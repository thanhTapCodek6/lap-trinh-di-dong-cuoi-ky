package com.example.lyfta;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class LibraryFragment extends Fragment {
    public LibraryFragment() { super(R.layout.fragment_library); }

    @Override
    public void onViewCreated(@NonNull View v, Bundle b) {
        LinearLayout rows = v.findViewById(R.id.rows);
        row(rows, R.drawable.ic_add, getString(R.string.create_program), "");
        row(rows, R.drawable.ic_bookmark, getString(R.string.favorites), Store.favs(requireContext()).size() + " bài tập")
                .setOnClickListener(x -> startActivity(new android.content.Intent(requireContext(), ExerciseListActivity.class)
                        .putExtra("fav", true)));
        row(rows, R.drawable.ic_library, "Trọng", getString(R.string.zero_exercises));
    }

    private View row(LinearLayout parent, int icon, String title, String sub) {
        View r = LayoutInflater.from(requireContext()).inflate(R.layout.item_library_row, parent, false);
        ((ImageView) r.findViewById(R.id.icon)).setImageResource(icon);
        ((TextView) r.findViewById(R.id.title)).setText(title);
        TextView s = r.findViewById(R.id.sub);
        s.setText(sub);
        s.setVisibility(sub.isEmpty() ? View.GONE : View.VISIBLE);
        parent.addView(r);
        return r;
    }

    @Override
    public void onResume() {
        super.onResume(); // số bài tập yêu thích có thể đã đổi
        View v = getView();
        if (v != null) { ((LinearLayout) v.findViewById(R.id.rows)).removeAllViews(); onViewCreated(v, null); }
    }
}
