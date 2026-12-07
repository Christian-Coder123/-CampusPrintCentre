package rw.ac.rp.campusprintcentre;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.JsonObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import rw.ac.rp.campusprintcentre.databinding.ItemJobBinding;

public final class JobAdapter extends ListAdapter<JobAdapter.Job, JobAdapter.Holder> {
    public interface OnJobClick { void onClick(int id); }
    private final OnJobClick listener;
    public JobAdapter(OnJobClick listener) {
        super(new DiffUtil.ItemCallback<Job>() {
            @Override public boolean areItemsTheSame(@NonNull Job a, @NonNull Job b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull Job a, @NonNull Job b) { return a.same(b); }
        }); this.listener = listener;
    }
    public static List<Job> parse(com.google.gson.JsonArray items) {
        List<Job> result = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) result.add(new Job(items.get(i).getAsJsonObject()));
        return result;
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(ItemJobBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Job job = getItem(position); holder.binding.jobTitle.setText(job.title);
        holder.binding.jobMeta.setText(holder.binding.getRoot().getContext().getString(R.string.job_metadata, job.pages, job.copies, job.mode.equals("colour") ? holder.binding.getRoot().getContext().getString(R.string.colour) : holder.binding.getRoot().getContext().getString(R.string.black_white)));
        int label = job.displayStatus.equals("pending") ? R.string.status_pending : job.displayStatus.equals("in_progress") ? R.string.status_in_progress : job.displayStatus.equals("ready") ? R.string.status_ready : R.string.status_cancelled;
        holder.binding.statusChip.setText(label);
        int bg, fg;
        if (job.displayStatus.equals("pending")) { bg = R.color.status_pending; fg = R.color.status_pending_text; }
        else if (job.displayStatus.equals("in_progress")) { bg = R.color.status_progress; fg = R.color.status_progress_text; }
        else if (job.displayStatus.equals("ready")) { bg = R.color.status_ready; fg = R.color.status_ready_text; }
        else { bg = R.color.status_cancelled; fg = R.color.status_cancelled_text; }
        holder.binding.statusChip.setChipBackgroundColor(ColorStateList.valueOf(holder.binding.getRoot().getContext().getColor(bg)));
        holder.binding.statusChip.setTextColor(holder.binding.getRoot().getContext().getColor(fg));
        holder.binding.requesterName.setVisibility(job.requesterName.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        holder.binding.requesterName.setText(job.requesterName.isEmpty() ? "" : holder.binding.getRoot().getContext().getString(R.string.operator_name, job.requesterName));
        holder.binding.jobDate.setText(formatDate(holder.binding.getRoot().getContext(), job.createdAt));
        holder.binding.getRoot().setOnClickListener(v -> listener.onClick(job.id));
    }
    private String formatDate(android.content.Context context, String value) {
        try { Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(value); return new SimpleDateFormat(context.getString(R.string.job_date_format), Locale.getDefault()).format(date); }
        catch (ParseException | NullPointerException e) { return value; }
    }
    static final class Holder extends RecyclerView.ViewHolder { final ItemJobBinding binding; Holder(ItemJobBinding binding) { super(binding.getRoot()); this.binding = binding; } }
    public static final class Job {
        final int id, pages, copies; final String title, mode, status, displayStatus, requesterName, createdAt;
        Job(JsonObject j) { id=j.get("request_id").getAsInt(); pages=j.get("page_count").getAsInt(); copies=j.get("copies").getAsInt(); title=j.get("document_title").getAsString(); mode=j.get("print_mode").getAsString(); status=j.get("status").getAsString(); displayStatus=j.get("display_status").getAsString().toLowerCase(Locale.ROOT); requesterName=j.has("requester_name")&&!j.get("requester_name").isJsonNull()?j.get("requester_name").getAsString():""; createdAt=j.get("created_at").getAsString(); }
        boolean same(Job x) { return id==x.id&&pages==x.pages&&copies==x.copies&&title.equals(x.title)&&mode.equals(x.mode)&&status.equals(x.status)&&displayStatus.equals(x.displayStatus)&&requesterName.equals(x.requesterName)&&createdAt.equals(x.createdAt); }
    }
}
