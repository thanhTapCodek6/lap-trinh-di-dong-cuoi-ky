package com.example.lyfta;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Dữ liệu cá nhân trên Firestore, dưới UID Firebase của tài khoản. */
public class Store {
    private static final Set<String> favorites = new TreeSet<>();
    private static final Map<String, LoggedSet> sets = new LinkedHashMap<>();
    private static DocumentReference user;
    private static Task<Void> opening;
    private static boolean onboarded;

    static boolean ready() {
        FirebaseUser account = AuthActivity.currentAccount();
        return account != null && user != null && user.getId().equals(account.getUid())
                && opening != null && opening.isSuccessful();
    }

    static void signOut() {
        FirebaseAuth.getInstance().signOut();
        user = null;
        opening = null;
        onboarded = false;
        favorites.clear();
        sets.clear();
        Data.sessions.clear();
    }

    static Task<Void> open(Context context) {
        FirebaseUser account = AuthActivity.currentAccount();
        if (account == null) return Tasks.forException(new IllegalStateException("Chưa đăng nhập"));
        String uid = account.getUid();
        if (user != null && user.getId().equals(uid) && opening != null
                && (!opening.isComplete() || opening.isSuccessful())) return opening;

        Context app = context.getApplicationContext();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference profileRef = db.collection("users").document(uid);
        user = profileRef;
        Task<DocumentSnapshot> catalog = db.document("catalog/current").get();
        Task<DocumentSnapshot> profile = profileRef.get();
        opening = Tasks.whenAll(catalog, profile).onSuccessTask(ignored -> {
            checkAccount(profileRef);
            if (!catalog.getResult().exists()) {
                throw new IllegalStateException("Thiếu danh mục bài tập trong Firestore");
            }
            Data.loadCatalog(new JSONObject(catalog.getResult().getData()));
            DocumentSnapshot savedProfile = profile.getResult();
            onboarded = Boolean.TRUE.equals(savedProfile.getBoolean("onboarded"));
            return LegacyData.importOnce(app, db, profileRef, savedProfile)
                    .onSuccessTask(importedOnboarding -> {
                        checkAccount(profileRef);
                        onboarded |= importedOnboarding;
                        return loadPersonalRecords(profileRef);
                    });
        });
        return opening;
    }

    private static void checkAccount(DocumentReference openedAccount) {
        if (user != openedAccount) throw new IllegalStateException("Tài khoản đã thay đổi");
    }

    private static Task<Void> loadPersonalRecords(DocumentReference profileRef) {
        Task<QuerySnapshot> savedFavorites = profileRef.collection("favorites").get();
        Task<QuerySnapshot> savedSessions = profileRef.collection("sessions").get();
        Task<QuerySnapshot> savedSets = profileRef.collection("sets").get();
        return Tasks.whenAll(savedFavorites, savedSessions, savedSets).onSuccessTask(ignored -> {
            checkAccount(profileRef);
            favorites.clear();
            for (DocumentSnapshot record : savedFavorites.getResult()) favorites.add(record.getId());

            Data.sessions.clear();
            for (DocumentSnapshot record : savedSessions.getResult()) {
                Data.sessions.add(new long[]{record.getLong("time"), record.getLong("minutes"),
                        record.getLong("volume")});
            }

            sets.clear();
            for (DocumentSnapshot record : savedSets.getResult()) {
                sets.put(record.getId(), new LoggedSet(record.getString("exerciseId"),
                        record.getLong("time"), record.getLong("kg"), record.getLong("reps")));
            }
            return Tasks.forResult(null);
        });
    }

    static boolean onboarded(Context context) { return onboarded; }

    static Task<Void> finishOnboarding(int weight) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("onboarded", true);
        profile.put("weight", weight);
        DocumentReference profileRef = user;
        return profileRef.set(profile, SetOptions.merge())
                .onSuccessTask(ignored -> {
                    checkAccount(profileRef);
                    onboarded = true;
                    return Tasks.forResult(null);
                });
    }

    static Set<String> favs(Context context) { return Collections.unmodifiableSet(favorites); }
    static boolean isFav(Context context, String id) { return favorites.contains(id); }

    static void toggleFav(Context context, String id) {
        DocumentReference record = user.collection("favorites").document(id);
        boolean added = favorites.add(id);
        if (!added) favorites.remove(id);
        Task<Void> write = added ? record.set(Collections.singletonMap("exerciseId", id)) : record.delete();
        observeWrite(context, write);
    }

    static void addSession(Context context, long time, long minutes, long volume) {
        long[] session = {time, minutes, volume};
        Data.sessions.add(session);
        Task<Void> write = user.collection("sessions").document().set(sessionData(time, minutes, volume));
        write.addOnFailureListener(error -> Data.sessions.remove(session));
        observeWrite(context, write);
    }

    static void addSet(Context context, String id, int kg, int reps) {
        DocumentReference record = user.collection("sets").document();
        LoggedSet set = new LoggedSet(id, System.currentTimeMillis(), kg, reps);
        sets.put(record.getId(), set);
        Task<Void> write = record.set(setData(id, set.time, kg, reps));
        write.addOnFailureListener(error -> sets.remove(record.getId()));
        observeWrite(context, write);
    }

    static List<long[]> history(Context context, String id) {
        List<long[]> result = new ArrayList<>();
        for (LoggedSet set : sets.values()) {
            if (id.equals(set.exerciseId)) result.add(new long[]{set.time, set.kg, set.reps});
        }
        result.sort((a, b) -> Long.compare(b[0], a[0]));
        return result;
    }

    static Map<String, Object> sessionData(long time, long minutes, long volume) {
        Map<String, Object> record = new HashMap<>();
        record.put("time", time);
        record.put("minutes", minutes);
        record.put("volume", volume);
        return record;
    }

    static Map<String, Object> setData(String exerciseId, long time, long kg, long reps) {
        Map<String, Object> record = new HashMap<>();
        record.put("exerciseId", exerciseId);
        record.put("time", time);
        record.put("kg", kg);
        record.put("reps", reps);
        return record;
    }

    private static void observeWrite(Context context, Task<Void> write) {
        Context app = context.getApplicationContext();
        write.addOnFailureListener(error -> {
            Log.e("Store", "Firestore write failed", error);
            Toast.makeText(app, "Không lưu được dữ liệu lên Firebase.", Toast.LENGTH_LONG).show();
        });
    }

    private static class LoggedSet {
        final String exerciseId;
        final long time, kg, reps;

        LoggedSet(String exerciseId, long time, long kg, long reps) {
            this.exerciseId = exerciseId;
            this.time = time;
            this.kg = kg;
            this.reps = reps;
        }
    }
}
