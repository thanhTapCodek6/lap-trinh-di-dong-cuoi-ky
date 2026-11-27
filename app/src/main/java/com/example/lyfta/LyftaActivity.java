package com.example.lyfta;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseUser;

/** Chờ Firebase và danh mục trước khi mở màn hình, kể cả khi Android khôi phục tiến trình. */
abstract class LyftaActivity extends AppCompatActivity {
    @Override
    protected final void onCreate(Bundle state) {
        // Fragment cũ có thể cần danh mục ngay trong onStart khi tiến trình bị khôi phục.
        Bundle restored = Store.ready() ? state : null;
        super.onCreate(restored);
        FirebaseUser account = AuthActivity.currentAccount();
        if (account == null) {
            AuthActivity.open(this);
            finish();
        } else if (Store.ready()) {
            onDataReady(restored);
        } else if (LegacyData.needsDecision(this, account.getUid())) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.auth_import_title)
                    .setMessage(getString(R.string.auth_import_message, account.getEmail()))
                    .setPositiveButton(R.string.auth_import, (dialog, choice) -> chooseImport(account, true))
                    .setNegativeButton(R.string.auth_skip_import, (dialog, choice) -> chooseImport(account, false))
                    .setCancelable(false)
                    .show();
        } else {
            loadData();
        }
    }

    protected abstract void onDataReady(Bundle state);

    private void chooseImport(FirebaseUser account, boolean include) {
        LegacyData.chooseAccount(this, account.getUid(), include);
        loadData();
    }

    private void loadData() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(32, 32, 32, 32);

        ProgressBar progress = new ProgressBar(this);
        content.addView(progress);
        TextView message = new TextView(this);
        message.setGravity(Gravity.CENTER);
        message.setText(R.string.firebase_loading);
        content.addView(message);
        Button retry = new Button(this);
        retry.setText(R.string.firebase_retry);
        retry.setVisibility(View.GONE);
        retry.setOnClickListener(view -> loadData());
        content.addView(retry);
        Button signOut = new Button(this);
        signOut.setText(R.string.auth_sign_out);
        signOut.setVisibility(View.GONE);
        signOut.setOnClickListener(view -> {
            Store.signOut();
            AuthActivity.open(this);
        });
        content.addView(signOut);
        setContentView(content);

        Store.open(this).addOnCompleteListener(task -> {
            if (isDestroyed() || isFinishing()) return;
            if (task.isSuccessful()) {
                onDataReady(null);
            } else {
                Log.e("LyftaActivity", "Firebase startup failed", task.getException());
                message.setText(R.string.firebase_load_error);
                progress.setVisibility(View.GONE);
                retry.setVisibility(View.VISIBLE);
                signOut.setVisibility(View.VISIBLE);
            }
        });
    }
}
