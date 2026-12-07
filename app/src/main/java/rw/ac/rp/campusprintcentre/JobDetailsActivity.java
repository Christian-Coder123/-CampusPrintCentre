package rw.ac.rp.campusprintcentre;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.JsonObject;
import java.text.SimpleDateFormat;
import java.util.Locale;
import rw.ac.rp.campusprintcentre.databinding.ActivityJobDetailsBinding;

public final class JobDetailsActivity extends AppCompatActivity {
    private ActivityJobDetailsBinding binding;
    private int jobId;
    private String status;
    private boolean cancelled;
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());binding=ActivityJobDetailsBinding.inflate(getLayoutInflater());setContentView(binding.getRoot());UiInsets.apply(binding.getRoot());jobId=getIntent().getIntExtra("job_id",0);binding.editButton.setOnClickListener(v->{startActivity(new Intent(this,JobFormActivity.class).putExtra("job_id",jobId));finish();});binding.cancelButton.setOnClickListener(v->confirmCancel());binding.primaryAction.setOnClickListener(v->confirmAdvance());binding.openPdfButton.setOnClickListener(v->startActivity(new Intent(this,PdfViewerActivity.class).putExtra("job_id",jobId)));load();}
    private void load(){setBusy(true);ApiClient.send(ApiClient.request(this,"job_get.php?id="+jobId).get().build(),result->{setBusy(false);if(result.code==401){ApiClient.expire(this);return;}if(!result.success()){Toast.makeText(this,ApiClient.errorMessage(this,result),Toast.LENGTH_LONG).show();finish();return;}render(result.json.getAsJsonObject("data"));});}
    private void render(JsonObject job){status=job.get("status").getAsString();cancelled=!job.get("deleted_at").isJsonNull();binding.jobTitle.setText(job.get("document_title").getAsString());binding.jobMetadata.setText(getString(R.string.job_detail_metadata,job.get("page_count").getAsInt(),job.get("copies").getAsInt(),job.get("print_mode").getAsString().equals("colour")?getString(R.string.colour):getString(R.string.black_white)));binding.requesterName.setText(getString(R.string.operator_name,job.get("requester_name").getAsString()));binding.requesterName.setVisibility(ApiClient.role(this).equals("print_operator")?View.VISIBLE:View.GONE);binding.jobDate.setText(formatDate(job.get("created_at").getAsString()));binding.statusLabel.setText(cancelled?R.string.status_cancelled:R.string.job_progress);binding.statusProgress.setVisibility(cancelled?View.GONE:View.VISIBLE);binding.statusProgress.setProgress(status.equals("pending")?0:status.equals("in_progress")?1:2);
        boolean requester=ApiClient.role(this).equals("staff_requester");boolean pending=status.equals("pending")&&!cancelled;binding.editButton.setVisibility(requester&&pending?View.VISIBLE:View.GONE);binding.cancelButton.setVisibility(requester&&pending?View.VISIBLE:View.GONE);binding.openPdfButton.setVisibility(!requester?View.VISIBLE:View.GONE);if(!requester&&!cancelled&&!status.equals("ready")){binding.primaryAction.setVisibility(View.VISIBLE);binding.primaryAction.setText(status.equals("pending")?R.string.start_printing:R.string.mark_ready);}else binding.primaryAction.setVisibility(View.GONE);
    }
    private String formatDate(String raw){try{return new SimpleDateFormat(getString(R.string.job_date_format),Locale.getDefault()).format(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).parse(raw));}catch(Exception e){return raw;}}
    private void confirmCancel(){new MaterialAlertDialogBuilder(this).setTitle(R.string.cancel_confirm_title).setMessage(R.string.cancel_confirm_message).setNegativeButton(R.string.keep_job,null).setPositiveButton(R.string.cancel_job,(d,w)->{JsonObject body=new JsonObject();body.addProperty("id",jobId);post("job_cancel.php",body,R.string.job_cancelled);}).show();}
    private void confirmAdvance(){String next=status.equals("pending")?"in_progress":"ready";String label=next.equals("ready")?getString(R.string.status_ready):getString(R.string.status_in_progress);new MaterialAlertDialogBuilder(this).setMessage(getString(R.string.advance_confirm_message,label)).setNegativeButton(android.R.string.cancel,null).setPositiveButton(R.string.confirm,(d,w)->{JsonObject body=new JsonObject();body.addProperty("id",jobId);body.addProperty("status",next);post("job_status.php",body,R.string.status_updated);}).show();}
    private void post(String endpoint,JsonObject body,int successText){setBusy(true);ApiClient.send(ApiClient.request(this,endpoint).post(ApiClient.jsonBody(body)).build(),result->{setBusy(false);if(result.code==401){ApiClient.expire(this);return;}if(!result.success()){Toast.makeText(this,ApiClient.errorMessage(this,result),Toast.LENGTH_LONG).show();return;}Toast.makeText(this,successText,Toast.LENGTH_SHORT).show();load();});}
    private void setBusy(boolean busy){binding.detailsProgress.setVisibility(busy?View.VISIBLE:View.GONE);binding.primaryAction.setEnabled(!busy);binding.editButton.setEnabled(!busy);binding.cancelButton.setEnabled(!busy);binding.openPdfButton.setEnabled(!busy);}
}
