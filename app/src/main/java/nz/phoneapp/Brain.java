package nz.phoneapp;
import android.app.Activity;
import android.content.Intent;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class Brain {
 interface ChunkCallback { void onChunk(byte[] chunk); boolean cancelled(); void timing(String phase,long ms); }
 static native byte[] generate(String path,byte[] question,ChunkCallback callback);
 static final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
 final Activity a; final TextView status,answer,userCaption; final Button pick,send,mic; final EditText question;
 final StringBuilder metrics=new StringBuilder();
 TextView diagnosticView;
 static long now(){return android.os.SystemClock.elapsedRealtime();}
 void metric(String message){android.util.Log.i("SophiePerf",message);a.runOnUiThread(()->{if(closed)return;metrics.append(message).append('\n');if(metrics.length()>16000)metrics.delete(0,metrics.length()-16000);if(diagnosticView!=null)diagnosticView.setText(metrics.toString());});}
 String path;
 volatile String groqKey="";
 String online(String q,String key,int current) throws Exception {
 java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://api.groq.com/openai/v1/chat/completions").openConnection();
 try{conn.setConnectTimeout(5000);conn.setReadTimeout(15000);conn.setRequestMethod("POST");conn.setDoOutput(true);conn.setInstanceFollowRedirects(false);conn.setRequestProperty("Authorization","Bearer "+key);conn.setRequestProperty("Content-Type","application/json");
 org.json.JSONArray messages=new org.json.JSONArray().put(new org.json.JSONObject().put("role","system").put("content","You are Sophie, a friendly AI assistant. Answer naturally and concisely. Never invent personal facts. The user is a separate person."));
 messages.put(new org.json.JSONObject().put("role","user").put("content",memory.prompt(q)));
 byte[] body=new org.json.JSONObject().put("model","openai/gpt-oss-120b").put("messages",messages).put("max_completion_tokens",512).toString().getBytes(StandardCharsets.UTF_8);
 try(OutputStream out=conn.getOutputStream()){out.write(body);}int code=conn.getResponseCode();if(code!=200)throw new IOException("Groq HTTP "+code);
 ByteArrayOutputStream data=new ByteArrayOutputStream();try(InputStream in=conn.getInputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(closed||turn!=current)throw new IOException("Cancelled");data.write(buf,0,n);if(data.size()>262144)throw new IOException("Response too large");}}
 String reply=new org.json.JSONObject(new String(data.toByteArray(),StandardCharsets.UTF_8)).getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","").trim();if(reply.isEmpty())throw new IOException("Empty online response");return reply;
 }finally{conn.disconnect();}
 }

 volatile int turn;
 volatile boolean closed;
 final SophieVoice voice;
 final TextView historyView; final ConversationMemory memory; final Button clearMemory;
 final VoskInput vosk; final Button importSpeech;
 void close(){closed=true;++previewId;previewHandler.removeCallbacksAndMessages(null);vosk.close();voice.close();}
 Brain(Activity a,LinearLayout screen,LinearLayout home,LinearLayout logs){
 this.a=a; memory=new ConversationMemory(a); vosk=new VoskInput(a); voice=new AndroidSophieVoice(a); path=a.getPreferences(0).getString("brainPath","");
 groqKey=a.getPreferences(0).getString("groqKey","");Button onlineSetup=new Button(a);onlineSetup.setText("Online brain (Groq)");screen.addView(onlineSetup);onlineSetup.setOnClickListener(v->{EditText key=new EditText(a);key.setSingleLine(true);key.setInputType(129);key.setHint(groqKey.isEmpty()?"Groq API key":"Enter replacement key");new android.app.AlertDialog.Builder(a).setTitle("Online brain").setMessage("When enabled, your messages and relevant saved memory are sent to Groq. Offline Qwen remains the fallback.").setView(key).setNegativeButton("Cancel",null).setNeutralButton("Disable",(d,w)->{groqKey="";a.getPreferences(0).edit().remove("groqKey").apply();}).setPositiveButton("Save",(d,w)->{String k=key.getText().toString().trim();if(!k.isEmpty()){groqKey=k;a.getPreferences(0).edit().putString("groqKey",k).apply();}}).show();});
 clearMemory=new Button(a);clearMemory.setText("Clear memory");screen.addView(clearMemory);
 pick=new Button(a);pick.setText("Brain");screen.addView(pick);
 status=new TextView(a);status.setText(path.isEmpty()?"Select Qwen GGUF":"Brain selected");home.addView(status);
 question=new EditText(a);question.setHint("Ask a question");question.setSingleLine(true);question.setMinHeight((int)(48*a.getResources().getDisplayMetrics().density));home.addView(question,new LinearLayout.LayoutParams(-1,-2));
 send=new Button(a);send.setText("Send");home.addView(send);
 mic=new Button(a);mic.setText("Talk to Sophie");home.addView(mic);mic.setOnClickListener(v->listen());
 importSpeech=new Button(a);importSpeech.setText(vosk.ready()?"English speech installed":"Import English speech ZIP");screen.addView(importSpeech);importSpeech.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);a.startActivityForResult(i,603);});
 userCaption=new TextView(a);userCaption.setText("You: ");home.addView(userCaption);
 answer=new TextView(a);answer.setText("Sophie: ");home.addView(answer); historyView=new TextView(a);logs.addView(historyView);refreshHistory();
 clearMemory.setOnClickListener(v->new android.app.AlertDialog.Builder(a).setMessage("Clear saved conversations?").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{memory.clear();answer.setText("");refreshHistory();}).show());
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);a.startActivityForResult(i,601);});
 send.setOnClickListener(v->{String q=question.getText().toString().trim();final String cached=q.equals(previewText)?previewReply:null;++previewId;previewText="";previewReply=null;if(q.isEmpty()||(path.isEmpty()&&groqKey.isEmpty())){status.setText("Select a brain and enter a question");return;}busy(true);final int current=++turn;final long submitted=now();metric("Turn "+current+": submitted; preview cache="+(cached!=null));userCaption.setText("You: "+q);question.setText("");answer.setText("Sophie: ");status.setText("Thinking…");voice.speak(acknowledgement(),true);if(listening){vosk.stop();listening=false;}monitorSpeech();worker.execute(()->{if(closed||turn!=current)return;try{final long started=now();metric("Turn "+current+": worker queue "+(started-submitted)+" ms");final long inference=now();metric("Native library ready in "+(inference-started)+" ms");final long[] first={0};final int[] chunks={0};ByteArrayOutputStream partial=new ByteArrayOutputStream(); int[] queued={0}; String direct=memory.directReply(q);String cloud=null;String key=groqKey;if(direct==null&&!key.isEmpty()){try{cloud=online(q,key,current);metric("Online brain response in "+(now()-inference)+" ms");}catch(Exception e){metric("Online brain unavailable; offline fallback");}}if(closed||turn!=current)return;if(direct==null&&cloud==null&&cached==null){if(path.isEmpty())throw new IOException("Online brain unavailable and no offline model installed");System.loadLibrary("phonebrain");}String reply=direct!=null?direct:cloud!=null?cloud:cached!=null?cached:new String(generate(path,memory.prompt(q).getBytes(StandardCharsets.UTF_8),new ChunkCallback(){public void timing(String phase,long ms){metric(phase+": "+ms+" ms");}public boolean cancelled(){return closed||turn!=current;} public void onChunk(byte[] chunk){chunks[0]++;if(first[0]==0){first[0]=now();metric("Turn "+current+": first token output "+(first[0]-inference)+" ms");}partial.write(chunk,0,chunk.length);String live=new String(partial.toByteArray(),StandardCharsets.UTF_8);if(live.endsWith("\uFFFD"))live=live.substring(0,live.length()-1);queueSpeech(live,queued,false,current);}}),StandardCharsets.UTF_8);if(closed||turn!=current){metric("Turn "+current+": cancelled");return;}long finished=now();metric("Turn "+current+": inference "+(finished-inference)+" ms; total to text "+(finished-submitted)+" ms; output chunks="+chunks[0]);if(chunks[0]>1&&finished>first[0])metric("Output chunks/sec: "+String.format(java.util.Locale.ROOT,"%.1f",(chunks[0]-1)*1000.0/(finished-first[0])));memory.add(q,reply);queueSpeech(reply,queued,true,current);a.runOnUiThread(()->{if(!closed&&turn==current){status.setText(voice.available()?"Ready":"Offline voice unavailable; text only");refreshHistory();busy(false);}});}catch(Throwable ex){metric("Inference error: "+ex.getClass().getSimpleName());a.runOnUiThread(()->{if(!closed&&turn==current){status.setText("Brain error: "+ex.getMessage());busy(false);}});}});});
 }
 void speedTest(Button button){
 if(path.isEmpty()){metric("Speed test: select a GGUF model first");return;}
 if(!send.isEnabled()||voice.isSpeaking()){metric("Speed test: wait until conversation is idle");return;}
 if(listening){vosk.stop();listening=false;}
 button.setEnabled(false);busy(true);final int current=++turn;final String modelPath=path;final long requested=now();
 metric("Speed test started: fixed offline prompt");
 worker.execute(()->{try{
 long started=now();System.loadLibrary("phonebrain");long inference=now();
 long[] first={0};int[] count={0};
 generate(modelPath,"Explain why the sky is blue in three short sentences.".getBytes(StandardCharsets.UTF_8),new ChunkCallback(){public void timing(String phase,long ms){metric(phase+": "+ms+" ms");}
 public boolean cancelled(){return closed||turn!=current;}
 public void onChunk(byte[] chunk){if(first[0]==0)first[0]=now();count[0]++;}
 });
 long end=now();
 if(closed||turn!=current){metric("Speed test cancelled");return;}
 metric("Speed test: queue "+(started-requested)+" ms; library "+(inference-started)+" ms; first output "+(first[0]==0?"unavailable":(first[0]-inference)+" ms")+"; total "+(end-requested)+" ms; chunks "+count[0]);
 if(count[0]>1&&end>first[0])metric("Speed test chunks/sec: "+String.format(java.util.Locale.ROOT,"%.1f",(count[0]-1)*1000.0/(end-first[0])));
 }catch(Throwable e){metric("Speed test error: "+e.getClass().getSimpleName());}
 finally{a.runOnUiThread(()->{if(!closed){button.setEnabled(true);if(turn==current)busy(false);}});}});
 }
 void refreshHistory(){historyView.setText(memory.history());}
 void queueSpeech(String live,int[] queued,boolean done,int current){
 while(queued[0]<live.length()){
 int start=queued[0],end=-1;
 for(int i=start;i<live.length();i++){
 char c=live.charAt(i);
 if(c=='\n'||((c=='.'||c=='!'||c=='?')&&i+1<live.length()&&Character.isWhitespace(live.charAt(i+1)))){end=i+1;break;}
 }
 if(end<0 && done)end=live.length();
 if(end<0&&live.length()>start&&".!?".indexOf(live.charAt(live.length()-1))>=0)end=live.length();
 int threshold=start==0?28:90;
 if(end<0 && live.length()-start>threshold){int space=live.lastIndexOf(' ',start+threshold);if(space>start)end=space+1;}
 if(end<0)return;
 String sentence=live.substring(start,end), visible=live.substring(0,end);
 queued[0]=end;
 final long speechQueued=now();
 if(start==0)metric("Turn "+current+": first speech segment queued");
 a.runOnUiThread(()->{if(!closed&&turn==current)voice.speak(sentence,false,()->a.runOnUiThread(()->{if(!closed&&turn==current){if(start==0)metric("Turn "+current+": first speech callback delay "+(now()-speechQueued)+" ms; voice available="+voice.available());answer.setText("Sophie: "+visible);}}));});
 }
 }
 volatile String previewText="", previewReply=null; volatile int previewId; final android.os.Handler previewHandler=new android.os.Handler(android.os.Looper.getMainLooper());
 void preview(String text){if(text!=null&&!text.trim().isEmpty())a.runOnUiThread(()->{if(!closed&&listening)userCaption.setText("You: "+text);});}

 private final String[] acknowledgements={"Let me think.","One moment.","Good question.","Give me a second.","Let me work that out.","Okay, let's see."};
 private int lastAck=-1;
 private String acknowledgement(){int i;do{i=java.util.concurrent.ThreadLocalRandom.current().nextInt(acknowledgements.length);}while(i==lastAck);lastAck=i;return acknowledgements[i];}
 boolean listening;
 int waveformState(){if(voice.isSpeaking())return 3;if(!send.isEnabled()&&status.getText().toString().toLowerCase(java.util.Locale.ROOT).contains("think"))return 2;if(listening)return 1;return 0;}
 void listen(){
 if(closed)return;if(listening){vosk.stop();listening=false;}
 if(!vosk.ready()){status.setText("Import English speech ZIP first");return;}
 if(a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){a.requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},602);return;}
 ++turn;voice.stop();final long listeningStart=now();metric("Microphone listening started");listening=true;busy(true);status.setText("Listening offline...");
 try{vosk.start((text,error)->{metric("Recognition completed in "+(now()-listeningStart)+" ms; error="+(error!=null));listening=false;busy(false);if(error!=null)status.setText(error);else if(text!=null&&!text.trim().isEmpty()){question.setText(text.trim());send.performClick();}else status.setText("No speech recognized");},()->{},this::preview);}
 catch(Exception | LinkageError e){vosk.stop();listening=false;busy(false);status.setText("Speech error: "+e.getMessage());}
 }
 void monitorSpeech(){
 if(closed||listening||!vosk.ready()||a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
 listening=true;
 final boolean[] interrupted={false};
 try{vosk.start((text,error)->{listening=false;if(closed)return;if(interrupted[0]){busy(false);if(error==null&&text!=null&&!text.trim().isEmpty()){question.setText(text.trim());send.performClick();}else status.setText("Ready");}else mic.setEnabled(true);},()->{if(!interrupted[0]&&!closed){interrupted[0]=true;++turn;voice.stop();status.setText("Listening offline...");}},this::preview);}
 catch(Exception|LinkageError e){vosk.stop();listening=false;mic.setEnabled(true);}
 }
 void importSpeech(Intent data){if(data==null||data.getData()==null)return;vosk.reset();busy(true);status.setText("Installing English speech...");
 worker.execute(()->{try{vosk.install(data.getData());a.runOnUiThread(()->{if(!closed){importSpeech.setText("English speech installed");status.setText("Offline speech ready");busy(false);}});}catch(Exception | LinkageError e){a.runOnUiThread(()->{if(!closed){status.setText("Speech import failed: "+e.getMessage());busy(false);}});}});}
 void busy(boolean b){pick.setEnabled(!b);send.setEnabled(!b);mic.setEnabled(true);importSpeech.setEnabled(!b);clearMemory.setEnabled(!b);}
 void selected(Intent data){if(data==null||data.getData()==null)return;busy(true);status.setText("Importing brain...");worker.execute(()->{File f=null;try{f=File.createTempFile("brain-",".gguf",a.getFilesDir());try(InputStream in=a.getContentResolver().openInputStream(data.getData());OutputStream out=new FileOutputStream(f)){byte[] magic=new byte[4];new DataInputStream(in).readFully(magic);if(!java.util.Arrays.equals(magic,new byte[]{71,71,85,70}))throw new IOException("Not a GGUF file");out.write(magic);byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}String next=f.getAbsolutePath();a.runOnUiThread(()->{String old=path;path=next;a.getPreferences(0).edit().putString("brainPath",path).apply();if(!old.isEmpty())new File(old).delete();status.setText("Brain selected");busy(false);});}catch(Exception ex){if(f!=null)f.delete();a.runOnUiThread(()->{status.setText("Import failed: "+ex.getMessage());busy(false);});}});}
}
