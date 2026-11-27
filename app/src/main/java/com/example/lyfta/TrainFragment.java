package com.example.lyfta;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.time.LocalDate;

public class TrainFragment extends Fragment {
    public TrainFragment() { super(R.layout.fragment_train); }

    @Override
    public void onViewCreated(@NonNull View v, Bundle b) {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
        ((TextView) v.findViewById(R.id.month)).setText("tháng " + today.getMonthValue() + " " + today.getDayOfMonth());
        ((TextView) v.findViewById(R.id.streak)).setText("" + Data.sessions.size());

        LinearLayout days = v.findViewById(R.id.days);
        for (int i = 0; i < 7; i++) {
            LocalDate d = monday.plusDays(i);
            boolean isToday = d.equals(today);
            View day = LayoutInflater.from(requireContext()).inflate(R.layout.item_day, days, false);
            TextView dow = day.findViewById(R.id.dow);
            dow.setText(isToday ? "HÔM NAY" : i == 6 ? "CN" : "T." + (i + 2));
            if (isToday) dow.setTextColor(getResources().getColor(R.color.white, null));
            TextView num = day.findViewById(R.id.num);
            num.setText("" + d.getDayOfMonth());
            if (isToday) num.setBackgroundResource(R.drawable.bg_avatar_dark);
            days.addView(day);
        }

        View.OnClickListener start = x -> startActivity(new Intent(requireContext(), WorkoutActivity.class));
        v.findViewById(R.id.fab).setOnClickListener(start);
        action(v.findViewById(R.id.act_start), R.drawable.ic_play, R.string.start_new, R.string.start_new_sub, start);
        action(v.findViewById(R.id.act_plan), R.drawable.ic_search, R.string.find_plan, R.string.find_plan_sub,
                x -> ((MainActivity) requireActivity()).select(R.id.nav_explore));
    }

    private void action(View row, int icon, int title, int sub, View.OnClickListener click) {
        ((ImageView) row.findViewById(R.id.icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.title)).setText(title);
        ((TextView) row.findViewById(R.id.sub)).setText(sub);
        row.setOnClickListener(click);
    }
}
