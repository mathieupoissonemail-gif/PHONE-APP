package nz.phoneapp;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;
final class AlbaTokens {
    static void prepare(File config, File output) throws Exception {
        JSONObject map=new JSONObject(new String(Files.readAllBytes(config.toPath()),StandardCharsets.UTF_8)).getJSONObject("phoneme_id_map");
        TreeMap<Integer,String> tokens=new TreeMap<>();
        Iterator<String> keys=map.keys();
        while(keys.hasNext()){
            String token=keys.next();
            JSONArray ids=map.getJSONArray(token);
            if(ids.length()!=1)throw new IOException("Unsupported phoneme mapping");
            int id=ids.getInt(0);
            if(id<0||id>65535||token.indexOf(10)>=0||token.indexOf(13)>=0)throw new IOException("Invalid phoneme");
            if(tokens.put(id,token)!=null)throw new IOException("Duplicate token ID");
        }
        if(tokens.isEmpty())throw new IOException("Empty token map");
        try(BufferedWriter w=Files.newBufferedWriter(output.toPath(),StandardCharsets.UTF_8)){
            for(Map.Entry<Integer,String> e:tokens.entrySet()){
                w.write(e.getValue()+" "+e.getKey());
                w.newLine();
            }
        }
    }
}
