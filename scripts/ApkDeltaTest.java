package nz.phoneapp;
import java.io.*;
import java.nio.file.*;
public class ApkDeltaTest {
    public static void main(String[] args) throws Exception {
        File base=new File(args[0]), target=new File(args[1]), patch=new File(args[2]), out=new File(args[3]);
        String b=ApkDelta.sha256(base), t=ApkDelta.sha256(target), p=ApkDelta.sha256(patch);
        ApkDelta.apply(base,patch,out,b,p,t,target.length());
        if(Files.mismatch(target.toPath(),out.toPath())!=-1) throw new AssertionError("Reconstruction mismatch");
        out.delete();
        reject(base,patch,out,"0".repeat(64),p,t,target.length());
        reject(base,patch,out,b,"0".repeat(64),t,target.length());
        reject(base,patch,out,b,p,"0".repeat(64),target.length());
        byte[] bytes=Files.readAllBytes(patch.toPath());
        Path copy=Files.createTempFile(out.toPath().toAbsolutePath().getParent(),"negative-", ".spd");
        try {
            Files.write(copy,java.util.Arrays.copyOf(bytes,bytes.length-1));
            reject(base,copy.toFile(),out,b,ApkDelta.sha256(copy.toFile()),t,target.length());
            bytes[0]^=1;
            Files.write(copy,bytes);
            reject(base,copy.toFile(),out,b,ApkDelta.sha256(copy.toFile()),t,target.length());
        } finally { Files.deleteIfExists(copy); }
        if(!p.equals(ApkDelta.sha256(patch))) throw new AssertionError("Patch modified");
        System.out.println("Delta reconstruction and rejection checks passed");
    }
    static void reject(File b,File p,File o,String bh,String ph,String th,long n)throws Exception {
        try { ApkDelta.apply(b,p,o,bh,ph,th,n); }
        catch(IOException expected){if(o.exists())throw new AssertionError("Partial output retained");return;}
        throw new AssertionError("Invalid patch accepted");
    }
}
