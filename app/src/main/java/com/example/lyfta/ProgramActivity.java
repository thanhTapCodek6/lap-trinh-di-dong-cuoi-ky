package com.example.lyfta;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


/** Chi tiết chương trình. Extras: "kind" (0 chương trình / 1 huấn luyện viên), "idx". */
public class ProgramActivity extends LyftaActivity {
    @Override
    protected void onDataReady(Bundle b) {
        setContentView(R.layout.activity_program);
        Data.Program[] src = getIntent().getIntExtra("kind", 0) == 0 ? Data.PROGRAMS : Data.TRAINERS;
        Data.Program p = src[getIntent().getIntExtra("idx", 0)];

        findViewById(R.id.back).setOnClickListener(v -> finish());
        ImageView cover = findViewById(R.id.cover);
        cover.setImageBitmap(Exercises.image(this, p.ids[0], 0));
        cover.setColorFilter(p.color, PorterDuff.Mode.MULTIPLY);
        ((TextView) findViewById(R.id.name)).setText(p.name);
        ((TextView) findViewById(R.id.meta)).setText("★ " + p.rating + " · " + p.downloads);

        TextView download = findViewById(R.id.download);
        download.setOnClickListener(v -> { download.setText("Đã tải xuống"); download.setEnabled(false); });
        findViewById(R.id.route).setOnClickListener(v -> startActivity(new Intent(this, WorkoutActivity.class)));

        LinearLayout list = findViewById(R.id.list);
        for (String id : p.ids) {
            Exercises.Exercise e = Exercises.byId(this, id);
            if (e == null) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_exercise_row, list, false);
            ((ImageView) row.findViewById(R.id.img)).setImageBitmap(Exercises.image(this, e.id, 0));
            ((TextView) row.findViewById(R.id.name)).setText(e.name);
            ((TextView) row.findViewById(R.id.sub)).setText("1 hiệp · " + Data.MUSCLES[e.group]);
            row.setOnClickListener(v -> startActivity(new Intent(this, ExerciseDetailActivity.class).putExtra("id", e.id)));
            list.addView(row);
        }
    }
}
