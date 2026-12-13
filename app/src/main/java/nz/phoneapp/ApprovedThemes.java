package nz.phoneapp;
import org.json.JSONObject;
final class ApprovedThemes {
    static final String STANDARD_NAME="Standard Theme";
    static final String STANDARD_FILE="Standard-Theme.zip";
    static final String STANDARD_BLOB="f87971d0563f6a5dd79090424d4c8becd33afca6";
    static final String STANDARD_SHA256="6bd9423018a4d6f8274d34f68e478993772118028bc70e0c9ef2eede4e1499d6";
    static final long STANDARD_SIZE=4214111L;
    private static final String[][] PACKAGES={{STANDARD_NAME,STANDARD_FILE,STANDARD_BLOB,Long.toString(STANDARD_SIZE)}};
    static boolean catalog(JSONObject e){
        for(String[] p:PACKAGES)if(p[1].equals(e.optString("name"))&&p[2].equals(e.optString("sha"))&&Long.parseLong(p[3])==e.optLong("size"))return true;
        return false;
    }
    static boolean manifest(JSONObject m){
        for(String[] p:PACKAGES)if(p[0].equals(m.optString("name")))return true;
        return false;
    }
    private ApprovedThemes(){}
}
