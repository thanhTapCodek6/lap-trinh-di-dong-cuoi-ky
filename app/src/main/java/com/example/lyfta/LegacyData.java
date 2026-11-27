package com.example.lyfta;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Đọc kho cũ để nâng cấp một lần. ID cố định giúp lần chạy lại không tạo bản trùng. */
final class LegacyData {
    private LegacyData() { }

    private static final String ACCOUNT = "firebaseImportOwner";
    private static final String SKIP_PREFIX = "firebaseImportSkipped_";

    static boolean needsDecision(Context context, String uid) {
        SharedPreferences old = preferences(context);
        boolean hasRecords = old.contains("onboarded") || old.contains("favs")
                || old.contains("sessions") || old.contains("sets");
        return hasRecords && !old.contains(ACCOUNT) && !old.getBoolean(SKIP_PREFIX + uid, false);
    }

    static void chooseAccount(Context context, String uid, boolean include) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (include) editor.putString(ACCOUNT, uid);
        else editor.putBoolean(SKIP_PREFIX + uid, true);
        editor.apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("lyfta", Context.MODE_PRIVATE);
    }

    static Task<Boolean> importOnce(Context context, FirebaseFirestore db,
                                    DocumentReference user, DocumentSnapshot profile) {
        SharedPreferences old = preferences(context);
        if (!user.getId().equals(old.getString(ACCOUNT, null))
                || Boolean.TRUE.equals(profile.getBoolean("legacyImported"))) {
            return Tasks.forResult(false);
        }

        List<WriteBatch> batches = new ArrayList<>();
        int count = 0;
        for (String id : old.getStringSet("favs", Collections.emptySet())) {
            batch(db, batches, count++).set(user.collection("favorites").document(id),
                    Collections.singletonMap("exerciseId", id));
        }

        String[] sessions = old.getString("sessions", "").split(";");
        for (int i = 0; i < sessions.length; i++) {
            if (sessions[i].isEmpty()) continue;
            String[] row = sessions[i].split(",");
            try {
                Map<String, Object> record = Store.sessionData(
                        Long.parseLong(row[0]), Long.parseLong(row[1]), Long.parseLong(row[2]));
                batch(db, batches, count++).set(user.collection("sessions").document("legacy-" + i), record);
            } catch (NumberFormatException | IndexOutOfBoundsException error) {
                Log.w("LegacyData", "Bỏ qua buổi tập cũ sai định dạng ở dòng " + i);
            }
        }

        String[] sets = old.getString("sets", "").split(";");
        for (int i = 0; i < sets.length; i++) {
            if (sets[i].isEmpty()) continue;
            String[] row = sets[i].split(",");
            try {
                Map<String, Object> record = Store.setData(
                        row[0], Long.parseLong(row[1]), Long.parseLong(row[2]), Long.parseLong(row[3]));
                batch(db, batches, count++).set(user.collection("sets").document("legacy-" + i), record);
            } catch (NumberFormatException | IndexOutOfBoundsException error) {
                Log.w("LegacyData", "Bỏ qua hiệp tập cũ sai định dạng ở dòng " + i);
            }
        }

        boolean importOnboarding = old.getBoolean("onboarded", false)
                && !Boolean.TRUE.equals(profile.getBoolean("onboarded"));
        Map<String, Object> updates = new HashMap<>();
        updates.put("legacyImported", true);
        if (importOnboarding) {
            updates.put("onboarded", true);
            updates.put("weight", old.getInt("weight", 75));
        }
        batch(db, batches, count).set(user, updates, SetOptions.merge());

        Task<Void> written = Tasks.forResult(null);
        for (WriteBatch batch : batches) written = written.onSuccessTask(ignored -> batch.commit());
        return written.onSuccessTask(ignored -> Tasks.forResult(importOnboarding));
    }

    private static WriteBatch batch(FirebaseFirestore db, List<WriteBatch> batches, int count) {
        if (count % 400 == 0) batches.add(db.batch());
        return batches.get(batches.size() - 1);
    }
}
