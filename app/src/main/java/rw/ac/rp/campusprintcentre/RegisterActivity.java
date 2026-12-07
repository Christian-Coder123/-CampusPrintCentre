package rw.ac.rp.campusprintcentre;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import android.widget.Toast;
import com.google.gson.JsonObject;
import rw.ac.rp.campusprintcentre.databinding.ActivityRegisterBinding;

public final class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());if(!ApiClient.role(this).equals("print_operator")){finish();return;}binding=ActivityRegisterBinding.inflate(getLayoutInflater());setContentView(binding.getRoot());UiInsets.apply(binding.getRoot());binding.registerButton.setOnClickListener(v->register());}
    private void register(){String name=value(binding.nameInput),username=value(binding.usernameInput),password=value(binding.passwordInput),confirm=value(binding.confirmInput);binding.nameLayout.setError(name.length()<2?getString(R.string.required_field):null);binding.usernameLayout.setError(username.length()<3?getString(R.string.username_minimum):null);binding.passwordLayout.setError(password.length()<6?getString(R.string.password_minimum):null);binding.confirmLayout.setError(!password.equals(confirm)?getString(R.string.password_mismatch):null);if(name.length()<2||username.length()<3||password.length()<6||!password.equals(confirm))return;JsonObject body=new JsonObject();body.addProperty("full_name",name);body.addProperty("username",username);body.addProperty("password",password);setBusy(true);ApiClient.send(ApiClient.request(this,"register_requester.php").post(ApiClient.jsonBody(body)).build(),result->{setBusy(false);if(result.code==401){ApiClient.expire(this);return;}if(!result.success()){binding.errorText.setText(ApiClient.errorMessage(this,result));binding.errorText.setVisibility(View.VISIBLE);return;}Toast.makeText(this,R.string.account_created,Toast.LENGTH_SHORT).show();setResult(RESULT_OK);finish();});}
    private String value(android.widget.EditText view){return view.getText()==null?"":view.getText().toString().trim();}
    private void setBusy(boolean busy){binding.registerButton.setEnabled(!busy);binding.progress.setVisibility(busy?View.VISIBLE:View.GONE);binding.registerButton.setText(busy?R.string.creating_account:R.string.create_account);}
}
