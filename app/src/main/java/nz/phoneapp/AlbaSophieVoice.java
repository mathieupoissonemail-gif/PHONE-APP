package nz.phoneapp;
import android.content.Context;
import android.media.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.IntConsumer;
final class AlbaSophieVoice implements SophieVoice {
    private final Context context;
    private final AndroidSophieVoice fallback;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final AtomicInteger epoch=new AtomicInteger(), pending=new AtomicInteger();
    private volatile boolean closed, failed;
    private volatile String status="Alba not yet tested";
    String status(){
        return status;
    }
    synchronized void reloadVoice(){
        if(closed)return;
        stop();
        worker.execute(()->{
            if(closed||androidControl())return;
            failed=false;try{
                if(engine!=null){AlbaEngine old=engine;engine=null;old.close();}
                VoiceTrace.mark("alba_init_begin");engine=new AlbaEngine(context);VoiceTrace.mark("alba_init_end");status="Alba initialized; awaiting speech";}
            catch(Exception|LinkageError e){
                failed=true;status="Alba initialization failed: "+e.getClass().getSimpleName()+"; Android fallback";android.util.Log.e("SophieAlba",status,e);}
        }
        );
    }
    private volatile float level;
    private volatile int volumePercent;
    int volumePercent(){return volumePercent;}
    void setVolumePercent(int value){volumePercent=Math.max(0,Math.min(300,value));context.getSharedPreferences("voice_diagnostics",0).edit().putInt("alba_volume_percent",volumePercent).apply();}
    private volatile AudioTrack track;
    private AlbaEngine engine;
    AlbaSophieVoice(Context c){
        context=c.getApplicationContext();
        fallback=new AndroidSophieVoice(c);
        volumePercent=Math.max(0,Math.min(300,context.getSharedPreferences("voice_diagnostics",0).getInt("alba_volume_percent",200)));
    }
    boolean androidControl(){return context.getSharedPreferences("voice_diagnostics",0).getBoolean("android_control",false);}
    void setAndroidControl(boolean enabled){
        stop();
        context.getSharedPreferences("voice_diagnostics",0).edit().putBoolean("android_control",enabled).apply();
        status=enabled?"Android TTS diagnostic mode":"Alba selected; awaiting speech";
    }
    private boolean useAlba(){
        return !androidControl()&&!closed&&!failed&&new AlbaModelStore(context).installed();
    }
    public boolean available(){
        return useAlba()||fallback.available();
    }
    public boolean isSpeaking(){
        return pending.get()>0||fallback.isSpeaking();
    }
    public float amplitude(){
        return pending.get()>0?level:fallback.amplitude();
    }
    public void speak(String s,boolean interrupt){
        speak(s,interrupt,null);
    }
    public void speak(String s,boolean interrupt,Runnable started){
        if(interrupt)stop();
        enqueue(s,started,null);
    }
    public void speakProgress(String s,IntConsumer progress){
        enqueue(s,null,progress);
    }
    private synchronized void enqueue(String s,Runnable started,IntConsumer progress){
        if(closed||s==null||s.trim().isEmpty())return;
        if(!useAlba()){
            status=androidControl()?"Android TTS diagnostic mode":failed?status:"Alba not installed; Android offline fallback";VoiceTrace.mark(fallback.available()?"android_tts_selected_ready":"android_tts_unavailable");
            if(progress!=null)fallback.speakProgress(s,progress);
            else fallback.speak(s,false,started);
            return;
        }
        final int token=epoch.get();
        pending.incrementAndGet();
        try{
            worker.execute(()->{
                boolean began=false;
                try{
                    if(closed||epoch.get()!=token)return;
                    if(failed){synchronized(this){if(epoch.get()==token&&!closed){if(progress!=null)fallback.speakProgress(s,progress);else fallback.speak(s,false,started);}}return;}
                    if(engine==null){VoiceTrace.mark("alba_init_begin");engine=new AlbaEngine(context);VoiceTrace.mark("alba_init_end");}
                    VoiceTrace.mark("alba_synthesis_begin");com.k2fsa.sherpa.onnx.GeneratedAudio audio=engine.generate(s);VoiceTrace.mark("alba_synthesis_end");
                    if(closed||epoch.get()!=token)return;
                    float[] samples=audio.getSamples();int rate=audio.getSampleRate();
                    if(samples==null||samples.length==0||rate<=0)throw new IllegalStateException("Empty Alba audio");
                    int buffer=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
                    if(buffer<=0)throw new IllegalStateException("Invalid audio buffer");
                    AudioTrack local=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(buffer).setTransferMode(AudioTrack.MODE_STREAM).build();
                    try{
                        synchronized(this){
                            if(epoch.get()!=token||closed)return;
                            track=local;
                            if(local.getState()!=AudioTrack.STATE_INITIALIZED)throw new IllegalStateException("AudioTrack initialization failed");
                            VoiceTrace.mark("audio_play_begin");local.play();VoiceTrace.mark("audio_play_started");status="Alba speaking";began=true;
                        }
                        if(started!=null&&epoch.get()==token)started.run();
                        short[] pcm=new short[512];int pos=0;int shown=0;
                        while(pos<samples.length&&epoch.get()==token&&!closed){
                            int n=Math.min(pcm.length,samples.length-pos);double sum=0;
                            for(int i=0;i<n;i++){
                                float raw=samples[pos+i];
                                float x=Float.isFinite(raw)?raw*volumePercent/100f:0f;
                                float magnitude=Math.abs(x);
                                if(magnitude>0.8f)x=Math.copySign(0.8f+0.19f*(float)Math.tanh((magnitude-0.8f)/0.19f),x);pcm[i]=(short)(x*32767);sum+=x*x;}
                            int written=local.write(pcm,0,n,AudioTrack.WRITE_BLOCKING);
                            if(written<=0)throw new IllegalStateException("Audio write failed");
                            pos+=written;level=(float)Math.min(1,Math.sqrt(sum/n)*4);
                            if(progress!=null&&epoch.get()==token&&!closed){int next=captionOffset(s,local.getPlaybackHeadPosition(),samples.length);if(next>shown){shown=next;progress.accept(shown);}}
                        }
                        long deadline=android.os.SystemClock.elapsedRealtime()+Math.max(5000L,1000L*pos/rate+3000L);
                        while(epoch.get()==token&&!closed&&local.getPlaybackHeadPosition()<pos){
                            if(android.os.SystemClock.elapsedRealtime()>deadline)throw new IllegalStateException("Audio playback stalled");if(progress!=null&&epoch.get()==token&&!closed){int next=captionOffset(s,local.getPlaybackHeadPosition(),samples.length);if(next>shown){shown=next;progress.accept(shown);}}Thread.sleep(20);}
                        if(epoch.get()==token&&!closed)status="Alba playback completed";
                        if(progress!=null&&epoch.get()==token&&!closed)progress.accept(s.length());
                    }
                    finally{
                        track=null;level=0;try{
                            local.stop();}
                        catch(Exception ignored){
                        }
                        local.release();}
                }
                catch(Exception|LinkageError e){
                    synchronized(this){if(epoch.get()==token&&!closed){
                        VoiceTrace.mark("alba_fallback_"+e.getClass().getSimpleName());failed=true;status="Alba failed: "+e.getClass().getSimpleName()+"; Android offline fallback";android.util.Log.e("SophieAlba","Alba unavailable",e);if(progress!=null)fallback.speakProgress(s,progress);else fallback.speak(s,false,began?null:started);}}
                }
                finally{
                    synchronized(this){if(epoch.get()==token)pending.decrementAndGet();}}
            }
            );
        }
        catch(RejectedExecutionException e){
            pending.decrementAndGet();
        }
    }
    // Alba provides PCM but no word timestamps; reveal complete words using played frames.
    static int captionOffset(String text,int frames,int total){
        if(total<=0||frames<=0)return 0;
        if(frames>=total)return text.length();
        int offset=(int)((long)frames*text.length()/total);
        while(offset>0&&!Character.isWhitespace(text.charAt(offset-1)))offset--;
        return offset;
    }
    public synchronized void stop(){
        epoch.incrementAndGet();
        pending.set(0);
        VoiceTrace.mark("voice_stop");
        level=0;
        fallback.stop();
        AudioTrack t=track;
        if(t!=null)try{
            t.pause();
            t.flush();
        }
        catch(Exception ignored){
        }
    }
    public synchronized void close(){
        if(closed)return;
        closed=true;
        stop();
        worker.execute(()->{
            if(engine!=null){AlbaEngine old=engine;engine=null;try{old.close();}catch(Exception|LinkageError e){android.util.Log.e("SophieAlba","Voice release failed",e);}}}
        );
        worker.shutdown();
        fallback.close();
    }
}
