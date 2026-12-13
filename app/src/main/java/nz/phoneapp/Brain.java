package nz.phoneapp;
import android.app.Activity;
import android.content.Intent;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class Brain {
    interface ChunkCallback {
        void onChunk(byte[] chunk);
        boolean cancelled();
        void timing(String phase,long ms);
    }
    static native byte[] generate(String path,byte[] question,ChunkCallback callback);
    static final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
    final Activity a;
    final TextView status,answer,userCaption;
    final Button pick,send,mic,onlineSetup;
    final EditText question;
    final StringBuilder metrics=new StringBuilder();
    TextView diagnosticView;
    static long now(){
        return android.os.SystemClock.elapsedRealtime();
    }
    void metric(String message){
        android.util.Log.i("SophiePerf",message);
        a.runOnUiThread(()->{
            if(closed)return;metrics.append(message).append('\n');if(metrics.length()>16000)metrics.delete(0,metrics.length()-16000);if(diagnosticView!=null)diagnosticView.setText(metrics.toString());}
        );
    }
    String path;
    volatile String groqKey="";
    javax.crypto.SecretKey keyForStorage() throws Exception {
        java.security.KeyStore ks=java.security.KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        String alias="sophie_groq_key";
        if(!ks.containsAlias(alias)){
            javax.crypto.KeyGenerator gen=javax.crypto.KeyGenerator.getInstance("AES","AndroidKeyStore");
            gen.init(new android.security.keystore.KeyGenParameterSpec.Builder(alias,3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());
            gen.generateKey();
        }
        return (javax.crypto.SecretKey)ks.getKey(alias,null);
    }
    void saveGroq(String value) throws Exception {
        javax.crypto.Cipher cipher=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE,keyForStorage());
        String encoded=android.util.Base64.encodeToString(cipher.getIV(),2)+":"+android.util.Base64.encodeToString(cipher.doFinal(value.getBytes(StandardCharsets.UTF_8)),2);
        if(!a.getPreferences(0).edit().putString("groqEncrypted",encoded).remove("groqKey").commit())throw new IOException("Cannot save key");
        groqKey=value;
    }
    String loadGroq(){
        try{
            String encrypted=a.getPreferences(0).getString("groqEncrypted","");
            if(!encrypted.isEmpty()){
                String[] parts=encrypted.split(":");
                javax.crypto.Cipher cipher=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(javax.crypto.Cipher.DECRYPT_MODE,keyForStorage(),new javax.crypto.spec.GCMParameterSpec(128,android.util.Base64.decode(parts[0],2)));
                return new String(cipher.doFinal(android.util.Base64.decode(parts[1],2)),StandardCharsets.UTF_8);
            }
            String old=a.getPreferences(0).getString("groqKey","");
            if(!old.isEmpty())saveGroq(old);
            return old;
        }
        catch(Exception e){
            a.getPreferences(0).edit().remove("groqKey").apply();
            return "";
        }
    }
    volatile java.net.HttpURLConnection activeOnline;
    void cancelOnline(){
        java.net.HttpURLConnection connection=activeOnline;
        if(connection!=null)new Thread(connection::disconnect,"sophie-online-cancel").start();
    }
    String online(String q,String key,int current,int[] queued) throws Exception {
        java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://api.groq.com/openai/v1/chat/completions").openConnection();
        activeOnline=conn;
        try{
            if(closed||turn!=current)throw new IOException("Cancelled");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Authorization","Bearer "+key);
            conn.setRequestProperty("Content-Type","application/json");
            org.json.JSONArray messages=memory.onlineMessages(q);
            byte[] body=new org.json.JSONObject().put("model","openai/gpt-oss-120b").put("messages",messages).put("stream",true).put("max_completion_tokens",512).toString().getBytes(StandardCharsets.UTF_8);
            try(OutputStream out=conn.getOutputStream()){
                out.write(body);
            }
            int code=conn.getResponseCode();
            if(code!=200)throw new IOException("Groq HTTP "+code);
            StringBuilder data=new StringBuilder();
            boolean complete=false;
            try(BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream(),StandardCharsets.UTF_8))){
                String line;
                while((line=in.readLine())!=null){
                    if(closed||turn!=current)throw new IOException("Cancelled");
                    if(line.length()>262144)throw new IOException("Response event too large");
                    if(!line.startsWith("data:"))continue;
                    String event=line.substring(5).trim();
                    if("[DONE]".equals(event)){complete=true;break;}
                    org.json.JSONArray choices=new org.json.JSONObject(event).optJSONArray("choices");
                    if(choices==null||choices.length()==0)continue;
                    org.json.JSONObject delta=choices.getJSONObject(0).optJSONObject("delta");
                    if(delta==null)continue;
                    String chunk=delta.optString("content","");
                    if(chunk.isEmpty()||delta.isNull("content"))continue;
                    data.append(chunk);
                    if(data.length()>262144)throw new IOException("Response too large");
                    queueSpeech(data.toString(),queued,false,current);
                }
            }catch(Exception e){
                if(closed||turn!=current||data.length()==0)throw e;
                metric("Online stream interrupted; retaining partial response");
            }
            if(!complete&&data.length()==0)throw new IOException("Incomplete online response");
            String reply=data.toString();
            if(reply.trim().isEmpty())throw new IOException("Empty online response");
            return reply;
        }
        finally{
            if(activeOnline==conn)activeOnline=null;
            conn.disconnect();
        }
    }
    volatile int turn;
    volatile boolean closed;
    final SophieVoice voice;
    final TextView historyView;
    final ConversationMemory memory;
    final Button clearMemory;
    final VoskInput vosk;
    final Button importSpeech;
    void close(){
        closed=true;
        cancelOnline();
        ++previewId;
        previewHandler.removeCallbacksAndMessages(null);
        vosk.close();
        voice.close();
    }
    Brain(Activity a,LinearLayout screen,LinearLayout home,LinearLayout logs){
        this.a=a;
        memory=new ConversationMemory(a);
        vosk=new VoskInput(a);
        voice=new AlbaSophieVoice(a);
        path=a.getPreferences(0).getString("brainPath","");
        groqKey=loadGroq();
        onlineSetup=new Button(a);
        onlineSetup.setText("Online brain (Groq)");
        screen.addView(onlineSetup);
        onlineSetup.setOnClickListener(v->{
            EditText key=new EditText(a);key.setSingleLine(true);key.setInputType(129);key.setHint(groqKey.isEmpty()?"Groq API key":"Enter replacement key");new android.app.AlertDialog.Builder(a).setTitle("Online brain").setMessage("When enabled, your microphone audio, messages and relevant saved memory are sent to Groq. Offline Qwen remains the fallback.").setView(key).setNegativeButton("Cancel",null).setNeutralButton("Disable",(d,w)->{
                groqKey="";a.getPreferences(0).edit().remove("groqKey").remove("groqEncrypted").apply();}
            ).setPositiveButton("Save",(d,w)->{
                String k=key.getText().toString().trim();if(!k.isEmpty()){
                    try{
                        saveGroq(k);}
                    catch(Exception e){
                        Toast.makeText(a,"Could not securely save key",Toast.LENGTH_LONG).show();}
                }
            }
            ).show();}
        );
        clearMemory=new Button(a);
        clearMemory.setText("Clear memory");
        screen.addView(clearMemory);
        pick=new Button(a);
        pick.setText("Brain");
        screen.addView(pick);
        status=new TextView(a);
        status.setText(path.isEmpty()?"Select Qwen GGUF":"Brain selected");
        home.addView(status);
        question=new EditText(a);
        question.setHint("Ask a question");
        question.setSingleLine(true);
        question.setMinHeight((int)(48*a.getResources().getDisplayMetrics().density));
        send=new Button(a);
        send.setText("Send");
        mic=new Button(a);
        mic.setText("Talk to Sophie");
        mic.setOnClickListener(v->toggleListening());
        importSpeech=new Button(a);
        importSpeech.setText(vosk.ready()?"English speech installed":"Import English speech ZIP");
        screen.addView(importSpeech);
        wakeEnabled=a.getPreferences(0).getBoolean("wake_phrase_enabled",true);
        Switch wakeSwitch=new Switch(a);wakeSwitch.setText("Hello Sophie — offline wake phrase (app open)");wakeSwitch.setChecked(wakeEnabled);
        screen.addView(wakeSwitch);
        wakeSwitch.setOnCheckedChangeListener((button,enabled)->{
            wakeEnabled=enabled;a.getPreferences(0).edit().putBoolean("wake_phrase_enabled",enabled).apply();
            if(!enabled){previewHandler.removeCallbacks(wakeRetry);if(standby){++recognitionEpoch;vosk.stop();standby=false;status.setText("Ready");}}
            else if(a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
                a.requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},608);
            else startStandby();
        });
        importSpeech.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);a.startActivityForResult(i,603);}
        );
        userCaption=new TextView(a);
        userCaption.setText("You: ");
        home.addView(userCaption);
        answer=new TextView(a);
        answer.setText("Sophie: ");
        home.addView(answer);
        historyView=new TextView(a);
        logs.addView(historyView);
        refreshHistory();
        clearMemory.setOnClickListener(v->new android.app.AlertDialog.Builder(a).setMessage("Clear saved conversations?").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{
            memory.clear();answer.setText("");refreshHistory();}
        ).show());
        pick.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);a.startActivityForResult(i,601);}
        );
        send.setOnClickListener(v->{
            String q=question.getText().toString().trim();final String cached=q.equals(previewText)?previewReply:null;++previewId;previewText="";previewReply=null;if(q.isEmpty()||(path.isEmpty()&&groqKey.isEmpty())){
                status.setText("Select a brain and enter a question");return;}
            busy(true);final int current=++turn;final long submitted=now();metric("Turn "+current+": submitted; preview cache="+(cached!=null));userCaption.setText("You: "+q);question.setText("");answer.setText("Sophie: ");status.setText("Thinking…");cancelOnline();voice.stop();if(listening||standby){
                ++recognitionEpoch;vosk.stop();listening=false;standby=false;}
            monitorSpeech();worker.execute(()->{
                if(closed||turn!=current)return;try{
                    final long started=now();metric("Turn "+current+": worker queue "+(started-submitted)+" ms");final long inference=now();metric("Native library ready in "+(inference-started)+" ms");final long[] first={
                        0}
                    ;final int[] chunks={
                        0}
                    ;ByteArrayOutputStream partial=new ByteArrayOutputStream(); int[] queued={
                        0}
                    ; String direct=memory.directReply(q);String cloud=null;String key=groqKey;if(direct==null&&!key.isEmpty()){
                        try{
                            cloud=online(q,key,current,queued);VoiceTrace.mark("groq_response_received");metric("Online brain response in "+(now()-inference)+" ms");}
                        catch(Exception e){
                            metric("Online brain unavailable; offline fallback");}
                    }
                    if(closed||turn!=current)return;if(direct==null&&cloud==null&&cached==null){
                        if(path.isEmpty())throw new IOException("Online brain unavailable and no offline model installed");System.loadLibrary("phonebrain");}
                    String reply=direct!=null?direct:cloud!=null?cloud:cached!=null?cached:new String(generate(path,memory.prompt(q).getBytes(StandardCharsets.UTF_8),new ChunkCallback(){
                        public void timing(String phase,long ms){
                            metric(phase+": "+ms+" ms");}
                        public boolean cancelled(){
                            return closed||turn!=current;}
                        public void onChunk(byte[] chunk){
                            chunks[0]++;if(first[0]==0){
                                first[0]=now();metric("Turn "+current+": first token output "+(first[0]-inference)+" ms");}
                            partial.write(chunk,0,chunk.length);String live=new String(partial.toByteArray(),StandardCharsets.UTF_8);if(live.endsWith("\uFFFD"))live=live.substring(0,live.length()-1);queueSpeech(live,queued,false,current);}
                    }
                    ),StandardCharsets.UTF_8);if(closed||turn!=current){
                        metric("Turn "+current+": cancelled");return;}
                    long finished=now();metric("Turn "+current+": inference "+(finished-inference)+" ms; total to text "+(finished-submitted)+" ms; output chunks="+chunks[0]);if(chunks[0]>1&&finished>first[0])metric("Output chunks/sec: "+String.format(java.util.Locale.ROOT,"%.1f",(chunks[0]-1)*1000.0/(finished-first[0])));memory.add(q,reply);
                    queueSpeech(reply,queued,true,current);a.runOnUiThread(()->{
                        if(!closed&&turn==current){
                            status.setText(voice.available()?"Ready":"Offline voice unavailable; text only");refreshHistory();if(chatTranscript!=null)chatTranscript.setText(memory.history());busy(false);if(!handsFree)startStandby();}
                    }
                    );}
                catch(Throwable ex){
                    metric("Inference error: "+ex.getClass().getSimpleName());a.runOnUiThread(()->{
                        if(!closed&&turn==current){
                            status.setText("Brain error: "+ex.getMessage());busy(false);if(!handsFree)startStandby();}
                    }
                    );}
            }
            );}
        );
    }
    void speedTest(Button button){
        if(path.isEmpty()){
            metric("Speed test: select a GGUF model first");
            return;
        }
        if(!send.isEnabled()||voice.isSpeaking()){
            metric("Speed test: wait until conversation is idle");
            return;
        }
        beginMaintenance();
        button.setEnabled(false);
        busy(true);
        final int current=++turn;
        final String modelPath=path;
        final long requested=now();
        metric("Speed test started: fixed offline prompt");
        worker.execute(()->{
            try{
                long started=now();System.loadLibrary("phonebrain");long inference=now();
                long[] first={
                    0}
                ;int[] count={
                    0}
                ;
                generate(modelPath,"Explain why the sky is blue in three short sentences.".getBytes(StandardCharsets.UTF_8),new ChunkCallback(){
                    public void timing(String phase,long ms){
                        metric(phase+": "+ms+" ms");}
                    public boolean cancelled(){
                        return closed||turn!=current;}
                    public void onChunk(byte[] chunk){
                        if(first[0]==0)first[0]=now();count[0]++;}
                }
                );
                long end=now();
                if(closed||turn!=current){
                    metric("Speed test cancelled");return;}
                metric("Speed test: queue "+(started-requested)+" ms; library "+(inference-started)+" ms; first output "+(first[0]==0?"unavailable":(first[0]-inference)+" ms")+"; total "+(end-requested)+" ms; chunks "+count[0]);
                if(count[0]>1&&end>first[0])metric("Speed test chunks/sec: "+String.format(java.util.Locale.ROOT,"%.1f",(count[0]-1)*1000.0/(end-first[0])));
            }
            catch(Throwable e){
                metric("Speed test error: "+e.getClass().getSimpleName());}
            finally{
                a.runOnUiThread(()->{
                    if(!closed){
                        button.setEnabled(true);if(turn==current)busy(false);endMaintenance();}
                }
                );}
        }
        );
    }
    void refreshHistory(){
        historyView.setText(memory.history());
    }
    void queueSpeech(String live,int[] queued,boolean done,int current){
        while(queued[0]<live.length()){
            int start=queued[0],end=-1;
            int threshold=start==0?28:90;
            int limit=Math.min(live.length(),start+threshold+1);
            for(int i=start;i<limit;i++){
                char c=live.charAt(i);
                boolean boundary=i+1<live.length()&&Character.isWhitespace(live.charAt(i+1));
                if(c=='\n'||(boundary&&(".!?".indexOf(c)>=0|| (i-start>=16&&",;:".indexOf(c)>=0)))){
                    end=i+1;
                    break;
                }
            }
            if(end<0&&live.length()-start>threshold){
                int space=live.lastIndexOf(' ',start+threshold);
                if(space>start)end=space+1;
            }
            if(end<0&&done)end=live.length();
            if(end<0)return;
            String sentence=live.substring(start,end), visible=live.substring(0,end);
            queued[0]=end;
            if(start==0)metric("Turn "+current+": first speech segment queued");
            a.runOnUiThread(()->{
                if(!closed&&turn==current)voice.speakProgress(sentence,offset->a.runOnUiThread(()->{
                    if(!closed&&turn==current){
                        int upto=Math.min(visible.length(),start+Math.max(0,offset));String next="Sophie: "+visible.substring(0,upto);if(next.length()>answer.getText().length())answer.setText(next);}
                }
                ));}
            );
        }
    }
    volatile String previewText="", previewReply=null;
    volatile int previewId;
    final android.os.Handler previewHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    void preview(String text){
        if(text!=null&&!text.trim().isEmpty())a.runOnUiThread(()->{
            if(!closed&&listening)userCaption.setText("You: "+text);}
        );
    }
    private final String[] acknowledgements={
        "Let me think.","One moment.","Good question.","Give me a second.","Let me work that out.","Okay, let's see."}
    ;
    private int lastAck=-1;
    private String acknowledgement(){
        int i;
        do{
            i=java.util.concurrent.ThreadLocalRandom.current().nextInt(acknowledgements.length);
        }
        while(i==lastAck);
        lastAck=i;
        return acknowledgements[i];
    }
    boolean listening;
    boolean handsFree;
    private boolean foreground,wakeEnabled,standby,maintenance;
    private final Runnable wakeRetry=()->startStandby();
    static String normalizeCommand(String text){
        return text==null?"":text.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z ]"," ").trim().replaceAll(" +"," ");
    }
    static boolean isWakeCommand(String text){return normalizeCommand(text).equals("hello sophie");}
    static boolean isStopCommand(String text){return normalizeCommand(text).equals("stop listening");}
    void setForeground(boolean active){
        foreground=active;
        if(!active){
            ++recognitionEpoch;previewHandler.removeCallbacks(wakeRetry);previewHandler.removeCallbacks(resumeListening);
            if(listening||standby){vosk.stop();listening=false;standby=false;if(handsFree&&status.getText().toString().startsWith("Listening"))busy(false);}
        }else if(handsFree)monitorSpeech();else startStandby();
    }
    void stopConversation(){
        handsFree=false;++recognitionEpoch;++turn;cancelOnline();voice.stop();
        previewHandler.removeCallbacks(resumeListening);previewHandler.removeCallbacks(wakeRetry);
        vosk.stop();listening=false;standby=false;busy(false);status.setText("Ready");
        startStandby();
    }
    void beginMaintenance(){
        maintenance=true;++recognitionEpoch;previewHandler.removeCallbacks(wakeRetry);previewHandler.removeCallbacks(resumeListening);
        if(listening||standby)vosk.stop();listening=false;standby=false;
    }
    void endMaintenance(){maintenance=false;if(closed)return;if(handsFree)monitorSpeech();else startStandby();}
    void startStandby(){
        if(closed||maintenance||!foreground||!wakeEnabled||handsFree||standby||listening||!vosk.ready()||
            a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
        if(voice.isSpeaking()||!send.isEnabled()){previewHandler.removeCallbacks(wakeRetry);previewHandler.postDelayed(wakeRetry,500);return;}
        final int token=++recognitionEpoch;
        standby=true;status.setText("Standby — say Hello Sophie");
        try{
            vosk.cloudKey="";
            vosk.start((text,error)->{
                if(closed||!foreground||token!=recognitionEpoch||!standby)return;
                standby=false;
                if(isWakeCommand(text)){listen();return;}
                previewHandler.removeCallbacks(wakeRetry);
                previewHandler.postDelayed(wakeRetry,error==null||"No speech recognized".equals(error)?150:2500);
            },()->{},partial->{
                if(closed||!foreground||token!=recognitionEpoch||!standby||!isWakeCommand(partial))return;
                standby=false;++recognitionEpoch;vosk.stop();previewHandler.post(()->{if(!closed&&foreground&&!maintenance&&wakeEnabled)listen();});
            });
        }catch(Exception|LinkageError e){
            standby=false;vosk.stop();status.setText("Wake phrase retrying");previewHandler.removeCallbacks(wakeRetry);previewHandler.postDelayed(wakeRetry,2500);
        }
    }
    private int recognitionEpoch;
    android.widget.TextView chatTranscript;
    void toggleListening(){
        if(maintenance)return;
        if(voice.isSpeaking()||(!send.isEnabled()&&!listening)){
            listen();
            return;
        }
        if(handsFree)stopConversation();
        else listen();
    }
    void openChat(){
        android.widget.LinearLayout panel=new android.widget.LinearLayout(a);
        panel.setOrientation(1);
        int pad=(int)(16*a.getResources().getDisplayMetrics().density);
        panel.setPadding(pad,pad,pad,pad);
        android.widget.ScrollView scroll=new android.widget.ScrollView(a);
        chatTranscript=new TextView(a);
        chatTranscript.setText(memory.history());
        scroll.addView(chatTranscript);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        EditText entry=new EditText(a);
        entry.setHint("Type your message");
        panel.addView(entry);
        Button submit=new Button(a);
        submit.setText("Send");
        submit.setGravity(android.view.Gravity.CENTER);
        submit.setPadding(0,0,0,0);
        submit.setIncludeFontPadding(false);
        panel.addView(submit);
        submit.setOnClickListener(v->{
            if(!send.isEnabled())return;question.setText(entry.getText());entry.setText("");send.performClick();}
        );
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(a).setTitle("Chat with Sophie").setView(panel).setNegativeButton("Close",null).create();
        dialog.setOnDismissListener(d->chatTranscript=null);
        dialog.show();
        Button close=dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE);
        close.setGravity(android.view.Gravity.CENTER);
        close.setPadding(0,0,0,0);
        close.setIncludeFontPadding(false);
        dialog.getWindow().setLayout(-1,(int)(a.getResources().getDisplayMetrics().heightPixels*.75));
    }
    int waveformState(){
        if(voice.isSpeaking())return 3;
        if(!send.isEnabled()&&status.getText().toString().toLowerCase(java.util.Locale.ROOT).contains("think"))return 2;
        if(listening)return 1;
        return 0;
    }
    void listen(){
        if(closed||maintenance||!foreground)return;
        handsFree=true;
        previewHandler.removeCallbacks(wakeRetry);
        // Cancel the previous turn before microphone setup, even if permission/model is missing.
        ++turn;
        cancelOnline();
        voice.stop();
        previewHandler.removeCallbacks(resumeListening);
        busy(false);
        final int recognitionToken=++recognitionEpoch;
        if(listening||standby){
            vosk.stop();
            listening=false;standby=false;
        }
        if(!vosk.ready()){
            handsFree=false;
            status.setText("Import English speech ZIP first");
            return;
        }
        if(a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            status.setText("Microphone permission required");
            a.requestPermissions(new String[]{
                android.Manifest.permission.RECORD_AUDIO}
            ,602);
            return;
        }
        final long listeningStart=now();
        metric("Microphone listening started");
        listening=true;
        busy(true);
        status.setText(groqKey.isEmpty()?"Listening offline...":"Listening...");
        try{
            vosk.cloudKey=groqKey;
            vosk.start((text,error)->{
                if(closed||recognitionToken!=recognitionEpoch)return;metric("Recognition completed in "+(now()-listeningStart)+" ms; error="+(error!=null));listening=false;busy(false);if(isStopCommand(text)){stopConversation();return;}if(error!=null)status.setText(error);else if(text!=null&&!text.trim().isEmpty()){
                    question.setText(text.trim());send.performClick();}
                else status.setText("No speech recognized");if(handsFree&&!listening)monitorSpeech();}
            ,()->{
            }
            ,this::preview);
        }
        catch(Exception | LinkageError e){
            vosk.stop();
            listening=false;
            busy(false);
            status.setText("Speech error: "+e.getMessage());
        }
    }
    private final Runnable resumeListening=()->monitorSpeech();
    void monitorSpeech(){
        if(closed||maintenance||!foreground||!handsFree||listening||standby||!vosk.ready()||a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
        listening=true;
        final int recognitionToken=++recognitionEpoch;
        final boolean[] interrupted={
            false}
        ;
        try{
            vosk.cloudKey="";
            vosk.start((text,error)->{
                if(closed||!foreground||recognitionToken!=recognitionEpoch||!handsFree)return;listening=false;if(isStopCommand(text)){stopConversation();return;}if(interrupted[0]){
                    busy(false);if(error==null&&text!=null&&!text.trim().isEmpty()){
                        question.setText(text.trim());send.performClick();}
                    else {
                        status.setText("Ready");if(handsFree)monitorSpeech();}
                }
                else {
                    mic.setEnabled(true);if(handsFree)monitorSpeech();}
            }
            ,()->{
                if(!voice.isSpeaking()&&!interrupted[0]&&!closed&&handsFree&&recognitionToken==recognitionEpoch){
                    interrupted[0]=true;++turn;cancelOnline();voice.stop();status.setText(groqKey.isEmpty()?"Listening offline...":"Listening...");}
            }
            ,partial->{
                if(closed||!handsFree||recognitionToken!=recognitionEpoch)return;
                String heard=normalizeCommand(partial);
                if(voice.isSpeaking()&&!interrupted[0]){
                    String spoken=normalizeCommand(answer.getText().toString());
                    if(heard.isEmpty()||spoken.contains(heard))return;
                    if(!isStopCommand(heard)&&!isWakeCommand(heard)&&heard.split(" ").length<3)return;
                    interrupted[0]=true;++turn;cancelOnline();voice.stop();status.setText("Listening offline...");
                }
                if(interrupted[0])preview(partial);
            });
        }
        catch(Exception|LinkageError e){
            vosk.stop();
            listening=false;
            mic.setEnabled(true);
        }
    }
    void importSpeech(Intent data){
        if(data==null||data.getData()==null)return;
        beginMaintenance();handsFree=false;
        vosk.reset();
        busy(true);
        status.setText("Installing English speech...");
        worker.execute(()->{
            try{
                vosk.install(data.getData());a.runOnUiThread(()->{
                    if(!closed){
                        importSpeech.setText("English speech installed");status.setText("Offline speech ready");busy(false);endMaintenance();}
                }
                );}
            catch(Exception | LinkageError e){
                a.runOnUiThread(()->{
                    if(!closed){
                        status.setText("Speech import failed: "+e.getMessage());busy(false);endMaintenance();}
                }
                );}
        }
        );
    }
    void busy(boolean b){
        pick.setEnabled(!b);
        send.setEnabled(!b);
        mic.setEnabled(true);
        importSpeech.setEnabled(!b);
        clearMemory.setEnabled(!b);
    }
    void selected(Intent data){
        if(data==null||data.getData()==null)return;
        beginMaintenance();busy(true);
        status.setText("Importing brain...");
        worker.execute(()->{
            File f=null;try{
                f=File.createTempFile("brain-",".gguf",a.getFilesDir());try(InputStream in=a.getContentResolver().openInputStream(data.getData());OutputStream out=new FileOutputStream(f)){
                    byte[] magic=new byte[4];new DataInputStream(in).readFully(magic);if(!java.util.Arrays.equals(magic,new byte[]{
                        71,71,85,70}
                    ))throw new IOException("Not a GGUF file");out.write(magic);byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
                String next=f.getAbsolutePath();a.runOnUiThread(()->{
                    String old=path;path=next;a.getPreferences(0).edit().putString("brainPath",path).apply();if(!old.isEmpty())new File(old).delete();status.setText("Brain selected");busy(false);endMaintenance();}
                );}
            catch(Exception ex){
                if(f!=null)f.delete();a.runOnUiThread(()->{
                    status.setText("Import failed: "+ex.getMessage());busy(false);endMaintenance();}
                );}
        }
        );
    }
}
