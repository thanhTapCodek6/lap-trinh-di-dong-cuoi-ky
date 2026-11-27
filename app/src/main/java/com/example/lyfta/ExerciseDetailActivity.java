package com.example.lyfta;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExerciseDetailActivity extends LyftaActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Exercises.Exercise ex;
    private LinearLayout content;
    private int frame;

    @Override
    protected void onDataReady(Bundle b) {
        setContentView(R.layout.activity_exercise_detail);
        ex = Exercises.byId(this, getIntent().getStringExtra("id"));
        if (ex == null) { finish(); return; }

        findViewById(R.id.back).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.title)).setText(ex.name);
        content = findViewById(R.id.content);

        // hai khung hình luân phiên để mô phỏng chuyển động
        ImageView photo = findViewById(R.id.photo);
        handler.post(new Runnable() {
            @Override public void run() {
                photo.setImageBitmap(Exercises.image(ExerciseDetailActivity.this, ex.id, frame++ % 2));
                handler.postDelayed(this, 900);
            }
        });

        TextView fav = findViewById(R.id.fav);
        paintFav(fav);
        fav.setOnClickListener(v -> { Store.toggleFav(this, ex.id); paintFav(fav); });
        findViewById(R.id.youtube).setOnClickListener(v -> open(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(ex.name + " exercise")))));
        findViewById(R.id.share).setOnClickListener(v -> open(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain").putExtra(Intent.EXTRA_TEXT, "Bài tập " + ex.name + " (Lyfta)"), null)));

        TabLayout tabs = findViewById(R.id.tabs);
        for (String t : new String[]{"Giới thiệu", "Lịch sử", "Tiến độ"}) tabs.addTab(tabs.newTab().setText(t));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { show(t.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab t) { }
            @Override public void onTabReselected(TabLayout.Tab t) { }
        });
        show(0);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void open(Intent i) {
        try { startActivity(i); } catch (Exception e) { /* không có ứng dụng xử lý: bỏ qua */ }
    }

    private void paintFav(TextView fav) {
        fav.setTextColor(getColor(Store.isFav(this, ex.id) ? R.color.blue : R.color.white));
        fav.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(
                getColor(Store.isFav(this, ex.id) ? R.color.blue : R.color.white)));
    }

    private TextView text(String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(getColor(colorRes));
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, 12);
        return t;
    }

    private void show(int tab) {
        content.removeAllViews();
        if (tab == 0) {
            content.addView(text("Cơ bắp mục tiêu", 20, true, R.color.white));
            ImageView fig = new ImageView(this);
            fig.setImageResource(Data.MUSCLE_ICONS[ex.group]);
            fig.setLayoutParams(new LinearLayout.LayoutParams((int) (120 * getResources().getDisplayMetrics().density),
                    (int) (150 * getResources().getDisplayMetrics().density)));
            content.addView(fig);
            content.addView(text(Data.MUSCLES[ex.group] + " · " + ex.equipment + " · " + ex.level, 15, false, R.color.muted));
            if (!ex.secondary.isEmpty()) content.addView(text("Cơ phụ: " + String.join(", ", ex.secondary), 15, false, R.color.muted));
            content.addView(text("Hướng dẫn", 20, true, R.color.white));
            for (int i = 0; i < ex.steps.size(); i++) content.addView(text((i + 1) + ". " + ex.steps.get(i), 16, false, R.color.white));
            return;
        }
        List<long[]> h = Store.history(this, ex.id);
        if (h.isEmpty()) {
            content.addView(text("Chưa có dữ liệu", 16, false, R.color.muted));
        } else if (tab == 1) {
            SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (long[] r : h) content.addView(text(f.format(new Date(r[0])) + "  —  " + r[1] + " kg × " + r[2], 16, false, R.color.white));
        } else {
            long best = 0, vol = 0;
            for (long[] r : h) { best = Math.max(best, r[1]); vol += r[1] * r[2]; }
            content.addView(text("Mức tạ cao nhất: " + best + " kg", 18, true, R.color.white));
            content.addView(text("Tổng khối lượng: " + vol + " kg trong " + h.size() + " hiệp", 16, false, R.color.muted));
        }
    }
}
