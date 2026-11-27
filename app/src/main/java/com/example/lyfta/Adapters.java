package com.example.lyfta;

import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class Adapters {
    static class VH extends RecyclerView.ViewHolder {
        VH(View v) { super(v); }
    }

    /** Thẻ chương trình / huấn luyện viên (item_program). kind: 0 = chương trình, 1 = huấn luyện viên. */
    static class ProgramAdapter extends RecyclerView.Adapter<VH> {
        final List<Data.Program> items;
        final boolean badge;
        final int kind;

        ProgramAdapter(List<Data.Program> items, boolean badge, int kind) {
            this.items = items; this.badge = badge; this.kind = kind;
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_program, p, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int i) {
            Data.Program p = items.get(i);
            Context c = h.itemView.getContext();
            View v = h.itemView;
            ImageView cover = v.findViewById(R.id.cover);
            cover.setImageBitmap(Exercises.image(c, p.ids[0], 0));
            // nhân màu: nền trắng của ảnh thành màu chương trình, chữ nổi lên
            cover.setColorFilter(p.color, PorterDuff.Mode.MULTIPLY);
            ((TextView) v.findViewById(R.id.image)).setText(p.name.length() > 18 ? p.name.substring(0, 18) : p.name);
            v.findViewById(R.id.badge).setVisibility(badge ? View.VISIBLE : View.GONE);
            ((TextView) v.findViewById(R.id.name)).setText(p.name);
            ((TextView) v.findViewById(R.id.downloads)).setText(p.downloads);
            ((TextView) v.findViewById(R.id.rating)).setText(p.rating);
            v.setOnClickListener(x -> {
                Data.Program[] src = kind == 0 ? Data.PROGRAMS : Data.TRAINERS;
                for (int k = 0; k < src.length; k++) {
                    if (src[k] == p) {
                        c.startActivity(new Intent(c, ProgramActivity.class).putExtra("kind", kind).putExtra("idx", k));
                    }
                }
            });
        }

        @Override public int getItemCount() { return items.size(); }
    }

    /** Nhóm cơ (item_muscle); widthDp > 0 khi dùng trong danh sách cuộn ngang. Bấm vào để xem bài tập của nhóm. */
    static class MuscleAdapter extends RecyclerView.Adapter<VH> {
        final List<String> items;
        final int widthDp;

        MuscleAdapter(List<String> items, int widthDp) { this.items = items; this.widthDp = widthDp; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_muscle, p, false);
            if (widthDp > 0) {
                v.getLayoutParams().width = (int) (widthDp * p.getResources().getDisplayMetrics().density);
            }
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int i) {
            String name = items.get(i);
            int g = java.util.Arrays.asList(Data.MUSCLES).indexOf(name);
            ((ImageView) h.itemView.findViewById(R.id.img)).setImageResource(Data.MUSCLE_ICONS[g]);
            ((TextView) h.itemView.findViewById(R.id.name)).setText(name);
            Context c = h.itemView.getContext();
            h.itemView.setOnClickListener(x ->
                    c.startActivity(new Intent(c, ExerciseListActivity.class).putExtra("group", g)));
        }

        @Override public int getItemCount() { return items.size(); }
    }

    /** Thẻ bài tập (item_exercise) dạng lưới. */
    static class ExerciseAdapter extends RecyclerView.Adapter<VH> {
        interface OnPick { void pick(Exercises.Exercise e); }

        final List<Exercises.Exercise> items;
        final OnPick onPick;

        ExerciseAdapter(List<Exercises.Exercise> items, OnPick onPick) { this.items = items; this.onPick = onPick; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_exercise, p, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int i) {
            Exercises.Exercise e = items.get(i);
            View v = h.itemView;
            ((ImageView) v.findViewById(R.id.img)).setImageBitmap(Exercises.image(v.getContext(), e.id, 0));
            ((TextView) v.findViewById(R.id.name)).setText(e.name);
            ((TextView) v.findViewById(R.id.group)).setText(Data.MUSCLES[e.group]);
            v.setOnClickListener(x -> onPick.pick(e));
        }

        @Override public int getItemCount() { return items.size(); }
    }
}
