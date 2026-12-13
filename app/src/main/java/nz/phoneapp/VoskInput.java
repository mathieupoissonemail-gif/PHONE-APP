package nz.phoneapp;
import android.app.Activity;
import android.net.Uri;
import java.io.*;
import java.util.zip.*;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
final class VoskInput {
    final Activity a;
    Model model;
    Recognizer rec;
    Thread worker;
    android.media.AudioRecord recorder;
    android.media.audiofx.AcousticEchoCanceler echo;
    android.media.audiofx.NoiseSuppressor noise;
    volatile boolean closed;
    volatile int session;
    volatile String cloudKey="";
    static String transcribe(byte[] pcm,String key) throws Exception {
        String boundary="SophieAudioBoundary"+System.nanoTime();
        java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://api.groq.com/openai/v1/audio/transcriptions").openConnection();
        try{
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Authorization","Bearer "+key);
            conn.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
            java.nio.ByteBuffer h=java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);
            h.put("RIFF".getBytes("US-ASCII")).putInt(36+pcm.length).put("WAVEfmt ".getBytes("US-ASCII")).putInt(16).putShort((short)1).putShort((short)1).putInt(16000).putInt(32000).putShort((short)2).putShort((short)16).put("data".getBytes("US-ASCII")).putInt(pcm.length);
            try(OutputStream out=conn.getOutputStream()){
                out.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"model\"\r\n\r\nwhisper-large-v3-turbo\r\n--"+boundary+"\r\nContent-Disposition: form-data; name=\"language\"\r\n\r\nen\r\n--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes("UTF-8"));
                out.write(h.array());
                out.write(pcm);
                out.write(("\r\n--"+boundary+"--\r\n").getBytes("UTF-8"));
            }
            if(conn.getResponseCode()!=200)throw new IOException("Transcription unavailable");
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            try(InputStream in=conn.getInputStream()){
                byte[] b=new byte[4096];
                int n;
                while((n=in.read(b))!=-1){
                    data.write(b,0,n);
                    if(data.size()>65536)throw new IOException("Response too large");
                }
            }
            return new org.json.JSONObject(data.toString("UTF-8")).optString("text").trim();
        }
        finally{
            conn.disconnect();
        }
    }
    VoskInput(Activity a){
        this.a=a;
    }
    File root(){
        return new File(a.getFilesDir(),"vosk-en");
    }
    boolean ready(){
        return new File(root(),"am/final.mdl").isFile() && new File(root(),"conf/model.conf").isFile();
    }
    static void erase(File f){
        File[] children=f.listFiles();
        if(children!=null)for(File c:children)erase(c);
        f.delete();
    }
    void install(Uri uri) throws Exception {
        File tmp=new File(a.getFilesDir(),"vosk-stage");
        erase(tmp);
        if(!tmp.mkdirs())throw new IOException("Cannot create model folder");
        long total=0;
        int entries=0;
        try{
            try(InputStream raw=a.getContentResolver().openInputStream(uri)){
                if(raw==null)throw new IOException("Cannot open ZIP");
                try(ZipInputStream zip=new ZipInputStream(raw)){
                    ZipEntry e;
                    byte[] buf=new byte[8192];
                    while((e=zip.getNextEntry())!=null){
                        if(++entries>10000)throw new IOException("Too many ZIP entries");
                        String name=e.getName();
                        if(name.startsWith("vosk-model-small-en-us-0.15/"))name=name.substring("vosk-model-small-en-us-0.15/".length());
                        if(name.isEmpty())continue;
                        File out=new File(tmp,name);
                        if(!out.getCanonicalPath().startsWith(tmp.getCanonicalPath()+File.separator))throw new IOException("Unsafe ZIP path");
                        if(e.isDirectory()){
                            out.mkdirs();
                            continue;
                        }
                        out.getParentFile().mkdirs();
                        try(OutputStream dest=new FileOutputStream(out)){
                            int n;
                            while((n=zip.read(buf))!=-1){
                                total+=n;
                                if(total>250L*1024*1024)throw new IOException("Model too large");
                                dest.write(buf,0,n);
                            }
                        }
                    }
                }
            }
            if(!new File(tmp,"am/final.mdl").isFile()||!new File(tmp,"conf/model.conf").isFile())throw new IOException("Select the Vosk small English model ZIP");
            try(Model check=new Model(tmp.getAbsolutePath())){
            }
            File old=new File(a.getFilesDir(),"vosk-old");
            erase(old);
            if(root().exists()&&!root().renameTo(old))throw new IOException("Cannot replace model");
            if(!tmp.renameTo(root())){
                old.renameTo(root());
                throw new IOException("Cannot save model");
            }
            erase(old);
        }
        finally{
            erase(tmp);
        }
    }
    interface Callback {
        void result(String text,String error);
    }
    void start(Callback cb) throws Exception {
        start(cb,()->{
        }
        );
    }
    void start(Callback cb,Runnable speechDetected) throws Exception {
        start(cb,speechDetected,t->{
        }
        );
    }
    void start(Callback cb,Runnable speechDetected,java.util.function.Consumer<String> preview) throws Exception {
        if(closed)throw new IOException("Recognition closed");
        stop();
        final int active=session;
        if(model==null)model=new Model(root().getAbsolutePath());
        rec=new Recognizer(model,16000f);
        int size=Math.max(6400,android.media.AudioRecord.getMinBufferSize(16000,android.media.AudioFormat.CHANNEL_IN_MONO,android.media.AudioFormat.ENCODING_PCM_16BIT));
        recorder=new android.media.AudioRecord(android.media.MediaRecorder.AudioSource.VOICE_COMMUNICATION,16000,android.media.AudioFormat.CHANNEL_IN_MONO,android.media.AudioFormat.ENCODING_PCM_16BIT,size);
        if(recorder.getState()!=android.media.AudioRecord.STATE_INITIALIZED){
            stop();
            throw new IOException("Microphone unavailable");
        }
        try{
            if(android.media.audiofx.AcousticEchoCanceler.isAvailable()){
                echo=android.media.audiofx.AcousticEchoCanceler.create(recorder.getAudioSessionId());
                if(echo!=null)echo.setEnabled(true);
            }
        }
        catch(RuntimeException ignored){
        }
        try{
            if(android.media.audiofx.NoiseSuppressor.isAvailable()){
                noise=android.media.audiofx.NoiseSuppressor.create(recorder.getAudioSessionId());
                if(noise!=null)noise.setEnabled(true);
            }
        }
        catch(RuntimeException ignored){
        }
        java.util.concurrent.atomic.AtomicBoolean done=new java.util.concurrent.atomic.AtomicBoolean();
        android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
        StringBuilder segments=new StringBuilder();
        String[] partial={
            ""}
        ;
        final String key=cloudKey;
        final ByteArrayOutputStream audio=new ByteArrayOutputStream();
        Runnable submit=()->{
            if(done.compareAndSet(false,true)&&!closed&&session==active){
                String t=(segments.toString()+" "+partial[0]).trim();
                stop();
                final int pending=session;
                if(key.isEmpty()||t.isEmpty()||Brain.isStopCommand(t)||Brain.isWakeCommand(t)){
                    cb.result(t,t.isEmpty()?"No speech recognized":null);
                    return;
                }
                byte[] pcm=audio.toByteArray();
                new Thread(()->{
                    String result=t;try{
                        String better=transcribe(pcm,key);if(!better.isEmpty())result=better;}
                    catch(Exception ignored){
                    }
                    final String finalText=result;handler.post(()->{
                        if(!closed&&session==pending)cb.result(finalText,null);}
                    );}
                ,"Sophie-Whisper").start();
            }
        }
        ;
        RecognitionListener listener=new RecognitionListener(){
            void schedule(){
                handler.removeCallbacks(submit);
                String words=(segments.toString()+" "+partial[0]).trim().toLowerCase(java.util.Locale.ROOT);
                boolean unfinished=words.matches(".*\\b(and|or|but|because|if|the|a|to|of|um|uh)$");
                handler.postDelayed(submit,unfinished?2000:1000);
            }
            void finish(String error){
                handler.removeCallbacks(submit);
                if(done.compareAndSet(false,true)&&!closed&&session==active){
                    stop();
                    cb.result(null,error);
                }
            }
            public void onPartialResult(String s){
                if(done.get()||session!=active)return;
                try{
                    String t=new org.json.JSONObject(s).optString("partial").trim();
                    if(!t.isEmpty()&&!t.equals(partial[0])){
                        partial[0]=t;
                        speechDetected.run();
                        preview.accept((segments.toString()+" "+partial[0]).trim());
                        schedule();
                    }
                }
                catch(Exception e){
                    finish(e.getMessage());
                }
            }
            public void onResult(String s){
                if(done.get()||session!=active)return;
                try{
                    String t=new org.json.JSONObject(s).optString("text").trim();
                    partial[0]="";
                    if(!t.isEmpty()){
                        if(segments.length()>0)segments.append(' ');
                        segments.append(t);
                        speechDetected.run();
                        preview.accept((segments.toString()+" "+partial[0]).trim());
                        schedule();
                    }
                }
                catch(Exception e){
                    finish(e.getMessage());
                }
            }
            public void onFinalResult(String s){
                if(done.get()||session!=active)return;
                onResult(s);
                handler.removeCallbacks(submit);
                submit.run();
            }
            public void onError(Exception e){
                finish(e.getMessage());
            }
            public void onTimeout(){
                handler.removeCallbacks(submit);
                submit.run();
            }
        }
        ;
        final android.media.AudioRecord input=recorder;
        final Recognizer recognizer=rec;
        try{
            input.startRecording();
        }
        catch(RuntimeException e){
            stop();
            throw new IOException("Microphone could not start",e);
        }
        worker=new Thread(()->{
            short[] buffer=new short[1600];
            long deadline=android.os.SystemClock.elapsedRealtime()+60000;
            try{
                while(!Thread.currentThread().isInterrupted() && android.os.SystemClock.elapsedRealtime()<deadline){
                    int n=input.read(buffer,0,buffer.length);
                    if(n<0)throw new IOException("Microphone read failed: "+n);
                    if(n==0)continue;
                    if(!key.isEmpty()){
                        byte[] bytes=new byte[n*2];for(int i=0;i<n;i++){
                            bytes[2*i]=(byte)buffer[i];bytes[2*i+1]=(byte)(buffer[i]>>8);}
                        audio.write(bytes,0,bytes.length);}
                    boolean complete=recognizer.acceptWaveForm(buffer,n);
                    String result=complete?recognizer.getResult():recognizer.getPartialResult();
                    handler.post(()->{
                        if(session==active&&!done.get()){
                            if(complete)listener.onResult(result);else listener.onPartialResult(result);}
                    }
                    );
                }
                if(!Thread.currentThread().isInterrupted())handler.post(()->{
                    if(session==active)listener.onTimeout();}
                );
            }
            catch(Exception e){
                handler.post(()->{
                    if(session==active)listener.onError(e);}
                );}
        }
        ,"Sophie-Vosk");
        worker.start();
    }
    void stop(){
        session++;
        Thread t=worker;
        worker=null;
        if(t!=null)t.interrupt();
        if(recorder!=null){
            try{
                recorder.stop();
            }
            catch(RuntimeException ignored){
            }
        }
        if(t!=null){
            boolean interrupted=false;
            while(t.isAlive()){
                try{
                    t.join();
                }
                catch(InterruptedException e){
                    interrupted=true;
                }
            }
            if(interrupted)Thread.currentThread().interrupt();
        }
        if(echo!=null){
            echo.release();
            echo=null;
        }
        if(noise!=null){
            noise.release();
            noise=null;
        }
        if(recorder!=null){
            recorder.release();
            recorder=null;
        }
        if(rec!=null){
            rec.close();
            rec=null;
        }
    }
    void reset(){
        stop();
        if(model!=null){
            model.close();
            model=null;
        }
    }
    void close(){
        closed=true;
        reset();
    }
}
