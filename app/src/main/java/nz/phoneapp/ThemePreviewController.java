package nz.phoneapp;
import android.app.Activity;
/** Downloads and caches the Classic and Neon gallery preview images. */
final class ThemePreviewController {
    private final Activity activity;
    ThemePreviewController(Activity activity) {
        this.activity = activity;
    }
    android.widget.ImageView neonPreview;
    private boolean previewLoading;
    void refreshNeonPreview(){
        if(neonPreview==null||previewLoading)return;
        previewLoading=true;
        new Thread(()->{
            java.io.File cached=new java.io.File(activity.getFilesDir(),"gallery-neon-preview"),tmp=null;
            java.net.HttpURLConnection conn=null;
            try{
                conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=1xF4C1HJcLNXu6QzObVgVcho5gh4ifyBv").openConnection();
                conn.setConnectTimeout(10000);conn.setReadTimeout(15000);
                if(conn.getResponseCode()!=200)throw new java.io.IOException("Preview unavailable");
                tmp=java.io.File.createTempFile("neon-preview-", ".png",activity.getFilesDir());
                try(java.io.InputStream in=conn.getInputStream();java.io.OutputStream out=new java.io.FileOutputStream(tmp)){
                    byte[] b=new byte[8192];int n;long size=0;while((n=in.read(b))!=-1){
                        if((size+=n)>2L*1024*1024)throw new java.io.IOException("Preview too large");out.write(b,0,n);}
                }
                android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(tmp.getPath(),bounds);
                if(bounds.outWidth<1||bounds.outHeight<1||bounds.outWidth>2048||bounds.outHeight>2048)throw new java.io.IOException("Invalid preview");
                java.nio.file.Files.move(tmp.toPath(),cached.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            }
            catch(Exception ignored){
            }
            finally{
                if(conn!=null)conn.disconnect();if(tmp!=null)tmp.delete();}
            activity.runOnUiThread(()->{
                previewLoading=false;if(activity.isFinishing()||activity.isDestroyed()||neonPreview==null)return;if(cached.isFile()){
                    android.graphics.drawable.Drawable image=android.graphics.drawable.Drawable.createFromPath(cached.getPath());if(image!=null)neonPreview.setImageDrawable(image);}
            }
            );
        }
        ,"neon-preview").start();
    }
    android.widget.ImageView classicPreview;
    private boolean classicPreviewLoading;
    void refreshClassicPreview(){
        if(classicPreview==null||classicPreviewLoading)return;
        classicPreviewLoading=true;
        new Thread(()->{
            java.io.File cached=new java.io.File(activity.getFilesDir(),"gallery-classic-preview"),tmp=null;
            java.net.HttpURLConnection conn=null;
            try{
                conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=1_DzGInnB56QwbzxQ3G1ATnXnBkTL6LBY").openConnection();
                conn.setConnectTimeout(10000);conn.setReadTimeout(15000);
                if(conn.getResponseCode()!=200)throw new java.io.IOException("Preview unavailable");
                tmp=java.io.File.createTempFile("classic-preview-", ".png",activity.getFilesDir());
                try(java.io.InputStream in=conn.getInputStream();java.io.OutputStream out=new java.io.FileOutputStream(tmp)){
                    byte[] b=new byte[8192];int n;long size=0;while((n=in.read(b))!=-1){
                        if((size+=n)>2L*1024*1024)throw new java.io.IOException("Preview too large");out.write(b,0,n);}
                }
                android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(tmp.getPath(),bounds);
                if(bounds.outWidth<1||bounds.outHeight<1||bounds.outWidth>2048||bounds.outHeight>4096)throw new java.io.IOException("Invalid preview");
                java.nio.file.Files.move(tmp.toPath(),cached.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            }
            catch(Exception ignored){
            }
            finally{
                if(conn!=null)conn.disconnect();if(tmp!=null)tmp.delete();}
            activity.runOnUiThread(()->{
                classicPreviewLoading=false;if(activity.isFinishing()||activity.isDestroyed()||classicPreview==null)return;if(cached.isFile()){
                    android.graphics.drawable.Drawable image=android.graphics.drawable.Drawable.createFromPath(cached.getPath());if(image!=null)classicPreview.setImageDrawable(image);}
            }
            );
        }
        ,"classic-preview").start();
    }
}
