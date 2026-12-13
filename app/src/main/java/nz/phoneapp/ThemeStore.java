package nz.phoneapp;
import android.content.Context;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.zip.*;
import org.json.*;
final class ThemeStore {
    private final File root;
    private static final Object LOCK=new Object();
    private static final long MAX=100L*1024*1024, ENTRY=12L*1024*1024;
    ThemeStore(Context c){
        root=new File(c.getFilesDir(),"themes");
    }
    private File active(){
        return new File(root,"active");
    }
    JSONObject manifest() throws Exception {
        synchronized(LOCK){
            recover();
            JSONObject m=read(new File(active(),"manifest.json"));
            if(!ApprovedThemes.manifest(m))throw new IOException("Obsolete theme inactive");
            return m;
        }
    }
    private void recover() throws IOException {
        File old=new File(root,"previous");
        // Never restore an obsolete previous theme automatically.
    }
    boolean needsStandardMigration(){
        try{JSONObject m=manifest();JSONObject a=m.getJSONObject("assets");return ApprovedThemes.STANDARD_NAME.equals(m.optString("name"))&&(asset("avatar.blink-half")==null||asset("avatar.blink-closed")==null||!a.has("avatar.calm"));}catch(Exception e){return true;}
    }
    void reset() throws IOException {
        synchronized(LOCK){
            clear(new File(root,"previous"));
            clear(active());
        }
    }
    void rollback() throws IOException {
        synchronized(LOCK){
            File old=new File(root,"previous");
            if(!old.isDirectory())throw new IOException("No previous theme");
            File discard=new File(root,"discard");
            clear(discard);
            if(active().exists())Files.move(active().toPath(),discard.toPath());
            try{
                Files.move(old.toPath(),active().toPath());
            }
            catch(IOException e){
                if(discard.exists())Files.move(discard.toPath(),active().toPath());
                throw e;
            }
            clear(discard);
        }
    }
    private static JSONObject read(File f)throws Exception{
        if(!f.isFile()||f.length()>65536)throw new IOException("Invalid theme manifest");
        return new JSONObject(new String(Files.readAllBytes(f.toPath()),java.nio.charset.StandardCharsets.UTF_8));
    }
    synchronized File asset(String key){
        try{
            String path=manifest().getJSONObject("assets").getString(key);
            File f=resolve(active(),path);
            return f.isFile()?f:null;
        }
        catch(Exception e){
            return null;
        }
    }
    private static File resolve(File base,String name)throws IOException{
        if(!name.matches("[A-Za-z0-9_./-]{1,180}")||name.startsWith("/")||Arrays.asList(name.split("/")).contains(".."))throw new IOException("Invalid asset path");
        File f=new File(base,name);
        if(!f.getCanonicalPath().startsWith(base.getCanonicalPath()+File.separator))throw new IOException("Unsafe asset path");
        return f;
    }
    void install(InputStream input)throws Exception{
        synchronized(LOCK){
            recover();
            if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Cannot create theme storage");
            File stage=Files.createTempDirectory(root.toPath(),"stage-").toFile();
            File old=new File(root,"previous");
            long total=0;
            int count=0;
            Set<String> seen=new HashSet<>();
            try{
                try(ZipInputStream zip=new ZipInputStream(input)){
                    ZipEntry e;
                    byte[] buffer=new byte[32768];
                    while((e=zip.getNextEntry())!=null){
                        if(++count>180)throw new IOException("Too many theme entries");
                        String entryName=e.getName();
                        if(entryName.equals("Standard-Theme/")&&e.isDirectory())continue;
                        if(entryName.startsWith("Standard-Theme/"))entryName=entryName.substring("Standard-Theme/".length());
                        File f=resolve(stage,entryName);
                        if(!seen.add(f.getCanonicalPath()))throw new IOException("Duplicate entry");
                        if(e.isDirectory())continue;
                        if(!e.getName().matches("(?i).+\\.(json|png|jpg|jpeg|webp|ttf|otf|ogg|wav|mp3)"))throw new IOException("Unsupported theme file");
                        File parent=f.getParentFile();
                        if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("Cannot create asset directory");
                        try(FileOutputStream out=new FileOutputStream(f)){
                            int n;
                            long size=0;
                            while((n=zip.read(buffer))!=-1){
                                size+=n;
                                total+=n;
                                if(size>ENTRY||total>MAX)throw new IOException("Theme exceeds size limit");
                                out.write(buffer,0,n);
                            }
                        }
                        zip.closeEntry();
                    }
                }
                JSONObject m=read(new File(stage,"manifest.json"));
                if(!m.has("assets")) {
                    JSONObject detected=new JSONObject();
                    File[] files=stage.listFiles();
                    if(files!=null)for(File f:files){
                        String n=f.getName();
                        if(!f.isFile())continue;
                        if(n.matches("sophie-scene-[0-9]+\\.(jpg|png|webp|jpeg)"))detected.put("background."+n.substring(13,n.lastIndexOf('.')),n);
                        else if(n.matches("sophie-face-[a-zA-Z0-9_-]+\\.(jpg|png|webp|jpeg)"))detected.put("avatar."+n.substring(12,n.lastIndexOf('.')),n);
                        else if(n.matches("sophie-title\\.(jpg|png|webp|jpeg)"))detected.put("title",n);
                    }
                    m.put("assets",detected);
                    m.put("schema",1);
                    if(m.optString("name").trim().isEmpty())m.put("name","Sophie V2");
                    Files.write(new File(stage,"manifest.json").toPath(),m.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
                if(m.getInt("schema")!=1||!ApprovedThemes.manifest(m))throw new IOException("Unsupported theme schema");
                JSONObject assets=m.getJSONObject("assets");
                if(ApprovedThemes.STANDARD_NAME.equals(m.optString("name"))&&(!"avatars/avatar-blink-half.jpg".equals(assets.optString("avatar.blink-half"))||!"avatars/avatar-blink-closed.jpg".equals(assets.optString("avatar.blink-closed"))))throw new IOException("Standard blink artwork required");
                String[][] optional={{"button.close","button-close.png"},{"button.send","button-send.png"},{"preview","theme-preview.png"},{"icon.brain","icon_brain.png"},{"icon.voice","icon_voice.png"},{"icon.language","icon_language.png"},{"icon.clear_brain","icon_clear_brain.png"}};
                for(String[] pair:optional)if(!assets.has(pair[0])&&new File(stage,pair[1]).isFile())assets.put(pair[0],pair[1]);
                Files.write(new File(stage,"manifest.json").toPath(),m.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                int backgrounds=0,avatars=0;
                Iterator<String> keys=assets.keys();
                while(keys.hasNext()){
                    String k=keys.next();
                    if(k.startsWith("background."))backgrounds++;
                    if(k.startsWith("avatar."))avatars++;
                    File f=resolve(stage,assets.getString(k));
                    if(!f.isFile()||f.length()==0)throw new IOException("Missing asset: "+k);
                    if(k.startsWith("background.")||k.startsWith("avatar.")||k.startsWith("icon.")||k.equals("title")||k.equals("startup")||k.startsWith("button.")||k.equals("preview")){
                        android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();
                        o.inJustDecodeBounds=true;
                        android.graphics.BitmapFactory.decodeFile(f.getPath(),o);
                        if(o.outWidth<1||o.outHeight<1||o.outWidth>4096||o.outHeight>4096||(long)o.outWidth*o.outHeight>12000000)throw new IOException("Invalid image: "+k);
                    }
                }
                if(backgrounds<1||avatars<1)throw new IOException("Theme needs at least one background and avatar");
                if(backgrounds>20||avatars>20)throw new IOException("Too many artwork slots");
                if(old.exists()&&!active().exists())Files.move(old.toPath(),active().toPath());
                clear(old);
                if(active().exists())Files.move(active().toPath(),old.toPath());
                try{
                    Files.move(stage.toPath(),active().toPath(),StandardCopyOption.ATOMIC_MOVE);
                }
                catch(Exception e){
                    if(old.exists()&&!active().exists())Files.move(old.toPath(),active().toPath());
                    throw e;
                }
            }
            finally{
                clear(stage);
            }
        }
    }
    private static void clear(File f)throws IOException{
        if(f.isDirectory()){
            File[] children=f.listFiles();
            if(children==null)throw new IOException("Cannot list theme files");
            for(File c:children)clear(c);
        }
        if(f.exists()&&!f.delete())throw new IOException("Cannot remove theme file");
    }
}
