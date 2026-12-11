package nz.phoneapp;
import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.Locale;
interface SophieVoice { void speak(String text, boolean interrupt); void speak(String text, boolean interrupt, Runnable started); boolean isSpeaking(); boolean available(); void stop(); void close(); }
final class AndroidSophieVoice implements SophieVoice {
 private TextToSpeech tts;
 private volatile boolean ready, closed;
 private final java.util.concurrent.ConcurrentHashMap<String,Runnable> starts=new java.util.concurrent.ConcurrentHashMap<>();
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
 public void onStart(String id){Runnable r=starts.remove(id);if(r!=null)r.run();}
 public void onDone(String id){Runnable r=starts.remove(id);if(r!=null)r.run();}
 public void onError(String id){Runnable r=starts.remove(id);if(r!=null)r.run();}
 });
 ready=best!=null && tts.setVoice(best)==TextToSpeech.SUCCESS;
  });
 }
 private int score(Voice v){
  String name=v.getName().toLowerCase(Locale.ROOT);
  return (name.contains("female")?1000:0)+(v.getLocale().equals(Locale.getDefault())?100:0)+v.getQuality()/100;
 }
 public void speak(String text,boolean interrupt){
  speak(text,interrupt,null);
 }
 public void speak(String text,boolean interrupt,Runnable started){
 if(!ready || closed || text==null || text.trim().isEmpty()){if(started!=null)started.run();return;}
 if(interrupt)starts.clear();
  int limit=TextToSpeech.getMaxSpeechInputLength();
  for(int start=0;start<text.length();){
   int end=Math.min(text.length(),start+limit);
   if(end<text.length()){int space=text.lastIndexOf(' ',end);if(space>start)end=space;}
   String id="sophie-"+System.nanoTime();
 if(start==0 && started!=null)starts.put(id,started);
 if(tts.speak(text.substring(start,end),interrupt&&start==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,id)==TextToSpeech.ERROR){Runnable r=starts.remove(id);if(r!=null)r.run();}
   start=end;
  }
 }
 public boolean available(){return ready&&!closed;}
 public boolean isSpeaking(){return ready&&!closed&&tts!=null&&tts.isSpeaking();}
 public void stop(){starts.clear();if(tts!=null)tts.stop();}
 public void close(){closed=true;ready=false;if(tts!=null){tts.stop();tts.shutdown();}}
}
