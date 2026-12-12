package nz.phoneapp;
import android.app.Activity;
/** Reads gallery previews from immutable theme packages, without installing them. */
final class ThemePreviewController {
    private final Activity activity;
    android.widget.ImageView neonPreview, classicPreview;
    private boolean neonLoading, classicLoading;
    ThemePreviewController(Activity activity){this.activity=activity;}
    void refreshNeonPreview(){if(neonPreview==null||neonLoading)return;neonLoading=true;load("Neon", "8305317337f5728df1523b63b5306cd355d1311dfa180ca9bc4d1bcf6e18681e",true);}
    void refreshClassicPreview(){if(classicPreview==null||classicLoading)return;classicLoading=true;load("Standard","070d60e39e91102ee797bc030177178552617b9ddc66a80125d731b27f6d4214",false);}
    private void load(String theme,String digest,boolean neon){
        new Thread(()->{
            android.graphics.Bitmap bitmap=null;
            java.io.File cache=new java.io.File(activity.getFilesDir(),"preview-"+digest+".png");
            java.net.HttpURLConnection conn=null;
            try{
                ThemeStore store=new ThemeStore(activity);
                try{
                    String active=store.manifest().optString("name","").toLowerCase(java.util.Locale.ROOT);
                    java.io.File local=store.asset("preview");
                    if(local!=null&&active.contains(theme.toLowerCase(java.util.Locale.ROOT)))bitmap=android.graphics.BitmapFactory.decodeFile(local.getPath());
                }catch(Exception ignored){}
                if(bitmap==null&&cache.isFile())bitmap=android.graphics.BitmapFactory.decodeFile(cache.getPath());
                if(bitmap==null){
                    conn=(java.net.HttpURLConnection)new java.net.URL("https://raw.githubusercontent.com/mathieupoissonemail-gif/PHONE-APP/cbb47a928ac3a0a1dd3e44cc8511e4deb06860b9/themes/"+theme+"-Theme.zip").openConnection();
                    conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
                    java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                    try(java.io.InputStream in=conn.getInputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(bytes.size()+n>8*1024*1024)throw new java.io.IOException("Theme too large");bytes.write(b,0,n);}}
                    byte[] archive=bytes.toByteArray();
                    StringBuilder hash=new StringBuilder();for(byte x:java.security.MessageDigest.getInstance("SHA-256").digest(archive))hash.append(String.format(java.util.Locale.ROOT,"%02x",x&255));
                    if(!digest.equals(hash.toString()))throw new java.io.IOException("Theme checksum mismatch");
                    String preview=null;
                    try(java.util.zip.ZipInputStream z=new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(archive))){
                        java.util.zip.ZipEntry e;while((e=z.getNextEntry())!=null){if(e.getName().equals("manifest.json")){java.io.ByteArrayOutputStream m=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=z.read(b))!=-1){if(m.size()+n>65536)throw new java.io.IOException("Manifest too large");m.write(b,0,n);}org.json.JSONObject assets=new org.json.JSONObject(m.toString("UTF-8")).optJSONObject("assets");if(assets!=null)preview=assets.optString("preview",null);break;}}
                    }
                    try(java.util.zip.ZipInputStream z=new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(archive))){
                        java.util.zip.ZipEntry e;while((e=z.getNextEntry())!=null){String name=e.getName();if(e.isDirectory()||!(preview!=null?name.equals(preview):name.toLowerCase(java.util.Locale.ROOT).matches(".*preview[^/]*\\.(jpg|jpeg|png)")))continue;
                            java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=z.read(b))!=-1){if(out.size()+n>4*1024*1024)throw new java.io.IOException("Preview too large");out.write(b,0,n);}
                            byte[] data=out.toByteArray();android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();o.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeByteArray(data,0,data.length,o);if(o.outWidth<1||o.outHeight<1||o.outWidth>4096||o.outHeight>4096)break;o.inJustDecodeBounds=false;o.inSampleSize=2;bitmap=android.graphics.BitmapFactory.decodeByteArray(data,0,data.length,o);break;
                        }
                    }
                    if(bitmap!=null){java.io.File tmp=java.io.File.createTempFile("preview-", ".png",activity.getFilesDir());try{try(java.io.OutputStream out=new java.io.FileOutputStream(tmp)){bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}java.nio.file.Files.move(tmp.toPath(),cache.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}finally{tmp.delete();}}
                }
            }catch(Exception ignored){}finally{if(conn!=null)conn.disconnect();}
            final android.graphics.Bitmap result=bitmap;
            activity.runOnUiThread(()->{if(neon)neonLoading=false;else classicLoading=false;if(activity.isDestroyed()||activity.isFinishing())return;android.widget.ImageView view=neon?neonPreview:classicPreview;if(view!=null&&result!=null)view.setImageBitmap(result);});
        },"theme-preview").start();
    }
}
