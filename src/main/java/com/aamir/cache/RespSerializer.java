package com.aamir.cache;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class RespSerializer {

    private RespSerializer() {
        // Utility class: no instances required.
    }

    public static byte[] simpleString(String value) {
        return encode("+" + value + "\r\n");
    }

    /**
     * Serializes a RESP simple error.
     *
     * RESP simple errors are "-<message>\r\n". The message may begin with an
     * uppercase error code (ERR, WRONGTYPE, NOAUTH, ...) followed by a space
     * and a human-readable description, per Redis convention. This method
     * does NOT inject a code: the caller is responsible for supplying the
     * complete message, including any error code.
     */
    public static byte[] error(String message) {
        if (message == null) {
            message = "ERR unknown error";
        }
        return encode("-" + message + "\r\n");
    }

    public static byte[] integer(long value) {
        return encode(":" + value + "\r\n");
    }

    public static byte[] bulkString(String value) {

        if (value == null) {
            return nullBulkString();
        }

        byte[] data = value.getBytes(StandardCharsets.UTF_8);

        byte[] header = encode("$" + data.length + "\r\n");
        byte[] ending = encode("\r\n");

        return combine(header, data, ending);
    }

    public static byte[] nullBulkString() {
        return encode("$-1\r\n");
    }

    public static byte[] array(List<String> values) {

        if (values == null) {
            return encode("*-1\r\n");
        }

        byte[] header = encode("*" + values.size() + "\r\n");

        byte[][] elements = new byte[values.size() + 1][];

        elements[0] = header;

        for (int i = 0; i < values.size(); i++) {
            elements[i + 1] = bulkString(values.get(i));
        }

        return combine(elements);
    }

    private static byte[] encode(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] combine(byte[]... parts) {

        int totalLength = 0;

        for (byte[] part : parts) {
            totalLength += part.length;
        }

        byte[] result = new byte[totalLength];

        int position = 0;

        for (byte[] part : parts) {
            System.arraycopy(
                    part, 0,
                    result, position,
                    part.length
            );

            position += part.length;
        }

        return result;
    }
}