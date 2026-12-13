package nz.phoneapp;

import java.io.*;
import java.security.MessageDigest;

final class ApkDelta {
    private static final long LIMIT = 200L * 1024 * 1024;
    private ApkDelta() {}
    static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[65536];
            int n;
            while ((n = in.read(buffer)) != -1) digest.update(buffer, 0, n);
        }
        StringBuilder hex = new StringBuilder();
        for (byte x : digest.digest()) hex.append(String.format(java.util.Locale.ROOT, "%02x", x & 255));
        return hex.toString();
    }
    static void apply(File base, File patch, File output, String baseHash,
                      String patchHash, String targetHash, long expected) throws Exception {
        if (base.getCanonicalFile().equals(output.getCanonicalFile()) ||
            patch.getCanonicalFile().equals(output.getCanonicalFile()))
            throw new IOException("Delta output aliases input");
        if (expected <= 0 || expected > LIMIT || base.length() <= 0 ||
            base.length() > LIMIT || patch.length() <= 0 || patch.length() >= expected)
            throw new IOException("Delta size outside bounds");
        if (!sha256(base).equals(baseHash) || !sha256(patch).equals(patchHash))
            throw new IOException("Delta input integrity mismatch");
        boolean success = false;
        try {
            try (RandomAccessFile source = new RandomAccessFile(base, "r");
                 DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(patch)));
                 BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(output))) {
                if (in.readInt() != 0x53504431 || in.readLong() != expected)
                    throw new IOException("Invalid delta header");
                byte[] buffer = new byte[65536];
                long written = 0;
                while (true) {
                    int op = in.readUnsignedByte();
                    if (op == 'E') {
                        if (written != expected || in.read() != -1)
                            throw new IOException("Invalid delta termination");
                        break;
                    }
                    long offset = op == 'C' ? in.readLong() : 0;
                    if (op != 'C' && op != 'L') throw new IOException("Unknown delta operation");
                    int count = in.readInt();
                    if (count <= 0 || count > expected - written)
                        throw new IOException("Invalid delta length");
                    if (op == 'C') {
                        if (offset < 0 || offset > source.length() || count > source.length() - offset)
                            throw new IOException("Invalid delta source range");
                        source.seek(offset);
                    }
                    int remaining = count;
                    while (remaining > 0) {
                        int n = Math.min(remaining, buffer.length);
                        if (op == 'C') source.readFully(buffer, 0, n);
                        else in.readFully(buffer, 0, n);
                        out.write(buffer, 0, n);
                        remaining -= n;
                    }
                    written += count;
                }
            }
            if (output.length() != expected || !sha256(output).equals(targetHash))
                throw new IOException("Reconstructed APK integrity mismatch");
            success = true;
        } finally {
            if (!success) output.delete();
        }
    }
}
