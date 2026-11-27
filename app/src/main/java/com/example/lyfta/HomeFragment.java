package com.example.lyfta;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {
    public HomeFragment() { super(R.layout.fragment_home); }

    @Override
    public void onViewCreated(@NonNull View v, Bundle b) {
        View.OnClickListener start = x -> startActivity(new Intent(requireContext(), WorkoutActivity.class));
        v.findViewById(R.id.btn_start).setOnClickListener(start);
        v.findViewById(R.id.fab).setOnClickListener(start);

        long weekAgo = System.currentTimeMillis() - 7L * 86400000;
        int n = 0, min = 0, vol = 0;
        for (long[] s : Data.sessions) if (s[0] > weekAgo) { n++; min += s[1]; vol += s[2]; }
        set(v, R.id.v_sessions, R.id.d_sessions, "" + n, "" + n);
        set(v, R.id.v_minutes, R.id.d_minutes, min + " phút", min + " phút");
        set(v, R.id.v_volume, R.id.d_volume, vol + " kg", vol + " kg");
    }

    private void set(View v, int valueId, int deltaId, String value, String delta) {
        ((TextView) v.findViewById(valueId)).setText(value);
        ((TextView) v.findViewById(deltaId)).setText("▲ " + delta);
    }
}
