package nz.phoneapp;
import android.app.Activity;
import android.widget.TextView;
import android.widget.Button;
/** Resolves artwork and downloads validated Standard theme artwork without replacing a working copy on failure. */
final class ArtworkController {
    private final Activity activity;
    private final ThemeStore themes;
    ArtworkController(Activity activity) {
        this.activity = activity;
        this.themes = new ThemeStore(activity);
    }
    java.io.InputStream openArtwork(String name)throws java.io.IOException{
        String key=name.equals("sophie-title.jpg")?"title":name.equals("sophie-v15-portrait.jpg")?"portrait":name.startsWith("sophie-face-")?"avatar."+name.substring(12,name.length()-4):name.startsWith("sophie-scene-")?"background."+name.substring(13,name.length()-4):name.startsWith("icon_")&&name.endsWith(".png")?"icon."+name.substring(5,name.length()-4):name;
        java.io.File themed=themes.asset(key);
        if(themed==null&&key.equals("portrait"))themed=themes.asset("avatar.calm");
        if(themed!=null)return new java.io.FileInputStream(themed);
        return activity.getAssets().open(name.equals("sophie-title.jpg")?"sophie-title-r22.jpg":name);
    }
    android.graphics.drawable.Drawable loadArtwork(String name,int maxDimension)throws java.io.IOException{
        android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();
        bounds.inJustDecodeBounds=true;
        try(java.io.InputStream in=openArtwork(name)){android.graphics.BitmapFactory.decodeStream(in,null,bounds);}
        if(bounds.outWidth<1||bounds.outHeight<1)throw new java.io.IOException("Invalid artwork");
        android.graphics.BitmapFactory.Options options=new android.graphics.BitmapFactory.Options();
        options.inSampleSize=1;
        while(Math.max(bounds.outWidth,bounds.outHeight)/options.inSampleSize>maxDimension*2)options.inSampleSize*=2;
        try(java.io.InputStream in=openArtwork(name)){
            android.graphics.Bitmap bitmap=android.graphics.BitmapFactory.decodeStream(in,null,options);
            if(bitmap==null)throw new java.io.IOException("Cannot decode artwork");
            return new android.graphics.drawable.BitmapDrawable(activity.getResources(),bitmap);
        }
    }
    void downloadArtwork(TextView status,Button button,Runnable reload){
        downloadArtwork(status,button,reload,()->{});
    }
    void downloadArtwork(TextView status,Button button,Runnable reload,Runnable onFailure){
        button.setEnabled(false);
        status.setText("Downloading artwork...");
        new Thread(()->{
            try{
                java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://raw.githubusercontent.com/mathieupoissonemail-gif/PHONE-APP/17d3cdfeec1926d92dc373a4089a910f020776c4/themes/Standard-Theme.zip").openConnection();
                conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
                java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                try(java.io.InputStream in=conn.getInputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(bytes.size()+n>16*1024*1024)throw new java.io.IOException("Artwork too large");bytes.write(buf,0,n);}}finally{conn.disconnect();}
                byte[] archive=bytes.toByteArray();StringBuilder hash=new StringBuilder();for(byte x:java.security.MessageDigest.getInstance("SHA-256").digest(archive))hash.append(String.format(java.util.Locale.ROOT,"%02x",x&255));
                if(!hash.toString().equals("6bd9423018a4d6f8274d34f68e478993772118028bc70e0c9ef2eede4e1499d6"))throw new java.io.IOException("Artwork checksum mismatch");
                themes.install(new java.io.ByteArrayInputStream(archive));
                activity.runOnUiThread(()->{
                    if(activity.isDestroyed())return;reload.run();status.setText("Artwork available offline");button.setEnabled(true);}
                );
            }
            catch(Exception ex){
                activity.runOnUiThread(()->{
                    if(activity.isDestroyed())return;status.setText("Artwork download failed: "+ex.getMessage());button.setEnabled(true);onFailure.run();}
                );}
        }
        ).start();
    }
}
