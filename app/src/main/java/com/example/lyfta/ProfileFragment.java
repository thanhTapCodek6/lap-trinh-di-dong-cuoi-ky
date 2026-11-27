package com.example.lyfta;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.time.LocalDate;
import java.util.Arrays;

public class ProfileFragment extends Fragment {
    public ProfileFragment() { super(R.layout.fragment_profile); }

    @Override
    public void onViewCreated(@NonNull View v, Bundle b) {
        v.findViewById(R.id.auth_sign_out).setOnClickListener(button ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.auth_sign_out)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.auth_sign_out, (dialog, choice) -> {
                            Store.signOut();
                            AuthActivity.open(requireContext());
                        })
                        .show());
        LocalDate today = LocalDate.now(), from = today.minusMonths(3);
        ((TextView) v.findViewById(R.id.count)).setText(Data.sessions.size() + " tập luyện");
        ((TextView) v.findViewById(R.id.range)).setText("Th" + from.getMonthValue() + " " + from.getDayOfMonth() + ", "
                + from.getYear() + " - Th" + today.getMonthValue() + " " + today.getDayOfMonth() + ", " + today.getYear());

        LinearLayout dots = v.findViewById(R.id.dots);
        int size = (int) (14 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < 12; i++) {
            View d = new View(requireContext());
            d.setBackgroundResource(R.drawable.bg_dot);
            dots.addView(d, new LinearLayout.LayoutParams(size, size));
            if (i < 11) dots.addView(new View(requireContext()), new LinearLayout.LayoutParams(0, 1, 1));
        }

        RecyclerView rv = v.findViewById(R.id.muscles);
        rv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(new Adapters.MuscleAdapter(Arrays.asList(Data.MUSCLES), 110));

        View overview = v.findViewById(R.id.overview), empty = v.findViewById(R.id.empty);
        ((TabLayout) v.findViewById(R.id.tabs)).addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) {
                boolean first = t.getPosition() == 0;
                overview.setVisibility(first ? View.VISIBLE : View.GONE);
                empty.setVisibility(first ? View.GONE : View.VISIBLE);
            }
            @Override public void onTabUnselected(TabLayout.Tab t) { }
            @Override public void onTabReselected(TabLayout.Tab t) { }
        });
    }
}
