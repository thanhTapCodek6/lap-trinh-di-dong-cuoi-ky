package com.example.lyfta;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

public class AuthActivity extends AppCompatActivity {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private EditText email, password;
    private Button signIn, register, reset;
    private TextView feedback;
    private ProgressBar progress;

    static void open(Context context) {
        context.startActivity(new Intent(context, AuthActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    static FirebaseUser currentAccount() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null && !user.isAnonymous() ? user : null;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (currentAccount() != null) {
            openApp();
            return;
        }
        if (auth.getCurrentUser() != null) Store.signOut();

        setContentView(R.layout.activity_auth);
        email = findViewById(R.id.auth_email);
        password = findViewById(R.id.auth_password);
        signIn = findViewById(R.id.auth_sign_in);
        register = findViewById(R.id.auth_register);
        reset = findViewById(R.id.auth_reset);
        feedback = findViewById(R.id.auth_feedback);
        progress = findViewById(R.id.auth_progress);

        signIn.setOnClickListener(view -> authenticate(false));
        register.setOnClickListener(view -> authenticate(true));
        reset.setOnClickListener(view -> resetPassword());
    }

    private void authenticate(boolean create) {
        String address = emailAddress();
        if (address == null) return;
        String secret = password.getText().toString();
        if (secret.isEmpty() || (create && secret.length() < 6)) {
            password.setError(getString(create ? R.string.auth_weak_password : R.string.auth_required_password));
            return;
        }
        setBusy(true);
        Task<AuthResult> request = create ? auth.createUserWithEmailAndPassword(address, secret)
                : auth.signInWithEmailAndPassword(address, secret);
        request.addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed()) return;
            setBusy(false);
            if (task.isSuccessful()) {
                openApp();
            } else {
                Exception error = task.getException();
                int message = error instanceof FirebaseAuthWeakPasswordException ? R.string.auth_weak_password
                        : create ? R.string.auth_register_error : R.string.auth_sign_in_error;
                showResult(error, message);
            }
        });
    }

    private void resetPassword() {
        String address = emailAddress();
        if (address == null) return;
        setBusy(true);
        auth.setLanguageCode("vi");
        auth.sendPasswordResetEmail(address).addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed()) return;
            setBusy(false);
            if (task.isSuccessful()) feedback.setText(R.string.auth_reset_sent);
            else showResult(task.getException(), R.string.auth_reset_error);
        });
    }

    private String emailAddress() {
        String address = email.getText().toString().trim();
        if (Patterns.EMAIL_ADDRESS.matcher(address).matches()) return address;
        email.setError(getString(R.string.auth_invalid_email));
        return null;
    }

    private void showResult(Exception error, int message) {
        feedback.setText(error instanceof FirebaseNetworkException ? R.string.auth_network_error : message);
    }

    private void setBusy(boolean busy) {
        signIn.setEnabled(!busy);
        register.setEnabled(!busy);
        reset.setEnabled(!busy);
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        if (busy) feedback.setText("");
    }

    private void openApp() {
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
