package nz.phoneapp;
import android.app.Activity;
import android.content.Intent;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class Brain {
 interface ChunkCallback { void onChunk(byte[] chunk); }
 static native byte[] generate(String path,byte[] question,ChunkCallback callback);
 static final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
 final Activity a; final TextView status,answer; final Button pick,send,mic; final EditText question;
 String path;
 volatile int turn;
 volatile boolean closed;
 final SophieVoice voice;
 void close(){closed=true;if(recognizer!=null){recognizer.destroy();recognizer=null;}voice.close();}
 Brain(Activity a,LinearLayout screen){
 this.a=a; voice=new AndroidSophieVoice(a); path=a.getPreferences(0).getString("brainPath","");
 pick=new Button(a);pick.setText("Brain");screen.addView(pick);
 status=new TextView(a);status.setText(path.isEmpty()?"Select Qwen GGUF":"Brain selected");screen.addView(status);
 question=new EditText(a);question.setHint("Ask a question");question.setSingleLine(true);screen.addView(question);
 send=new Button(a);send.setText("Send");screen.addView(send);
 mic=new Button(a);mic.setText("Talk to Sophie");screen.addView(mic);mic.setOnClickListener(v->listen());
 answer=new TextView(a);answer.setMaxLines(6);answer.setMovementMethod(new android.text.method.ScrollingMovementMethod());screen.addView(answer);
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);a.startActivityForResult(i,601);});
 send.setOnClickListener(v->{String q=question.getText().toString().trim();if(q.isEmpty()||path.isEmpty()){status.setText("Select a brain and enter a question");return;}busy(true);final int current=++turn;answer.setText("");status.setText("Sophie: Let me think.");voice.speak("Let me think.",true);worker.execute(()->{try{System.loadLibrary("phonebrain");ByteArrayOutputStream partial=new ByteArrayOutputStream(); int[] queued={0}; String reply=new String(generate(path,q.getBytes(StandardCharsets.UTF_8),chunk->{partial.write(chunk,0,chunk.length);String live=new String(partial.toByteArray(),StandardCharsets.UTF_8);if(live.endsWith("\uFFFD"))live=live.substring(0,live.length()-1);queueSpeech(live,queued,false,current);}),StandardCharsets.UTF_8);queueSpeech(reply,queued,true,current);a.runOnUiThread(()->{status.setText("Offline answer");busy(false);});}catch(Throwable ex){a.runOnUiThread(()->{status.setText("Brain error: "+ex.getMessage());busy(false);});}});});
 }
 void queueSpeech(String live,int[] queued,boolean done,int current){
 while(queued[0]<live.length()){
 int start=queued[0],end=-1;
 for(int i=start;i<live.length();i++){
 char c=live.charAt(i);
 if(c=='\n'||((c=='.'||c=='!'||c=='?')&&i+1<live.length()&&Character.isWhitespace(live.charAt(i+1)))){end=i+1;break;}
 }
 if(end<0 && done)end=live.length();
 if(end<0 && live.length()-start>240){int space=live.lastIndexOf(' ',start+240);if(space>start)end=space+1;}
 if(end<0)return;
 String sentence=live.substring(start,end), visible=live.substring(0,end);
 queued[0]=end;
 a.runOnUiThread(()->{if(!closed&&turn==current)voice.speak(sentence,false,()->a.runOnUiThread(()->{if(!closed&&turn==current&&answer.length()<=visible.length())answer.setText(visible);}));});
 }
 }
 android.speech.SpeechRecognizer recognizer;
 boolean listening;
 void listen(){
 if(closed||listening)return;
 if(android.os.Build.VERSION.SDK_INT<31||!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(a)){status.setText("Offline speech unavailable on this device; install an on-device speech service.");return;}
 if(a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){a.requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},602);return;}
 try{
 if(recognizer!=null)recognizer.destroy();
 recognizer=android.speech.SpeechRecognizer.createOnDeviceSpeechRecognizer(a);
 recognizer.setRecognitionListener(new android.speech.RecognitionListener(){
 public void onReadyForSpeech(android.os.Bundle p){status.setText("Listening offline...");}
 public void onBeginningOfSpeech(){}
 public void onRmsChanged(float x){}
 public void onBufferReceived(byte[] x){}
 public void onEndOfSpeech(){status.setText("Recognizing speech...");}
 public void onError(int error){finishListening();status.setText("Offline recognition error "+error+". Check installed speech language.");}
 public void onResults(android.os.Bundle result){
 finishListening();
 java.util.ArrayList<String> words=result.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);
 if(words!=null&&!words.isEmpty()){question.setText(words.get(0));status.setText("Speech recognized");}else status.setText("No speech recognized");
 }
 public void onPartialResults(android.os.Bundle p){}
 public void onEvent(int e,android.os.Bundle p){}
 });
 android.content.Intent i=new android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
 i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
 i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,"en-US");
 i.putExtra(android.speech.RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
 listening=true;busy(true);status.setText("Starting offline microphone...");recognizer.startListening(i);
 }catch(Exception ex){finishListening();status.setText("Offline speech unavailable: "+ex.getMessage());}
 }
 void finishListening(){listening=false;busy(false);}
 void busy(boolean b){pick.setEnabled(!b);send.setEnabled(!b);mic.setEnabled(!b);}
 void selected(Intent data){if(data==null||data.getData()==null)return;busy(true);status.setText("Importing brain...");worker.execute(()->{File f=null;try{f=File.createTempFile("brain-",".gguf",a.getFilesDir());try(InputStream in=a.getContentResolver().openInputStream(data.getData());OutputStream out=new FileOutputStream(f)){byte[] magic=new byte[4];new DataInputStream(in).readFully(magic);if(!java.util.Arrays.equals(magic,new byte[]{71,71,85,70}))throw new IOException("Not a GGUF file");out.write(magic);byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}String next=f.getAbsolutePath();a.runOnUiThread(()->{String old=path;path=next;a.getPreferences(0).edit().putString("brainPath",path).apply();if(!old.isEmpty())new File(old).delete();status.setText("Brain selected");busy(false);});}catch(Exception ex){if(f!=null)f.delete();a.runOnUiThread(()->{status.setText("Import failed: "+ex.getMessage());busy(false);});}});}
}
