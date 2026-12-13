package nz.phoneapp;
import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
/** Coordinates the main screen, app lifecycle, and feature modules. */
public class MainActivity extends Activity {
    private Brain brain;
    private final ThemeDownloadController themeDownloadController = new ThemeDownloadController(this);
    private final ThemePreviewController themePreviewController = new ThemePreviewController(this);
    private volatile String albaImportState="";
    private final ThemePresentation themePresentation = new ThemePresentation(this);
    private final DiagnosticsController diagnosticsController = new DiagnosticsController(this);
    private final ArtworkController artworkController = new ArtworkController(this);
    private static final int ICE_BLUE=0xFF9DDEFF;
    private Button themedClose,themedSend;
    private void applyButtonArtwork(Button button,String key,String glyph){
        if(button==null)return;
        java.io.File file=new ThemeStore(this).asset(key);
        android.graphics.drawable.Drawable image=file==null?null:android.graphics.drawable.Drawable.createFromPath(file.getPath());
        button.setText(image==null?glyph:"");
        button.setForeground(image);
    }
    private void refreshChatButtons(){applyButtonArtwork(themedClose,"button.close","×");applyButtonArtwork(themedSend,"button.send","➤");}
    private void applyAccents(android.view.View view) {
        ThemeStyling.applyAccents(view, themeFont, themeAccent, themeText);
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        super.onRequestPermissionsResult(request,permissions,results);
        if(request==608&&brain!=null){
            if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)brain.startStandby();
            else brain.status.setText("Wake phrase needs microphone permission");
        }
        if(request==602&&brain!=null){
            if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)brain.listen();
            else brain.status.setText("Microphone permission denied");
        }
    }
    private static final String[] WAVE_STYLES={
        "Neon bars","Smooth waveform","Neural pulse","Digital spectrum","Minimal waveform"}
    ;
    private int waveStyle=0;
    private WaveformView liveWave;
    private void selectWave(int style){
        waveStyle=style;
        getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().putInt("waveStyle",style).apply();
        if(liveWave!=null){
            liveWave.style=style;
            liveWave.invalidate();
        }
    }
    private void chooseWave(){
        new android.app.AlertDialog.Builder(this).setTitle("Voice waveform").setSingleChoiceItems(WAVE_STYLES,waveStyle,(dialog,which)->{
            selectWave(which);dialog.dismiss();}
        ).setNegativeButton("Cancel",null).show();
    }
    private LinearLayout themeRoot,themeTabs;
    private void refreshThemeIcons() {
        ThemeStyling.refreshThemeIcons(this, themeTabs);
    }
    private int themeAccent=ICE_BLUE,themeText=0xFFE1EAF0;
    private android.graphics.Typeface themeFont;
    private int themeMic=0;
    private void applyThemeVisuals(){
        refreshThemeIcons();
        refreshChatButtons();
        try{
            org.json.JSONObject m=new ThemeStore(this).manifest();
            org.json.JSONObject v=m.optJSONObject("visuals");
            if(v==null)return;
            themeAccent=themeColor(v,"accent",ICE_BLUE);
            themeMic=Math.max(0,Math.min(3,v.optInt("microphone",0)));
            themeFont=null;
            java.io.File font=new ThemeStore(this).asset("font");
            if(font!=null)try{
                themeFont=android.graphics.Typeface.createFromFile(font);
            }
            catch(Exception ignored){
            }
            themeText=themeColor(v,"text",0xFFE1EAF0);
            if(themeRoot!=null){
                themeRoot.setBackgroundColor(themeColor(v,"background",0xFF071225));
                applyAccents(themeRoot);
            }
            if(v.has("waveform"))selectWave(Math.max(0,Math.min(4,v.optInt("waveform",0))));
            if(liveWave!=null){
                liveWave.accent=themeAccent;
                liveWave.micStyle=themeMic;
                liveWave.invalidate();
            }
        }
        catch(Exception ignored){
        }
    }
    private int themeColor(org.json.JSONObject v,String key,int fallback){
        try{
            return android.graphics.Color.parseColor(v.getString(key));
        }
        catch(Exception e){
            return fallback;
        }
    }
    private void recoverTheme(boolean reset){
        if(!importThemeButton.isEnabled()||!onlineThemeButton.isEnabled())return;
        new android.app.AlertDialog.Builder(this).setTitle(reset?"Restore original Sophie?":"Restore previous theme?").setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->{
            try{
                ThemeStore store=new ThemeStore(this);if(reset)store.reset();else store.rollback();getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().remove("waveStyle").apply();recreate();}
            catch(Exception e){
                themeStatusView.setText(e.getMessage());}
        }
        ).show();
    }
    private Button onlineThemeButton;
    private void downloadTheme() {
        themeDownloadController.downloadTheme(onlineThemeButton, importThemeButton, themeStatusView, this::refreshThemeName, () -> {
            refreshThemeArtwork.run(); applyThemeVisuals(); themePresentation.playThemeSound(); }
        );
    }
    private ThemeGallery dynamicGallery;
    private void addGalleryCard(LinearLayout parent,org.json.JSONObject entry){
        String name=entry.optString("name").replaceFirst("(?i)\\.zip$", "").replace('-', ' ');
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(1);
        int pad=(int)(12*getResources().getDisplayMetrics().density);
        card.setPadding(pad,pad,pad,pad);
        android.widget.ImageView preview=new android.widget.ImageView(this);
        preview.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        preview.setContentDescription(name+" theme preview");
        android.widget.FrameLayout frame=new android.widget.FrameLayout(this);
        android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();
        border.setColor(0xFF102B45);border.setStroke(2,0xFF80CFFF);
        frame.setBackground(border);frame.setPadding(2,2,2,2);
        TextView missing=new TextView(this);missing.setText("Preview unavailable");missing.setGravity(android.view.Gravity.CENTER);missing.setTextColor(0xFFBBDDEE);
        frame.addView(missing,new android.widget.FrameLayout.LayoutParams(-1,-1));
        frame.addView(preview,new android.widget.FrameLayout.LayoutParams(-1,-1));
        dynamicGallery.preview(entry,preview);
        int width=(int)(132*getResources().getDisplayMetrics().density+.5f);
        LinearLayout.LayoutParams previewParams=new LinearLayout.LayoutParams(width,width*2);
        previewParams.gravity=android.view.Gravity.CENTER_HORIZONTAL;
        card.addView(frame,previewParams);
        TextView label=new TextView(this);
        label.setText(name);
        label.setTextSize(20);
        label.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        card.addView(label);
        TextView hint=new TextView(this);
        hint.setText("Tap to apply theme");
        hint.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        card.addView(hint);
        card.setBackgroundColor(0xFF102B45);
        card.setFocusable(true);
        card.setContentDescription(name+". "+hint.getText());
        card.setOnClickListener(v->{
            if(!onlineThemeButton.isEnabled()||!importThemeButton.isEnabled())return;
            dynamicGallery.install(entry,onlineThemeButton,importThemeButton,themeStatusView);
        }
        );
        parent.addView(card,new LinearLayout.LayoutParams(-1,-2));
    }
    private void applyGalleryV2() {
        themeDownloadController.applyGalleryV2(onlineThemeButton, importThemeButton, themeStatusView);
    }
    private TextView themeStatusView,activeThemeView;
    private Button importThemeButton;
    private Runnable refreshThemeArtwork=()->{
    }
    ;
    private void refreshThemeName(){
        try{
            activeThemeView.setText("Current theme: "+new ThemeStore(this).manifest().getString("name"));
        }
        catch(Exception e){
            activeThemeView.setText("Current theme: Standard unavailable");
        }
    }
    private void importTheme(android.content.Intent data) {
        themeDownloadController.importTheme(data, importThemeButton, onlineThemeButton, themeStatusView, this::refreshThemeName, () -> {
            refreshThemeArtwork.run(); applyThemeVisuals(); themePresentation.playThemeSound(); }
        );
    }
    @Override protected void onActivityResult(int request,int result,android.content.Intent data){
        super.onActivityResult(request,result,data);
        if(request==607){
            if(result==RESULT_OK)importTheme(data);
            return;
        }
        if(request==604){
            if(result==RESULT_OK)diagnosticsController.saveDiagnostics(brain, data);
            diagnosticsController.clearPendingExport();
            return;
        }
        if(request==601 && result==RESULT_OK && brain!=null)brain.selected(data);
        if(request==603 && result==RESULT_OK && brain!=null)brain.importSpeech(data);
    }
    @Override public void onCreate(Bundle savedState) {
        setTheme(android.R.style.Theme_Material_NoActionBar);
        super.onCreate(savedState);
        try{ThemeStore store=new ThemeStore(this);if(store.needsStandardMigration())try(java.io.InputStream in=getAssets().open("standard-theme.zip")){store.install(in);}}catch(Exception e){android.util.Log.e("SophieTheme","Standard migration failed",e);}
        VoiceTrace.init(this);VoiceTrace.mark("activity_create");
        if(android.os.Build.VERSION.SDK_INT>=30){
            try{
                android.app.ActivityManager am=getSystemService(android.app.ActivityManager.class);
                if(am!=null){
                    java.util.List<android.app.ApplicationExitInfo> exits=am.getHistoricalProcessExitReasons(getPackageName(),0,1);
                    if(!exits.isEmpty()){
                        android.app.ApplicationExitInfo e=exits.get(0);
                        VoiceTrace.mark("previous_exit reason="+e.getReason()+" status="+e.getStatus()+" timestamp="+e.getTimestamp());
                    }
                }
            }catch(RuntimeException ignored){}
        }
        waveStyle=Math.max(0,Math.min(4,getSharedPreferences("theme_visuals",MODE_PRIVATE).getInt("waveStyle",0)));
        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(0);
        LinearLayout root = new LinearLayout(this);
        themeRoot=root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{
            0xFF020711,0xFF071225,0xFF03040D}
        ));
        LinearLayout tabs = new LinearLayout(this);
        themeTabs=tabs;
        root.addView(tabs);
        android.widget.FrameLayout pages = new android.widget.FrameLayout(this);
        root.addView(pages,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout screen = new LinearLayout(this);
        LinearLayout home = new LinearLayout(this);
        home.setOrientation(1);
        home.setPadding(4,0,4,4);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        LinearLayout logs = new LinearLayout(this);
        logs.setOrientation(1);
        android.widget.ScrollView settingsScroll=new android.widget.ScrollView(this);
        settingsScroll.addView(screen);
        android.widget.ScrollView logScroll=new android.widget.ScrollView(this);
        logScroll.addView(logs);
        LinearLayout diagnostics=new LinearLayout(this);
        diagnostics.setOrientation(1);
        int dp=(int)(16*getResources().getDisplayMetrics().density);
        diagnostics.setPadding(dp,dp,dp,dp);
        TextView diagnosticTitle=new TextView(this);
        diagnosticTitle.setText("Diagnostics");
        diagnosticTitle.setTextSize(24);
        diagnostics.addView(diagnosticTitle);
        Button speedTest=new Button(this);
        speedTest.setText("Run AI speed test");
        diagnostics.addView(speedTest);
        Button exportLogs=new Button(this);
        exportLogs.setText("Export diagnostic logs");
        diagnostics.addView(exportLogs);
        exportLogs.setOnClickListener(v->diagnosticsController.exportDiagnostics(brain));
        speedTest.setOnClickListener(v->{
            if(brain!=null)brain.speedTest(speedTest);}
        );
        TextView diagnosticStatus=new TextView(this);
        diagnosticStatus.setText("Performance measurements are not connected yet.");
        diagnostics.addView(diagnosticStatus);
        android.widget.ScrollView diagnosticScroll=new android.widget.ScrollView(this);
        diagnosticScroll.addView(diagnostics);
        LinearLayout themes=new LinearLayout(this);
        themes.setOrientation(1);
        themes.setPadding(dp,dp,dp,dp);
        TextView themeTitle=new TextView(this);
        themeTitle.setText("Themes");
        themeTitle.setTextSize(28);
        themes.addView(themeTitle);
        TextView activeTheme=new TextView(this);
        activeTheme.setText("Current theme: Original Sophie");
        themes.addView(activeTheme);
        activeThemeView=activeTheme;
        refreshThemeName();
        TextView themeInfo=new TextView(this);
        themeInfo.setText("Themes change artwork and appearance only. Installed artwork remains available offline. Voice, AI and conversation memory are kept separate.");
        themes.addView(themeInfo);
        dynamicGallery=new ThemeGallery(this);
        LinearLayout gallery=new LinearLayout(this);gallery.setOrientation(1);themes.addView(gallery);
        TextView galleryStatus=new TextView(this);themes.addView(galleryStatus);
        LinearLayout themeTools=new LinearLayout(this);themeTools.setOrientation(1);themeTools.setVisibility(android.view.View.GONE);
        Button showThemeTools=new Button(this);showThemeTools.setText("Theme tools");themes.addView(showThemeTools);themes.addView(themeTools);
        showThemeTools.setOnClickListener(v->themeTools.setVisibility(themeTools.getVisibility()==android.view.View.VISIBLE?android.view.View.GONE:android.view.View.VISIBLE));
        Button refreshGallery=new Button(this);refreshGallery.setText("Refresh themes");themeTools.addView(refreshGallery);
        Runnable loadGallery=()->dynamicGallery.refresh(entries->{gallery.removeAllViews();for(int k=0;k<entries.length();k++){org.json.JSONObject entry=entries.optJSONObject(k);if(entry!=null)addGalleryCard(gallery,entry);}},galleryStatus);
        refreshGallery.setOnClickListener(v->loadGallery.run());
        Button downloadTheme=new Button(this);
        downloadTheme.setText("Install Standard Theme");
        onlineThemeButton=downloadTheme;
        themeTools.addView(downloadTheme);
        downloadTheme.setOnClickListener(v->themeDownloadController.applyGalleryV2(onlineThemeButton, importThemeButton, themeStatusView));
        TextView themeStatus=new TextView(this);
        themeStatus.setText("Standard Theme is the only supported theme.");
        themeTools.addView(themeStatus);
        themeStatusView=themeStatus;
        importThemeButton=new Button(this);
        importThemeButton.setText("Install theme ZIP");
        importThemeButton.setVisibility(android.view.View.GONE);
        Button previousTheme=new Button(this);
        previousTheme.setText("Restore previous theme");
        previousTheme.setVisibility(android.view.View.GONE);
        previousTheme.setOnClickListener(v->recoverTheme(false));
        Button resetTheme=new Button(this);
        resetTheme.setText("Restore original Sophie");
        resetTheme.setVisibility(android.view.View.GONE);
        resetTheme.setOnClickListener(v->recoverTheme(true));
        importThemeButton.setOnClickListener(v->{
            android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,607);}
        );
        Button waveChoice=new Button(this);
        waveChoice.setText("Voice waveform style");
        themes.addView(waveChoice);
        android.widget.Switch sounds=new android.widget.Switch(this);
        sounds.setText("Theme notification sounds");
        sounds.setChecked(getSharedPreferences("theme_visuals",MODE_PRIVATE).getBoolean("sounds",false));
        sounds.setOnCheckedChangeListener((b,on)->{
            getSharedPreferences("theme_visuals",MODE_PRIVATE).edit().putBoolean("sounds",on).apply();if(on)themePresentation.playThemeSound();else themePresentation.close();}
        );
        themes.addView(sounds);
        waveChoice.setOnClickListener(v->chooseWave());
        android.widget.ScrollView themeScroll=new android.widget.ScrollView(this);
        themeScroll.addView(themes);
        android.view.View[] views={
            home,settingsScroll,diagnosticScroll,themeScroll}
        ;
        String[] names={
            "Home","Sophie","Diagnostics","Themes"}
        ;

        for(int i=0;i<views.length;i++){
            final int index=i;
            Button tab=new NeonTab(this,i<2?i:i+1);
            tab.setText("");
            tab.setContentDescription(names[i]);
            tab.setTooltipText(names[i]);
            tab.setAllCaps(false);
            tab.setTextSize(19);
            tab.setMinWidth(0);
            tab.setMinimumWidth(0);
            tab.setPadding(0,0,0,0);
            LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,(int)(54*getResources().getDisplayMetrics().density),1);
            tp.setMargins(5,5,5,5);
            tabs.addView(tab,tp);
            pages.addView(views[i],new android.widget.FrameLayout.LayoutParams(-1,-1));
            views[i].setVisibility(i==0?android.view.View.VISIBLE:android.view.View.GONE);
            tab.setSelected(i==0);
            tab.setOnClickListener(v->{
                for(int j=0;j<views.length;j++){
                    views[j].setVisibility(j==index?android.view.View.VISIBLE:android.view.View.GONE);tabs.getChildAt(j).setSelected(j==index);}
                applyAccents(tabs);if(index==3){
                    loadGallery.run();}
            }
            );
        }
        screen.setOrientation(LinearLayout.VERTICAL);
        int inset=(int)(16*getResources().getDisplayMetrics().density);
        logs.setPadding(inset,inset,inset,inset);
        int padding = (int)(24 * getResources().getDisplayMetrics().density);
        screen.setPadding(padding, padding, padding, padding);
        TextView title = new TextView(this);
        title.setText("Sophie settings");
        Button importAlba=new Button(this);
        importAlba.setText("Download compatible Alba voice");
        // R26: accessed through compact Voice control.
        importAlba.setOnClickListener(v->{
            if("Installing".equals(albaImportState))return;
            albaImportState="Installing";
            importAlba.setEnabled(false);
            new Thread(()->{
                String result;
                try{new AlbaModelStore(this).downloadCompatible(progress->{albaImportState=progress;runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())importAlba.setText(progress);});});result="Compatible Alba downloaded. Disable Android diagnostic voice to test.";}
                catch(Exception e){result="Alba download failed: "+e.getMessage();}
                final String message=result;
                albaImportState=message.startsWith("Alba download failed")?message:"Saved locally";
                runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()){importAlba.setEnabled(true);importAlba.setText("Download compatible Alba voice");android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_LONG).show();}});
            },"alba-compatible-download").start();}
        );
        title.setTextSize(28);
        screen.addView(title);
        TextView version = new TextView(this);
        try {
            version.setText("Installed version: " + getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
        }
        catch (android.content.pm.PackageManager.NameNotFoundException e) {
            version.setText("Version unavailable");
        }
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
        }
        catch(Exception ignored){
        }
        Button update = new Button(this);
        update.setText("Check for updates");
        update.setOnClickListener(v -> {
            if (!getPackageManager().canRequestPackageInstalls()) {
                status.setText("Allow installs from this app, then tap Check for updates again.");
                startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + getPackageName())));
                return;
            }
            if (DevelopmentUpdates.pendingInstall(this) || !DevelopmentUpdates.BUSY.compareAndSet(false,true)) { status.setText("Another update operation is running."); return; }
            update.setEnabled(false);
            status.setText("Checking GitHub...");
            progress.setVisibility(android.view.View.VISIBLE);progress.setIndeterminate(true);
            new Thread(() -> {
                java.io.File apk = null;
                try {
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/mathieupoissonemail-gif/PHONE-APP/releases/latest").openConnection();
                    c.setConnectTimeout(15000); c.setReadTimeout(15000);
                    c.setRequestProperty("Accept", "application/vnd.github+json");
                    String json;
                    try (java.io.InputStream in = c.getInputStream(); java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
                        byte[] b = new byte[8192]; int n; while ((n=in.read(b))!=-1) { if(out.size()+n>1024*1024)throw new java.io.IOException("Release metadata too large");out.write(b,0,n); }
                        json=out.toString("UTF-8");
                    }
                    finally {
                        c.disconnect(); }
                    org.json.JSONObject release = new org.json.JSONObject(json);
                    String tag=release.getString("tag_name");
                    if(!tag.matches("build-[0-9]+")||release.optBoolean("draft")||release.optBoolean("prerelease"))throw new java.io.IOException("Invalid stable release");
                    int next = Integer.parseInt(tag.substring(6));
                    int current = getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
                    if (next <= current) {
                        runOnUiThread(() -> {
                            status.setText("Already up to date."); progress.setVisibility(android.view.View.GONE); update.setEnabled(true);}
                        ); return; }
                    org.json.JSONArray assets = release.getJSONArray("assets");
                    String url = null; long expectedSize=-1; String expectedDigest="";
                    for(int i=0;i<assets.length();i++){
                        org.json.JSONObject a=assets.getJSONObject(i);if(a.getString("name").equals("phone-app.apk")) {url=a.getString("browser_download_url");expectedSize=a.optLong("size",-1);expectedDigest=a.optString("digest","");}}
                    if(url==null || !url.equals("https://github.com/mathieupoissonemail-gif/PHONE-APP/releases/download/"+tag+"/phone-app.apk")) throw new java.io.IOException("Update asset unavailable");
                    if(expectedSize<=0||expectedSize>200L*1024*1024||!expectedDigest.matches("sha256:[0-9a-f]{64}"))throw new java.io.IOException("Missing stable APK integrity metadata");
                    java.security.MessageDigest digest=java.security.MessageDigest.getInstance("SHA-256");
                    runOnUiThread(() -> status.setText("Downloading update..."));
                    apk = java.io.File.createTempFile("stable-",".apk",getCacheDir());
                    java.net.HttpURLConnection d=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
                    d.setConnectTimeout(15000);d.setReadTimeout(30000);
                    try(java.io.InputStream in=d.getInputStream();java.io.FileOutputStream out=new java.io.FileOutputStream(apk)){
                        byte[] b=new byte[8192];int n;long total=0;int last=-1;long size=d.getContentLengthLong();while((n=in.read(b))!=-1){
                            total+=n;if(total>expectedSize)throw new java.io.IOException("Update too large");digest.update(b,0,n);out.write(b,0,n);if(size>0){
                                int percent=(int)Math.min(100,total*100/size);if(percent!=last){
                                    last=percent;runOnUiThread(()->{
                                        progress.setIndeterminate(false);progress.setProgress(percent);status.setText("Downloading update: "+percent+"%");}
                                    );}
                            }
                        }
                        if(total!=expectedSize)throw new java.io.IOException("APK size mismatch");
                    }
                    finally{
                        d.disconnect();}
                    StringBuilder actualDigest=new StringBuilder("sha256:");for(byte x:digest.digest())actualDigest.append(String.format(java.util.Locale.ROOT,"%02x",x&255));
                    if(!expectedDigest.equals(actualDigest.toString()))throw new java.io.IOException("APK checksum mismatch");
                    runOnUiThread(()->{
                        progress.setIndeterminate(true);status.setText("Verifying signed update...");}
                    );
                    android.content.pm.PackageInfo candidate=getPackageManager().getPackageArchiveInfo(apk.getPath(),android.content.pm.PackageManager.GET_SIGNATURES);
                    android.content.pm.PackageInfo installed=getPackageManager().getPackageInfo(getPackageName(),android.content.pm.PackageManager.GET_SIGNATURES);
                    if(candidate==null || !getPackageName().equals(candidate.packageName) || candidate.versionCode!=next || next<=installed.versionCode || DevelopmentUpdates.compareVersion(candidate.versionName,installed.versionName)<0 || !java.util.Arrays.equals(candidate.signatures,installed.signatures))throw new java.io.IOException("Update identity or signature mismatch");
                    android.content.pm.PackageInstaller installer=getPackageManager().getPackageInstaller();
                    android.content.pm.PackageInstaller.SessionParams params=new android.content.pm.PackageInstaller.SessionParams(android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                    params.setAppPackageName(getPackageName());
                    int sessionId=installer.createSession(params);
                    try(android.content.pm.PackageInstaller.Session session=installer.openSession(sessionId)){
                        try(java.io.InputStream in=new java.io.FileInputStream(apk);java.io.OutputStream out=session.openWrite("base.apk",0,apk.length())){
                            byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);session.fsync(out);}
                        android.content.Intent callback=new android.content.Intent(this,InstallReceiver.class);
                        android.app.PendingIntent pending=android.app.PendingIntent.getBroadcast(this,sessionId,callback,android.app.PendingIntent.FLAG_UPDATE_CURRENT|android.app.PendingIntent.FLAG_MUTABLE);
                        session.commit(pending.getIntentSender());
                    }
                    catch(Exception e){
                        installer.abandonSession(sessionId);throw e;}
                    runOnUiThread(() -> {
                        status.setText("Confirm installation, then tap Open or reopen Phone App.");progress.setVisibility(android.view.View.GONE);update.setEnabled(true);}
                    );
                }
                catch(Exception e){
                    runOnUiThread(() -> {
                        status.setText("Update failed: "+e.getMessage());progress.setVisibility(android.view.View.GONE);update.setEnabled(true);}
                    );}
                finally { if(apk!=null)apk.delete(); DevelopmentUpdates.BUSY.set(false); }
            }
            ).start();
        }
        );
        screen.addView(update);
        new DevelopmentUpdates(this).attach(screen);
        TextView artStatus=new TextView(this);
        // Legacy artwork status retained for controller compatibility.
        Button retryArt=new Button(this);
        retryArt.setText("Download artwork");
        // R26: legacy artwork retry is superseded by the Themes gallery.
        android.widget.ImageView logo=new android.widget.ImageView(this);
        logo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        logo.setAdjustViewBounds(true);
        home.addView(logo,new LinearLayout.LayoutParams(-1,-2));
        logo.setContentDescription("SOPHIE");
        TextView brandFallback=new TextView(this);
        brandFallback.setText("SOPHIE");
        brandFallback.setTextSize(32);
        brandFallback.setTypeface(null,1);
        brandFallback.setGravity(android.view.Gravity.CENTER);
        brandFallback.setTextColor(ICE_BLUE);
        home.addView(brandFallback,new LinearLayout.LayoutParams(-1,-2));
        TextView brandExpansion=new TextView(this);
        brandExpansion.setText("Smart Offline Personal Hybrid Intelligence Engine");
        brandExpansion.setTextSize(11);
        brandExpansion.setGravity(android.view.Gravity.CENTER);
        brandExpansion.setTextColor(ICE_BLUE);
        home.addView(brandExpansion,new LinearLayout.LayoutParams(-1,-2));
        WaveformView waveform=new WaveformView(this);
        liveWave=waveform;
        waveform.style=waveStyle;
        waveform.setOnLongClickListener(v->{
            selectWave((waveStyle+1)%WAVE_STYLES.length);android.widget.Toast.makeText(this,WAVE_STYLES[waveStyle],android.widget.Toast.LENGTH_SHORT).show();return true;}
        );
        android.widget.ImageView artwork=new android.widget.ImageView(this);
        artwork.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        artwork.setPadding(0,0,0,0);
        try(java.io.InputStream image=artworkController.openArtwork("sophie-scene-1.jpg")){
            artwork.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(image,null));
        }
        catch(java.io.IOException e){
            artwork.setContentDescription("Install Standard theme to display backgrounds");
        }
        artwork.setAdjustViewBounds(true);
        artwork.setMaxHeight((int)(getResources().getDisplayMetrics().heightPixels*0.27f));
        LinearLayout.LayoutParams sceneLayout=new LinearLayout.LayoutParams(-1,-2);
        sceneLayout.gravity=android.view.Gravity.TOP;
        home.addView(artwork,sceneLayout);
        artwork.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        LinearLayout information=new LinearLayout(this);
        information.setOrientation(1);
        information.setPadding(4,4,4,4);
        LinearLayout conversation=new LinearLayout(this);
        conversation.setOrientation(1);
        int chatInset=Math.max(4,inset/3);
        conversation.setPadding(chatInset,chatInset,chatInset,chatInset);
        android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();
        border.setColors(new int[]{
            0xFF101A31,0xFF080E20}
        );
        border.setCornerRadius(inset);
        border.setStroke(Math.max(1,(int)getResources().getDisplayMetrics().density),0xFFFF60EF);
        conversation.setBackground(border);
        conversation.setElevation(8*getResources().getDisplayMetrics().density);
        android.view.View chat=new ChatGlyph(this);
        chat.setContentDescription("Open conversation");
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(inset*3,inset*3);
        cp.setMargins(0,4,inset,4);
        cp.gravity=android.view.Gravity.END;
        home.addView(chat,cp);
        android.widget.ImageView portrait=new android.widget.ImageView(this);
        portrait.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        try(java.io.InputStream image=artworkController.openArtwork("sophie-v15-portrait.jpg")){
            portrait.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(image,null));
        }
        catch(java.io.IOException ignored){
        }
        portrait.setOutlineProvider(new android.view.ViewOutlineProvider(){
            public void getOutline(android.view.View v,android.graphics.Outline o){
                o.setOval(0,0,v.getWidth(),v.getHeight());}
        }
        );
        portrait.setClipToOutline(false);
        android.graphics.drawable.GradientDrawable avatarFrame=new android.graphics.drawable.GradientDrawable();
        avatarFrame.setColor(android.graphics.Color.TRANSPARENT);
        avatarFrame.setCornerRadius(3*getResources().getDisplayMetrics().density);
        avatarFrame.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density)),0x8090CFE8);
        portrait.setForeground(avatarFrame);
        int avatarSize=(int)(96*getResources().getDisplayMetrics().density+.5f);
        LinearLayout.LayoutParams portraitParams=new LinearLayout.LayoutParams(avatarSize,avatarSize);
        portraitParams.gravity=android.view.Gravity.START;
        portraitParams.setMargins(0,0,inset,0);
        Button close=new Button(this);
        themedClose=close;
        close.setText("×");
        close.setContentDescription("Close conversation");
        close.setMinWidth(0);
        close.setMinimumWidth(0);
        close.setMinHeight(0);
        close.setMinimumHeight(0);
        close.setPadding(0,0,0,0);
        close.setGravity(android.view.Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setTextSize(24);
        android.widget.FrameLayout transcriptFrame=new android.widget.FrameLayout(this);
        android.widget.ScrollView scroll=new android.widget.ScrollView(this);
        int closeSize=(int)(40*getResources().getDisplayMetrics().density+.5f);
        scroll.setPadding(0,0,closeSize+chatInset,0);
        scroll.addView(information);
        transcriptFrame.addView(scroll,new android.widget.FrameLayout.LayoutParams(-1,-1));
        transcriptFrame.addView(close,new android.widget.FrameLayout.LayoutParams(closeSize,closeSize,android.view.Gravity.TOP|android.view.Gravity.END));
        conversation.addView(transcriptFrame,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout.LayoutParams overlayParams=new LinearLayout.LayoutParams(-1,0,1.6f);
        overlayParams.setMargins(chatInset,2,chatInset,2);
        home.addView(conversation,overlayParams);
        conversation.setVisibility(android.view.View.VISIBLE);
        chat.setVisibility(android.view.View.GONE);
        home.addView(waveform,new LinearLayout.LayoutParams(-1,(int)(100*getResources().getDisplayMetrics().density)));
        brain=new Brain(this,screen,information,logs);
        TextView albaStatus=new TextView(this);
        screen.addView(albaStatus);
        TextView brainReady=new TextView(this),voskReady=new TextView(this);
        LinearLayout quickControls=new LinearLayout(this);
        quickControls.setOrientation(0);
        quickControls.setBackgroundColor(0xFF101B2D);
        LinearLayout settingsPanel=new LinearLayout(this);settingsPanel.setOrientation(1);android.graphics.drawable.GradientDrawable panelBg=new android.graphics.drawable.GradientDrawable();panelBg.setColor(0xFF101B2D);panelBg.setCornerRadius(12*getResources().getDisplayMetrics().density);panelBg.setStroke(1,0xFF28669A);settingsPanel.setBackground(panelBg);screen.addView(settingsPanel,1);
        TextView settingsHeader=new TextView(this);settingsHeader.setText("⚙ Sophie Settings");settingsHeader.setTextColor(0xFFFFFFFF);settingsHeader.setTextSize(18);settingsHeader.setPadding(12,8,8,8);settingsPanel.addView(settingsHeader);
        android.view.View headerLine=new android.view.View(this);headerLine.setBackgroundColor(0xFF36B9FF);settingsPanel.addView(headerLine,new LinearLayout.LayoutParams(-1,2));settingsPanel.addView(quickControls);
        Button[] compact=new Button[5];
        TextView[] badges=new TextView[5];
        String[] labels={"AI Brain","Groq Brain","Voice","Language","Clear Brain"};
        
        int[] fallbackIcons={android.R.drawable.ic_menu_manage,android.R.drawable.ic_menu_upload,android.R.drawable.ic_btn_speak_now,android.R.drawable.ic_menu_agenda,android.R.drawable.ic_menu_delete};
        Button[] actions={brain.pick,brain.onlineSetup,importAlba,brain.importSpeech,brain.clearMemory};
        for(int k=0;k<5;k++){
            final Button action=actions[k];
            Button b=new Button(this);compact[k]=b;b.setText(labels[k]);b.setAllCaps(false);
            b.setTextSize(11);
            b.setTextColor(0xFFFFFFFF);b.setBackgroundColor(0xFF101B2D);
            String[] artNames={"brain","groq","voice","language","clear_brain"};
            android.graphics.drawable.Drawable icon=null;
            try(java.io.InputStream in=getAssets().open("settings/icon_"+artNames[k]+".png")){icon=android.graphics.drawable.Drawable.createFromStream(in,null);}catch(java.io.IOException ignored){}
            if(icon==null)icon=getDrawable(fallbackIcons[k]);
            if(icon!=null){int size=(int)(42*getResources().getDisplayMetrics().density);icon.setBounds(0,0,size,size);b.setCompoundDrawables(null,icon,null,null);}
            b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,0);
            LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setGravity(android.view.Gravity.CENTER);
            if(k>0){android.view.View separator=new android.view.View(this);separator.setBackgroundColor(0xFF244B68);quickControls.addView(separator,new LinearLayout.LayoutParams(1,-1));}
            quickControls.addView(tile,new LinearLayout.LayoutParams(0,-2,1));
            tile.addView(b,new LinearLayout.LayoutParams(-1,(int)(72*getResources().getDisplayMetrics().density)));
            TextView badge=new TextView(this);badges[k]=badge;badge.setTextSize(9);badge.setGravity(android.view.Gravity.CENTER);tile.addView(badge,new LinearLayout.LayoutParams(-1,-2));
            b.setOnClickListener(v->{if(action.isEnabled())action.performClick();});
            action.setVisibility(android.view.View.GONE);
        }
        if(brain.voice instanceof AlbaSophieVoice){
            AlbaSophieVoice diagnosticVoice=(AlbaSophieVoice)brain.voice;
            android.widget.Switch control=new android.widget.Switch(this);
            control.setText("Diagnostic: use Android voice instead of Alba");
            control.setTextColor(0xFFFFFFFF);
            control.setChecked(diagnosticVoice.androidControl());
            control.setOnCheckedChangeListener((button,checked)->diagnosticVoice.setAndroidControl(checked));
            settingsPanel.addView(control);
            TextView volumeLabel=new TextView(this);volumeLabel.setTextColor(0xFFFFFFFF);volumeLabel.setText("Alba voice gain: "+diagnosticVoice.volumePercent()+"%");settingsPanel.addView(volumeLabel);
            android.widget.SeekBar volume=new android.widget.SeekBar(this);volume.setMax(300);volume.setProgress(diagnosticVoice.volumePercent());volume.setContentDescription("Alba voice gain");settingsPanel.addView(volume);
            volume.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(android.widget.SeekBar bar,int value,boolean fromUser){volumeLabel.setText("Alba voice gain: "+value+"%");if(fromUser)diagnosticVoice.setVolumePercent(value);}
                public void onStartTrackingTouch(android.widget.SeekBar bar){}
                public void onStopTrackingTouch(android.widget.SeekBar bar){}
            });
            Button report=new Button(this);report.setText("Voice diagnostic report");
            report.setOnClickListener(v->{
                String trace=VoiceTrace.report();
                new android.app.AlertDialog.Builder(this).setTitle("Voice diagnostics").setMessage(trace).setPositiveButton("Close",null).setNeutralButton("Copy",(d,w)->{
                    android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    if(clipboard!=null)clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Voice diagnostics",trace));
                }).show();
            });settingsPanel.addView(report);
        }
        compact[4].setContentDescription("Clear saved conversations");
        TextView legend=new TextView(this);legend.setText(android.text.Html.fromHtml("<font color=\"#55CC77\">● Installed</font>　<font color=\"#FFCC66\">● Installing</font>　<font color=\"#BBBBBB\">● Not installed</font>　<font color=\"#FF6666\">● Error</font>",0));legend.setTextSize(10);legend.setGravity(android.view.Gravity.CENTER);settingsPanel.addView(legend);legend.setPadding(0,12,0,12);
        albaStatus.post(new Runnable(){
            public void run(){
                if(isFinishing()||isDestroyed())return;if(brain.voice instanceof AlbaSophieVoice){
                    AlbaSophieVoice v=(AlbaSophieVoice)brain.voice;boolean installed=new AlbaModelStore(MainActivity.this).installed();boolean played=installed&&v.status().equals("Alba playback completed");albaStatus.setText((installed?"✓ Alba files installed":"○ Alba not installed")+" — "+(played?"✓ Voice playback verified":v.status()));albaStatus.setTextColor(played?0xFF55CC77:installed?0xFFFFCC66:0xFFBBBBBB);}
                String modelPath=getPreferences(0).getString("brainPath","");boolean brainInstalled=!modelPath.isEmpty()&&new java.io.File(modelPath).isFile();boolean speechInstalled=new java.io.File(getFilesDir(),"vosk-en/am/final.mdl").isFile()&&new java.io.File(getFilesDir(),"vosk-en/conf/model.conf").isFile();brainReady.setText(brainInstalled?"✓ Offline brain file installed":"○ Offline brain not installed");brainReady.setTextColor(brainInstalled?0xFF55CC77:0xFFBBBBBB);voskReady.setText(speechInstalled?"✓ Vosk speech files installed":"○ Vosk speech not installed");voskReady.setTextColor(speechInstalled?0xFF55CC77:0xFFBBBBBB);boolean[] installed={brainInstalled,!brain.groqKey.isEmpty(),new AlbaModelStore(MainActivity.this).installed(),speechInstalled,true};
                for(int k=0;k<5;k++){int color=installed[k]?0xFF55CC77:0xFFBBBBBB;badges[k].setText(k==4?"Available":k==1?(installed[k]?"Configured":"Not configured"):(installed[k]?"Installed":"Not installed"));String operation=brain.status.getText().toString();String state=null;if(k==0){if(operation.startsWith("Importing brain"))state="Installing";else if(operation.startsWith("Import failed"))state="Error";}if(k==3){if(operation.startsWith("Installing English speech"))state="Installing";else if(operation.startsWith("Speech import failed"))state="Error";}if(k==2&&!albaImportState.isEmpty())state=albaImportState;if(state!=null){color=(state.equals("Error")||state.startsWith("Alba download failed"))?0xFFFF6666:0xFFFFCC66;badges[k].setText(state);}badges[k].setTextColor(k==4?0xFFBBBBBB:color);android.graphics.drawable.GradientDrawable pill=new android.graphics.drawable.GradientDrawable();pill.setColor(0xFF101B2D);pill.setCornerRadius(12*getResources().getDisplayMetrics().density);pill.setStroke(1,k==4?0xFFBBBBBB:color);badges[k].setBackground(pill);compact[k].setEnabled(actions[k].isEnabled());}albaStatus.postDelayed(this,1000);}
        }
        );
        TextView transcript=new TextView(this);
        information.addView(transcript,0);
        brain.chatTranscript=transcript;
        transcript.setText(brain.memory.history());
        brain.userCaption.setTextColor(ICE_BLUE);
        brain.answer.setTextColor(0xFFFFB5F3);
        brain.status.setVisibility(android.view.View.GONE);
        final boolean[] followLatest={true};
        final boolean[] scrollQueued={false};
        final int nearBottom=(int)(48*getResources().getDisplayMetrics().density);
        Runnable scrollLatest=()->{
            if(scrollQueued[0])return;
            scrollQueued[0]=true;
            scroll.post(()->{scrollQueued[0]=false;if(followLatest[0]&&scroll.isShown())scroll.scrollTo(0,Math.max(0,information.getHeight()-scroll.getHeight()+scroll.getPaddingBottom()+scroll.getPaddingTop()));});
        };
        scroll.setOnScrollChangeListener((view,x,y,oldX,oldY)->{
            if(!scroll.isShown())return;
            if(y<oldY)followLatest[0]=false;
            if(information.getHeight()-scroll.getHeight()-y<=nearBottom)followLatest[0]=true;
        });
        information.addOnLayoutChangeListener((view,l,t,r,bt,ol,ot,or,ob)->{if(bt-t!=ob-ot&&followLatest[0])scrollLatest.run();});
        scroll.addOnLayoutChangeListener((view,l,t,r,bt,ol,ot,or,ob)->{if(bt-t!=ob-ot&&followLatest[0])scrollLatest.run();});
        android.text.TextWatcher autoScroll=new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){
            }
            public void onTextChanged(CharSequence s,int start,int before,int count){
                if(followLatest[0])scrollLatest.run();
            }
            public void afterTextChanged(android.text.Editable e){
            }
        }
        ;
        transcript.addTextChangedListener(autoScroll);
        brain.userCaption.addTextChangedListener(autoScroll);
        brain.answer.addTextChangedListener(autoScroll);
        LinearLayout composer=new LinearLayout(this);
        composer.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.FrameLayout floatingLayer=new android.widget.FrameLayout(this);
        floatingLayer.setClickable(false);
        pages.addView(floatingLayer,new android.widget.FrameLayout.LayoutParams(-1,-1));
        android.content.SharedPreferences avatarPrefs=getSharedPreferences("floating_avatar",MODE_PRIVATE);
        float density=getResources().getDisplayMetrics().density;
        final float[] avatarPosition={avatarPrefs.getFloat("x",0f),avatarPrefs.getFloat("y",0.65f)};
        final int[] preferredSize={Math.max(48,Math.min(220,avatarPrefs.getInt("size",96)))};
        android.widget.FrameLayout.LayoutParams floatingParams=new android.widget.FrameLayout.LayoutParams(avatarSize,avatarSize);
        floatingLayer.addView(portrait,floatingParams);
        final boolean[] avatarTyping={false};
        Runnable placeAvatar=()->{
            if(floatingLayer.getWidth()==0||floatingLayer.getHeight()==0)return;
            int size=Math.min(Math.min(floatingLayer.getWidth(),floatingLayer.getHeight()),Math.round(density*(avatarTyping[0]?48:preferredSize[0])));
            int x=Math.round(Math.max(0,Math.min(1,avatarPosition[0]))*Math.max(0,floatingLayer.getWidth()-size));
            int y=avatarTyping[0]?0:Math.round(Math.max(0,Math.min(1,avatarPosition[1]))*Math.max(0,floatingLayer.getHeight()-size));
            if(floatingParams.width!=size||floatingParams.height!=size||floatingParams.leftMargin!=x||floatingParams.topMargin!=y){
                floatingParams.width=size;floatingParams.height=size;floatingParams.leftMargin=x;floatingParams.topMargin=y;portrait.setLayoutParams(floatingParams);
            }
        };
        Runnable saveAvatar=()->avatarPrefs.edit().putFloat("x",avatarPosition[0]).putFloat("y",avatarPosition[1]).putInt("size",preferredSize[0]).apply();
        android.view.ScaleGestureDetector resizeAvatar=new android.view.ScaleGestureDetector(this,new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener(){
            float scale;
            @Override public boolean onScaleBegin(android.view.ScaleGestureDetector d){scale=preferredSize[0];return !avatarTyping[0];}
            @Override public boolean onScale(android.view.ScaleGestureDetector d){scale=Math.max(48,Math.min(220,scale*d.getScaleFactor()));preferredSize[0]=Math.round(scale);placeAvatar.run();return true;}
        });
        portrait.setContentDescription("Sophie avatar. Drag to move, pinch to resize.");
        portrait.setOnTouchListener(new android.view.View.OnTouchListener(){
            float lastX,lastY;boolean multi;
            public boolean onTouch(android.view.View v,android.view.MotionEvent e){
                resizeAvatar.onTouchEvent(e);
                int action=e.getActionMasked();
                if(action==android.view.MotionEvent.ACTION_DOWN){lastX=e.getRawX();lastY=e.getRawY();multi=false;return true;}
                if(e.getPointerCount()>1)multi=true;
                if(action==android.view.MotionEvent.ACTION_MOVE&&!multi&&!avatarTyping[0]){
                    int w=Math.max(1,floatingLayer.getWidth()-portrait.getWidth()),h=Math.max(1,floatingLayer.getHeight()-portrait.getHeight());
                    avatarPosition[0]=Math.max(0,Math.min(1,avatarPosition[0]+(e.getRawX()-lastX)/w));
                    avatarPosition[1]=Math.max(0,Math.min(1,avatarPosition[1]+(e.getRawY()-lastY)/h));
                    lastX=e.getRawX();lastY=e.getRawY();placeAvatar.run();
                }
                if(action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL)saveAvatar.run();
                return true;
            }
        });
        Button resetAvatar=new Button(this);resetAvatar.setText("Reset avatar position and size");
        settingsPanel.addView(resetAvatar);
        resetAvatar.setOnClickListener(v->{avatarPosition[0]=0;avatarPosition[1]=0.65f;preferredSize[0]=96;saveAvatar.run();placeAvatar.run();});
        floatingLayer.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->placeAvatar.run());
        composer.addView(brain.question,new LinearLayout.LayoutParams(0,-2,1));
        themedSend=brain.send;
        brain.send.setText("➤");
        brain.send.setContentDescription("Send message");
        brain.send.setMinWidth(0);
        brain.send.setMinimumWidth(0);
        brain.send.setMinHeight(0);
        brain.send.setMinimumHeight(0);
        brain.send.setPadding(0,0,0,0);
        brain.send.setGravity(android.view.Gravity.CENTER);
        brain.send.setIncludeFontPadding(false);
        brain.send.setTextSize(22);
        composer.addView(brain.send,new LinearLayout.LayoutParams((int)(48*getResources().getDisplayMetrics().density+.5f),(int)(48*getResources().getDisplayMetrics().density+.5f)));
        conversation.addView(composer);
        brain.send.setVisibility(android.view.View.GONE);
        brain.question.setSingleLine(false);
        brain.question.setMaxLines(4);
        brain.question.setHorizontallyScrolling(false);
        brain.question.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEND);
        brain.question.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        brain.question.setSingleLine(false);
        brain.question.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEND);
        brain.question.setOnEditorActionListener((v,action,event)->{
            boolean enter=event!=null&&event.getKeyCode()==android.view.KeyEvent.KEYCODE_ENTER;
            if(action==android.view.inputmethod.EditorInfo.IME_ACTION_SEND||enter){
                if((event==null||event.getAction()==android.view.KeyEvent.ACTION_DOWN)&&brain.send.isEnabled()&&!brain.question.getText().toString().trim().isEmpty())brain.send.performClick();
                return true;
            }
            return false;
        });
        final boolean[] typing={false};
        root.getViewTreeObserver().addOnGlobalLayoutListener(()->{
            android.graphics.Rect visible=new android.graphics.Rect();
            root.getWindowVisibleDisplayFrame(visible);
            boolean keyboard;
            if(android.os.Build.VERSION.SDK_INT>=30&&root.getRootWindowInsets()!=null)
                keyboard=root.getRootWindowInsets().isVisible(android.view.WindowInsets.Type.ime());
            else keyboard=root.getRootView().getHeight()-visible.bottom>150*getResources().getDisplayMetrics().density;
            boolean active=keyboard&&home.isShown()&&conversation.isShown()&&brain.question.hasFocus();
            floatingLayer.setVisibility(home.isShown()&&!active?android.view.View.VISIBLE:android.view.View.GONE);
            if(active==typing[0])return;
            typing[0]=active;
            boolean branded=logo.getDrawable()!=null;
            logo.setVisibility(!active&&branded?android.view.View.VISIBLE:android.view.View.GONE);
            brandFallback.setVisibility(!active&&!branded?android.view.View.VISIBLE:android.view.View.GONE);
            brandExpansion.setVisibility(!active&&!branded?android.view.View.VISIBLE:android.view.View.GONE);
            artwork.setVisibility(active?android.view.View.GONE:android.view.View.VISIBLE);
            waveform.setVisibility(active?android.view.View.GONE:android.view.View.VISIBLE);
            avatarTyping[0]=active;placeAvatar.run();
            if(followLatest[0])scrollLatest.run();
        });
        chat.setOnClickListener(v->{
            followLatest[0]=true;conversation.setVisibility(android.view.View.VISIBLE);portrait.setVisibility(android.view.View.VISIBLE);chat.setVisibility(android.view.View.GONE);scrollLatest.run();}
        );
        close.setOnClickListener(v->{
            conversation.setVisibility(android.view.View.GONE);portrait.setVisibility(android.view.View.VISIBLE);chat.setVisibility(android.view.View.VISIBLE);((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(brain.question.getWindowToken(),0);}
        );
        waveform.state=()->brain.waveformState();
        waveform.audio=()->brain.voice.amplitude();
        waveform.setOnClickListener(v->brain.toggleListening());
        waveform.setContentDescription("Toggle Sophie microphone");
        java.util.Map<String,android.graphics.drawable.Drawable> faces=new java.util.HashMap<>();
        for(String mood:new String[]{
            "calm","happy","playful","thoughtful","listening","mechanic","concerned","surprised","serious","confident","tired","caring","blink","half-blink"}
        ){
            try(java.io.InputStream in=artworkController.openArtwork("sophie-face-"+mood+".jpg")){
                faces.put(mood,android.graphics.drawable.Drawable.createFromStream(in,null));
            }
            catch(java.io.IOException ignored){
            }
        }
        Runnable loadBlinkFrames=()->{
            // Resolve compatible manifest keys without assuming a particular ZIP filename.
            try {
                ThemeStore store=new ThemeStore(this);
                org.json.JSONObject assets=store.manifest().getJSONObject("assets");
                java.util.Iterator<String> keys=assets.keys();
                while(keys.hasNext()){
                    String key=keys.next();
                    if(!key.startsWith("avatar."))continue;
                    String normalized=key.substring(7).toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]","");
                    String slot=normalized.equals("halfblink")||normalized.equals("blinkhalf")?"half-blink":normalized.equals("fullblink")||normalized.equals("blinkfull")||normalized.equals("blinkclosed")?"blink":null;
                    if(slot==null)continue;
                    java.io.File file=store.asset(key);
                    if(file!=null)try(java.io.InputStream in=new java.io.FileInputStream(file)){
                        android.graphics.drawable.Drawable frame=android.graphics.drawable.Drawable.createFromStream(in,null);
                        if(frame!=null)faces.put(slot,frame);
                    }
                }
            }catch(Exception ignored){}
        };
        loadBlinkFrames.run();
        portrait.post(new Runnable(){
            String previous="",candidate="",spokenMood="calm";int lastMode=-1,blinkPhase=0;long candidateSince=0,nextBlink=0,blinkUntil=0;
            public void run(){
                if(isFinishing()||isDestroyed())return;
                long now=android.os.SystemClock.uptimeMillis();int mode=brain.waveformState();
                boolean visible=portrait.isShown()&&hasWindowFocus();
                // Small vertical breathing motion; never change measured avatar size or saved position.
                boolean breathe=visible&&mode==0&&!avatarTyping[0];
                if(android.os.Build.VERSION.SDK_INT>=26&&!android.animation.ValueAnimator.areAnimatorsEnabled())breathe=false;
                float target=breathe?(float)(1.0+0.008*(1.0-Math.cos(2.0*Math.PI*(now%4400L)/4400.0))):1f;
                if(blinkPhase==0){
                    if(breathe)portrait.animate().scaleY(target).setDuration(150).setInterpolator(new android.view.animation.LinearInterpolator()).start();
                    else {portrait.animate().cancel();portrait.setScaleY(1f);}
                }
                if(nextBlink==0)nextBlink=now+3500;
                android.graphics.drawable.Drawable calm=faces.get("calm"),half=faces.get("half-blink"),full=faces.get("blink");
                if(blinkPhase!=0){
                    if(!visible||mode!=0||calm==null||full==null){blinkPhase=0;if(calm!=null)portrait.setImageDrawable(calm);previous="";}
                    else if(now<blinkUntil){portrait.postDelayed(this,Math.max(1,blinkUntil-now));return;}
                    else if(blinkPhase==1){portrait.setImageDrawable(full);blinkPhase=2;blinkUntil=now+100;portrait.postDelayed(this,100);return;}
                    else if(blinkPhase==2&&half!=null){portrait.setImageDrawable(half);blinkPhase=3;blinkUntil=now+60;portrait.postDelayed(this,60);return;}
                    else {blinkPhase=0;portrait.setImageDrawable(calm);previous="calm";}
                }
                if(visible&&mode==0&&now>=nextBlink){
                    nextBlink=now+java.util.concurrent.ThreadLocalRandom.current().nextLong(3000,7001);
                    if(calm!=null&&full!=null){portrait.setImageDrawable(half!=null?half:full);blinkPhase=half!=null?1:2;long duration=half!=null?60:100;blinkUntil=now+duration;portrait.postDelayed(this,duration);return;}
                }
                boolean stateChanged=mode!=lastMode;
                if(mode==3&&stateChanged)spokenMood=AvatarExpression.expressionFor(brain.answer.getText().toString().toLowerCase(java.util.Locale.ROOT));
                String mood=mode==3?spokenMood:mode==1?"listening":mode==2?"thoughtful":"calm";
                lastMode=mode;
                if(!mood.equals(candidate)){candidate=mood;candidateSince=now;}
                if(visible&&(stateChanged||previous.isEmpty()||portrait.getDrawable()==null||(!candidate.equals(previous)&&now-candidateSince>=150))){
                    android.graphics.drawable.Drawable face=faces.get(candidate);
                    if(face==null)face=faces.get("calm");
                    if(face==null)face=portrait.getDrawable();
                    if(face instanceof android.graphics.drawable.TransitionDrawable)face=((android.graphics.drawable.TransitionDrawable)face).getDrawable(1);
                    android.graphics.drawable.Drawable old=portrait.getDrawable();
                    if(old instanceof android.graphics.drawable.TransitionDrawable)old=((android.graphics.drawable.TransitionDrawable)old).getDrawable(1);
                    if(old!=null&&face!=null&&old!=face){
                        android.graphics.drawable.TransitionDrawable transition=new android.graphics.drawable.TransitionDrawable(new android.graphics.drawable.Drawable[]{old,face});
                        transition.setCrossFadeEnabled(true);portrait.setImageDrawable(transition);transition.startTransition(180);
                    }else portrait.setImageDrawable(face);
                    previous=candidate;
                }
                portrait.postDelayed(this,visible?150:1000);
            }
        });
        java.util.List<String> scenes=new java.util.ArrayList<>();
        final int[] sceneIndex={0};
        final long[] nextScene={0};
        final int[] sceneGeneration={0};
        final java.util.concurrent.atomic.AtomicBoolean sceneLoading=new java.util.concurrent.atomic.AtomicBoolean(false);
        artwork.postDelayed(new Runnable(){
            public void run(){
                if(isFinishing()||isDestroyed())return;
                long now=android.os.SystemClock.uptimeMillis();
                if(!artwork.isShown()||!hasWindowFocus()){nextScene[0]=0;}
                else if(nextScene[0]==0){nextScene[0]=now+10000;}
                else if(now>=nextScene[0]){
                    nextScene[0]=now+10000;
                    if(scenes.size()>1&&sceneLoading.compareAndSet(false,true)){
                        final int candidate=(sceneIndex[0]+1)%scenes.size();
                        final String scene=scenes.get(candidate);
                        final int generation=sceneGeneration[0];
                        new Thread(()->{
                        try(java.io.InputStream in=artworkController.openArtwork(scene)){
                            android.graphics.drawable.Drawable incoming=android.graphics.drawable.Drawable.createFromStream(in,null);
                            runOnUiThread(()->{
                            if(isDestroyed()||isFinishing()||generation!=sceneGeneration[0]||!artwork.isShown()||incoming==null)return;
                            sceneIndex[0]=candidate;
                            android.graphics.drawable.Drawable old=artwork.getDrawable();
                            if(old instanceof android.graphics.drawable.TransitionDrawable)old=((android.graphics.drawable.TransitionDrawable)old).getDrawable(1);
                            if(incoming!=null){
                                if(old!=null){
                                    android.graphics.drawable.TransitionDrawable transition=new android.graphics.drawable.TransitionDrawable(new android.graphics.drawable.Drawable[]{old,incoming});
                                    transition.setCrossFadeEnabled(true);artwork.setImageDrawable(transition);transition.startTransition(1000);
                                }else artwork.setImageDrawable(incoming);
                            }
                        });
                        }catch(java.io.IOException ignored){}finally{sceneLoading.set(false);}
                        },"SophieSceneDecode").start();
                    }
                }
                artwork.postDelayed(this,artwork.isShown()&&hasWindowFocus()?1000:5000);
            }
        },1000);
        Runnable reload=()->{
            sceneGeneration[0]++;
            refreshChatButtons();
            faces.clear();
            try(java.io.InputStream in=artworkController.openArtwork("sophie-title.jpg")){
                logo.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,null));
            }
            catch(Exception ignored){
                logo.setImageDrawable(null);
            }
            boolean hasBrand=logo.getDrawable()!=null;
            logo.setVisibility(hasBrand?android.view.View.VISIBLE:android.view.View.GONE);
            brandFallback.setVisibility(hasBrand?android.view.View.GONE:android.view.View.VISIBLE);
            brandExpansion.setVisibility(hasBrand?android.view.View.GONE:android.view.View.VISIBLE);
            try(java.io.InputStream in=artworkController.openArtwork("sophie-scene-1.jpg")){
                artwork.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,null));
            }
            catch(Exception ignored){
            }
            for(String mood:new String[]{
                "calm","happy","playful","thoughtful","listening","mechanic","concerned","surprised","serious","confident","tired","caring","blink","half-blink"}
            ){
                try(java.io.InputStream in=artworkController.openArtwork("sophie-face-"+mood+".jpg")){
                    faces.put(mood,android.graphics.drawable.Drawable.createFromStream(in,null));
                }
                catch(Exception ignored){
                }
            }
            loadBlinkFrames.run();
            if(faces.containsKey("calm"))portrait.setImageDrawable(faces.get("calm"));
            else try(java.io.InputStream in=artworkController.openArtwork("sophie-v15-portrait.jpg")){portrait.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,null));}catch(Exception ignored){portrait.setImageDrawable(null);}
            if(conversation.isShown())portrait.setVisibility(android.view.View.VISIBLE);
            scenes.clear();
            try{
                org.json.JSONObject assets=new ThemeStore(this).manifest().getJSONObject("assets");
                java.util.Iterator<String> keys=assets.keys();
                while(keys.hasNext()){
                    String key=keys.next();
                    if(key.startsWith("background.")&&new ThemeStore(this).asset(key)!=null)scenes.add(key);
                }
            }catch(Exception ignored){}
            if(scenes.isEmpty()){
                try{for(String asset:getAssets().list(""))if(asset.matches("sophie-scene-[0-9]+[.]jpg"))scenes.add(asset);}catch(java.io.IOException ignored){}
            }
            java.util.Collections.sort(scenes);
            sceneIndex[0]=0;nextScene[0]=0;
            if(!scenes.isEmpty()){
                android.content.SharedPreferences scenePrefs=getSharedPreferences("theme_scene_start",MODE_PRIVATE);
                String previousStart=scenePrefs.getString("last_start","");
                java.util.List<String> starts=new java.util.ArrayList<>(scenes);
                if(starts.size()>1)starts.remove(previousStart);
                String selected=starts.get(new java.util.Random().nextInt(starts.size()));
                sceneIndex[0]=scenes.indexOf(selected);
                
                try(java.io.InputStream in=artworkController.openArtwork(selected)){
                    android.graphics.drawable.Drawable first=android.graphics.drawable.Drawable.createFromStream(in,null);
                    if(first!=null){artwork.setImageDrawable(first);scenePrefs.edit().putString("last_start",selected).apply();}
                }catch(java.io.IOException ignored){}
            }
        }
        ;
        refreshThemeArtwork=reload;
        applyThemeVisuals();
        reload.run();
        retryArt.setOnClickListener(v->artworkController.downloadArtwork(artStatus,retryArt,reload));
        artStatus.setText("Choose artwork in Themes.");
        brain.diagnosticView=diagnosticStatus;
        diagnosticStatus.setText("No measurements yet. Ask Sophie a question.");
        // R26: development history tab retired; conversation memory remains on Home.
        title.setTextColor(ICE_BLUE);
        diagnosticTitle.setTextColor(ICE_BLUE);
        applyAccents(root);
        brain.userCaption.setTextColor(ICE_BLUE);
        brain.answer.setTextColor(0xFFE2B4FF);
        setContentView(root);
        if(savedState==null)themePresentation.showThemeStartup();
    }
    @Override protected void onResume(){super.onResume();VoiceTrace.mark("activity_resume");if(brain!=null)brain.setForeground(true);}
    @Override protected void onPause(){VoiceTrace.mark("activity_pause");if(brain!=null)brain.setForeground(false);super.onPause();}
    @Override protected void onStop(){VoiceTrace.mark("activity_stop");super.onStop();}
    @Override protected void onDestroy(){
        VoiceTrace.mark("activity_destroy");
        if(dynamicGallery!=null)dynamicGallery.close();
        themePresentation.close();
        if(brain!=null)brain.close();
        super.onDestroy();
    }
    public static class InstallReceiver extends android.content.BroadcastReceiver {
        @Override public void onReceive(android.content.Context context,android.content.Intent intent){
            int status=intent.getIntExtra(android.content.pm.PackageInstaller.EXTRA_STATUS,-999);
            if(status==android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION){
                android.content.Intent confirm=intent.getParcelableExtra(android.content.Intent.EXTRA_INTENT);
                if(confirm!=null){
                    confirm.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(confirm);
                }
            }
            else if(status!=android.content.pm.PackageInstaller.STATUS_SUCCESS){
                android.widget.Toast.makeText(context,"Installation not completed",android.widget.Toast.LENGTH_LONG).show();
            }
        }
    }
}
