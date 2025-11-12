package VData;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class BitExtractor {

    private static final Charset STRING_ENCODING = StandardCharsets.ISO_8859_1; // temp, have to be an option

    public static Object extractValue(byte[] data, int dtSI, int dtBL, Class<?> type) {
        if (dtBL <= 0) {return null;};


        // Copy into a long
        long value = 0;
        for (int i = 0; i < dtBL; i++) {
            int bytePos = (dtSI + i) / 8;
            int bitPos = 7 - ((dtSI + i) % 8); // Bit MSB-first
            int bit = (data[bytePos] >> bitPos) & 1;
            value = (value << 1) | bit;
        }

        // convert to type
        if (type == Integer.class) {
            return (int) value;
        } else if (type == Boolean.class) {
            return value != 0;
        } else if (type == Float.class) {
            if (dtBL != 32) throw new IllegalArgumentException("Float requires 32 bits");
            return Float.intBitsToFloat((int) value);
        } else if (type == Double.class) {
            if (dtBL != 64) throw new IllegalArgumentException("Double requires 64 bits");
            return Double.longBitsToDouble(value);
        }else if (type == String.class) {
            return extractString(data,dtSI,dtBL);
        } else if (type == HalfFloat.class) {
            return new HalfFloat((short) value);
        }

        throw new IllegalArgumentException("Unsupported target type: " + type.getName());
    }

    private static String extractString( byte[] data, int dtSI, int dtBL ){
        // How many bytes to extract
        int bytesToExtract;

        if (STRING_ENCODING.equals(StandardCharsets.UTF_8)) { // UTF-8
            bytesToExtract = dtBL / 8; 
        } else if (STRING_ENCODING.equals(StandardCharsets.UTF_16) || STRING_ENCODING.equals(StandardCharsets.UTF_16BE) || STRING_ENCODING.equals(StandardCharsets.UTF_16LE)) { // UTF-16
            if (dtBL % 16 != 0) {
                throw new IllegalArgumentException("UTF-16 encodings require bit length to be multiple of 16");
            }
            bytesToExtract = dtBL / 8;
        } else if (STRING_ENCODING.equals(StandardCharsets.ISO_8859_1) || STRING_ENCODING.equals(StandardCharsets.US_ASCII)) { // ascii
            if (dtBL % 8 != 0) {
                throw new IllegalArgumentException("ISO-8859-1 or ASCII require bit length multiple of 8");
            }
            bytesToExtract = dtBL / 8;
        } else {
            throw new UnsupportedOperationException("Unsupported charset: " + STRING_ENCODING.name());
        }

        // extraction
        byte[] stringBytes = new byte[bytesToExtract];
        for (int i = 0; i < bytesToExtract; i++) {
            int byteStartBit = dtSI + (i * 8);
            int b = 0;
            for (int j = 0; j < 8; j++) {
                int bit = (data[(byteStartBit + j) / 8] >> (7 - ((byteStartBit + j) % 8))) & 1;
                b = (b << 1) | bit;
            }
            stringBytes[i] = (byte) b;
        }

        return new String(stringBytes, STRING_ENCODING);
    }
    
}
