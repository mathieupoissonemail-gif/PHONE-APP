package nz.phoneapp;
import android.content.Context;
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
    synchronized void downloadCompatible(java.util.function.Consumer<String> progress) throws Exception {
        if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Cannot create voice storage");
        File stage=Files.createTempDirectory(root.toPath(),"compatible-").toFile();
        File active=new File(root,"active"),backup=new File(root,"previous");
        try{
            String base="https://huggingface.co/csukuangfj/vits-piper-en_GB-alba-medium/resolve/main/";
            fetch(base+MODEL,new File(stage,MODEL),150L*1024*1024,progress);
            fetch(base+CONFIG,new File(stage,CONFIG),1024*1024,progress);
            fetch(base+"tokens.txt",new File(stage,"tokens.txt"),1024*1024,progress);
            progress.accept("Validating voice files");
            validate(new File(stage,MODEL),new File(stage,CONFIG));
            if(new File(stage,"tokens.txt").length()==0)throw new IOException("Empty tokens");
            if(!new File(stage,".sherpa-compatible-v1").createNewFile())throw new IOException("Cannot mark compatible model");
            if(backup.exists()&&!active.exists())Files.move(backup.toPath(),active.toPath());
            clear(backup);
            if(active.exists())Files.move(active.toPath(),backup.toPath());
            try{Files.move(stage.toPath(),active.toPath(),StandardCopyOption.ATOMIC_MOVE);context.getSharedPreferences("alba_native_guard",0).edit().remove("initializing").remove("synthesizing").commit();}
            catch(Exception e){if(backup.exists()&&!active.exists())Files.move(backup.toPath(),active.toPath());throw e;}
        }finally{clear(stage);}
    }
    private static void fetch(String url,File target,long max,java.util.function.Consumer<String> progress)throws Exception{
        for(int attempt=1;attempt<=3;attempt++){
            java.net.HttpURLConnection c=null;
            try{
                progress.accept("Connecting: "+target.getName());
                c=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
                c.setConnectTimeout(20000);c.setReadTimeout(60000);
                if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
                long expected=c.getContentLengthLong(),start=android.os.SystemClock.elapsedRealtime(),last=0;
                try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(target)){
                    byte[] buf=new byte[65536];long total=0;int n;
                    while((n=in.read(buf))!=-1){
                        total+=n;if(total>max)throw new IOException("Voice file too large");out.write(buf,0,n);
                        long now=android.os.SystemClock.elapsedRealtime();
                        if(now-last>=500){progress.accept(String.format(java.util.Locale.ROOT,"Downloading %s: %.1f MB%s — %.1f MB/s",target.getName(),total/1048576.0,expected>0?String.format(java.util.Locale.ROOT," / %.1f MB (%d%%)",expected/1048576.0,100*total/expected):"",total/1048576.0*1000/Math.max(1,now-start)));last=now;}
                    }
                    if(total==0||(expected>0&&total!=expected))throw new IOException("Incomplete voice download");
                    out.getFD().sync();
                }
                return;
            }catch(IOException e){if(attempt==3)throw new IOException(target.getName()+": "+e.getMessage(),e);progress.accept("Retry "+attempt+"/2: "+e.getMessage());Thread.sleep(1500L*attempt);}
            finally{if(c!=null)c.disconnect();}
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
