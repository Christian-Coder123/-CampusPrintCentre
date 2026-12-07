package rw.ac.rp.campusprintcentre;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import rw.ac.rp.campusprintcentre.databinding.ActivityPdfViewerBinding;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public final class PdfViewerActivity extends AppCompatActivity {
    private ActivityPdfViewerBinding binding;private File pdfFile;private PdfPageAdapter adapter;
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());binding=ActivityPdfViewerBinding.inflate(getLayoutInflater());setContentView(binding.getRoot());UiInsets.apply(binding.getRoot());binding.openExternalButton.setOnClickListener(v->openWithApp());binding.pagesRecycler.setLayoutManager(new LinearLayoutManager(this));binding.pagesRecycler.addOnScrollListener(new RecyclerView.OnScrollListener(){@Override public void onScrolled(RecyclerView view,int dx,int dy){updateIndicator();}});binding.retryPdfButton.setOnClickListener(v->download(getIntent().getIntExtra("job_id",0)));download(getIntent().getIntExtra("job_id",0));}
    private void download(int id){runOnUiThread(()->{binding.errorState.setVisibility(View.GONE);binding.loadingState.setVisibility(View.VISIBLE);});ApiClient.HTTP.newCall(ApiClient.request(this,"job_file.php?id="+id).get().build()).enqueue(new Callback(){@Override public void onFailure(Call call,IOException error){runOnUiThread(()->showError(ApiClient.errorMessage(PdfViewerActivity.this,new ApiClient.Result(0,null,null,error))));}@Override public void onResponse(Call call,Response response)throws IOException{try(Response r=response){if(r.code()==401){runOnUiThread(()->ApiClient.expire(PdfViewerActivity.this));return;}if(!r.isSuccessful()){String message=getString(R.string.pdf_error);try{com.google.gson.JsonObject body=com.google.gson.JsonParser.parseString(r.body().string()).getAsJsonObject();if(body.has("message"))message=body.get("message").getAsString();}catch(Exception ignored){}String error=message;runOnUiThread(()->showError(error));return;}pdfFile=new File(getCacheDir(),"job-"+id+".pdf");try(FileOutputStream output=new FileOutputStream(pdfFile)){byte[] buffer=new byte[8192];int count;while((count=r.body().byteStream().read(buffer))!=-1)output.write(buffer,0,count);}runOnUiThread(()->showPdf());}catch(Exception e){runOnUiThread(()->showError(getString(R.string.pdf_error)));}}});}
    private void showPdf(){if(isFinishing()||pdfFile==null)return;binding.loadingState.setVisibility(View.GONE);binding.errorState.setVisibility(View.GONE);int width=Math.max(1,getResources().getDisplayMetrics().widthPixels-getResources().getDimensionPixelSize(R.dimen.pdf_page_horizontal_padding));adapter=new PdfPageAdapter(pdfFile,width,new PdfPageAdapter.PageCountListener(){@Override public void onPageCount(int count){if(count==0)showError(getString(R.string.pdf_error));else updateIndicator();}@Override public void onRenderError(){if(!isFinishing())Snackbar.make(binding.getRoot(),R.string.pdf_render_error,Snackbar.LENGTH_LONG).show();}});binding.pagesRecycler.setAdapter(adapter);}
    private void updateIndicator(){if(adapter==null||adapter.getItemCount()==0)return;int position=((LinearLayoutManager)binding.pagesRecycler.getLayoutManager()).findFirstVisibleItemPosition();binding.pageIndicator.setText(getString(R.string.page_indicator,Math.max(0,position)+1,adapter.getItemCount()));}
    private void openWithApp(){if(pdfFile==null||!pdfFile.exists())return;try{Uri uri=FileProvider.getUriForFile(this,getPackageName()+".files",pdfFile);Intent intent=new Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(intent);}catch(ActivityNotFoundException e){Snackbar.make(binding.getRoot(),R.string.no_pdf_app,Snackbar.LENGTH_LONG).show();}catch(Exception e){Snackbar.make(binding.getRoot(),R.string.pdf_share_error,Snackbar.LENGTH_LONG).show();}}
    private void showError(String message){if(isFinishing())return;binding.loadingState.setVisibility(View.GONE);binding.errorText.setText(message);binding.errorState.setVisibility(View.VISIBLE);}
    @Override protected void onDestroy(){if(adapter!=null){binding.pagesRecycler.setAdapter(null);adapter.close();}super.onDestroy();}
}
