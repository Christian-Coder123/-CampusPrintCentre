package rw.ac.rp.campusprintcentre;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.navigation.NavigationBarView;
import com.google.gson.JsonArray;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import rw.ac.rp.campusprintcentre.databinding.ActivityMainBinding;

public final class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private JobAdapter adapter;
    private String scope="active", statusFilter="", query="";
    private boolean operator;
    private boolean requestRunning;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable=()->loadJobs(false);

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); WindowCompat.enableEdgeToEdge(getWindow());
        if (ApiClient.token(this).isEmpty()) { goLogin(); return; }
        operator=ApiClient.role(this).equals("print_operator");
        binding=ActivityMainBinding.inflate(getLayoutInflater()); setContentView(binding.getRoot()); UiInsets.apply(binding.getRoot());
        binding.bottomNavigation.inflateMenu(operator?R.menu.operator_navigation:R.menu.requester_navigation);
        binding.toolbar.setTitle(operator?R.string.active_jobs:R.string.my_jobs);
        adapter=new JobAdapter(id->startActivity(new Intent(this,JobDetailsActivity.class).putExtra("job_id",id)));
        binding.jobsRecycler.setLayoutManager(new LinearLayoutManager(this)); binding.jobsRecycler.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(()->loadJobs(false));
        binding.retryButton.setOnClickListener(v->loadJobs(true));
        binding.bottomNavigation.setOnItemSelectedListener(navListener());
        binding.bottomNavigation.setSelectedItemId(R.id.nav_active);
        binding.filterGroup.setOnCheckedChangeListener((group,checkedId)->{statusFilter=checkedId==R.id.filterPending?"pending":checkedId==R.id.filterProgress?"in_progress":checkedId==R.id.filterReady?"ready":"";loadJobs(true);});
        binding.searchInput.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){} public void onTextChanged(CharSequence s,int st,int before,int count){query=s.toString().trim();handler.removeCallbacks(searchRunnable);handler.postDelayed(searchRunnable,350);}public void afterTextChanged(Editable e){}});
        loadJobs(true);
    }
    private NavigationBarView.OnItemSelectedListener navListener(){return item->{int id=item.getItemId();if(id==R.id.nav_active){scope="active";setListMode(false);return true;}if(id==R.id.nav_history){scope="history";setListMode(true);return true;}if(id==R.id.nav_new&&!operator){startActivity(new Intent(this,JobFormActivity.class));return true;}if(id==R.id.nav_register&&operator){startActivity(new Intent(this,RegisterActivity.class));return true;}if(id==R.id.nav_profile){startActivity(new Intent(this,ProfileActivity.class));return true;}return false;};}
    private void setListMode(boolean history){binding.toolbar.setTitle(history?R.string.history:(operator?R.string.active_jobs:R.string.my_jobs));binding.searchLayout.setVisibility(View.VISIBLE);binding.filterScroll.setVisibility(history?View.GONE:View.VISIBLE);loadJobs(true);}
    private void loadJobs(boolean showLoading){if(binding==null||isFinishing()||requestRunning)return;requestRunning=true;binding.errorState.setVisibility(View.GONE);binding.emptyState.setVisibility(View.GONE);if(showLoading&&adapter.getCurrentList().isEmpty())binding.loadingState.setVisibility(View.VISIBLE);String requestedScope=scope,requestedQuery=query,requestedStatus=statusFilter;StringBuilder path=new StringBuilder("jobs_list.php?scope=").append(requestedScope);try{if(!requestedQuery.isEmpty())path.append("&q=").append(URLEncoder.encode(requestedQuery,StandardCharsets.UTF_8.name()));}catch(Exception ignored){}if(!requestedStatus.isEmpty()&&requestedScope.equals("active"))path.append("&status=").append(requestedStatus);
        ApiClient.send(ApiClient.request(this,path.toString()).get().build(),result->{requestRunning=false;binding.loadingState.setVisibility(View.GONE);binding.swipeRefresh.setRefreshing(false);if(!requestedScope.equals(scope)||!requestedQuery.equals(query)||!requestedStatus.equals(statusFilter)){loadJobs(true);return;}if(result.code==401){ApiClient.expire(this);return;}if(!result.success()){showError(ApiClient.errorMessage(this,result));return;}JsonArray jobs=result.json.getAsJsonArray("data");adapter.submitList(JobAdapter.parse(jobs));if(jobs.size()==0){binding.emptyText.setText(requestedScope.equals("history")?R.string.empty_history:R.string.empty_active);binding.emptyState.setVisibility(View.VISIBLE);}});
    }
    private void showError(String message){binding.errorText.setText(message);binding.errorState.setVisibility(View.VISIBLE);adapter.submitList(java.util.Collections.emptyList());}
    private void goLogin(){ApiClient.clearSession(this);startActivity(new Intent(this,LoginActivity.class));finish();}
    @Override protected void onResume(){super.onResume();if(binding!=null&&!ApiClient.token(this).isEmpty()&&!requestRunning)loadJobs(true);}
    @Override protected void onDestroy(){handler.removeCallbacks(searchRunnable);super.onDestroy();}
}
