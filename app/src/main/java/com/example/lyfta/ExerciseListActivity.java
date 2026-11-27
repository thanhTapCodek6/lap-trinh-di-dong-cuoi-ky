package com.example.lyfta;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Danh sách bài tập, lọc theo nhóm cơ / từ khóa.
 * Extras: "group" (int, -1 = tất cả), "pick" (boolean: chọn bài tập rồi trả về id), "fav" (chỉ yêu thích).
 */
public class ExerciseListActivity extends LyftaActivity {
    private int group;
    private boolean pick, favOnly;
    private EditText search;
    private RecyclerView rv;
    private LinearLayout filter;

    @Override
    protected void onDataReady(Bundle b) {
        setContentView(R.layout.activity_exercises);
        group = getIntent().getIntExtra("group", -1);
        pick = getIntent().getBooleanExtra("pick", false);
        favOnly = getIntent().getBooleanExtra("fav", false);

        ((TextView) findViewById(R.id.title)).setText(pick ? "Thêm bài tập" : favOnly ? "Yêu thích" : "Bài tập");
        findViewById(R.id.back).setOnClickListener(v -> finish());
        search = findViewById(R.id.search);
        rv = findViewById(R.id.rv);
        filter = findViewById(R.id.filter);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void afterTextChanged(Editable e) { refresh(); }
        });
        buildFilter();
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (rv != null) refresh(); // yêu thích có thể đã đổi ở màn chi tiết
    }

    /** Hàng biểu tượng nhóm cơ: "Tất cả" + 9 nhóm, nhóm đang chọn có viền xanh. */
    private void buildFilter() {
        filter.removeAllViews();
        int size = (int) (56 * getResources().getDisplayMetrics().density);
        for (int g = -1; g < Data.MUSCLES.length; g++) {
            final int idx = g;
            View item;
            if (g < 0) {
                TextView all = new TextView(this);
                all.setText("Tất cả");
                all.setGravity(android.view.Gravity.CENTER);
                all.setTextColor(getColor(R.color.white));
                item = all;
            } else {
                ImageView iv = new ImageView(this);
                iv.setImageResource(Data.MUSCLE_ICONS[g]);
                iv.setPadding(6, 6, 6, 6);
                item = iv;
            }
            item.setBackgroundResource(idx == group ? R.drawable.bg_option_sel : R.drawable.bg_option);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size + size / 4);
            lp.rightMargin = size / 6;
            item.setLayoutParams(lp);
            item.setOnClickListener(v -> { group = idx; buildFilter(); refresh(); });
            filter.addView(item);
        }
    }

    private void refresh() {
        rv.setAdapter(new Adapters.ExerciseAdapter(
                Exercises.find(this, group, search.getText().toString(), favOnly), e -> {
            if (pick) {
                setResult(RESULT_OK, new Intent().putExtra("id", e.id));
                finish();
            } else {
                startActivity(new Intent(this, ExerciseDetailActivity.class).putExtra("id", e.id));
            }
        }));
    }
}
