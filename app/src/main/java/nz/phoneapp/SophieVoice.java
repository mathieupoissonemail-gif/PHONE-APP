package nz.phoneapp;
import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.Locale;
interface SophieVoice { void speak(String text, boolean interrupt); void close(); }
final class AndroidSophieVoice implements SophieVoice {
 private TextToSpeech tts;
 private boolean ready, closed;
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
   ready=best!=null && tts.setVoice(best)==TextToSpeech.SUCCESS;
  });
 }
 private int score(Voice v){
  String name=v.getName().toLowerCase(Locale.ROOT);
  return (name.contains("female")?1000:0)+(v.getLocale().equals(Locale.getDefault())?100:0)+v.getQuality()/100;
 }
 public void speak(String text,boolean interrupt){
  if(!ready || closed || text==null || text.trim().isEmpty())return;
  int limit=TextToSpeech.getMaxSpeechInputLength();
  for(int start=0;start<text.length();){
   int end=Math.min(text.length(),start+limit);
   if(end<text.length()){int space=text.lastIndexOf(' ',end);if(space>start)end=space;}
   tts.speak(text.substring(start,end),interrupt&&start==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,"sophie-"+System.nanoTime());
   start=end;
  }
 }
 public void close(){closed=true;ready=false;if(tts!=null){tts.stop();tts.shutdown();}}
}
