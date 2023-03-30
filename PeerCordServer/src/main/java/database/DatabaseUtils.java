package database;

public class DatabaseUtils {
    private static final char[] HEX_ARRAY = "0123456789ABCDEF".toCharArray();
    /**
     * Converts a byte array to a hex string
     * This code is from this answer on stackoverflow https://stackoverflow.com/a/9855338 because it's apparently
     * really fast
     * @param bytes the raw bytes
     * @return the hexadecimal representation of said bytes as a String
     */
    public static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int j = 0; j < bytes.length; j++) {
            int v = bytes[j] & 0xFF;
            hexChars[j * 2] = HEX_ARRAY[v >>> 4];
            hexChars[j * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }
}
