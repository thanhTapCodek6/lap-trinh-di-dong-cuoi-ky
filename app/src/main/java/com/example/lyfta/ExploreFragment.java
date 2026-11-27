package com.example.lyfta;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ExploreFragment extends Fragment {
    private static final int[] HINTS = {R.string.search_programs, R.string.search_exercises, R.string.search_trainers};
    private LinearLayout list;
    private EditText search;
    private TabLayout tabs;

    public ExploreFragment() { super(R.layout.fragment_explore); }

    @Override
    public void onViewCreated(@NonNull View v, Bundle b) {
        list = v.findViewById(R.id.list);
        search = v.findViewById(R.id.search);
        tabs = v.findViewById(R.id.tabs);
        search.setHint(HINTS[0]);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) {
                search.setHint(HINTS[t.getPosition()]);
                search.setText(""); // gọi lại build() qua TextWatcher
                build();
            }
            @Override public void onTabUnselected(TabLayout.Tab t) { }
            @Override public void onTabReselected(TabLayout.Tab t) { }
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void afterTextChanged(Editable e) { build(); }
        });
        build();
    }

    private void build() {
        list.removeAllViews();
        String q = search.getText().toString().toLowerCase();
        switch (tabs.getSelectedTabPosition()) {
            case 0:
                section(R.string.popular, filter(Data.PROGRAMS, q), false, 0);
                section(R.string.recommended, filter(new Data.Program[]{Data.PROGRAMS[2], Data.PROGRAMS[3],
                        Data.PROGRAMS[0], Data.PROGRAMS[1]}, q), false, 0);
                break;
            case 1:
                RecyclerView grid = new RecyclerView(requireContext());
                grid.setNestedScrollingEnabled(false);
                if (q.isEmpty()) { // không tìm kiếm: lưới nhóm cơ; có chữ: danh sách bài tập khớp tên
                    grid.setLayoutManager(new GridLayoutManager(requireContext(), 3));
                    grid.setPadding(dp(8), dp(16), dp(8), 0);
                    grid.setAdapter(new Adapters.MuscleAdapter(Arrays.asList(Data.MUSCLES), 0));
                } else {
                    grid.setLayoutManager(new GridLayoutManager(requireContext(), 2));
                    grid.setPadding(dp(10), dp(10), dp(10), 0);
                    grid.setAdapter(new Adapters.ExerciseAdapter(Exercises.find(requireContext(), -1, q, false),
                            e -> startActivity(new android.content.Intent(requireContext(), ExerciseDetailActivity.class)
                                    .putExtra("id", e.id))));
                }
                list.addView(grid);
                break;
            default:
                section(R.string.top_picks, filter(new Data.Program[]{Data.TRAINERS[0], Data.TRAINERS[1]}, q), true, 1);
                section(R.string.new_trainer_programs, filter(new Data.Program[]{Data.TRAINERS[2], Data.TRAINERS[3]}, q), false, 1);
        }
    }

    private List<Data.Program> filter(Data.Program[] all, String q) {
        List<Data.Program> out = new ArrayList<>();
        for (Data.Program p : all) if (p.name.toLowerCase().contains(q)) out.add(p);
        return out;
    }

    private void section(int title, List<Data.Program> items, boolean badge, int kind) {
        View s = LayoutInflater.from(requireContext()).inflate(R.layout.item_section, list, false);
        ((TextView) s.findViewById(R.id.title)).setText(title);
        RecyclerView rv = s.findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(new Adapters.ProgramAdapter(items, badge, kind));
        list.addView(s);
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
}
