package nz.phoneapp;
import android.app.Activity;
import android.widget.*;
import android.graphics.BitmapFactory;
import java.io.*;
import java.net.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import org.json.*;

final class ThemeGallery {
    private static final String API="https://api.github.com/repos/mathieupoissonemail-gif/PHONE-APP/contents/themes?ref=artwork-library";
    private static final String RAW="https://raw.githubusercontent.com/mathieupoissonemail-gif/PHONE-APP/artwork-library/themes/";
    private static final long LIMIT=110L*1024*1024;
    private final Activity activity;
    private final File root;
    private boolean loading;
    private volatile boolean closed;
    void close(){closed=true;previews.shutdownNow();}
    interface Renderer { void render(JSONArray entries); }
    ThemeGallery(Activity a){activity=a;root=new File(a.getFilesDir(),"theme-gallery");}
    private byte[] read(InputStream in,int max)throws IOException{
        ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
        while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("Response too large");out.write(buf,0,n);}return out.toByteArray();
    }
    private HttpURLConnection connect(String url)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(30000);
        if(c.getResponseCode()!=200){int status=c.getResponseCode();c.disconnect();throw new IOException("HTTP "+status);}return c;
    }
    private boolean valid(JSONObject e){return e.optString("name").matches("[A-Za-z0-9 _.-]{1,150}\\.zip")&&e.optString("sha").matches("[a-f0-9]{40}")&&e.optLong("size")>0&&e.optLong("size")<=LIMIT;}
    private File cache(JSONObject e){return new File(root,e.optString("sha")+".zip");}
    private void save(File dest,byte[] data)throws Exception{File tmp=File.createTempFile("gallery-",".tmp",root);try{java.nio.file.Files.write(tmp.toPath(),data);java.nio.file.Files.move(tmp.toPath(),dest.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}finally{tmp.delete();}}
    void refresh(Renderer renderer,TextView status){
        if(loading||closed)return;loading=true;
        new Thread(()->{JSONArray result=new JSONArray();String message;
            try{if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Cache unavailable");
                HttpURLConnection c=connect(API);JSONArray source;try(InputStream in=c.getInputStream()){source=new JSONArray(new String(read(in,2*1024*1024),"UTF-8"));}finally{c.disconnect();}
                for(int i=0;i<source.length();i++){JSONObject e=source.getJSONObject(i);if("file".equals(e.optString("type"))&&valid(e))result.put(e);}
                save(new File(root,"catalog.json"),result.toString().getBytes("UTF-8"));message=result.length()+" themes available";
            }catch(Exception ex){try{result=new JSONArray(new String(java.nio.file.Files.readAllBytes(new File(root,"catalog.json").toPath()),"UTF-8"));}catch(Exception ignored){}message="Offline or unavailable — showing saved gallery";}
            final JSONArray entries=result;final String msg=message;activity.runOnUiThread(()->{loading=false;if(activity.isDestroyed()||activity.isFinishing())return;status.setText(msg);renderer.render(entries);});
        },"theme-catalog").start();
    }
    private synchronized File obtain(JSONObject e)throws Exception{
        if(!valid(e))throw new IOException("Invalid catalog entry");if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Cache unavailable");
        File dest=cache(e);if(dest.isFile()){if(matches(dest,e))return dest;dest.delete();}
        File tmp=File.createTempFile("theme-",".tmp",root);
        try{String name=URLEncoder.encode(e.getString("name"),"UTF-8").replace("+","%20");HttpURLConnection c=connect(RAW+name);
            try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(tmp)){byte[] buf=new byte[32768];long size=0;int n;while((n=in.read(buf))!=-1){size+=n;if(size>e.getLong("size")||size>LIMIT)throw new IOException("ZIP too large");out.write(buf,0,n);}}finally{c.disconnect();}
            if(!matches(tmp,e))throw new IOException("Theme changed; refresh gallery");
            java.nio.file.Files.move(tmp.toPath(),dest.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);return dest;
        }finally{tmp.delete();}
    }
    private boolean matches(File f,JSONObject e)throws Exception{
        if(f.length()!=e.getLong("size"))return false;MessageDigest d=MessageDigest.getInstance("SHA-1");d.update(("blob "+f.length()+"\0").getBytes("UTF-8"));
        try(InputStream in=new FileInputStream(f)){byte[] buf=new byte[32768];int n;while((n=in.read(buf))!=-1)d.update(buf,0,n);}
        StringBuilder hex=new StringBuilder();for(byte v:d.digest())hex.append(String.format(Locale.ROOT,"%02x",v&255));return hex.toString().equals(e.getString("sha"));
    }
    private final java.util.concurrent.ExecutorService previews=java.util.concurrent.Executors.newSingleThreadExecutor();
    void preview(JSONObject e,ImageView view){
        if(closed)return;
        previews.execute(()->{if(closed||Thread.currentThread().isInterrupted())return;android.graphics.Bitmap bitmap=null;
            try(ZipFile zip=new ZipFile(obtain(e))){
                ZipEntry manifest=zip.getEntry("manifest.json");if(manifest==null)throw new IOException("Missing manifest");String path="theme-preview.png";
                try(InputStream in=zip.getInputStream(manifest)){JSONObject m=new JSONObject(new String(read(in,65536),"UTF-8"));JSONObject assets=m.optJSONObject("assets");if(assets!=null)path=assets.optString("preview",path);}
                ZipEntry entry=zip.getEntry(path);if(entry==null)entry=zip.getEntry("theme-preview.png");if(entry==null)entry=zip.getEntry("branding/theme-preview.png");
                if(entry!=null){byte[] bytes;try(InputStream in=zip.getInputStream(entry)){bytes=read(in,4*1024*1024);}BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);if(o.outWidth>0&&o.outHeight>0&&o.outWidth<=4096&&o.outHeight<=4096&&(long)o.outWidth*o.outHeight<=12000000){o.inJustDecodeBounds=false;o.inSampleSize=Math.max(1,Math.max(o.outWidth/528,o.outHeight/1056));bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);}}
            }catch(Exception ignored){}
            final android.graphics.Bitmap image=bitmap;activity.runOnUiThread(()->{if(!closed&&!activity.isDestroyed()&&!activity.isFinishing()&&image!=null)view.setImageBitmap(image);});
        });
    }
    void install(JSONObject e,Button online,Button local,TextView status){
        if(!online.isEnabled()||!local.isEnabled())return;online.setEnabled(false);local.setEnabled(false);status.setText("Validating theme...");
        new Thread(()->{String error=null;try(InputStream in=new FileInputStream(obtain(e))){new ThemeStore(activity).install(in);}catch(Exception ex){error=ex.getMessage()==null?"Invalid theme":ex.getMessage();}
            final String failure=error;activity.runOnUiThread(()->{if(activity.isDestroyed()||activity.isFinishing())return;online.setEnabled(true);local.setEnabled(true);if(failure==null){activity.getSharedPreferences("theme_visuals",Activity.MODE_PRIVATE).edit().remove("waveStyle").apply();activity.recreate();}else status.setText("Theme installation failed: "+failure);});
        },"gallery-install").start();
    }
}
