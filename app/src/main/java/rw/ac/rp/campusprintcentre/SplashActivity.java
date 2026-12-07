package rw.ac.rp.campusprintcentre;

import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import rw.ac.rp.campusprintcentre.databinding.ActivitySplashBinding;

public final class SplashActivity extends AppCompatActivity {
    private static final String ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK";

    private final ActivityResultLauncher<String> localNetworkPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) routeAfterPermission(); else showLocalNetworkPermissionHelp();
            });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.apply(binding.getRoot());
        if (Build.VERSION.SDK_INT >= 37 && ApiConfig.BASE_URL.startsWith("http://")
                && checkSelfPermission(ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
            localNetworkPermission.launch(ACCESS_LOCAL_NETWORK);
            return;
        }
        routeAfterPermission();
    }

    private void routeAfterPermission() {
        if (ApiClient.token(this).isEmpty()) { routeLogin(); return; }
        ApiClient.send(ApiClient.request(this, "me.php").get().build(), result -> {
            if (isFinishing()) return;
            if (result.success()) routeHome(); else { ApiClient.clearSession(this); routeLogin(); }
        });
    }

    private void showLocalNetworkPermissionHelp() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.local_network_permission_title)
                .setMessage(R.string.local_network_permission_message)
                .setPositiveButton(R.string.open_settings, (dialog, which) -> {
                    Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", getPackageName(), null));
                    startActivity(settings);
                    finish();
                })
                .setNegativeButton(R.string.continue_offline, (dialog, which) -> routeLogin())
                .setOnCancelListener(dialog -> routeLogin())
                .show();
    }

    private void routeHome() { startActivity(new Intent(this, MainActivity.class)); finish(); }
    private void routeLogin() { startActivity(new Intent(this, LoginActivity.class)); finish(); }
}
