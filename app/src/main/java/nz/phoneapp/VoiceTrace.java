package nz.phoneapp;
final class VoiceTrace {
    private static android.content.SharedPreferences prefs;
    static synchronized void init(android.content.Context c){prefs=c.getApplicationContext().getSharedPreferences("voice_trace",0);}
    static synchronized void mark(String phase){
        android.util.Log.i("SophieVoiceTrace",phase);
        if(prefs==null)return;
        String s=prefs.getString("report","")+System.currentTimeMillis()+" "+phase+"\n";
        if(s.length()>12000)s=s.substring(s.indexOf('\n',s.length()-12000)+1);
        prefs.edit().putString("report",s).commit();
    }
    static synchronized String report(){return prefs==null?"No diagnostics":prefs.getString("report","No diagnostics");}
}
