package nz.phoneapp;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
final class SophieMemory {
    private final SharedPreferences store;
    private static final int MAX_TURNS=100;
    SophieMemory(Context context){
        store=context.getSharedPreferences("sophie_memory",Context.MODE_PRIVATE);
    }
    private JSONArray read(){
        try{
            return new JSONArray(store.getString("turns","[]"));
        }
        catch(Exception e){
            return new JSONArray();
        }
    }
    synchronized void remember(String question,String answer){
        try{
            JSONArray old=read(), next=new JSONArray();
            for(int i=Math.max(0,old.length()-MAX_TURNS+1);i<old.length();i++)next.put(old.getJSONObject(i));
            next.put(new JSONObject().put("question",question).put("answer",answer).put("time",System.currentTimeMillis()));
            store.edit().putString("turns",next.toString()).apply();
        }
        catch(org.json.JSONException e){
            android.util.Log.w("SophieMemory","Could not store conversation",e);
        }
    }
    synchronized String recentContext(int maxChars){
        JSONArray turns=read();
        StringBuilder result=new StringBuilder();
        for(int i=turns.length()-1;i>=0;i--){
            JSONObject t=turns.optJSONObject(i);
            if(t==null)continue;
            String entry="User: "+t.optString("question")+"\nSophie: "+t.optString("answer")+"\n";
            if(result.length()+entry.length()>maxChars)break;
            result.insert(0,entry);
        }
        return result.toString();
    }
    synchronized void clear(){
        store.edit().remove("turns").apply();
    }
}
