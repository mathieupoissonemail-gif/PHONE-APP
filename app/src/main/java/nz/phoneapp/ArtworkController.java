package nz.phoneapp;
import android.app.Activity;
import android.widget.TextView;
import android.widget.Button;
/** Resolves artwork and downloads validated legacy artwork without replacing a working copy on failure. */
final class ArtworkController {
    private final Activity activity;
    ArtworkController(Activity activity) {
        this.activity = activity;
    }
    java.io.InputStream openArtwork(String name)throws java.io.IOException{
        String key=name.equals("sophie-title.jpg")?"title":name.equals("sophie-v15-portrait.jpg")?"avatar.calm":name.startsWith("sophie-face-")?"avatar."+name.substring(12,name.length()-4):name.startsWith("sophie-scene-")?"background."+name.substring(13,name.length()-4):name;
        java.io.File themed=new ThemeStore(activity).asset(key);
        if(themed!=null)return new java.io.FileInputStream(themed);
        return activity.getAssets().open(name.equals("sophie-title.jpg")?"sophie-title-r22.jpg":name);
    }
    void downloadArtwork(TextView status,Button button,Runnable reload){
        button.setEnabled(false);
        status.setText("Downloading artwork...");
        new Thread(()->{
            java.io.File temp=null;try{
                java.io.File dest=new java.io.File(activity.getFilesDir(),"artwork-v2");
                java.util.Set<String> expected=new java.util.HashSet<>();
                java.util.Collections.addAll(expected,"manifest.json","sophie-title.jpg","sophie-v15-portrait.jpg");
                for(int i=1;i<=8;i++)expected.add("sophie-scene-"+i+".jpg");
                for(String m:new String[]{
                    "calm","happy","playful","thoughtful","listening","mechanic","concerned","surprised","serious","confident","tired","caring"}
                )expected.add("sophie-face-"+m+".jpg");
                java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=1RVO06Lnf-qawDqUZJkTboOBFq88473yY").openConnection();
                conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
                java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                try(java.io.InputStream in=conn.getInputStream()){
                    byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){
                        if(bytes.size()+n>4*1024*1024)throw new java.io.IOException("Artwork too large");bytes.write(b,0,n);}
                }
                finally{
                    conn.disconnect();}
                byte[] archive=bytes.toByteArray();StringBuilder hash=new StringBuilder();for(byte b:java.security.MessageDigest.getInstance("SHA-256").digest(archive))hash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
                if(!hash.toString().equals("8da9944c6c786332b1d70e4a430844d751ac80d5ec1e44ccb480eb4ddf684bf2"))throw new java.io.IOException("Artwork checksum mismatch");
                temp=java.nio.file.Files.createTempDirectory(activity.getFilesDir().toPath(),"artwork-staging-").toFile();
                java.util.Set<String> seen=new java.util.HashSet<>();long total=0;
                try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(archive))){
                    java.util.zip.ZipEntry e;byte[] b=new byte[8192];while((e=zip.getNextEntry())!=null){
                        String n=e.getName();if(!expected.contains(n)||e.isDirectory()||!seen.add(n))throw new java.io.IOException("Invalid artwork entry");try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(temp,n))){
                            int k;while((k=zip.read(b))!=-1){
                                total+=k;if(total>4L*1024*1024)throw new java.io.IOException("Artwork too large");out.write(b,0,k);}
                        }
                    }
                }
                if(!seen.equals(expected))throw new java.io.IOException("Incomplete artwork");
                java.io.File backup=new java.io.File(activity.getFilesDir(),"artwork-backup-"+System.nanoTime());
                if(dest.exists()&&!dest.renameTo(backup))throw new java.io.IOException("Cannot preserve artwork");
                if(!temp.renameTo(dest)){
                    if(backup.exists())backup.renameTo(dest);throw new java.io.IOException("Cannot save artwork");}
                deleteArtworkTree(backup);
                activity.runOnUiThread(()->{
                    if(activity.isDestroyed())return;reload.run();status.setText("Artwork available offline");button.setEnabled(true);}
                );
            }
            catch(Exception ex){
                activity.runOnUiThread(()->{
                    if(activity.isDestroyed())return;status.setText("Artwork download failed: "+ex.getMessage());button.setEnabled(true);}
                );}
            finally{
                deleteArtworkTree(temp);}
        }
        ).start();
    }
    private void deleteArtworkTree(java.io.File f){
        if(f==null)return;
        java.io.File[] children=f.listFiles();
        if(children!=null)for(java.io.File c:children)deleteArtworkTree(c);
        f.delete();
    }
}
