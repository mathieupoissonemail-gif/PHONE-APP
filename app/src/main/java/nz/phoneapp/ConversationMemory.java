package nz.phoneapp;
import android.content.Context;
import org.json.*;
final class ConversationMemory {
 private final android.content.SharedPreferences prefs;
 ConversationMemory(Context c){prefs=c.getSharedPreferences("sophie_memory",Context.MODE_PRIVATE);}
 private JSONArray read(){try{return new JSONArray(prefs.getString("turns","[]"));}catch(JSONException e){return new JSONArray();}}
 synchronized String prompt(String q){JSONArray a=read();StringBuilder b=new StringBuilder();for(int i=Math.max(0,a.length()-4);i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t!=null)b.append("User: ").append(t.optString("q")).append("\nAssistant: ").append(t.optString("a")).append("\n");}return b.length()==0?q:"Previous conversation (context only):\n"+b+"\nCurrent user question: "+q;}
 synchronized void add(String q,String a){try{JSONArray old=read(),next=new JSONArray();for(int i=Math.max(0,old.length()-19);i<old.length();i++)next.put(old.get(i));next.put(new JSONObject().put("q",limit(q,1000)).put("a",limit(a,2000)));prefs.edit().putString("turns",next.toString()).apply();}catch(JSONException e){throw new IllegalStateException(e);}}
 private String limit(String s,int n){return s.length()>n?s.substring(0,n):s;}
 synchronized void clear(){prefs.edit().remove("turns").apply();}
 synchronized String history(){JSONArray a=read();StringBuilder b=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t!=null)b.append("You: ").append(t.optString("q")).append("\nSophie: ").append(t.optString("a")).append("\n\n");}return b.toString();}
}
