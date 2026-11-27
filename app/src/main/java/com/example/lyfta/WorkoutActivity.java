package com.example.lyfta;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.ArrayList;
import java.util.List;

public class WorkoutActivity extends LyftaActivity {
    private final List<String> sets = new ArrayList<>();
    private long total = 0;
    private final long start = System.currentTimeMillis();
    private String pickedId; // id bài tập chọn từ danh sách; null nếu tự gõ tên

    private final ActivityResultLauncher<Intent> picker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                Exercises.Exercise exercise = Exercises.byId(this, result.getData().getStringExtra("id"));
                if (exercise == null) return;
                pickedId = exercise.id;
                ((EditText) findViewById(R.id.name)).setText(exercise.name);
                ((ImageView) findViewById(R.id.thumb)).setImageBitmap(Exercises.image(this, exercise.id, 0));
            });

    @Override
    protected void onDataReady(Bundle b) {
        setContentView(R.layout.activity_workout);
        TextView log = findViewById(R.id.log);
        EditText name = findViewById(R.id.name), kg = findViewById(R.id.kg), reps = findViewById(R.id.reps);

        findViewById(R.id.pick).setOnClickListener(v ->
                picker.launch(new Intent(this, ExerciseListActivity.class).putExtra("pick", true)));

        findViewById(R.id.add).setOnClickListener(v -> {
            int w = parse(kg), n = parse(reps);
            String ex = name.getText().toString().trim();
            if (ex.isEmpty() || w == 0 || n == 0) return;
            if (pickedId != null && !Exercises.byId(this, pickedId).name.equals(ex)) pickedId = null; // đã sửa tên tay
            sets.add((sets.size() + 1) + ". " + ex + " — " + w + " kg × " + n);
            total += (long) w * n;
            Store.addSet(this, pickedId != null ? pickedId : ex, w, n);
            log.setText(String.join("\n", sets));
            log.setTextColor(getColor(R.color.white));
            kg.setText("");
            reps.setText("");
        });
        findViewById(R.id.finish).setOnClickListener(v -> {
            if (sets.isEmpty()) return;
            long min = Math.max(1, (System.currentTimeMillis() - start) / 60000);
            Store.addSession(this, System.currentTimeMillis(), min, total);
            finish();
        });
        findViewById(R.id.cancel).setOnClickListener(v -> finish());
    }

    private int parse(EditText e) {
        try { return Integer.parseInt(e.getText().toString()); } catch (NumberFormatException x) { return 0; }
    }
}
