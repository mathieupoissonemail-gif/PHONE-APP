package nz.phoneapp;
import android.content.Context;
import android.net.Uri;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import org.json.JSONObject;
final class AlbaModelStore {
    private static final String MODEL="en_GB-alba-medium.onnx", CONFIG=MODEL+".json";
    private final Context context;
    private final File root;
    AlbaModelStore(Context c){
        context=c.getApplicationContext();
        root=new File(context.getFilesDir(),"alba-voice");
    }
    File model(){
        return new File(new File(root,"active"),MODEL);
    }
    File tokens(){
        return new File(new File(root,"active"),"tokens.txt");
    }
    File config(){
        return new File(new File(root,"active"),CONFIG);
    }
    synchronized boolean installed(){
        try{
            validate(model(),config());
            return new File(model().getParentFile(),".sherpa-compatible-v1").isFile()&&tokens().isFile()&&tokens().length()>0;
        }
        catch(Exception e){
            return false;
        }
    }
    // Call on a worker thread with two explicitly selected document URIs.
    synchronized void importFiles(Uri modelUri,Uri configUri) throws Exception {
        if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Cannot create voice storage");
        File stage=Files.createTempDirectory(root.toPath(),"import-").toFile();
        File active=new File(root,"active"), backup=new File(root,"previous");
        try{
            copy(modelUri,new File(stage,MODEL),150L*1024*1024);
            copy(configUri,new File(stage,CONFIG),1024*1024);
            validate(new File(stage,MODEL),new File(stage,CONFIG));
            AlbaTokens.prepare(new File(stage,CONFIG),new File(stage,"tokens.txt"));
            if(backup.exists()&&!active.exists())Files.move(backup.toPath(),active.toPath());
            clear(backup);
            if(active.exists())Files.move(active.toPath(),backup.toPath());
            try{
                Files.move(stage.toPath(),active.toPath(),StandardCopyOption.ATOMIC_MOVE);
            }
            catch(Exception e){
                if(backup.exists()&&!active.exists())Files.move(backup.toPath(),active.toPath());
                throw e;
            }
            clear(backup);
        }
        finally{
            clear(stage);
        }
    }
    synchronized void downloadCompatible() throws Exception {
        if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Cannot create voice storage");
        File stage=Files.createTempDirectory(root.toPath(),"compatible-").toFile();
        File active=new File(root,"active"),backup=new File(root,"previous");
        try{
            String base="https://huggingface.co/csukuangfj/vits-piper-en_GB-alba-medium/resolve/main/";
            fetch(base+MODEL,new File(stage,MODEL),150L*1024*1024);
            fetch(base+CONFIG,new File(stage,CONFIG),1024*1024);
            fetch(base+"tokens.txt",new File(stage,"tokens.txt"),1024*1024);
            validate(new File(stage,MODEL),new File(stage,CONFIG));
            if(new File(stage,"tokens.txt").length()==0)throw new IOException("Empty tokens");
            if(!new File(stage,".sherpa-compatible-v1").createNewFile())throw new IOException("Cannot mark compatible model");
            if(backup.exists()&&!active.exists())Files.move(backup.toPath(),active.toPath());
            clear(backup);
            if(active.exists())Files.move(active.toPath(),backup.toPath());
            try{Files.move(stage.toPath(),active.toPath(),StandardCopyOption.ATOMIC_MOVE);}
            catch(Exception e){if(backup.exists()&&!active.exists())Files.move(backup.toPath(),active.toPath());throw e;}
        }finally{clear(stage);}
    }
    private static void fetch(String url,File target,long max)throws IOException{
        java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
        c.setConnectTimeout(20000);c.setReadTimeout(60000);
        try{
            if(c.getResponseCode()!=200)throw new IOException("Voice download HTTP "+c.getResponseCode());
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(target)){
                byte[] buf=new byte[65536];long total=0;int n;
                while((n=in.read(buf))!=-1){total+=n;if(total>max)throw new IOException("Voice file too large");out.write(buf,0,n);}
                if(total==0||(c.getContentLengthLong()>0&&total!=c.getContentLengthLong()))throw new IOException("Incomplete voice download");
                out.getFD().sync();
            }
        }finally{c.disconnect();}
    }
    private void copy(Uri uri,File target,long max) throws IOException {
        try(InputStream in=context.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(target)){
            if(in==null)throw new IOException("Cannot open selected file");
            byte[] buf=new byte[65536];
            long total=0;
            int n;
            while((n=in.read(buf))!=-1){
                total+=n;
                if(total>max)throw new IOException("Voice file exceeds size limit");
                out.write(buf,0,n);
            }
            out.getFD().sync();
        }
    }
    private static void validate(File model,File config) throws Exception {
        if(!model.isFile()||model.length()<1024*1024||model.length()>150L*1024*1024||!config.isFile()||config.length()>1024*1024)throw new IOException("Incomplete voice files");
        JSONObject json=new JSONObject(new String(Files.readAllBytes(config.toPath()),java.nio.charset.StandardCharsets.UTF_8));
        if(!"espeak".equals(json.optString("phoneme_type"))||!("en-gb".equalsIgnoreCase(json.getJSONObject("espeak").getString("voice"))||"en-gb-x-rp".equalsIgnoreCase(json.getJSONObject("espeak").getString("voice")))||json.getJSONObject("audio").getInt("sample_rate")!=22050||json.getJSONObject("phoneme_id_map").length()==0)throw new IOException("Unsupported Alba configuration");
    }
    private static void clear(File f){
        if(f.isDirectory()){
            File[] children=f.listFiles();
            if(children!=null)for(File child:children)clear(child);
        }
        if(f.exists())f.delete();
    }
}
