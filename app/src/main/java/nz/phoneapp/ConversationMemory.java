package nz.phoneapp;
import android.content.Context;
import org.json.*;
final class ConversationMemory {
 private final android.content.SharedPreferences prefs;
 ConversationMemory(Context c){prefs=c.getSharedPreferences("sophie_memory",Context.MODE_PRIVATE);}
 private JSONArray read(){try{return new JSONArray(prefs.getString("turns","[]"));}catch(JSONException e){return new JSONArray();}}
 synchronized String prompt(String q){JSONArray a=read();StringBuilder b=new StringBuilder();for(int i=Math.max(0,a.length()-20);i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t==null)continue;String s=t.optString("q");if(s.matches("(?i)^(my |i have |i am |i live |i like |i love ).*")&&!s.matches("(?i).*\\b(what|who|where|when|why|how|do you|can you)\\b.*")&&!s.contains("?")){b.append(limit(s,140)).append("\n");if(b.length()>450)b.delete(0,b.indexOf("\n")+1);}}return (b.length()==0?"":"Earlier statements by the human (not Sophie):\n"+b+"\n")+"Current human message: "+q;}
 private static final String[] KEYS={"favorite color","daughter's name","my name"};
 private String factKey(String q){String s=q.toLowerCase(java.util.Locale.ROOT).replace("favourite","favorite").replace("colour","color").replace("’","'");if(s.contains("favorite color"))return KEYS[0];if(s.contains("daughter")&&s.contains("name"))return KEYS[1];if(s.contains("my name"))return KEYS[2];return null;}
 private String explicitValue(String q,String key){String s=q.trim().replace("’","'");String pattern=key.equals(KEYS[0])?"(?i)^my favou?rite colou?r is (.+)$":key.equals(KEYS[1])?"(?i)^my daughter(?:'s|s) name is (.+)$":"(?i)^my name is (.+)$";java.util.regex.Matcher m=java.util.regex.Pattern.compile(pattern).matcher(s);if(!m.matches()||s.contains("?"))return null;String value=m.group(1).trim().replaceAll("[.!]+$","");return value.isEmpty()||value.length()>80?null:value;}
 synchronized String directReply(String q){String key=factKey(q);if(key==null)return null;String value=explicitValue(q,key);if(value!=null){prefs.edit().putString("fact:"+key,value).apply();return "I'll remember that.";}String lower=q.toLowerCase(java.util.Locale.ROOT);if(!(lower.contains("what")||lower.contains("know")||lower.contains("remember")))return null;value=prefs.getString("fact:"+key,null);if(value==null){JSONArray a=read();for(int i=a.length()-1;i>=0;i--){JSONObject t=a.optJSONObject(i);if(t!=null&&(value=explicitValue(t.optString("q"),key))!=null)break;}}if(value==null)return "I don't know yet. Please tell me.";return key.equals(KEYS[0])?"Your favorite color is "+value+".":key.equals(KEYS[1])?"Your daughter's name is "+value+".":"Your name is "+value+".";}
 synchronized org.json.JSONArray onlineMessages(String q) throws JSONException {
 org.json.JSONArray messages=new org.json.JSONArray();
 messages.put(new JSONObject().put("role","system").put("content","You are Sophie, a friendly AI assistant. Answer naturally and concisely. Never invent personal facts. The human is a separate person. Earlier assistant replies are not proof of personal facts. "+prompt("")));
 JSONArray a=read();for(int i=Math.max(0,a.length()-6);i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t==null)continue;messages.put(new JSONObject().put("role","user").put("content",limit(t.optString("q"),600)));messages.put(new JSONObject().put("role","assistant").put("content",limit(t.optString("a"),900)));}
 messages.put(new JSONObject().put("role","user").put("content",q));return messages;
 }
 synchronized void add(String q,String a){try{JSONArray old=read(),next=new JSONArray();for(int i=Math.max(0,old.length()-19);i<old.length();i++)next.put(old.get(i));next.put(new JSONObject().put("q",limit(q,1000)).put("a",limit(a,2000)));prefs.edit().putString("turns",next.toString()).apply();}catch(JSONException e){throw new IllegalStateException(e);}}
 private String limit(String s,int n){return s.length()>n?s.substring(0,n):s;}
 synchronized void clear(){prefs.edit().clear().apply();}
 synchronized String history(){JSONArray a=read();StringBuilder b=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t!=null)b.append("You: ").append(t.optString("q")).append("\nSophie: ").append(t.optString("a")).append("\n\n");}return b.toString();}
}
