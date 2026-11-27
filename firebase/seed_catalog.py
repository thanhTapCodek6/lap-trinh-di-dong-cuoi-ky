#!/usr/bin/env python3
"""Load the Lyfta catalog once using an authorized Firestore REST token."""
import argparse
import json
import os
import re
import sys
import urllib.error
import urllib.request
from pathlib import Path


def firestore_value(value):
    if value is None:
        return {"nullValue": None}
    if isinstance(value, str):
        return {"stringValue": value}
    if isinstance(value, int):
        return {"integerValue": str(value)}
    if isinstance(value, list):
        return {"arrayValue": {"values": [firestore_value(item) for item in value]} if value else {}}
    if isinstance(value, dict):
        return {"mapValue": {"fields": {key: firestore_value(item) for key, item in value.items()}}}
    raise ValueError(f"Unsupported catalog value type: {type(value).__name__}")


def request_json(url, token, payload=None):
    body = None if payload is None else json.dumps(payload).encode("utf-8")
    request = urllib.request.Request(url, data=body, headers={
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json",
    })
    with urllib.request.urlopen(request, timeout=25) as response:
        return json.load(response)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("project_id")
    options = parser.parse_args()
    if not re.fullmatch(r"[a-z][a-z0-9-]{4,28}[a-z0-9]", options.project_id):
        parser.error("Invalid Firebase project ID")

    emulator = os.environ.get("FIRESTORE_EMULATOR_HOST")
    token = "owner" if emulator else os.environ.get("FIREBASE_ACCESS_TOKEN")
    if not token:
        parser.error("Set FIREBASE_ACCESS_TOKEN to an authorized Firestore token")
    if emulator and not re.fullmatch(r"(localhost|127\.0\.0\.1):\d+", emulator):
        parser.error("Use a loopback address for FIRESTORE_EMULATOR_HOST")

    host = f"http://{emulator}" if emulator else "https://firestore.googleapis.com"
    database = f"projects/{options.project_id}/databases/(default)"
    collection_url = f"{host}/v1/{database}/documents"
    doc_url = f"{collection_url}/catalog/current"
    catalog = json.loads(Path(__file__).with_name("catalog.json").read_text(encoding="utf-8"))
    fields = {key: firestore_value(value) for key, value in catalog.items()}

    try:
        current = request_json(doc_url, token)
    except urllib.error.HTTPError as error:
        if error.code != 404:
            raise
        request_json(f"{collection_url}:commit", token, {"writes": [{
            "update": {"name": f"{database}/documents/catalog/current", "fields": fields},
            "currentDocument": {"exists": False},
        }]})
        current = request_json(doc_url, token)
    if current["fields"] != fields:
        raise ValueError("A different catalog already exists; it was left unchanged")
    print(f"Verified {len(catalog['exercises'])} exercises in {options.project_id}/catalog/current")


if __name__ == "__main__":
    try:
        main()
    except urllib.error.HTTPError as error:
        print(error.read().decode("utf-8", errors="replace"), file=sys.stderr)
        sys.exit(1)
    except (ValueError, OSError) as error:
        print(error, file=sys.stderr)
        sys.exit(1)
