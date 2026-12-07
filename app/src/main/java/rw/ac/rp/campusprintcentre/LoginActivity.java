package rw.ac.rp.campusprintcentre;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.google.gson.JsonObject;
import rw.ac.rp.campusprintcentre.databinding.ActivityLoginBinding;

public final class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private boolean requestRunning;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.apply(binding.getRoot());
        if (getIntent().getBooleanExtra("session_expired", false)) showError(getString(R.string.session_expired));
        String notice = getIntent().getStringExtra("notice");
        if (notice != null) Toast.makeText(this, notice, Toast.LENGTH_LONG).show();
        binding.loginButton.setOnClickListener(v -> login());
        binding.passwordInput.setOnEditorActionListener((v, action, event) -> { login(); return true; });
    }
    private void login() {
        if (requestRunning) return;
        String username = value(binding.usernameInput);
        String password = value(binding.passwordInput);
        binding.usernameLayout.setError(username.isEmpty() ? getString(R.string.required_field) : null);
        binding.passwordLayout.setError(password.isEmpty() ? getString(R.string.required_field) : null);
        if (username.isEmpty() || password.isEmpty()) return;
        requestRunning=true; setBusy(true); binding.errorText.setVisibility(View.GONE);
        JsonObject data = new JsonObject(); data.addProperty("username", username); data.addProperty("password", password);
        ApiClient.send(ApiClient.request(this, "login.php").post(ApiClient.jsonBody(data)).build(), result -> {
            requestRunning=false; setBusy(false);
            if (result.success()) {
                JsonObject payload = result.json.getAsJsonObject("data");
                ApiClient.saveSession(this, payload.get("token").getAsString(), payload.getAsJsonObject("user"));
                startActivity(new Intent(this, MainActivity.class)); finish();
            } else showError(result.code == 401 ? getString(R.string.invalid_login) : ApiClient.errorMessage(this, result));
        });
    }
    private String value(android.widget.EditText view) { return view.getText() == null ? "" : view.getText().toString().trim(); }
    private void setBusy(boolean busy) { binding.loginButton.setEnabled(!busy); binding.loginProgress.setVisibility(busy ? View.VISIBLE : View.GONE); binding.loginButton.setText(busy ? R.string.signing_in : R.string.sign_in); }
    private void showError(String error) { binding.errorText.setText(error); binding.errorText.setVisibility(View.VISIBLE); }
}
