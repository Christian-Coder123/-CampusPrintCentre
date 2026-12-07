package rw.ac.rp.campusprintcentre;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import rw.ac.rp.campusprintcentre.databinding.ActivityJobFormBinding;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;

public final class JobFormActivity extends AppCompatActivity {
    private static final long MAX_PDF=10L*1024L*1024L;
    private ActivityJobFormBinding binding;
    private Uri selectedPdf;
    private String selectedName="";
    private long selectedSize=-1;
    private int jobId;
    private final ActivityResultLauncher<String[]> pdfPicker=registerForActivityResult(new ActivityResultContracts.OpenDocument(),uri->{if(uri!=null)selectPdf(uri);});
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());binding=ActivityJobFormBinding.inflate(getLayoutInflater());setContentView(binding.getRoot());UiInsets.apply(binding.getRoot());jobId=getIntent().getIntExtra("job_id",0);binding.modeGroup.check(binding.blackWhiteButton.getId());binding.choosePdfButton.setOnClickListener(v->pdfPicker.launch(new String[]{"application/pdf"}));binding.submitButton.setOnClickListener(v->submit());if(jobId>0){binding.formHeading.setText(R.string.edit_job);binding.submitButton.setText(R.string.save_changes);loadExisting();}}
    private void loadExisting(){setBusy(true);ApiClient.send(ApiClient.request(this,"job_get.php?id="+jobId).get().build(),result->{setBusy(false);if(result.code==401){ApiClient.expire(this);return;}if(!result.success()){showError(ApiClient.errorMessage(this,result));return;}JsonObject j=result.json.getAsJsonObject("data");if(!j.get("status").getAsString().equals("pending")||!j.get("deleted_at").isJsonNull()){showError(getString(R.string.edit_pending_only));binding.submitButton.setEnabled(false);return;}binding.titleInput.setText(j.get("document_title").getAsString());binding.pagesInput.setText(j.get("page_count").getAsString());binding.copiesInput.setText(j.get("copies").getAsString());binding.modeGroup.check(j.get("print_mode").getAsString().equals("colour")?binding.colourButton.getId():binding.blackWhiteButton.getId());binding.fileName.setText(R.string.existing_pdf_kept);});}
    private void selectPdf(Uri uri){try{String name=getString(R.string.pdf_file);long size=-1;try(Cursor cursor=getContentResolver().query(uri,null,null,null,null)){if(cursor!=null&&cursor.moveToFirst()){int n=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(n>=0)name=cursor.getString(n);int z=cursor.getColumnIndex(OpenableColumns.SIZE);if(z>=0&&!cursor.isNull(z))size=cursor.getLong(z);}}if(size>MAX_PDF){showError(getString(R.string.file_too_large));return;}selectedPdf=uri;selectedName=name;selectedSize=size;binding.fileName.setText(name);binding.fileSize.setText(size>=0?getString(R.string.file_size_kb,(size+1023)/1024):getString(R.string.pdf_limit));binding.formError.setVisibility(View.GONE);}catch(Exception e){showError(getString(R.string.pdf_read_error));}}
    private boolean validate(){boolean valid=true;String title=text(binding.titleInput);String pages=text(binding.pagesInput);String copies=text(binding.copiesInput);binding.titleLayout.setError(null);binding.pagesLayout.setError(null);binding.copiesLayout.setError(null);if(title.length()<3||title.length()>150){binding.titleLayout.setError(getString(R.string.invalid_title));valid=false;}try{int n=Integer.parseInt(pages);if(n<1||n>2000)throw new NumberFormatException();}catch(NumberFormatException e){binding.pagesLayout.setError(getString(R.string.invalid_pages));valid=false;}try{int n=Integer.parseInt(copies);if(n<1||n>500)throw new NumberFormatException();}catch(NumberFormatException e){binding.copiesLayout.setError(getString(R.string.invalid_copies));valid=false;}if(jobId==0&&selectedPdf==null){showError(getString(R.string.select_pdf));valid=false;}return valid;}
    private void submit(){if(!validate())return;binding.formError.setVisibility(View.GONE);setBusy(true);try{MultipartBody.Builder multipart=new MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart("document_title",text(binding.titleInput)).addFormDataPart("page_count",text(binding.pagesInput)).addFormDataPart("copies",text(binding.copiesInput)).addFormDataPart("print_mode",binding.modeGroup.getCheckedButtonId()==binding.colourButton.getId()?"colour":"black_white");if(jobId>0)multipart.addFormDataPart("id",String.valueOf(jobId));if(selectedPdf!=null){byte[] bytes=readSelectedPdf();multipart.addFormDataPart("pdf",selectedName,RequestBody.create(bytes,MediaType.get("application/pdf")));}Request request=ApiClient.request(this,jobId==0?"job_create.php":"job_update.php").post(multipart.build()).build();ApiClient.send(request,result->{setBusy(false);if(result.code==401){ApiClient.expire(this);return;}if(!result.success()){showError(ApiClient.errorMessage(this,result));return;}Toast.makeText(this,jobId==0?R.string.new_job_success:R.string.edit_job_success,Toast.LENGTH_SHORT).show();setResult(RESULT_OK);finish();});}catch(PdfTooLargeException e){setBusy(false);showError(getString(R.string.file_too_large));}catch(Exception e){setBusy(false);showError(getString(R.string.pdf_read_error));}}
    private byte[] readSelectedPdf()throws Exception{try(InputStream input=getContentResolver().openInputStream(selectedPdf);ByteArrayOutputStream output=new ByteArrayOutputStream()){if(input==null)throw new IllegalStateException();byte[] buffer=new byte[8192];int count;while((count=input.read(buffer))!=-1){output.write(buffer,0,count);if(output.size()>MAX_PDF)throw new PdfTooLargeException();}byte[] data=output.toByteArray();if(data.length<5||data[0]!='%'||data[1]!='P'||data[2]!='D'||data[3]!='F'||data[4]!='-')throw new IllegalArgumentException("pdf");return data;}}
    private static final class PdfTooLargeException extends Exception { private static final long serialVersionUID=1L; }
    private String text(android.widget.EditText input){return input.getText()==null?"":input.getText().toString().trim();}
    private void showError(String message){binding.formError.setText(message);binding.formError.setVisibility(View.VISIBLE);}
    private void setBusy(boolean busy){binding.submitButton.setEnabled(!busy);binding.choosePdfButton.setEnabled(!busy);binding.formProgress.setVisibility(busy?View.VISIBLE:View.GONE);binding.submitButton.setText(busy?R.string.uploading:jobId==0?R.string.submit_job:R.string.save_changes);}
}
