package com.example.lyfta;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Danh mục đọc từ Cloud Firestore và dữ liệu dùng để hiển thị trong phiên hiện tại. */
public class Data {
    public static class Program {
        final String name, downloads, rating;
        final int color;
        final String[] ids;

        Program(JSONObject record) throws JSONException {
            name = record.getString("name");
            downloads = record.getString("downloads");
            rating = record.getString("rating");
            color = (int) record.getLong("color");
            ids = strings(record.getJSONArray("ids"));
            if (ids.length == 0) throw new JSONException("Chương trình thiếu bài tập");
        }
    }

    // Mỗi buổi tập: {thời điểm (ms), số phút, khối lượng kg}.
    static final List<long[]> sessions = new ArrayList<>();
    static String[] MUSCLES;
    static Program[] PROGRAMS, TRAINERS;

    static final int[] MUSCLE_ICONS = {R.drawable.ic_muscle_0, R.drawable.ic_muscle_1, R.drawable.ic_muscle_2,
            R.drawable.ic_muscle_3, R.drawable.ic_muscle_4, R.drawable.ic_muscle_5, R.drawable.ic_muscle_6,
            R.drawable.ic_muscle_7, R.drawable.ic_muscle_8};

    static void loadCatalog(JSONObject catalog) throws JSONException {
        String[] muscles = strings(catalog.getJSONArray("muscles"));
        Program[] programs = programs(catalog.getJSONArray("programs"));
        Program[] trainers = programs(catalog.getJSONArray("trainers"));
        if (muscles.length != MUSCLE_ICONS.length || programs.length < 4 || trainers.length < 4) {
            throw new JSONException("Danh mục không khớp với giao diện");
        }
        Exercises.loadCatalog(catalog.getJSONArray("exercises"), muscles.length);
        MUSCLES = muscles;
        PROGRAMS = programs;
        TRAINERS = trainers;
    }

    static String[] strings(JSONArray values) throws JSONException {
        String[] result = new String[values.length()];
        for (int i = 0; i < values.length(); i++) result[i] = values.getString(i);
        return result;
    }

    private static Program[] programs(JSONArray values) throws JSONException {
        Program[] result = new Program[values.length()];
        for (int i = 0; i < values.length(); i++) result[i] = new Program(values.getJSONObject(i));
        return result;
    }
}
