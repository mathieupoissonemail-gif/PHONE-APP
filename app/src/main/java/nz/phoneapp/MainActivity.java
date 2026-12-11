package nz.phoneapp;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

// Step 1.1: Minimal screen. No AI or network activity yet.
public class MainActivity extends Activity {
 private Brain brain;
 private static final int ICE_BLUE=0xFF9DDEFF;
 private void applyAccents(android.view.View view){
  if(view instanceof Button){Button b=(Button)view;b.setTextColor(ICE_BLUE);b.setAllCaps(false);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{b.isSelected()?0xFF23495D:0xFF14232D,0xFF071018});bg.setCornerRadius(12*getResources().getDisplayMetrics().density);bg.setStroke(1,b.isSelected()?ICE_BLUE:0xFF203442);b.setBackground(bg);}
  if(view instanceof TextView && !(view instanceof Button) && !(view instanceof android.widget.EditText)){TextView t=(TextView)view;if(t.getCurrentTextColor()!=ICE_BLUE)t.setTextColor(0xFFE1EAF0);}
  if(view instanceof android.widget.EditText){android.widget.EditText e=(android.widget.EditText)view;e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ICE_BLUE));e.setHintTextColor(0xFF8CA7B5);}
  if(view instanceof android.widget.ProgressBar)((android.widget.ProgressBar)view).setProgressTintList(android.content.res.ColorStateList.valueOf(ICE_BLUE));
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)applyAccents(group.getChildAt(i));}
 }
 private String pendingDiagnosticExport;
 private void exportDiagnostics(){if(brain==null)return;pendingDiagnosticExport="Sophie diagnostics\n"+brain.metrics.toString();android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(android.content.Intent.EXTRA_TITLE,"sophie-diagnostics.txt");startActivityForResult(i,604);}
 private void saveDiagnostics(android.content.Intent data){if(data==null||data.getData()==null||pendingDiagnosticExport==null)return;try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new java.io.IOException("Cannot open destination");out.write(pendingDiagnosticExport.getBytes(java.nio.charset.StandardCharsets.UTF_8));android.widget.Toast.makeText(this,"Diagnostics exported",android.widget.Toast.LENGTH_SHORT).show();}catch(Exception e){if(brain!=null)brain.metric("Export error: "+e.getClass().getSimpleName());android.widget.Toast.makeText(this,"Export failed",android.widget.Toast.LENGTH_SHORT).show();}finally{pendingDiagnosticExport=null;}}
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==602&&brain!=null){if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)brain.listen();else brain.status.setText("Microphone permission denied");}}
 @Override protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request==604){if(result==RESULT_OK)saveDiagnostics(data);pendingDiagnosticExport=null;return;}if(request==601 && result==RESULT_OK && brain!=null)brain.selected(data);if(request==603 && result==RESULT_OK && brain!=null)brain.importSpeech(data);}

 @Override public void onCreate(Bundle savedState) {
  setTheme(android.R.style.Theme_Material_NoActionBar);
  super.onCreate(savedState);
  getWindow().setStatusBarColor(android.graphics.Color.BLACK);
  getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
  getWindow().getDecorView().setSystemUiVisibility(0);
  LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(android.graphics.Color.BLACK);
  LinearLayout tabs = new LinearLayout(this); root.addView(tabs);
  android.widget.FrameLayout pages = new android.widget.FrameLayout(this); root.addView(pages,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout screen = new LinearLayout(this);
  LinearLayout home = new LinearLayout(this); home.setOrientation(1);
  LinearLayout logs = new LinearLayout(this); logs.setOrientation(1);
  LinearLayout history = new LinearLayout(this); history.setOrientation(1);
  android.widget.ScrollView settingsScroll=new android.widget.ScrollView(this); settingsScroll.addView(screen);
  android.widget.ScrollView logScroll=new android.widget.ScrollView(this); logScroll.addView(logs);
  android.widget.ScrollView historyScroll=new android.widget.ScrollView(this); historyScroll.addView(history);
  LinearLayout diagnostics=new LinearLayout(this); diagnostics.setOrientation(1);
  int dp=(int)(16*getResources().getDisplayMetrics().density); diagnostics.setPadding(dp,dp,dp,dp);
  TextView diagnosticTitle=new TextView(this); diagnosticTitle.setText("Diagnostics"); diagnosticTitle.setTextSize(24); diagnostics.addView(diagnosticTitle);
  Button speedTest=new Button(this);speedTest.setText("Run AI speed test");diagnostics.addView(speedTest);
  Button exportLogs=new Button(this);exportLogs.setText("Export diagnostic logs");diagnostics.addView(exportLogs);exportLogs.setOnClickListener(v->exportDiagnostics());speedTest.setOnClickListener(v->{if(brain!=null)brain.speedTest(speedTest);});
  TextView diagnosticStatus=new TextView(this); diagnosticStatus.setText("Performance measurements are not connected yet."); diagnostics.addView(diagnosticStatus);
  android.widget.ScrollView diagnosticScroll=new android.widget.ScrollView(this); diagnosticScroll.addView(diagnostics);
  android.view.View[] views={home,settingsScroll,logScroll,historyScroll,diagnosticScroll};
  String[] names={"Home","Sophie","Logs","History","Diagnostics"};
  String[] glyphs={"⌂","⚙","≡","◷","⌁"};
  for(int i=0;i<views.length;i++){final int index=i; Button tab=new Button(this);tab.setText(glyphs[i]);tab.setContentDescription(names[i]);tab.setTooltipText(names[i]);tab.setAllCaps(false);tab.setTextSize(19);tab.setMinWidth(0);tab.setMinimumWidth(0);tab.setPadding(0,0,0,0);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.setMargins(3,3,3,3);tabs.addView(tab,tp);pages.addView(views[i],new android.widget.FrameLayout.LayoutParams(-1,-1));views[i].setVisibility(i==0?android.view.View.VISIBLE:android.view.View.GONE);tab.setSelected(i==0);tab.setOnClickListener(v->{for(int j=0;j<views.length;j++){views[j].setVisibility(j==index?android.view.View.VISIBLE:android.view.View.GONE);tabs.getChildAt(j).setSelected(j==index);}applyAccents(tabs);if(index==2&&brain!=null)brain.refreshHistory();});}

  screen.setOrientation(LinearLayout.VERTICAL);
  int inset=(int)(16*getResources().getDisplayMetrics().density);
  logs.setPadding(inset,inset,inset,inset);history.setPadding(inset,inset,inset,inset);
  int padding = (int)(24 * getResources().getDisplayMetrics().density);
  screen.setPadding(padding, padding, padding, padding);
  TextView title = new TextView(this);
  title.setText("Sophie settings");
  title.setTextSize(28);
  screen.addView(title);
  TextView version = new TextView(this);
  try { version.setText("Installed version: " + getPackageManager().getPackageInfo(getPackageName(), 0).versionName); }
  catch (android.content.pm.PackageManager.NameNotFoundException e) { version.setText("Version unavailable"); }
  screen.addView(version);
  TextView status = new TextView(this);
  status.setText("Ready to check for updates.");
  screen.addView(status);
  android.widget.ProgressBar progress = new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  progress.setMax(100);
  progress.setVisibility(android.view.View.GONE);
  screen.addView(progress);
  try {
   int current=getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
   int previous=getPreferences(MODE_PRIVATE).getInt("seenVersion",0);
   if(previous>0 && current>previous)status.setText("Update installed successfully.");
   getPreferences(MODE_PRIVATE).edit().putInt("seenVersion",current).apply();
  }catch(Exception ignored){}
  Button update = new Button(this);
  update.setText("Check for updates");
  update.setOnClickListener(v -> {
   if (!getPackageManager().canRequestPackageInstalls()) {
    status.setText("Allow installs from this app, then tap Check for updates again.");
    startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + getPackageName())));
    return;
   }
   update.setEnabled(false);
   status.setText("Checking GitHub...");
   progress.setVisibility(android.view.View.VISIBLE);progress.setIndeterminate(true);
   new Thread(() -> {
    try {
     java.net.HttpURLConnection c = (java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/mathieupoissonemail-gif/PHONE-APP/releases/latest").openConnection();
     c.setConnectTimeout(15000); c.setReadTimeout(15000);
     c.setRequestProperty("Accept", "application/vnd.github+json");
     String json;
     try (java.io.InputStream in = c.getInputStream(); java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
      byte[] b = new byte[8192]; int n; while ((n=in.read(b))!=-1) out.write(b,0,n);
      json=out.toString("UTF-8");
     } finally { c.disconnect(); }
     org.json.JSONObject release = new org.json.JSONObject(json);
     int next = Integer.parseInt(release.getString("tag_name").replace("build-", ""));
     int current = getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
     if (next <= current) { runOnUiThread(() -> {status.setText("Already up to date."); progress.setVisibility(android.view.View.GONE); update.setEnabled(true);}); return; }
     org.json.JSONArray assets = release.getJSONArray("assets");
     String url = null;
     for(int i=0;i<assets.length();i++){org.json.JSONObject a=assets.getJSONObject(i);if(a.getString("name").equals("phone-app.apk")) url=a.getString("browser_download_url");}
     if(url==null || !url.startsWith("https://github.com/mathieupoissonemail-gif/PHONE-APP/releases/download/")) throw new java.io.IOException("Update asset unavailable");
     runOnUiThread(() -> status.setText("Downloading update..."));
     java.io.File apk = new java.io.File(getCacheDir(),"update.apk");
     java.net.HttpURLConnection d=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
     d.setConnectTimeout(15000);d.setReadTimeout(30000);
     try(java.io.InputStream in=d.getInputStream();java.io.FileOutputStream out=new java.io.FileOutputStream(apk)){byte[] b=new byte[8192];int n;long total=0;int last=-1;long size=d.getContentLengthLong();while((n=in.read(b))!=-1){total+=n;if(total>200L*1024*1024)throw new java.io.IOException("Update too large");out.write(b,0,n);if(size>0){int percent=(int)Math.min(100,total*100/size);if(percent!=last){last=percent;runOnUiThread(()->{progress.setIndeterminate(false);progress.setProgress(percent);status.setText("Downloading update: "+percent+"%");});}}}}finally{d.disconnect();}
     runOnUiThread(()->{progress.setIndeterminate(true);status.setText("Verifying signed update...");});
     android.content.pm.PackageInfo candidate=getPackageManager().getPackageArchiveInfo(apk.getPath(),android.content.pm.PackageManager.GET_SIGNATURES);
     android.content.pm.PackageInfo installed=getPackageManager().getPackageInfo(getPackageName(),android.content.pm.PackageManager.GET_SIGNATURES);
     if(candidate==null || !getPackageName().equals(candidate.packageName) || candidate.versionCode!=next || !java.util.Arrays.equals(candidate.signatures,installed.signatures))throw new java.io.IOException("Update identity or signature mismatch");
     android.content.pm.PackageInstaller installer=getPackageManager().getPackageInstaller();
     android.content.pm.PackageInstaller.SessionParams params=new android.content.pm.PackageInstaller.SessionParams(android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL);
     params.setAppPackageName(getPackageName());
     int sessionId=installer.createSession(params);
     try(android.content.pm.PackageInstaller.Session session=installer.openSession(sessionId)){
      try(java.io.InputStream in=new java.io.FileInputStream(apk);java.io.OutputStream out=session.openWrite("base.apk",0,apk.length())){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);session.fsync(out);}
      android.content.Intent callback=new android.content.Intent(this,InstallReceiver.class);
      android.app.PendingIntent pending=android.app.PendingIntent.getBroadcast(this,sessionId,callback,android.app.PendingIntent.FLAG_UPDATE_CURRENT|android.app.PendingIntent.FLAG_MUTABLE);
      session.commit(pending.getIntentSender());
     }catch(Exception e){installer.abandonSession(sessionId);throw e;}
     runOnUiThread(() -> {status.setText("Confirm installation, then tap Open or reopen Phone App.");progress.setVisibility(android.view.View.GONE);update.setEnabled(true);});
    }catch(Exception e){runOnUiThread(() -> {status.setText("Update failed: "+e.getMessage());progress.setVisibility(android.view.View.GONE);update.setEnabled(true);});}
   }).start();
  });
  screen.addView(update);
  WaveformView waveform=new WaveformView(this);
  TextView brand=new TextView(this);brand.setText("S O P H I E");brand.setTextSize(30);brand.setGravity(android.view.Gravity.CENTER);brand.setTextColor(ICE_BLUE);brand.setTypeface(android.graphics.Typeface.create("sans-serif-light",0));home.addView(brand);
  TextView tagline=new TextView(this);tagline.setText("HILUX SURF CO-PILOT");tagline.setTextColor(ICE_BLUE);tagline.setGravity(android.view.Gravity.CENTER);tagline.setLetterSpacing(.15f);home.addView(tagline);
  android.webkit.WebView artwork=new android.webkit.WebView(this);artwork.setBackgroundColor(0xFF000000);artwork.getSettings().setJavaScriptEnabled(false);artwork.getSettings().setAllowContentAccess(false);artwork.loadDataWithBaseURL("file:///android_asset/","<html><body style=\"margin:0;background:black\"><img src=\"sophie-banner.svg\" style=\"width:100%;height:100%;object-fit:contain\"></body></html>","text/html","UTF-8",null);home.addView(artwork,new LinearLayout.LayoutParams(-1,(int)(160*getResources().getDisplayMetrics().density)));
  TextView brand=new TextView(this);brand.setText("S O P H I E");brand.setTextSize(32);brand.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));brand.setGravity(android.view.Gravity.CENTER);brand.setTextColor(ICE_BLUE);brand.setShadowLayer(12,0,0,0xFF168FC0);home.addView(brand);
  TextView tagline=new TextView(this);tagline.setText("HILUX SURF CO-PILOT");tagline.setTextColor(ICE_BLUE);tagline.setGravity(android.view.Gravity.CENTER);tagline.setLetterSpacing(.12f);home.addView(tagline);
  LinearLayout information=new LinearLayout(this);information.setOrientation(1);information.setPadding(inset,inset,inset,inset);
  LinearLayout conversation=new LinearLayout(this);conversation.setOrientation(1);conversation.setPadding(inset,inset,inset,inset);
  android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();border.setColor(0xFF101820);border.setCornerRadius(inset);border.setStroke((int)(2*getResources().getDisplayMetrics().density),0xFFB06CFF);conversation.setBackground(border);conversation.setElevation(8*getResources().getDisplayMetrics().density);
  android.view.View chat=new ChatGlyph(this);chat.setContentDescription("Open conversation");
  LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(inset*3,inset*3);cp.setMargins(0,4,inset,4);cp.gravity=android.view.Gravity.END;home.addView(chat,cp);
  LinearLayout header=new LinearLayout(this);TextView label=new TextView(this);label.setText("Conversation");label.setTextColor(ICE_BLUE);header.addView(label,new LinearLayout.LayoutParams(0,-2,1));Button close=new Button(this);close.setText("×");close.setContentDescription("Close conversation");header.addView(close);conversation.addView(header);
  android.widget.ScrollView scroll=new android.widget.ScrollView(this);scroll.addView(information);conversation.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout.LayoutParams overlayParams=new LinearLayout.LayoutParams(-1,0,2f);overlayParams.setMargins(inset,4,inset,4);home.addView(conversation,overlayParams);conversation.setVisibility(android.view.View.GONE);
  home.addView(waveform,new LinearLayout.LayoutParams(-1,0,2f));
  brain=new Brain(this,screen,information,logs);
  TextView transcript=new TextView(this);information.addView(transcript,0);brain.chatTranscript=transcript;transcript.setText(brain.memory.history());brain.userCaption.setTextColor(ICE_BLUE);brain.answer.setTextColor(0xFFE2B4FF);brain.status.setVisibility(android.view.View.GONE);android.text.TextWatcher autoScroll=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){scroll.post(()->scroll.fullScroll(android.view.View.FOCUS_DOWN));}public void afterTextChanged(android.text.Editable e){}};transcript.addTextChangedListener(autoScroll);brain.userCaption.addTextChangedListener(autoScroll);brain.answer.addTextChangedListener(autoScroll);
  LinearLayout composer=new LinearLayout(this);composer.addView(brain.question,new LinearLayout.LayoutParams(0,-2,1));brain.send.setText("➤");brain.send.setContentDescription("Send message");composer.addView(brain.send);conversation.addView(composer);
  chat.setOnClickListener(v->{conversation.setVisibility(android.view.View.VISIBLE);chat.setVisibility(android.view.View.GONE);});close.setOnClickListener(v->{conversation.setVisibility(android.view.View.GONE);chat.setVisibility(android.view.View.VISIBLE);((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(brain.question.getWindowToken(),0);});
  waveform.state=()->brain.waveformState();waveform.audio=()->brain.voice.amplitude();waveform.setOnClickListener(v->brain.toggleListening());waveform.setContentDescription("Toggle Sophie microphone");
  brain.diagnosticView=diagnosticStatus; diagnosticStatus.setText("No measurements yet. Ask Sophie a question.");
  DevelopmentHistory.populate(this,history);
  title.setTextColor(ICE_BLUE); diagnosticTitle.setTextColor(ICE_BLUE);
  applyAccents(root);brain.userCaption.setTextColor(ICE_BLUE);brain.answer.setTextColor(0xFFE2B4FF);
  setContentView(root);
 }
 @Override protected void onDestroy(){if(brain!=null)brain.close();super.onDestroy();}
 private static final class ChatGlyph extends android.view.View {final android.graphics.Paint p=new android.graphics.Paint(3);ChatGlyph(android.content.Context c){super(c);setLayerType(LAYER_TYPE_SOFTWARE,null);}protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight();p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2*getResources().getDisplayMetrics().density);p.setColor(0xFFB06CFF);p.setShadowLayer(8,0,0,0xFFB06CFF);c.drawRoundRect(4,4,w-4,h-4,14,14,p);p.clearShadowLayer();p.setColor(ICE_BLUE);android.graphics.Path bubble=new android.graphics.Path();bubble.moveTo(w*.24f,h*.26f);bubble.lineTo(w*.76f,h*.26f);bubble.lineTo(w*.76f,h*.64f);bubble.lineTo(w*.43f,h*.64f);bubble.lineTo(w*.28f,h*.77f);bubble.lineTo(w*.28f,h*.64f);bubble.lineTo(w*.24f,h*.64f);bubble.close();c.drawPath(bubble,p);p.setStyle(android.graphics.Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(w*(.37f+i*.13f),h*.45f,w*.025f,p);}}
 private static final class ChatBubble extends android.view.View { private final android.graphics.Paint p=new android.graphics.Paint(3); ChatBubble(android.content.Context c){super(c);setLayerType(LAYER_TYPE_SOFTWARE,null);} protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight(),d=getResources().getDisplayMetrics().density;p.setColor(0xFF101820);p.setStyle(android.graphics.Paint.Style.FILL);c.drawRoundRect(5*d,5*d,w-5*d,h-5*d,12*d,12*d,p);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2*d);p.setColor(0xFFB06CFF);p.setShadowLayer(5*d,0,0,0xFFB06CFF);c.drawRoundRect(5*d,5*d,w-5*d,h-5*d,12*d,12*d,p);p.clearShadowLayer();p.setColor(ICE_BLUE);c.drawRoundRect(w*.23f,h*.25f,w*.77f,h*.65f,5*d,5*d,p);c.drawLine(w*.35f,h*.65f,w*.35f,h*.77f,p);c.drawLine(w*.35f,h*.77f,w*.48f,h*.65f,p);p.setStyle(android.graphics.Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(w*(.35f+i*.15f),h*.45f,1.6f*d,p);}}
 private static final class WaveformView extends android.view.View {
  java.util.function.IntSupplier state=()->0; java.util.function.DoubleSupplier audio=()->0;
  private final android.graphics.Paint paint=new android.graphics.Paint(3);
  private final android.graphics.Path wave=new android.graphics.Path();
  WaveformView(android.content.Context context){super(context);setLayerType(LAYER_TYPE_SOFTWARE,null);setContentDescription("Animated Sophie waveform");}
  @Override protected void onDraw(android.graphics.Canvas canvas){
   super.onDraw(canvas);
   float w=getWidth(),h=getHeight(),mid=h/2f;
   if(w<=0||h<=0)return;
   int mode=state.getAsInt();float density=getResources().getDisplayMetrics().density;
   if(mode!=3){int color=mode==1?0xFF30E887:ICE_BLUE;float radius=32*density;paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(mode==1?0xFF103B2A:0xFF101D29);canvas.drawCircle(w/2,mid,radius,paint);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setColor(mode==1?0x3030E887:0x309DDEFF);paint.setStrokeWidth(10*density);canvas.drawCircle(w/2,mid,radius,paint);paint.setStrokeWidth(2*density);paint.setColor(color);paint.setShadowLayer(12*density,0,0,color);canvas.drawCircle(w/2,mid,radius,paint);paint.clearShadowLayer();canvas.drawRoundRect(w/2-5*density,mid-15*density,w/2+5*density,mid+3*density,5*density,5*density,paint);canvas.drawArc(w/2-11*density,mid-8*density,w/2+11*density,mid+12*density,0,180,false,paint);canvas.drawLine(w/2,mid+12*density,w/2,mid+18*density,paint);canvas.drawLine(w/2-7*density,mid+18*density,w/2+7*density,mid+18*density,paint);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setTextAlign(android.graphics.Paint.Align.CENTER);paint.setTextSize(13*density);canvas.drawText(mode==1?"LISTENING":mode==2?"THINKING":"TAP TO TALK",w/2,mid+55*density,paint);if(isShown())postInvalidateDelayed(100);return;}
   float amplitude=mode==3?(float)Math.max(.08,audio.getAsDouble()):mode==1?.65f:mode==2?.18f:0f;
   double t=android.os.SystemClock.uptimeMillis()/(mode==2?1100.0:650.0);
   wave.reset();
   for(int i=0;i<=120;i++){float u=i/120f;float x=w*(0.08f+0.84f*u);double envelope=Math.pow(Math.sin(Math.PI*u),2);float y=mid+(float)(Math.min(h*.34,w*.22)*amplitude*envelope*(Math.sin(u*35-t)+.35*Math.sin(u*63+t*1.4)));if(i==0)wave.moveTo(x,y);else wave.lineTo(x,y);}
   paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
   float d=getResources().getDisplayMetrics().density;
   paint.setColor(mode==3?0x20B06CFF:0x183CBFFF);paint.setStrokeWidth(13*d);canvas.drawPath(wave,paint);
   paint.setColor(mode==3?0x60B06CFF:0x503CBFFF);paint.setStrokeWidth(6*d);canvas.drawPath(wave,paint);
   paint.setColor(mode==3?0xFFB06CFF:ICE_BLUE);paint.setStrokeWidth(2.5f*d);paint.setShadowLayer(9*d,0,0,0xFFB06CFF);canvas.drawPath(wave,paint);paint.clearShadowLayer();
   paint.setStyle(android.graphics.Paint.Style.FILL);paint.setTextAlign(android.graphics.Paint.Align.CENTER);paint.setTextSize(13*d);paint.setColor(mode==3?0xFFB06CFF:ICE_BLUE);canvas.drawText(mode==3?"SPEAKING":mode==2?"THINKING":mode==1?"LISTENING":"READY",w/2,h*.85f,paint);
   if(isShown())postInvalidateDelayed(33);
  }
  @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);if(visibility==VISIBLE)invalidate();}
  @Override protected void onVisibilityChanged(android.view.View changed,int visibility){super.onVisibilityChanged(changed,visibility);if(visibility==VISIBLE)invalidate();}
 }
 public static class InstallReceiver extends android.content.BroadcastReceiver {
  @Override public void onReceive(android.content.Context context,android.content.Intent intent){
   int status=intent.getIntExtra(android.content.pm.PackageInstaller.EXTRA_STATUS,-999);
   if(status==android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION){
    android.content.Intent confirm=intent.getParcelableExtra(android.content.Intent.EXTRA_INTENT);
    if(confirm!=null){confirm.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);context.startActivity(confirm);}
   }else if(status!=android.content.pm.PackageInstaller.STATUS_SUCCESS){
    android.widget.Toast.makeText(context,"Installation not completed",android.widget.Toast.LENGTH_LONG).show();
   }
  }
 }
}
