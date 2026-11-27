package com.example.lyfta;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Đọc danh mục Firestore và ảnh từ tài nguyên của app (nguồn: free-exercise-db, Unlicense/public domain). */
public class Exercises {
    static class Exercise {
        String id, name, equipment, level;
        int group;
        List<String> secondary, steps;
    }

    private static List<Exercise> all;
    private static final LruCache<String, Bitmap> cache = new LruCache<>(24 * 1024 * 1024) {
        @Override protected int sizeOf(String k, Bitmap b) { return b.getByteCount(); }
    };

    static void loadCatalog(JSONArray records, int muscleCount) throws JSONException {
        List<Exercise> loaded = new ArrayList<>();
        for (int i = 0; i < records.length(); i++) {
            JSONObject record = records.getJSONObject(i);
            Exercise e = new Exercise();
            e.id = record.getString("id");
            e.name = record.getString("name");
            e.group = record.getInt("g");
            if (e.group < 0 || e.group >= muscleCount) {
                throw new JSONException("Nhóm cơ không hợp lệ: " + e.id);
            }
            e.equipment = record.optString("eq", "");
            e.level = record.optString("lvl", "");
            e.secondary = strings(record.optJSONArray("sec"));
            e.steps = strings(record.optJSONArray("ins"));
            loaded.add(e);
        }
        all = loaded;
    }

    private static List<String> strings(JSONArray values) throws JSONException {
        return values == null ? Collections.emptyList() : Arrays.asList(Data.strings(values));
    }

    static Exercise byId(Context c, String id) {
        for (Exercise e : all) if (e.id.equals(id)) return e;
        return null;
    }

    /** group < 0: tất cả nhóm. Lọc thêm theo từ khóa tên và (tuỳ chọn) chỉ yêu thích. */
    static List<Exercise> find(Context c, int group, String q, boolean favOnly) {
        List<Exercise> out = new ArrayList<>();
        q = q.toLowerCase();
        for (Exercise e : all) {
            if (group >= 0 && e.group != group) continue;
            if (!e.name.toLowerCase().contains(q)) continue;
            if (favOnly && !Store.isFav(c, e.id)) continue;
            out.add(e);
        }
        return out;
    }

    /** k = 0 hoặc 1 (hai khung hình của bài tập). Trả về null nếu thiếu ảnh. */
    static Bitmap image(Context c, String id, int k) {
        String key = id + "_" + k;
        Bitmap b = cache.get(key);
        if (b != null) return b;
        try (InputStream in = c.getAssets().open("exercises/" + key + ".jpg")) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 2;
            b = BitmapFactory.decodeStream(in, null, o);
            if (b != null) cache.put(key, b);
            return b;
        } catch (Exception e) {
            return null;
        }
    }
}
