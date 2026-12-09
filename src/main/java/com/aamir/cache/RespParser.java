
package com.aamir.cache;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RespParser {

    private static final int MAX_ARRAY_LENGTH = 1024;
    private static final int MAX_BULK_STRING_LENGTH = 1024 * 1024;
    private static final int MAX_HEADER_LENGTH = 64;

    // Reads an incoming RESP command array.
    public List<String> readCommand(InputStream input)
            throws IOException {

        int firstByte = input.read();

        if (firstByte == -1) {
            return null;
        }

        if (firstByte != '*') {
            throw new IOException("Expected RESP array");
        }

        int arrayLength = parseInteger(readLine(input));

        if (arrayLength <= 0 || arrayLength > MAX_ARRAY_LENGTH) {
            throw new IOException("Invalid array length");
        }

        List<String> command = new ArrayList<>();

        for (int i = 0; i < arrayLength; i++) {

            int type = input.read();

            if (type != '$') {
                throw new IOException("Expected bulk string");
            }

            int length = parseInteger(readLine(input));

            if (length < 0 || length > MAX_BULK_STRING_LENGTH) {
                throw new IOException("Invalid bulk string length");
            }

            byte[] data = input.readNBytes(length);

            if (data.length != length) {
                throw new IOException("Incomplete bulk string");
            }

            expectCRLF(input);

            command.add(
                    new String(data, StandardCharsets.UTF_8)
            );
        }

        return command;
    }

    // Reads a RESP response from the server.
    public String readResponse(InputStream input)
            throws IOException {

        int type = input.read();

        if (type == -1) {
            return null;
        }

        switch (type) {

            case '+':
                return readLine(input);

            case '-':
                return "ERROR: " + readLine(input);

            case ':':
                return readLine(input);

            case '$':
                int length = parseInteger(readLine(input));

                if (length == -1) {
                    return "(nil)";
                }

                if (length < -1 ||
                        length > MAX_BULK_STRING_LENGTH) {
                    throw new IOException("Invalid bulk string length");
                }

                byte[] data = input.readNBytes(length);

                if (data.length != length) {
                    throw new IOException("Incomplete bulk string");
                }

                expectCRLF(input);

                return new String(data, StandardCharsets.UTF_8);

            default:
                throw new IOException("Unknown RESP response type");
        }
    }

    private String readLine(InputStream input)
            throws IOException {

        StringBuilder line = new StringBuilder();

        while (true) {

            int current = input.read();

            if (current == -1) {
                throw new IOException("Unexpected end of stream");
            }

            if (current == '\r') {

                int next = input.read();

                if (next != '\n') {
                    throw new IOException("Expected CRLF");
                }

                return line.toString();
            }

            if (current == '\n') {
                throw new IOException("Invalid line ending");
            }

            line.append((char) current);

            if (line.length() > MAX_HEADER_LENGTH) {
                throw new IOException("Header too long");
            }
        }
    }

    private void expectCRLF(InputStream input)
            throws IOException {

        int carriageReturn = input.read();
        int lineFeed = input.read();

        if (carriageReturn != '\r' || lineFeed != '\n') {
            throw new IOException(
                    "Expected CRLF after bulk string"
            );
        }
    }

    private int parseInteger(String value)
            throws IOException {

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid RESP integer", e);
        }
    }
}
