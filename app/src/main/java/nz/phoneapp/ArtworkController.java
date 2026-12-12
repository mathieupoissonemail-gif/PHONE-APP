package nz.phoneapp;
import android.app.Activity;
import android.widget.TextView;
import android.widget.Button;
/** Resolves artwork and downloads validated Standard theme artwork without replacing a working copy on failure. */
final class ArtworkController {
    private final Activity activity;
    ArtworkController(Activity activity) {
        this.activity = activity;
    }
    java.io.InputStream openArtwork(String name)throws java.io.IOException{
        String key=name.equals("sophie-title.jpg")?"title":name.equals("sophie-v15-portrait.jpg")?"portrait":name.startsWith("sophie-face-")?"avatar."+name.substring(12,name.length()-4):name.startsWith("sophie-scene-")?"background."+name.substring(13,name.length()-4):name.startsWith("icon_")&&name.endsWith(".png")?"icon."+name.substring(5,name.length()-4):name;
        java.io.File themed=new ThemeStore(activity).asset(key);
        if(themed==null&&key.equals("portrait"))themed=new ThemeStore(activity).asset("avatar.calm");
        if(themed!=null)return new java.io.FileInputStream(themed);
        return activity.getAssets().open(name.equals("sophie-title.jpg")?"sophie-title-r22.jpg":name);
    }
    void downloadArtwork(TextView status,Button button,Runnable reload){
        downloadArtwork(status,button,reload,()->{});
    }
    void downloadArtwork(TextView status,Button button,Runnable reload,Runnable onFailure){
        button.setEnabled(false);
        status.setText("Downloading artwork...");
        new Thread(()->{
            try{
                java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://raw.githubusercontent.com/mathieupoissonemail-gif/PHONE-APP/cbb47a928ac3a0a1dd3e44cc8511e4deb06860b9/themes/Standard-Theme.zip").openConnection();
                conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
                java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                try(java.io.InputStream in=conn.getInputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(bytes.size()+n>4*1024*1024)throw new java.io.IOException("Artwork too large");bytes.write(buf,0,n);}}finally{conn.disconnect();}
                byte[] archive=bytes.toByteArray();StringBuilder hash=new StringBuilder();for(byte x:java.security.MessageDigest.getInstance("SHA-256").digest(archive))hash.append(String.format(java.util.Locale.ROOT,"%02x",x&255));
                if(!hash.toString().equals("070d60e39e91102ee797bc030177178552617b9ddc66a80125d731b27f6d4214"))throw new java.io.IOException("Artwork checksum mismatch");
                new ThemeStore(activity).install(new java.io.ByteArrayInputStream(archive));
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
