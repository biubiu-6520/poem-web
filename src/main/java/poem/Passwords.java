package poem;

import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;

public final class Passwords {
    static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b)
            s.append(String.format("%02x", x & 255));
        return s.toString();
    }

    static byte[] unhex(String s) {
        byte[] b = new byte[s.length() / 2];
        for (int i = 0; i < b.length; i++)
            b[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        return b;
    }

    static byte[] derive(String p, byte[] salt) throws Exception {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(p.toCharArray(), salt, 120000, 256)).getEncoded();
    }

    public static String hash(String p) throws Exception {
        byte[] s = new byte[16];
        new SecureRandom().nextBytes(s);
        return hex(s) + ":" + hex(derive(p, s));
    }

    public static boolean verify(String p, String h) {
        try {
            String[] a = h.split(":");
            return MessageDigest.isEqual(unhex(a[1]), derive(p, unhex(a[0])));
        } catch (Exception e) {
            return false;
        }
    }
}
