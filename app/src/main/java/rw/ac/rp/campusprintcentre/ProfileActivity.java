package rw.ac.rp.campusprintcentre;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import rw.ac.rp.campusprintcentre.databinding.ActivityProfileBinding;

public final class ProfileActivity extends AppCompatActivity {
    private ActivityProfileBinding binding;
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());binding=ActivityProfileBinding.inflate(getLayoutInflater());setContentView(binding.getRoot());UiInsets.apply(binding.getRoot());binding.fullName.setText(ApiClient.fullName(this));binding.role.setText(ApiClient.role(this).equals("print_operator")?R.string.operator_role:R.string.requester_role);binding.logoutButton.setOnClickListener(v->confirmLogout());}
    private void confirmLogout(){new MaterialAlertDialogBuilder(this).setMessage(R.string.logout_confirm).setNegativeButton(android.R.string.cancel,null).setPositiveButton(R.string.logout,(d,w)->logout()).show();}
    private void logout(){binding.logoutButton.setEnabled(false);binding.progress.setVisibility(View.VISIBLE);ApiClient.send(ApiClient.request(this,"logout.php").post(ApiClient.jsonBody(new com.google.gson.JsonObject())).build(),result->{ApiClient.clearSession(this);String message=result.success()?getString(R.string.logout_success):ApiClient.errorMessage(this,result);Intent intent=new Intent(this,LoginActivity.class).putExtra("notice",message).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(intent);finish();});}
}
