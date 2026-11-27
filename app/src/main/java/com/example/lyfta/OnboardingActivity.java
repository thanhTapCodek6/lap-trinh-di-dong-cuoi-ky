package com.example.lyfta;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ProgressBar;
import android.widget.TextView;


import java.util.HashSet;
import java.util.Set;

/** Luồng làm quen theo video: chào mừng → vùng tập trung → số ngày → lý do → cân nặng → tải. */
public class OnboardingActivity extends LyftaActivity {
    private static final String[] DAYS = {"1 ngày một tuần", "2 ngày một tuần", "3 ngày một tuần", "4 ngày một tuần",
            "5 ngày một tuần", "6 ngày một tuần", "7 ngày một tuần"};
    private static final String[] REASONS = {"Để theo dõi sự tiến bộ của tôi theo thời gian",
            "Để duy trì động lực và tập luyện đều đặn", "Để tập luyện theo một kế hoạch rõ ràng",
            "Để đạt được các mục tiêu thể hình cụ thể", "Để hiểu cách cơ thể phục hồi và nghỉ ngơi", "Khác"};

    private int step = 0, weight = 75;
    private TextView title, sub, next;
    private LinearLayout options;
    private ProgressBar progress;
    private final Set<Integer> chosen = new HashSet<>();

    @Override
    protected void onDataReady(Bundle b) {
        setContentView(R.layout.activity_onboarding);
        title = findViewById(R.id.title);
        sub = findViewById(R.id.sub);
        options = findViewById(R.id.options);
        next = findViewById(R.id.next);
        progress = findViewById(R.id.progress);
        next.setOnClickListener(v -> { step++; render(); });
        render();
    }

    private void render() {
        options.removeAllViews();
        chosen.clear();
        progress.setProgress(step);
        next.setVisibility(View.VISIBLE);
        next.setText("Tiếp tục");
        switch (step) {
            case 0:
                title.setText("Mạnh mẽ hơn.\nXem sự tiến bộ của bạn.");
                sub.setText("");
                next.setText("Bắt đầu miễn phí");
                break;
            case 1:
                title.setText("Bạn muốn tập trung vào đâu?");
                sub.setText("Chọn bao nhiêu tùy thích. Bạn có thể thay đổi bất cứ lúc nào.");
                choices(Data.MUSCLES, true);
                break;
            case 2:
                title.setText("Bạn muốn tập luyện bao nhiêu ngày mỗi tuần?");
                sub.setText("Bạn có thể thay đổi bất cứ lúc nào");
                choices(DAYS, false);
                break;
            case 3:
                title.setText("Tại sao bạn theo dõi các buổi tập của mình?");
                sub.setText("Chọn bao nhiêu tùy thích.");
                choices(REASONS, true);
                break;
            case 4:
                title.setText("Bạn nặng bao nhiêu?");
                sub.setText("Đơn vị: kg");
                NumberPicker np = new NumberPicker(this);
                np.setMinValue(30);
                np.setMaxValue(200);
                np.setValue(weight);
                np.setOnValueChangedListener((p, o, n) -> weight = n);
                options.addView(np);
                break;
            default:
                title.setText("LYFTA");
                sub.setText("Đang tải...");
                next.setVisibility(View.GONE);
                saveProfile();
        }
    }

    private void saveProfile() {
        next.setVisibility(View.GONE);
        sub.setText(R.string.firebase_loading);
        Store.finishOnboarding(weight).addOnCompleteListener(task -> {
            if (isDestroyed() || isFinishing()) return;
            if (task.isSuccessful()) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                sub.setText(R.string.firebase_save_error);
                next.setText(R.string.firebase_retry);
                next.setVisibility(View.VISIBLE);
                next.setOnClickListener(v -> saveProfile());
            }
        });
    }

    private void choices(String[] labels, boolean multi) {
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(labels[i]);
            t.setTextSize(17);
            t.setTextColor(getColor(R.color.white));
            t.setGravity(Gravity.CENTER_VERTICAL);
            t.setPadding(40, 36, 40, 36);
            t.setBackgroundResource(R.drawable.bg_option);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = 20;
            t.setLayoutParams(lp);
            t.setOnClickListener(v -> {
                if (!multi) { chosen.clear(); for (int k = 0; k < options.getChildCount(); k++) options.getChildAt(k).setBackgroundResource(R.drawable.bg_option); }
                if (!chosen.remove(idx)) chosen.add(idx);
                t.setBackgroundResource(chosen.contains(idx) ? R.drawable.bg_option_sel : R.drawable.bg_option);
            });
            options.addView(t);
        }
    }
}
