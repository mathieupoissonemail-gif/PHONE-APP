package nz.phoneapp;
import android.content.Context;
import org.json.*;
final class ConversationMemory {
    private final android.content.SharedPreferences prefs;
    ConversationMemory(Context c){
        prefs=c.getSharedPreferences("sophie_memory",Context.MODE_PRIVATE);
    }
    private JSONArray read(){
        try{
            return new JSONArray(prefs.getString("turns","[]"));
        }
        catch(JSONException e){
            return new JSONArray();
        }
    }
    private static final String[] KEYS={
        "favorite color","daughter's name","my name","dog's name"}
    ;
    private String normalize(String s){
        return s.toLowerCase(java.util.Locale.ROOT).replace("favourite","favorite").replace("colour","color").replace("’","'").trim();
    }
    private String canonical(String s){
        s=normalize(s).replaceAll("^(my |the )","").replaceAll("[.!?]+$","").trim();
        if(s.equals("daughters name")||s.equals("daughter name"))return "daughter's name";
        if(s.equals("dogs name")||s.equals("dog name"))return "dog's name";
        return s.equals("name")?"my name":s;
    }
    private java.util.Map<String,String> facts(){
        java.util.Map<String,String> m=new java.util.TreeMap<>();
        for(java.util.Map.Entry<String,?> e:prefs.getAll().entrySet())if(e.getKey().startsWith("fact:")&&e.getValue() instanceof String)m.put(e.getKey().substring(5),(String)e.getValue());
        return m;
    }
    synchronized String prompt(String q){
        return "Persistent user memory (current facts only): "+new JSONObject(facts()).toString()+"\nCurrent human message: "+q;
    }
    private String value(String k,String v){
        v=v.trim().replaceAll("[.!]+$","");
        if(k.contains("name")&&!v.isEmpty()){
            if(v.matches("(?i)[a-z](?:[ ,\\-]+[a-z]){1,30}"))v=v.replaceAll("[ ,\\-]+","").toLowerCase(java.util.Locale.ROOT);
            v=Character.toUpperCase(v.charAt(0))+v.substring(1);
        }
        return v;
    }
    private String mutate(String k,String v){
        k=canonical(k);
        focus(k);
        if(k.isEmpty()||k.length()>100||v!=null&&(v.isEmpty()||v.length()>300))return "Please specify the memory and its correct value.";
        android.content.SharedPreferences.Editor e=prefs.edit();
        if(v==null)e.remove("fact:"+k);
        else e.putString("fact:"+k,value(k,v));
        // Remove stale conversational context so deleted or superseded facts cannot be recalled.
        if(v==null||prefs.contains("fact:"+k))e.remove("turns");
        if(!e.commit())return "I couldn't save that memory change.";
        return v==null?"I've removed that memory.":"I've saved your "+(k.equals("my name")?"name":k)+" as "+value(k,v)+".";
    }
    private String lastFact(){
        return prefs.getString("last_fact","");
    }
    private void focus(String k){
        prefs.edit().putString("last_fact",k).apply();
    }
    synchronized String directReply(String q){
        String s=q.trim().replace("’","'");
        java.util.regex.Matcher m;
        String lower=normalize(s);
        String focused=lastFact();
        if(lower.matches(".*\\b(daughter|daughters|daughter's)\\b.*")&&lower.contains("name")){
            focused="daughter's name";
            focus(focused);
        }
        if(!focused.isEmpty()&&!s.contains("?")){
            m=java.util.regex.Pattern.compile("(?i)^(?:(?:no|actually|sorry|that's wrong|that is wrong)[,.! ]+)*(?:(?:her|his|the|my daughter's|my dog's) name is|correct name is|change it to|correct it to|update it to)\\s+(.+)$").matcher(s);
            if(m.matches()){
                if(lower.contains("her name is")&&!focused.equals("daughter\'s name")&&!focused.contains("name"))return "Whose name should I update?";
                String v=m.group(1).replaceFirst("(?i)[, ]+(?:just like|like|not|spelled|please remember)\\b.*$","").trim();
                return mutate(focused,v);
            }
            if(lower.matches("^(?:no[, ]+)?(?:that's|that is|it is|it's) (?:wrong|incorrect|not right)[.!]?$"))return "What is the correct "+focused+"?";
        }
        m=java.util.regex.Pattern.compile("(?i)^(?:please\\s+)?(?:forget|delete|remove)\\s+(?:the memory of\\s+|that\\s+)?(?:my\\s+)?(.+?)[.!]?$").matcher(s);
        if(m.matches()){
            String k=canonical(m.group(1));
            if(!facts().containsKey(k))return "I couldn't find that saved memory. Which fact should I remove?";
            return mutate(k,null);
        }
        m=java.util.regex.Pattern.compile("(?i)^(?:please\\s+)?(?:change|update|correct|replace)\\s+(?:my\\s+)?(.+?)\\s+(?:to|with)\\s+(.+?)[.!]?$").matcher(s);
        if(m.matches()&&!s.contains("?"))return mutate(m.group(1),m.group(2));
        m=java.util.regex.Pattern.compile("(?i)^(?:actually[, ]+|no[, ]+|remember(?: that)?\\s+|please remember(?: that)?\\s+)?my\\s+(.+?)\\s+is\\s+(.+?)[.!]?$").matcher(s);
        if(m.matches()&&!s.contains("?"))return mutate(m.group(1),m.group(2));
        m=java.util.regex.Pattern.compile("(?i)^(?:what is|what's|do you remember|do you know)\\s+my\\s+(.+?)[?!.]?$").matcher(s);
        if(m.matches()){
            String k=canonical(m.group(1));
            focus(k);
            String v=facts().get(k);
            if(v==null)return "I don't have that saved yet.";
            if(v!=null)return "Your "+(k.equals("my name")?"name":k)+" is "+v+".";
        }
        return null;
    }
    synchronized org.json.JSONArray onlineMessages(String q) throws JSONException {
        org.json.JSONArray messages=new org.json.JSONArray();
        messages.put(new JSONObject().put("role","system").put("content","You are Sophie, a friendly AI assistant. Answer naturally and concisely. Never invent personal facts. The human is a separate person. You have persistent local memory supplied below. Acknowledge it accurately, use saved facts in general questions, and use recent dialogue for follow-ups. Earlier assistant replies are not proof of personal facts. Never claim a memory was changed unless the app confirms it. If a correction is ambiguous, ask the user to state the exact fact and new value. "+prompt("")));
        JSONArray a=read();
        for(int i=Math.max(0,a.length()-6);i<a.length();i++){
            JSONObject t=a.optJSONObject(i);
            if(t==null)continue;
            messages.put(new JSONObject().put("role","user").put("content",limit(t.optString("q"),600)));
            messages.put(new JSONObject().put("role","assistant").put("content",limit(t.optString("a"),900)));
        }
        messages.put(new JSONObject().put("role","user").put("content",q));
        return messages;
    }
    synchronized void add(String q,String a){
        try{
            JSONArray old=read(),next=new JSONArray();
            for(int i=Math.max(0,old.length()-19);i<old.length();i++)next.put(old.get(i));
            next.put(new JSONObject().put("q",limit(q,1000)).put("a",limit(a,2000)));
            prefs.edit().putString("turns",next.toString()).apply();
        }
        catch(JSONException e){
            throw new IllegalStateException(e);
        }
    }
    private String limit(String s,int n){
        return s.length()>n?s.substring(0,n):s;
    }
    synchronized void clear(){
        prefs.edit().clear().apply();
    }
    synchronized String history(){
        JSONArray a=read();
        StringBuilder b=new StringBuilder();
        for(int i=0;i<a.length();i++){
            JSONObject t=a.optJSONObject(i);
            if(t!=null)b.append("You: ").append(t.optString("q")).append("\nSophie: ").append(t.optString("a")).append("\n\n");
        }
        return b.toString();
    }
}
