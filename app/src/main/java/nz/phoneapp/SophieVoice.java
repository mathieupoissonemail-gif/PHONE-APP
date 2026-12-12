package nz.phoneapp;
import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.Locale;
interface SophieVoice {
    void speak(String text, boolean interrupt);
    void speak(String text, boolean interrupt, Runnable started);
    void speakProgress(String text, java.util.function.IntConsumer progress);
    boolean isSpeaking();
    float amplitude();
    boolean available();
    void stop();
    void close();
}
final class AndroidSophieVoice implements SophieVoice {
    private TextToSpeech tts;
    private volatile boolean ready, closed;
    private volatile float level;
    private volatile long audioAt;
    private volatile int encoding;
    public float amplitude(){
        return android.os.SystemClock.uptimeMillis()-audioAt<250?level:0f;
    }
    private final java.util.concurrent.ConcurrentHashMap<String,Runnable> starts=new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.concurrent.ConcurrentHashMap<String,Progress> progressMap=new java.util.concurrent.ConcurrentHashMap<>();
    private final android.os.Handler clock=new android.os.Handler(android.os.Looper.getMainLooper());
    private static final class Progress {
        final String text;
        final int length;
        final java.util.function.IntConsumer callback;
        volatile boolean timed;
        int offset;
        Progress(String s,java.util.function.IntConsumer c){
            text=s;
            length=s.length();
            callback=c;
        }
    }
    private void estimate(String id,Progress p){
        clock.postDelayed(()->{
            if(progressMap.get(id)!=p||p.timed)return;int i=p.offset;while(i<p.length&&Character.isWhitespace(p.text.charAt(i)))i++;while(i<p.length&&!Character.isWhitespace(p.text.charAt(i)))i++;p.offset=i;p.callback.accept(i);if(i<p.length)estimate(id,p);}
        ,330);
    }
    AndroidSophieVoice(Context context){
        tts=new TextToSpeech(context.getApplicationContext(), status -> {
            if(closed || status!=TextToSpeech.SUCCESS || tts==null)return;
            java.util.Set<Voice> voices=tts.getVoices();
            if(voices==null)return;
            Voice best=null;
            for(Voice v:voices){
                if(v.isNetworkConnectionRequired() || v.getFeatures()!=null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) || !"en".equals(v.getLocale().getLanguage()))continue;
                if(best==null || score(v)>score(best))best=v;
            }
            tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){
                public void onBeginSynthesis(String id,int rate,int format,int channels){
                    encoding=format;}
                public void onAudioAvailable(String id,byte[] audio){
                    if(encoding!=android.media.AudioFormat.ENCODING_PCM_16BIT||audio.length<2)return;double sum=0;int n=audio.length/2;for(int i=0;i+1<audio.length;i+=2){
                        short sample=(short)((audio[i]&255)|(audio[i+1]<<8));double x=sample/32768.0;sum+=x*x;}
                    level=(float)Math.min(1,Math.sqrt(sum/n)*4);audioAt=android.os.SystemClock.uptimeMillis();}
                public void onStart(String id){
                    Runnable r=starts.remove(id);if(r!=null)r.run();Progress p=progressMap.get(id);if(p!=null)estimate(id,p);}
                public void onDone(String id){
                    Runnable r=starts.remove(id);if(r!=null)r.run();Progress p=progressMap.remove(id);if(p!=null)p.callback.accept(p.length);}
                public void onRangeStart(String id,int start,int end,int frame){
                    Progress p=progressMap.get(id);if(p!=null&&end-start<p.length){
                        p.timed=true;p.callback.accept(Math.min(p.length,end));}
                }
                public void onStop(String id,boolean interrupted){
                    starts.remove(id);progressMap.remove(id);}
                public void onError(String id){
                    Runnable r=starts.remove(id);if(r!=null)r.run();Progress p=progressMap.remove(id);if(p!=null)p.callback.accept(p.length);}
            }
            );
            ready=best!=null && tts.setVoice(best)==TextToSpeech.SUCCESS;
            if(ready){
                tts.setSpeechRate(0.94f);tts.setPitch(1.04f);}
        }
        );
    }
    private int score(Voice v){
        String name=v.getName().toLowerCase(Locale.ROOT);
        return (name.contains("female")?300:0)+(v.getLocale().equals(Locale.getDefault())?60:0)+v.getQuality()*2-v.getLatency()/4;
    }
    public void speak(String text,boolean interrupt){
        speak(text,interrupt,null);
    }
    public void speak(String text,boolean interrupt,Runnable started){
        if(!ready || closed || text==null || text.trim().isEmpty()){
            if(started!=null)started.run();
            return;
        }
        if(interrupt){
            starts.clear();
            progressMap.clear();
        }
        int limit=TextToSpeech.getMaxSpeechInputLength();
        for(int start=0;start<text.length();){
            int end=Math.min(text.length(),start+limit);
            if(end<text.length()){
                int space=text.lastIndexOf(' ',end);
                if(space>start)end=space;
            }
            String id="sophie-"+System.nanoTime();
            if(start==0 && started!=null)starts.put(id,started);
            if(tts.speak(text.substring(start,end),interrupt&&start==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,id)==TextToSpeech.ERROR){
                Runnable r=starts.remove(id);
                if(r!=null)r.run();
            }
            start=end;
        }
    }
    public void speakProgress(String text,java.util.function.IntConsumer progress){
        if(!ready||closed||text.trim().isEmpty()){
            progress.accept(text.length());
            return;
        }
        String id="sophie-progress-"+System.nanoTime();
        progressMap.put(id,new Progress(text,progress));
        if(tts.speak(text,TextToSpeech.QUEUE_ADD,null,id)==TextToSpeech.ERROR){
            progressMap.remove(id);
            progress.accept(text.length());
        }
    }
    public boolean available(){
        return ready&&!closed;
    }
    public boolean isSpeaking(){
        return ready&&!closed&&tts!=null&&tts.isSpeaking();
    }
    public void stop(){
        level=0;
        audioAt=0;
        starts.clear();
        progressMap.clear();
        if(tts!=null)tts.stop();
    }
    public void close(){
        progressMap.clear();
        starts.clear();
        closed=true;
        ready=false;
        if(tts!=null){
            tts.stop();
            tts.shutdown();
        }
    }
}
