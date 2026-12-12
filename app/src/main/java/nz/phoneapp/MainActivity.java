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
  if(themeFont!=null&&view instanceof TextView)((TextView)view).setTypeface(themeFont);
  if(view instanceof Button){Button b=(Button)view;b.setTextColor(themeAccent);b.setAllCaps(false);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{b.isSelected()?0xFF16466B:0xFF102B45,0xFF030A16});bg.setCornerRadius(12*getResources().getDisplayMetrics().density);bg.setStroke(b.isSelected()?3:1,b.isSelected()?0xFF55DFFF:0xFF3675A6);b.setShadowLayer(b.isSelected()?8:3,0,0,0xFF37BFFF);b.setBackground(bg);}
  if(view instanceof TextView && !(view instanceof Button) && !(view instanceof android.widget.EditText)){TextView t=(TextView)view;if(t.getCurrentTextColor()!=ICE_BLUE)t.setTextColor(themeText);}
  if(view instanceof android.widget.EditText){android.widget.EditText e=(android.widget.EditText)view;e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ICE_BLUE));e.setHintTextColor(0xFF8CA7B5);}
  if(view instanceof android.widget.ProgressBar)((android.widget.ProgressBar)view).setProgressTintList(android.content.res.ColorStateList.valueOf(ICE_BLUE));
  if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)applyAccents(group.getChildAt(i));}
 }
 private String pendingDiagnosticExport;
 private void exportDiagnostics(){if(brain==null)return;pendingDiagnosticExport="Sophie diagnostics\n"+brain.metrics.toString();android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(android.content.Intent.EXTRA_TITLE,"sophie-diagnostics.txt");startActivityForResult(i,604);}
 private void saveDiagnostics(android.content.Intent data){if(data==null||data.getData()==null||pendingDiagnosticExport==null)return;try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new java.io.IOException("Cannot open destination");out.write(pendingDiagnosticExport.getBytes(java.nio.charset.StandardCharsets.UTF_8));android.widget.Toast.makeText(this,"Diagnostics exported",android.widget.Toast.LENGTH_SHORT).show();}catch(Exception e){if(brain!=null)brain.metric("Export error: "+e.getClass().getSimpleName());android.widget.Toast.makeText(this,"Export failed",android.widget.Toast.LENGTH_SHORT).show();}finally{pendingDiagnosticExport=null;}}
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==602&&brain!=null){if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)brain.listen();else brain.status.setText("Microphone permission denied");}}
 private static final String[] WAVE_STYLES={"Neon bars","Smooth waveform","Neural pulse","Digital spectrum","Minimal waveform"};
 private int waveStyle=0; private WaveformView liveWave;
 private void selectWave(int style){waveStyle=style;getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().putInt("waveStyle",style).apply();if(liveWave!=null){liveWave.style=style;liveWave.invalidate();}}
 private void chooseWave(){new android.app.AlertDialog.Builder(this).setTitle("Voice waveform").setSingleChoiceItems(WAVE_STYLES,waveStyle,(dialog,which)->{selectWave(which);dialog.dismiss();}).setNegativeButton("Cancel",null).show();}
 private LinearLayout themeRoot,themeTabs;
 private void refreshThemeIcons(){if(themeTabs==null)return;String[] keys={"home","settings","chat","diagnostics","themes"};for(int i=0;i<themeTabs.getChildCount()&&i<keys.length;i++){android.view.View child=themeTabs.getChildAt(i);if(child instanceof NeonTab){NeonTab tab=(NeonTab)child;tab.art=null;java.io.File f=new ThemeStore(this).asset("icon."+keys[i]);if(f!=null)try{android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(f.getPath(),bounds);if(bounds.outWidth>0&&bounds.outHeight>0&&bounds.outWidth<=1024&&bounds.outHeight<=1024)tab.art=android.graphics.BitmapFactory.decodeFile(f.getPath());}catch(Exception ignored){}tab.invalidate();}}}
 private int themeAccent=ICE_BLUE,themeText=0xFFE1EAF0; private android.graphics.Typeface themeFont; private int themeMic=0;
 private void applyThemeVisuals(){refreshThemeIcons();try{org.json.JSONObject m=new ThemeStore(this).manifest();org.json.JSONObject v=m.optJSONObject("visuals");if(v==null)return;themeAccent=themeColor(v,"accent",ICE_BLUE);themeMic=Math.max(0,Math.min(3,v.optInt("microphone",0)));themeFont=null;java.io.File font=new ThemeStore(this).asset("font");if(font!=null)try{themeFont=android.graphics.Typeface.createFromFile(font);}catch(Exception ignored){}themeText=themeColor(v,"text",0xFFE1EAF0);if(themeRoot!=null){themeRoot.setBackgroundColor(themeColor(v,"background",0xFF071225));applyAccents(themeRoot);}if(v.has("waveform"))selectWave(Math.max(0,Math.min(4,v.optInt("waveform",0))));if(liveWave!=null){liveWave.accent=themeAccent;liveWave.micStyle=themeMic;liveWave.invalidate();}}catch(Exception ignored){}}
 private int themeColor(org.json.JSONObject v,String key,int fallback){try{return android.graphics.Color.parseColor(v.getString(key));}catch(Exception e){return fallback;}}
 private void recoverTheme(boolean reset){if(!importThemeButton.isEnabled()||!onlineThemeButton.isEnabled())return;new android.app.AlertDialog.Builder(this).setTitle(reset?"Restore original Sophie?":"Restore previous theme?").setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->{try{ThemeStore store=new ThemeStore(this);if(reset)store.reset();else store.rollback();getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().remove("waveStyle").apply();recreate();}catch(Exception e){themeStatusView.setText(e.getMessage());}}).show();}
 private android.media.MediaPlayer themeSound;
 private void playThemeSound(){if(!getSharedPreferences("theme_visuals",MODE_PRIVATE).getBoolean("sounds",false))return;java.io.File f=new ThemeStore(this).asset("sound.notification");if(f==null)return;try{if(themeSound!=null)themeSound.release();themeSound=new android.media.MediaPlayer();themeSound.setDataSource(f.getPath());themeSound.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build());themeSound.setOnPreparedListener(p->p.start());themeSound.setOnCompletionListener(p->{if(themeSound==p){themeSound=null;p.release();}});themeSound.prepareAsync();}catch(Exception ignored){if(themeSound!=null){themeSound.release();themeSound=null;}}}
 private void showThemeStartup(){java.io.File f=new ThemeStore(this).asset("startup");if(f==null)return;android.graphics.Bitmap b=android.graphics.BitmapFactory.decodeFile(f.getPath());if(b==null)return;android.widget.FrameLayout content=findViewById(android.R.id.content);android.widget.ImageView splash=new android.widget.ImageView(this);splash.setImageBitmap(b);splash.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);splash.setBackgroundColor(0xFF071225);content.addView(splash,new android.widget.FrameLayout.LayoutParams(-1,-1));int style=0;try{org.json.JSONObject v=new ThemeStore(this).manifest().optJSONObject("visuals");if(v!=null)style=v.optInt("loading",0);}catch(Exception ignored){}if(style==1){splash.setScaleX(.85f);splash.setScaleY(.85f);splash.animate().scaleX(1).scaleY(1).setDuration(450).start();}else if(style==2){splash.setTranslationY(40);splash.animate().translationY(0).setDuration(450).start();}else{splash.setAlpha(0);splash.animate().alpha(1).setDuration(350).start();}splash.postDelayed(()->{if(!isDestroyed())splash.animate().alpha(0).setDuration(250).withEndAction(()->content.removeView(splash)).start();},1000);}
 private Button onlineThemeButton;
 private void downloadTheme(){
  android.widget.EditText url=new android.widget.EditText(this);url.setHint("https://.../theme.zip");url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);url.setText(getSharedPreferences("theme_visuals",MODE_PRIVATE).getString("themeUrl",""));
  new android.app.AlertDialog.Builder(this).setTitle("Download theme ZIP").setView(url).setNegativeButton("Cancel",null).setPositiveButton("Download",(dialog,which)->{
   String address=url.getText().toString().trim();if(!address.startsWith("https://")){themeStatusView.setText("An HTTPS ZIP link is required.");return;}
   onlineThemeButton.setEnabled(false);importThemeButton.setEnabled(false);themeStatusView.setText("Downloading and validating theme...");
   new Thread(()->{String message;boolean success=false;java.net.HttpURLConnection connection=null;try{
    java.net.URL target=new java.net.URL(address);for(int redirects=0;;redirects++){if(!"https".equalsIgnoreCase(target.getProtocol())||redirects>5)throw new java.io.IOException("Unsafe redirect");connection=(java.net.HttpURLConnection)target.openConnection();connection.setInstanceFollowRedirects(false);connection.setConnectTimeout(15000);connection.setReadTimeout(30000);int code=connection.getResponseCode();if(code>=300&&code<400){String location=connection.getHeaderField("Location");connection.disconnect();if(location==null)throw new java.io.IOException("Missing redirect");target=new java.net.URL(target,location);continue;}if(code!=200)throw new java.io.IOException("HTTP "+code);break;}
    if(connection.getContentLengthLong()>110L*1024*1024)throw new java.io.IOException("ZIP too large");
    try(java.io.InputStream raw=connection.getInputStream();java.io.InputStream in=new java.io.FilterInputStream(raw){long count;private void check(int n)throws java.io.IOException{if(n>0&&(count+=n)>110L*1024*1024)throw new java.io.IOException("Download too large");}public int read()throws java.io.IOException{int n=super.read();check(n<0?0:1);return n;}public int read(byte[] b,int o,int l)throws java.io.IOException{int n=super.read(b,o,l);check(n);return n;}}){new ThemeStore(this).install(in);}
    getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().putString("themeUrl",address).apply();success=true;message="Theme installed. Available offline.";
   }catch(Exception e){message="Download failed: "+e.getMessage();}finally{if(connection!=null)connection.disconnect();}
   final String status=message;final boolean installed=success;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;onlineThemeButton.setEnabled(true);importThemeButton.setEnabled(true);onlineThemeButton.setEnabled(true);themeStatusView.setText(status);refreshThemeName();if(installed){refreshThemeArtwork.run();applyThemeVisuals();playThemeSound();}});},"theme-download").start();
  }).show();
 }
 private android.widget.ImageView neonPreview;
 private boolean previewLoading;
 private void refreshNeonPreview(){
  if(neonPreview==null||previewLoading)return;
  previewLoading=true;
  new Thread(()->{
   java.io.File cached=new java.io.File(getFilesDir(),"gallery-neon-preview"),tmp=null;
   java.net.HttpURLConnection conn=null;
   try{
    conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=1xF4C1HJcLNXu6QzObVgVcho5gh4ifyBv").openConnection();
    conn.setConnectTimeout(10000);conn.setReadTimeout(15000);
    if(conn.getResponseCode()!=200)throw new java.io.IOException("Preview unavailable");
    tmp=java.io.File.createTempFile("neon-preview-", ".png",getFilesDir());
    try(java.io.InputStream in=conn.getInputStream();java.io.OutputStream out=new java.io.FileOutputStream(tmp)){
     byte[] b=new byte[8192];int n;long size=0;while((n=in.read(b))!=-1){if((size+=n)>2L*1024*1024)throw new java.io.IOException("Preview too large");out.write(b,0,n);}
    }
    android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(tmp.getPath(),bounds);
    if(bounds.outWidth<1||bounds.outHeight<1||bounds.outWidth>2048||bounds.outHeight>2048)throw new java.io.IOException("Invalid preview");
    java.nio.file.Files.move(tmp.toPath(),cached.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);
   }catch(Exception ignored){}finally{if(conn!=null)conn.disconnect();if(tmp!=null)tmp.delete();}
   runOnUiThread(()->{previewLoading=false;if(isFinishing()||isDestroyed()||neonPreview==null)return;if(cached.isFile()){android.graphics.drawable.Drawable image=android.graphics.drawable.Drawable.createFromPath(cached.getPath());if(image!=null)neonPreview.setImageDrawable(image);}});
  },"neon-preview").start();
 }
 private android.widget.ImageView classicPreview;
 private boolean classicPreviewLoading;
 private void refreshClassicPreview(){
  if(classicPreview==null||classicPreviewLoading)return;
  classicPreviewLoading=true;
  new Thread(()->{
   java.io.File cached=new java.io.File(getFilesDir(),"gallery-classic-preview"),tmp=null;
   java.net.HttpURLConnection conn=null;
   try{
    conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=1_DzGInnB56QwbzxQ3G1ATnXnBkTL6LBY").openConnection();
    conn.setConnectTimeout(10000);conn.setReadTimeout(15000);
    if(conn.getResponseCode()!=200)throw new java.io.IOException("Preview unavailable");
    tmp=java.io.File.createTempFile("classic-preview-", ".png",getFilesDir());
    try(java.io.InputStream in=conn.getInputStream();java.io.OutputStream out=new java.io.FileOutputStream(tmp)){
     byte[] b=new byte[8192];int n;long size=0;while((n=in.read(b))!=-1){if((size+=n)>2L*1024*1024)throw new java.io.IOException("Preview too large");out.write(b,0,n);}
    }
    android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(tmp.getPath(),bounds);
    if(bounds.outWidth<1||bounds.outHeight<1||bounds.outWidth>2048||bounds.outHeight>4096)throw new java.io.IOException("Invalid preview");
    java.nio.file.Files.move(tmp.toPath(),cached.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);
   }catch(Exception ignored){}finally{if(conn!=null)conn.disconnect();if(tmp!=null)tmp.delete();}
   runOnUiThread(()->{classicPreviewLoading=false;if(isFinishing()||isDestroyed()||classicPreview==null)return;if(cached.isFile()){android.graphics.drawable.Drawable image=android.graphics.drawable.Drawable.createFromPath(cached.getPath());if(image!=null)classicPreview.setImageDrawable(image);}});
  },"classic-preview").start();
 }
 private void addGalleryCard(LinearLayout parent,String name,boolean test){
  LinearLayout card=new LinearLayout(this);card.setOrientation(1);int pad=(int)(12*getResources().getDisplayMetrics().density);card.setPadding(pad,pad,pad,pad);
  android.widget.ImageView preview=new android.widget.ImageView(this);preview.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
  try{if(test){java.io.File f=new java.io.File(getFilesDir(),"gallery-neon-preview");if(f.isFile())preview.setImageDrawable(android.graphics.drawable.Drawable.createFromPath(f.getPath()));else try(java.io.InputStream in=getAssets().open("gallery-neon-preview.jpg")){preview.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,null));}}else {java.io.File f=new java.io.File(getFilesDir(),"gallery-classic-preview");if(f.isFile())preview.setImageDrawable(android.graphics.drawable.Drawable.createFromPath(f.getPath()));else preview.setContentDescription("Classic preview downloads when online");}}catch(Exception ignored){}
  if(test)neonPreview=preview;else classicPreview=preview;
  preview.setAdjustViewBounds(false); LinearLayout.LayoutParams previewParams=new LinearLayout.LayoutParams(-1,(int)(264*getResources().getDisplayMetrics().density+.5f));previewParams.gravity=android.view.Gravity.CENTER_HORIZONTAL;card.addView(preview,previewParams);TextView label=new TextView(this);label.setText(name);label.setTextSize(20);label.setGravity(android.view.Gravity.CENTER_HORIZONTAL);card.addView(label);
  TextView hint=new TextView(this);hint.setText(test?(new java.io.File(getFilesDir(),"gallery-neon-r22.zip").isFile()?"Tap to apply offline":"Tap to download and apply"):"Tap to restore original");hint.setGravity(android.view.Gravity.CENTER_HORIZONTAL);card.addView(hint);
  card.setBackgroundColor(0xFF102B45);card.setFocusable(true);card.setContentDescription(name+". "+hint.getText());card.setOnClickListener(v->{if(!onlineThemeButton.isEnabled()||!importThemeButton.isEnabled())return;if(test)applyGalleryV2();else try{new ThemeStore(this).reset();getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().remove("waveStyle").apply();recreate();}catch(Exception e){themeStatusView.setText(e.getMessage());}});parent.addView(card,new LinearLayout.LayoutParams(-1,-2));
 }
 private void applyGalleryV2(){
  onlineThemeButton.setEnabled(false);importThemeButton.setEnabled(false);themeStatusView.setText("Preparing Neon theme...");
  new Thread(()->{String error=null;java.io.File cache=new java.io.File(getFilesDir(),"gallery-neon-r22.zip"),temp=null;java.net.HttpURLConnection conn=null;
   try{java.io.File source=cache;if(!cache.isFile()){
    temp=java.io.File.createTempFile("gallery-v2-", ".zip",getFilesDir());source=temp;
    conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=16Xu5_JtUSHz_GF593US9q0xcPTHSfmer").openConnection();conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
    try(java.io.InputStream in=conn.getInputStream();java.io.OutputStream out=new java.io.FileOutputStream(temp)){byte[] b=new byte[32768];long size=0;int n;while((n=in.read(b))!=-1){if((size+=n)>110L*1024*1024)throw new java.io.IOException("ZIP too large");out.write(b,0,n);}}
   }
   ThemeStore store=new ThemeStore(this);try(java.io.InputStream in=new java.io.FileInputStream(source)){store.install(in);}
   if(temp!=null)java.nio.file.Files.move(temp.toPath(),cache.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
 
   }catch(Exception e){error=e.getMessage();}finally{if(conn!=null)conn.disconnect();if(temp!=null)temp.delete();}
   final String failure=error;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;onlineThemeButton.setEnabled(true);importThemeButton.setEnabled(true);if(failure==null){getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().remove("waveStyle").apply();recreate();}else themeStatusView.setText("Neon installation failed: "+failure);});
  },"gallery-v2").start();
 }
 private TextView themeStatusView,activeThemeView;
 private Button importThemeButton;
 private Runnable refreshThemeArtwork=()->{};
 private void refreshThemeName(){try{activeThemeView.setText("Current theme: "+new ThemeStore(this).manifest().getString("name"));}catch(Exception e){activeThemeView.setText("Current theme: Original Sophie");}}
 private void importTheme(android.content.Intent data){
  if(data==null||data.getData()==null)return;
  android.net.Uri uri=data.getData();importThemeButton.setEnabled(false);onlineThemeButton.setEnabled(false);themeStatusView.setText("Validating theme...");
  new Thread(()->{String message;boolean success=false;try(java.io.InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new java.io.IOException("Cannot open ZIP");new ThemeStore(this).install(in);message="Theme installed. Available offline.";success=true;}catch(Exception e){message="Theme installation failed: "+e.getMessage();}final String status=message;final boolean installed=success;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;importThemeButton.setEnabled(true);onlineThemeButton.setEnabled(true);themeStatusView.setText(status);refreshThemeName();if(installed){refreshThemeArtwork.run();applyThemeVisuals();playThemeSound();}});},"theme-install").start();
 }
 private android.net.Uri albaModelUri;
 private void pickAlba(int request){android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,request);}
 private void albaSelected(int request,int result,android.content.Intent data){if(result!=RESULT_OK||data==null||data.getData()==null){albaModelUri=null;return;}if(request==605){albaModelUri=data.getData();android.widget.Toast.makeText(this,"Now select the Alba .onnx.json configuration",android.widget.Toast.LENGTH_LONG).show();pickAlba(606);return;}android.net.Uri model=albaModelUri,config=data.getData();albaModelUri=null;if(model==null)return;new Thread(()->{String message;try{new AlbaModelStore(this).importFiles(model,config);message="Alba files imported; initializing voice";}catch(Exception e){message="Alba import failed: "+e.getMessage();}final String status=message;runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()){android.widget.Toast.makeText(this,status,android.widget.Toast.LENGTH_LONG).show();if(status.startsWith("Alba files imported")&&brain!=null&&brain.voice instanceof AlbaSophieVoice)((AlbaSophieVoice)brain.voice).reloadVoice();}});},"alba-import").start();}
 @Override protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request==607){if(result==RESULT_OK)importTheme(data);return;}if(request==605||request==606){albaSelected(request,result,data);return;}if(request==604){if(result==RESULT_OK)saveDiagnostics(data);pendingDiagnosticExport=null;return;}if(request==601 && result==RESULT_OK && brain!=null)brain.selected(data);if(request==603 && result==RESULT_OK && brain!=null)brain.importSpeech(data);}

 @Override public void onCreate(Bundle savedState) {
  setTheme(android.R.style.Theme_Material_NoActionBar);
  super.onCreate(savedState);waveStyle=Math.max(0,Math.min(4,getSharedPreferences("theme_visuals",MODE_PRIVATE).getInt("waveStyle",0)));
  getWindow().setStatusBarColor(android.graphics.Color.BLACK);
  getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
  getWindow().getDecorView().setSystemUiVisibility(0);
  LinearLayout root = new LinearLayout(this);themeRoot=root; root.setOrientation(LinearLayout.VERTICAL); root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xFF020711,0xFF071225,0xFF03040D}));
  LinearLayout tabs = new LinearLayout(this);themeTabs=tabs; root.addView(tabs);
  android.widget.FrameLayout pages = new android.widget.FrameLayout(this); root.addView(pages,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout screen = new LinearLayout(this);
  LinearLayout home = new LinearLayout(this); home.setOrientation(1);home.setPadding(4,0,4,4);getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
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
  LinearLayout themes=new LinearLayout(this);themes.setOrientation(1);themes.setPadding(dp,dp,dp,dp);
  TextView themeTitle=new TextView(this);themeTitle.setText("Themes");themeTitle.setTextSize(28);themes.addView(themeTitle);
  TextView activeTheme=new TextView(this);activeTheme.setText("Current theme: Original Sophie");themes.addView(activeTheme);activeThemeView=activeTheme;refreshThemeName();
  TextView themeInfo=new TextView(this);themeInfo.setText("Themes change artwork and appearance only. Installed artwork remains available offline. Voice, AI and conversation memory are kept separate.");themes.addView(themeInfo);
  addGalleryCard(themes,"Classic Sophie (V1)",false);addGalleryCard(themes,"Sophie Neon Test",true);
  Button downloadTheme=new Button(this);downloadTheme.setText("Download new theme");onlineThemeButton=downloadTheme;themes.addView(downloadTheme);downloadTheme.setOnClickListener(v->downloadTheme());
  TextView themeStatus=new TextView(this);themeStatus.setText("Install a local ZIP or enter a direct HTTPS theme link.");themes.addView(themeStatus);themeStatusView=themeStatus;importThemeButton=new Button(this);importThemeButton.setText("Install theme ZIP");themes.addView(importThemeButton);Button previousTheme=new Button(this);previousTheme.setText("Restore previous theme");themes.addView(previousTheme);previousTheme.setOnClickListener(v->recoverTheme(false));Button resetTheme=new Button(this);resetTheme.setText("Restore original Sophie");themes.addView(resetTheme);resetTheme.setOnClickListener(v->recoverTheme(true));importThemeButton.setOnClickListener(v->{android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,607);});
  Button waveChoice=new Button(this);waveChoice.setText("Voice waveform style");themes.addView(waveChoice);android.widget.Switch sounds=new android.widget.Switch(this);sounds.setText("Theme notification sounds");sounds.setChecked(getSharedPreferences("theme_visuals",MODE_PRIVATE).getBoolean("sounds",false));sounds.setOnCheckedChangeListener((b,on)->{getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().putBoolean("sounds",on).apply();if(on)playThemeSound();else if(themeSound!=null){themeSound.release();themeSound=null;}});themes.addView(sounds);waveChoice.setOnClickListener(v->chooseWave());
  android.widget.ScrollView themeScroll=new android.widget.ScrollView(this);themeScroll.addView(themes);
  android.view.View[] views={home,settingsScroll,historyScroll,diagnosticScroll,themeScroll};
  String[] names={"Home","Sophie","Conversations","Diagnostics","Themes"};
  String[] glyphs={"⌂","⚙","≡","◷","⌁"};
  for(int i=0;i<views.length;i++){final int index=i; Button tab=new NeonTab(this,i<2?i:i+1);tab.setText("");tab.setContentDescription(names[i]);tab.setTooltipText(names[i]);tab.setAllCaps(false);tab.setTextSize(19);tab.setMinWidth(0);tab.setMinimumWidth(0);tab.setPadding(0,0,0,0);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,(int)(54*getResources().getDisplayMetrics().density),1);tp.setMargins(5,5,5,5);tabs.addView(tab,tp);pages.addView(views[i],new android.widget.FrameLayout.LayoutParams(-1,-1));views[i].setVisibility(i==0?android.view.View.VISIBLE:android.view.View.GONE);tab.setSelected(i==0);tab.setOnClickListener(v->{for(int j=0;j<views.length;j++){views[j].setVisibility(j==index?android.view.View.VISIBLE:android.view.View.GONE);tabs.getChildAt(j).setSelected(j==index);}applyAccents(tabs);if(index==4){refreshNeonPreview();refreshClassicPreview();}});}

  screen.setOrientation(LinearLayout.VERTICAL);
  int inset=(int)(16*getResources().getDisplayMetrics().density);
  logs.setPadding(inset,inset,inset,inset);history.setPadding(inset,inset,inset,inset);
  int padding = (int)(24 * getResources().getDisplayMetrics().density);
  screen.setPadding(padding, padding, padding, padding);
  TextView title = new TextView(this);
  title.setText("Sophie settings");
  Button importAlba=new Button(this);importAlba.setText("Import Alba offline voice");screen.addView(importAlba);importAlba.setOnClickListener(v->{android.widget.Toast.makeText(this,"Select en_GB-alba-medium.onnx first",android.widget.Toast.LENGTH_LONG).show();pickAlba(605);});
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
  TextView artStatus=new TextView(this);screen.addView(artStatus);Button retryArt=new Button(this);retryArt.setText("Download artwork");screen.addView(retryArt);
  android.widget.ImageView logo=new android.widget.ImageView(this);logo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);home.addView(logo,new LinearLayout.LayoutParams(-1,(int)(60*getResources().getDisplayMetrics().density))); logo.setContentDescription("SOPHIE"); TextView brandFallback=new TextView(this);brandFallback.setText("SOPHIE");brandFallback.setTextSize(32);brandFallback.setTypeface(null,1);brandFallback.setGravity(android.view.Gravity.CENTER);brandFallback.setTextColor(ICE_BLUE);home.addView(brandFallback,new LinearLayout.LayoutParams(-1,-2)); TextView brandExpansion=new TextView(this);brandExpansion.setText("Smart Offline Personal Hybrid Intelligence Engine");brandExpansion.setTextSize(11);brandExpansion.setGravity(android.view.Gravity.CENTER);brandExpansion.setTextColor(ICE_BLUE);home.addView(brandExpansion,new LinearLayout.LayoutParams(-1,-2));
  WaveformView waveform=new WaveformView(this);liveWave=waveform;waveform.style=waveStyle;waveform.setOnLongClickListener(v->{selectWave((waveStyle+1)%WAVE_STYLES.length);android.widget.Toast.makeText(this,WAVE_STYLES[waveStyle],android.widget.Toast.LENGTH_SHORT).show();return true;});
  android.widget.ImageView artwork=new android.widget.ImageView(this);artwork.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);try(java.io.InputStream image=openArtwork("sophie-scene-1.jpg")){artwork.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(image,null));}catch(java.io.IOException e){try(java.io.InputStream image=openArtwork("sophie-cyberpunk-banner.jpg")){artwork.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(image,null));}catch(java.io.IOException ignored){artwork.setContentDescription("Artwork asset unavailable");}}home.addView(artwork,new LinearLayout.LayoutParams(-1,0,1.4f));
  LinearLayout information=new LinearLayout(this);information.setOrientation(1);information.setPadding(4,4,4,4);
  LinearLayout conversation=new LinearLayout(this);conversation.setOrientation(1);conversation.setPadding(inset,inset,inset,inset);
  android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();border.setColors(new int[]{0xFF101A31,0xFF080E20});border.setCornerRadius(inset);border.setStroke((int)(2*getResources().getDisplayMetrics().density),0xFFFF60EF);conversation.setBackground(border);conversation.setElevation(8*getResources().getDisplayMetrics().density);
  android.view.View chat=new ChatGlyph(this);chat.setContentDescription("Open conversation");
  LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(inset*3,inset*3);cp.setMargins(0,4,inset,4);cp.gravity=android.view.Gravity.END;home.addView(chat,cp);
  LinearLayout header=new LinearLayout(this);header.setGravity(android.view.Gravity.CENTER_VERTICAL);android.widget.ImageView portrait=new android.widget.ImageView(this);portrait.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);try(java.io.InputStream image=openArtwork("sophie-v15-portrait.jpg")){portrait.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(image,null));}catch(java.io.IOException ignored){}portrait.setOutlineProvider(new android.view.ViewOutlineProvider(){public void getOutline(android.view.View v,android.graphics.Outline o){o.setOval(0,0,v.getWidth(),v.getHeight());}});portrait.setClipToOutline(true);LinearLayout.LayoutParams portraitParams=new LinearLayout.LayoutParams(inset*3,inset*3);portraitParams.setMargins(0,0,inset/2,0);header.addView(portrait,portraitParams);TextView label=new TextView(this);label.setText("Conversation");label.setTextColor(ICE_BLUE);label.setTextSize(17);label.setTypeface(null,1);label.setShadowLayer(5,0,0,0xFF36CFFF);header.addView(label,new LinearLayout.LayoutParams(0,-2,1));Button close=new Button(this);close.setText("×");close.setContentDescription("Close conversation");close.setMinWidth(0);close.setMinimumWidth(0);close.setMinHeight(0);close.setMinimumHeight(0);close.setPadding(0,0,0,0);close.setGravity(android.view.Gravity.CENTER);close.setIncludeFontPadding(false);header.addView(close,new LinearLayout.LayoutParams(inset*3,inset*2));conversation.addView(header);
  android.widget.ScrollView scroll=new android.widget.ScrollView(this);scroll.addView(information);conversation.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout.LayoutParams overlayParams=new LinearLayout.LayoutParams(-1,0,1f);overlayParams.setMargins(inset,4,inset,4);home.addView(conversation,overlayParams);conversation.setVisibility(android.view.View.VISIBLE);chat.setVisibility(android.view.View.GONE);
  home.addView(waveform,new LinearLayout.LayoutParams(-1,(int)(100*getResources().getDisplayMetrics().density)));
  brain=new Brain(this,screen,information,logs);
  TextView albaStatus=new TextView(this);screen.addView(albaStatus);
  TextView brainReady=new TextView(this),voskReady=new TextView(this);screen.addView(brainReady);screen.addView(voskReady);
  albaStatus.post(new Runnable(){public void run(){if(isFinishing()||isDestroyed())return;if(brain.voice instanceof AlbaSophieVoice){AlbaSophieVoice v=(AlbaSophieVoice)brain.voice;boolean installed=new AlbaModelStore(MainActivity.this).installed();boolean played=installed&&v.status().equals("Alba playback completed");albaStatus.setText((installed?"✓ Alba files installed":"○ Alba not installed")+" — "+(played?"✓ Voice playback verified":v.status()));albaStatus.setTextColor(played?0xFF55CC77:installed?0xFFFFCC66:0xFFBBBBBB);}String modelPath=getPreferences(0).getString("brainPath","");boolean brainInstalled=!modelPath.isEmpty()&&new java.io.File(modelPath).isFile();boolean speechInstalled=new java.io.File(getFilesDir(),"vosk-en/am/final.mdl").isFile()&&new java.io.File(getFilesDir(),"vosk-en/conf/model.conf").isFile();brainReady.setText(brainInstalled?"✓ Offline brain file installed":"○ Offline brain not installed");brainReady.setTextColor(brainInstalled?0xFF55CC77:0xFFBBBBBB);voskReady.setText(speechInstalled?"✓ Vosk speech files installed":"○ Vosk speech not installed");voskReady.setTextColor(speechInstalled?0xFF55CC77:0xFFBBBBBB);albaStatus.postDelayed(this,1000);}});
  TextView transcript=new TextView(this);information.addView(transcript,0);brain.chatTranscript=transcript;transcript.setText(brain.memory.history());brain.userCaption.setTextColor(ICE_BLUE);brain.answer.setTextColor(0xFFFFB5F3);brain.status.setVisibility(android.view.View.GONE);android.text.TextWatcher autoScroll=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){scroll.post(()->scroll.fullScroll(android.view.View.FOCUS_DOWN));}public void afterTextChanged(android.text.Editable e){}};transcript.addTextChangedListener(autoScroll);brain.userCaption.addTextChangedListener(autoScroll);brain.answer.addTextChangedListener(autoScroll);
  LinearLayout composer=new LinearLayout(this);composer.setGravity(android.view.Gravity.CENTER_VERTICAL);composer.addView(brain.question,new LinearLayout.LayoutParams(0,-2,1));brain.send.setText("➤");brain.send.setContentDescription("Send message");brain.send.setMinWidth(0);brain.send.setMinimumWidth(0);brain.send.setMinHeight(0);brain.send.setMinimumHeight(0);brain.send.setPadding(0,0,0,0);brain.send.setGravity(android.view.Gravity.CENTER);brain.send.setIncludeFontPadding(false);composer.addView(brain.send,new LinearLayout.LayoutParams(inset*3,inset*2));conversation.addView(composer);
  chat.setOnClickListener(v->{conversation.setVisibility(android.view.View.VISIBLE);chat.setVisibility(android.view.View.GONE);});close.setOnClickListener(v->{conversation.setVisibility(android.view.View.GONE);chat.setVisibility(android.view.View.VISIBLE);((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(brain.question.getWindowToken(),0);});
  waveform.state=()->brain.waveformState();waveform.audio=()->brain.voice.amplitude();waveform.setOnClickListener(v->brain.toggleListening());waveform.setContentDescription("Toggle Sophie microphone");
  java.util.Map<String,android.graphics.drawable.Drawable> faces=new java.util.HashMap<>();
  for(String mood:new String[]{"calm","happy","playful","thoughtful","listening","mechanic","concerned","surprised","serious","confident","tired","caring"}){try(java.io.InputStream in=openArtwork("sophie-face-"+mood+".jpg")){faces.put(mood,android.graphics.drawable.Drawable.createFromStream(in,null));}catch(java.io.IOException ignored){}}
  android.graphics.drawable.Drawable fallback=portrait.getDrawable();
  portrait.post(new Runnable(){String previous="",candidate="",spokenMood="calm";int lastMode=-1;long candidateSince=0,changed=0;public void run(){if(isFinishing()||isDestroyed())return;long now=android.os.SystemClock.uptimeMillis();int mode=brain.waveformState();if(mode==3&&lastMode!=3)spokenMood=expressionFor(brain.answer.getText().toString().toLowerCase(java.util.Locale.ROOT));String mood=mode==3?spokenMood:mode==1?"listening":mode==2?"thoughtful":"calm";lastMode=mode;if(!mood.equals(candidate)){candidate=mood;candidateSince=now;}if(previous.isEmpty()||portrait.getDrawable()==null||(!candidate.equals(previous)&&now-candidateSince>=1800&&now-changed>=6000)){android.graphics.drawable.Drawable face=faces.get(candidate);if(face==null)face=faces.get("calm");if(face==null)face=fallback;android.graphics.drawable.Drawable old=portrait.getDrawable();if(old instanceof android.graphics.drawable.TransitionDrawable)old=((android.graphics.drawable.TransitionDrawable)old).getDrawable(1);if(old!=null&&face!=null&&old!=face){android.graphics.drawable.TransitionDrawable transition=new android.graphics.drawable.TransitionDrawable(new android.graphics.drawable.Drawable[]{old,face});transition.setCrossFadeEnabled(true);portrait.setImageDrawable(transition);transition.startTransition(900);}else portrait.setImageDrawable(face);previous=candidate;changed=now;}portrait.postDelayed(this,350);}});
  java.util.List<String> scenes=new java.util.ArrayList<>();
  try{for(String asset:getAssets().list(""))if(asset.matches("sophie-scene-[0-9]+[.]jpg"))scenes.add(asset);}catch(java.io.IOException ignored){}
  java.util.Random sceneRandom=new java.util.Random();
  artwork.postDelayed(new Runnable(){String current="sophie-scene-1.jpg";long next=0;public void run(){if(isFinishing()||isDestroyed())return;long now=android.os.SystemClock.uptimeMillis();if(next==0)next=now+10000+sceneRandom.nextInt(10001);if(now>=next&&artwork.isShown()&&!scenes.isEmpty()){java.util.List<String> choices=new java.util.ArrayList<>(scenes);choices.remove(current);if(!choices.isEmpty()){String chosen=choices.get(sceneRandom.nextInt(choices.size()));try(java.io.InputStream in=openArtwork(chosen)){android.graphics.drawable.Drawable incoming=android.graphics.drawable.Drawable.createFromStream(in,null);if(incoming!=null){android.graphics.drawable.Drawable old=artwork.getDrawable();if(old!=null){android.graphics.drawable.TransitionDrawable transition=new android.graphics.drawable.TransitionDrawable(new android.graphics.drawable.Drawable[]{old instanceof android.graphics.drawable.TransitionDrawable?((android.graphics.drawable.TransitionDrawable)old).getDrawable(1):old,incoming});transition.setCrossFadeEnabled(true);artwork.setImageDrawable(transition);transition.startTransition(1000);}else artwork.setImageDrawable(incoming);current=chosen;}}catch(java.io.IOException ignored){}}next=now+10000+sceneRandom.nextInt(10001);}artwork.postDelayed(this,1000);}},1000);
  Runnable reload=()->{faces.clear();try(java.io.InputStream in=openArtwork("sophie-title.jpg")){logo.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,null));}catch(Exception ignored){logo.setImageDrawable(null);} boolean hasBrand=logo.getDrawable()!=null;logo.setVisibility(hasBrand?android.view.View.VISIBLE:android.view.View.GONE);brandFallback.setVisibility(hasBrand?android.view.View.GONE:android.view.View.VISIBLE);
  try(java.io.InputStream in=openArtwork("sophie-scene-1.jpg")){artwork.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,null));}catch(Exception ignored){}
  for(String mood:new String[]{"calm","happy","playful","thoughtful","listening","mechanic","concerned","surprised","serious","confident","tired","caring"}){try(java.io.InputStream in=openArtwork("sophie-face-"+mood+".jpg")){faces.put(mood,android.graphics.drawable.Drawable.createFromStream(in,null));}catch(Exception ignored){}}
  if(faces.containsKey("calm"))portrait.setImageDrawable(faces.get("calm"));scenes.clear();for(int i=1;i<=20;i++){String n="sophie-scene-"+i+".jpg";try(java.io.InputStream in=openArtwork(n)){scenes.add(n);}catch(Exception ignored){}}};refreshThemeArtwork=reload;applyThemeVisuals();
  reload.run();retryArt.setOnClickListener(v->downloadArtwork(artStatus,retryArt,reload));artStatus.setText("Choose artwork in Themes.");
  brain.diagnosticView=diagnosticStatus; diagnosticStatus.setText("No measurements yet. Ask Sophie a question.");
  DevelopmentHistory.populate(this,history);
  title.setTextColor(ICE_BLUE); diagnosticTitle.setTextColor(ICE_BLUE);
  applyAccents(root);brain.userCaption.setTextColor(ICE_BLUE);brain.answer.setTextColor(0xFFE2B4FF);
  setContentView(root);if(savedState==null)showThemeStartup();
 }
 private java.io.InputStream openArtwork(String name)throws java.io.IOException{String key=name.equals("sophie-title.jpg")?"title":name.equals("sophie-v15-portrait.jpg")?"avatar.calm":name.startsWith("sophie-face-")?"avatar."+name.substring(12,name.length()-4):name.startsWith("sophie-scene-")?"background."+name.substring(13,name.length()-4):name;java.io.File themed=new ThemeStore(this).asset(key);if(themed!=null)return new java.io.FileInputStream(themed);return getAssets().open(name.equals("sophie-title.jpg")?"sophie-title-r22.jpg":name);}
 private void downloadArtwork(TextView status,Button button,Runnable reload){
 button.setEnabled(false);status.setText("Downloading artwork...");
 new Thread(()->{java.io.File temp=null;try{
 java.io.File dest=new java.io.File(getFilesDir(),"artwork-v2");
 java.util.Set<String> expected=new java.util.HashSet<>();
 java.util.Collections.addAll(expected,"manifest.json","sophie-title.jpg","sophie-v15-portrait.jpg");
 for(int i=1;i<=8;i++)expected.add("sophie-scene-"+i+".jpg");
 for(String m:new String[]{"calm","happy","playful","thoughtful","listening","mechanic","concerned","surprised","serious","confident","tired","caring"})expected.add("sophie-face-"+m+".jpg");
 java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://drive.google.com/uc?export=download&id=1RVO06Lnf-qawDqUZJkTboOBFq88473yY").openConnection();
 conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
 java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
 try(java.io.InputStream in=conn.getInputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(bytes.size()+n>4*1024*1024)throw new java.io.IOException("Artwork too large");bytes.write(b,0,n);}}finally{conn.disconnect();}
 byte[] archive=bytes.toByteArray();StringBuilder hash=new StringBuilder();for(byte b:java.security.MessageDigest.getInstance("SHA-256").digest(archive))hash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
 if(!hash.toString().equals("8da9944c6c786332b1d70e4a430844d751ac80d5ec1e44ccb480eb4ddf684bf2"))throw new java.io.IOException("Artwork checksum mismatch");
 temp=java.nio.file.Files.createTempDirectory(getFilesDir().toPath(),"artwork-staging-").toFile();
 java.util.Set<String> seen=new java.util.HashSet<>();long total=0;
 try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(archive))){java.util.zip.ZipEntry e;byte[] b=new byte[8192];while((e=zip.getNextEntry())!=null){String n=e.getName();if(!expected.contains(n)||e.isDirectory()||!seen.add(n))throw new java.io.IOException("Invalid artwork entry");try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(temp,n))){int k;while((k=zip.read(b))!=-1){total+=k;if(total>4L*1024*1024)throw new java.io.IOException("Artwork too large");out.write(b,0,k);}}}}
 if(!seen.equals(expected))throw new java.io.IOException("Incomplete artwork");
 java.io.File backup=new java.io.File(getFilesDir(),"artwork-backup-"+System.nanoTime());
 if(dest.exists()&&!dest.renameTo(backup))throw new java.io.IOException("Cannot preserve artwork");
 if(!temp.renameTo(dest)){if(backup.exists())backup.renameTo(dest);throw new java.io.IOException("Cannot save artwork");}
 deleteArtworkTree(backup);
 runOnUiThread(()->{if(isDestroyed())return;reload.run();status.setText("Artwork available offline");button.setEnabled(true);});
 }catch(Exception ex){runOnUiThread(()->{if(isDestroyed())return;status.setText("Artwork download failed: "+ex.getMessage());button.setEnabled(true);});}finally{deleteArtworkTree(temp);}}).start();}
 private void deleteArtworkTree(java.io.File f){if(f==null)return;java.io.File[] children=f.listFiles();if(children!=null)for(java.io.File c:children)deleteArtworkTree(c);f.delete();}

 private static String expressionFor(String s){
 if(s.matches("(?s).*(stop driving|pull over|do not drive|fire risk|dangerous|safety warning).*"))return "serious";
 if(s.matches("(?s).*(overheat|fault|problem|leak|low oil|warning|sorry).*"))return "concerned";
 if(s.matches("(?s).*(joke|haha|hilarious|funny).*"))return "playful";
 if(s.matches("(?s).*(surprising|unexpected|wow).*"))return "surprised";
 if(s.matches("(?s).*(engine|turbo|brake|coolant|mechanic|battery|gearbox).*"))return "mechanic";
 if(s.matches("(?s).*(take a break|feeling tired|fatigue|sleepy|rest stop).*"))return "tired";
 if(s.matches("(?s).*(here for you|take care|understand how|hope you feel|support you).*"))return "caring";
 if(s.matches("(?s).*(confirmed|sorted|problem solved|fixed|ready to go).*"))return "confident";
 if(s.matches("(?s).*(great|excellent|happy|glad|well done|thank you).*"))return "happy";
 return "calm";
 }
 @Override protected void onDestroy(){if(themeSound!=null){themeSound.release();themeSound=null;}if(brain!=null)brain.close();super.onDestroy();}
 private static final class NeonTab extends Button {
 android.graphics.Bitmap art; final int index; final android.graphics.Paint p=new android.graphics.Paint(3);
 NeonTab(android.content.Context c,int i){super(c);index=i;setLayerType(LAYER_TYPE_SOFTWARE,null);}
 @Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);if(art!=null){float side=Math.min(getWidth(),getHeight())*.65f;float scale=side/Math.max(art.getWidth(),art.getHeight());float w=art.getWidth()*scale,h=art.getHeight()*scale;p.setShadowLayer(0,0,0,0);p.setFilterBitmap(true);c.drawBitmap(art,null,new android.graphics.RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),p);return;}c.save();float s=Math.min(getWidth(),getHeight())/48f;c.translate(getWidth()/2f-12*s,getHeight()/2f-12*s);c.scale(s,s);p.setColor(0xFF9DEAFF);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setShadowLayer(isSelected()?4:2,0,0,0xFF36CFFF);android.graphics.Path a=new android.graphics.Path();
 switch(index){case 0:a.moveTo(2,11);a.lineTo(12,2);a.lineTo(22,11);a.moveTo(5,10);a.lineTo(5,22);a.lineTo(10,22);a.lineTo(10,15);a.lineTo(15,15);a.lineTo(15,22);a.lineTo(19,22);a.lineTo(19,10);c.drawPath(a,p);break;
 case 1:c.drawCircle(12,12,7,p);c.drawCircle(12,12,3,p);for(int i=0;i<8;i++){double t=i*Math.PI/4;c.drawLine(12+7*(float)Math.cos(t),12+7*(float)Math.sin(t),12+10*(float)Math.cos(t),12+10*(float)Math.sin(t),p);}break;
 case 2:for(int i=0;i<3;i++){c.drawCircle(4,6+i*6,1,p);c.drawLine(8,6+i*6,21,6+i*6,p);}break;
 case 3:c.drawCircle(12,12,9,p);c.drawLine(12,6,12,12,p);c.drawLine(12,12,17,15,p);break;
 case 5:c.drawOval(2,3,22,21,p);c.drawCircle(7,9,1.4f,p);c.drawCircle(12,6.5f,1.4f,p);c.drawCircle(17,9,1.4f,p);c.drawCircle(7,15,1.4f,p);break;
 default:a.moveTo(1,13);a.lineTo(6,13);a.lineTo(9,5);a.lineTo(13,20);a.lineTo(17,10);a.lineTo(20,13);a.lineTo(23,13);c.drawPath(a,p);}
 p.clearShadowLayer();c.restore();}
 }
 private static final class ChatGlyph extends android.view.View {final android.graphics.Paint p=new android.graphics.Paint(3);ChatGlyph(android.content.Context c){super(c);setLayerType(LAYER_TYPE_SOFTWARE,null);}protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight();p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2*getResources().getDisplayMetrics().density);p.setColor(0xFFB06CFF);p.setShadowLayer(8,0,0,0xFFB06CFF);c.drawRoundRect(4,4,w-4,h-4,14,14,p);p.clearShadowLayer();p.setColor(ICE_BLUE);android.graphics.Path bubble=new android.graphics.Path();bubble.moveTo(w*.24f,h*.26f);bubble.lineTo(w*.76f,h*.26f);bubble.lineTo(w*.76f,h*.64f);bubble.lineTo(w*.43f,h*.64f);bubble.lineTo(w*.28f,h*.77f);bubble.lineTo(w*.28f,h*.64f);bubble.lineTo(w*.24f,h*.64f);bubble.close();c.drawPath(bubble,p);p.setStyle(android.graphics.Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(w*(.37f+i*.13f),h*.45f,w*.025f,p);}}
 private static final class ChatBubble extends android.view.View { private final android.graphics.Paint p=new android.graphics.Paint(3); ChatBubble(android.content.Context c){super(c);setLayerType(LAYER_TYPE_SOFTWARE,null);} protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight(),d=getResources().getDisplayMetrics().density;p.setColor(0xFF101820);p.setStyle(android.graphics.Paint.Style.FILL);c.drawRoundRect(5*d,5*d,w-5*d,h-5*d,12*d,12*d,p);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2*d);p.setColor(0xFFB06CFF);p.setShadowLayer(5*d,0,0,0xFFB06CFF);c.drawRoundRect(5*d,5*d,w-5*d,h-5*d,12*d,12*d,p);p.clearShadowLayer();p.setColor(ICE_BLUE);c.drawRoundRect(w*.23f,h*.25f,w*.77f,h*.65f,5*d,5*d,p);c.drawLine(w*.35f,h*.65f,w*.35f,h*.77f,p);c.drawLine(w*.35f,h*.77f,w*.48f,h*.65f,p);p.setStyle(android.graphics.Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(w*(.35f+i*.15f),h*.45f,1.6f*d,p);}}
 private static final class WaveformView extends android.view.View {
  int style=0,accent=0xFF43DEFF,micStyle=0; java.util.function.IntSupplier state=()->0; java.util.function.DoubleSupplier audio=()->0;
  private final android.graphics.Paint paint=new android.graphics.Paint(3);
  private final android.graphics.Path wave=new android.graphics.Path();
  private final android.graphics.Path micFrame=new android.graphics.Path();
  WaveformView(android.content.Context context){super(context);setLayerType(LAYER_TYPE_SOFTWARE,null);setContentDescription("Animated Sophie waveform");}
  private void drawMicFrame(android.graphics.Canvas c,float x,float y,float r,android.graphics.Paint p){if(micStyle==1)c.drawRoundRect(x-r,y-r,x+r,y+r,r*.3f,r*.3f,p);else if(micStyle==2){android.graphics.Path shape=micFrame;shape.reset();for(int i=0;i<6;i++){double a=i*Math.PI/3;float px=x+r*(float)Math.cos(a),py=y+r*(float)Math.sin(a);if(i==0)shape.moveTo(px,py);else shape.lineTo(px,py);}shape.close();c.drawPath(shape,p);}else if(micStyle==3)c.drawOval(x-r*1.12f,y-r*.82f,x+r*1.12f,y+r*.82f,p);else c.drawCircle(x,y,r,p);}
  @Override protected void onDraw(android.graphics.Canvas canvas){
   super.onDraw(canvas);
   float w=getWidth(),h=getHeight(),mid=h/2f;
   if(w<=0||h<=0)return;
   int mode=state.getAsInt();float density=getResources().getDisplayMetrics().density;
   float d=density,r=Math.min(25*d,h*.29f);mid=h*.42f;
   float amplitude=mode==3?(float)Math.min(1,Math.max(.08,audio.getAsDouble())):mode==1?.65f:mode==2?.18f:.04f;
   double t=android.os.SystemClock.uptimeMillis()/650.0;
   paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);paint.setStrokeWidth(2*d);
   if(style==1||style==4){for(int side=0;side<2;side++){wave.reset();float start=side==0?w*.02f:w/2+r+6*d,end=side==0?w/2-r-6*d:w*.98f;for(int j=0;j<=100;j++){float u=j/100f,x=start+(end-start)*u;float y=mid+(float)(Math.sin(u*(style==1?18:35)+t*3)*Math.sin(u*Math.PI)*h*.3*amplitude);if(j==0)wave.moveTo(x,y);else wave.lineTo(x,y);}paint.setColor(mode==1?0xFF30E887:accent);canvas.drawPath(wave,paint);}}else if(style==2){paint.setColor(mode==1?0xFF30E887:accent);for(int j=0;j<5;j++){float radius=r+6*d+j*7*d+(float)(Math.sin(t*3+j)*3*d*amplitude);canvas.drawOval(w/2-radius,mid-radius*.55f,w/2+radius,mid+radius*.55f,paint);}}else for(int i=0;i<81;i++){float u=i/80f,x=w*(.02f+.96f*u);if(Math.abs(x-w/2)<r+6*d)continue;float env=(float)(.3+.7*Math.abs(Math.sin(u*4*Math.PI)));float bar=(float)(h*.31*amplitude*env*(.25+.75*Math.abs(Math.sin(i*.63+t*3))));int color=mode==1?0xFF30E887:Math.abs(u-.5f)>.28f?accent:0xFFFF65ED;paint.setColor(color);paint.setShadowLayer(5*d,0,0,color);canvas.drawLine(x,style==3?mid+h*.22f:mid-bar, x,style==3?mid+h*.22f-2*bar:mid+bar,paint);}
   paint.clearShadowLayer();paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xFF071525);drawMicFrame(canvas,w/2,mid,r,paint);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(2.5f*d);int color=mode==1?0xFF30E887:mode==3?0xFFFF65ED:ICE_BLUE;paint.setColor(color);paint.setShadowLayer(7*d,0,0,color);drawMicFrame(canvas,w/2,mid,r,paint);paint.clearShadowLayer();paint.setColor(ICE_BLUE);paint.setStrokeWidth(1.5f*d);canvas.drawRoundRect(w/2-4*d,mid-11*d,w/2+4*d,mid+2*d,4*d,4*d,paint);canvas.drawArc(w/2-8*d,mid-5*d,w/2+8*d,mid+8*d,0,180,false,paint);canvas.drawLine(w/2,mid+8*d,w/2,mid+13*d,paint);canvas.drawLine(w/2-5*d,mid+13*d,w/2+5*d,mid+13*d,paint);
   paint.setStyle(android.graphics.Paint.Style.FILL);paint.setTextAlign(android.graphics.Paint.Align.CENTER);paint.setTextSize(11*d);paint.setColor(color);canvas.drawText(mode==3?"SPEAKING":mode==2?"THINKING":mode==1?"LISTENING":"TAP TO TALK",w/2,h*.91f,paint);
   if(isShown()&&getWindowVisibility()==android.view.View.VISIBLE)postInvalidateDelayed(mode==0?250:mode==2?66:33);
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
