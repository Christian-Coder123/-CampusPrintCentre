package rw.ac.rp.campusprintcentre;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.util.LruCache;
import rw.ac.rp.campusprintcentre.databinding.ItemPdfPageBinding;

public final class PdfPageAdapter extends RecyclerView.Adapter<PdfPageAdapter.PageHolder> {
    public interface PageCountListener { void onPageCount(int count); void onRenderError(); }
    private final ExecutorService rendererThread=Executors.newSingleThreadExecutor();
    private final Handler main=new Handler(Looper.getMainLooper());
    private final LruCache<Integer,Bitmap> bitmaps=new LruCache<Integer,Bitmap>(24*1024*1024){@Override protected int sizeOf(Integer key,Bitmap bitmap){return bitmap.getByteCount();}@Override protected void entryRemoved(boolean evicted,Integer key,Bitmap oldValue,Bitmap newValue){if(evicted&&!oldValue.isRecycled())oldValue.recycle();}};
    private final File file;private final int targetWidth;private final PageCountListener listener;private volatile int pageCount;private PdfRenderer renderer;private ParcelFileDescriptor descriptor;private volatile boolean closed;
    public PdfPageAdapter(File file,int width,PageCountListener listener){this.file=file;this.targetWidth=width;this.listener=listener;setHasStableIds(true);rendererThread.execute(()->{try{descriptor=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY);renderer=new PdfRenderer(descriptor);pageCount=renderer.getPageCount();main.post(()->{if(!closed){notifyDataSetChanged();listener.onPageCount(pageCount);}});}catch(Exception e){main.post(listener::onRenderError);}});}
    @Override public long getItemId(int position){return position;}
    @NonNull @Override public PageHolder onCreateViewHolder(@NonNull ViewGroup parent,int type){return new PageHolder(ItemPdfPageBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));}
    @Override public int getItemCount(){return pageCount;}
    @Override public void onBindViewHolder(@NonNull PageHolder holder,int position){holder.binding.pageImage.setImageDrawable(null);holder.binding.pageNumber.setText(holder.binding.getRoot().getContext().getString(R.string.page_indicator,position+1,Math.max(pageCount,1)));holder.binding.pageImage.setTag(position);Bitmap cached=bitmaps.get(position);if(cached!=null){holder.binding.pageImage.setImageBitmap(cached);return;}rendererThread.execute(()->render(position,holder));}
    private void render(int index,PageHolder holder){if(closed||renderer==null||index>=pageCount)return;Bitmap bitmap=null;try(PdfRenderer.Page page=renderer.openPage(index)){int width=Math.max(1,targetWidth);int height=Math.max(1,(int)((double)width*page.getHeight()/page.getWidth()));bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);bitmap.eraseColor(Color.WHITE);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);if(closed){bitmap.recycle();return;}bitmaps.put(index,bitmap);Bitmap result=bitmap;main.post(()->{if(!closed&&holder.binding.pageImage.getTag() instanceof Integer&&((Integer)holder.binding.pageImage.getTag())==index)holder.binding.pageImage.setImageBitmap(result);});}catch(Exception e){if(bitmap!=null&&!bitmap.isRecycled())bitmap.recycle();main.post(listener::onRenderError);}}
    @Override public void onViewRecycled(@NonNull PageHolder holder){holder.binding.pageImage.setImageDrawable(null);holder.binding.pageImage.setTag(null);super.onViewRecycled(holder);}
    public void close(){closed=true;rendererThread.execute(()->{try{if(renderer!=null)renderer.close();if(descriptor!=null)descriptor.close();}catch(Exception ignored){}main.post(bitmaps::evictAll);});rendererThread.shutdown();}
    static final class PageHolder extends RecyclerView.ViewHolder{final ItemPdfPageBinding binding;PageHolder(ItemPdfPageBinding binding){super(binding.getRoot());this.binding=binding;}}
}
