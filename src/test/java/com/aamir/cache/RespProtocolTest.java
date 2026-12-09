package com.aamir.cache;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RespProtocolTest {

    private final RespParser parser = new RespParser();

    private String decode(byte[] response) {
        return new String(response, StandardCharsets.UTF_8);
    }

    @Test
    void shouldParseSimpleCommand() throws IOException {

        String message =
                "*1\r\n" +
                "$4\r\n" +
                "PING\r\n";

        List<String> result = parser.readCommand(
                new ByteArrayInputStream(
                        message.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(List.of("PING"), result);
    }

    @Test
    void shouldParseCommandWithMultipleArguments()
            throws IOException {

        String message =
        "*3\r\n" +
        "$3\r\n" +
        "SET\r\n" +
        "$7\r\n" +       // fighter = 7 bytes
        "fighter\r\n" +
        "$11\r\n" +
        "Aamir Ahmed\r\n";

        List<String> result = parser.readCommand(
                new ByteArrayInputStream(
                        message.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(
                List.of("SET", "fighter", "Aamir Ahmed"),
                result
        );
    }

    @Test
    void shouldParseUnicodeValues() throws IOException {

        String value = "こんにちは";

        byte[] valueBytes =
                value.getBytes(StandardCharsets.UTF_8);

        String message =
                "*1\r\n" +
                "$" + valueBytes.length + "\r\n" +
                value + "\r\n";

        List<String> result = parser.readCommand(
                new ByteArrayInputStream(
                        message.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(List.of(value), result);
    }

    @Test
    void shouldSerializeSimpleString() {

        assertEquals(
                "+OK\r\n",
                decode(RespSerializer.simpleString("OK"))
        );
    }

    @Test
    void shouldSerializeError() {

        assertEquals(
                "-ERR invalid command\r\n",
                decode(RespSerializer.error("ERR invalid command"))
        );
    }

    @Test
    void shouldSerializeNonErrErrorCode() {

        // RESP simple errors do not require the ERR prefix; other codes
        // (WRONGTYPE, NOAUTH, ...) must be preserved verbatim.
        assertEquals(
                "-WRONGTYPE Operation against a key holding the wrong kind of value\r\n",
                decode(RespSerializer.error(
                        "WRONGTYPE Operation against a key holding the wrong kind of value"
                ))
        );
    }

    @Test
    void shouldSerializeInteger() {

        assertEquals(
                ":42\r\n",
                decode(RespSerializer.integer(42))
        );
    }

    @Test
    void shouldSerializeBulkString() {

        assertEquals(
                "$5\r\nhello\r\n",
                decode(RespSerializer.bulkString("hello"))
        );
    }

    @Test
    void shouldSerializeNullBulkString() {

        assertEquals(
                "$-1\r\n",
                decode(RespSerializer.nullBulkString())
        );
    }

    @Test
    void shouldSerializeArray() {

        assertEquals(
                "*2\r\n" +
                "$4\r\nPING\r\n" +
                "$5\r\nhello\r\n",
                decode(
                        RespSerializer.array(
                                List.of("PING", "hello")
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidArrayPrefix() {

        String message = "+PING\r\n";

        assertThrows(
                IOException.class,
                () -> parser.readCommand(
                        new ByteArrayInputStream(
                                message.getBytes(StandardCharsets.UTF_8)
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidArrayLength() {

        String message = "*invalid\r\n";

        assertThrows(
                IOException.class,
                () -> parser.readCommand(
                        new ByteArrayInputStream(
                                message.getBytes(StandardCharsets.UTF_8)
                        )
                )
        );
    }

    @Test
    void shouldRejectIncompleteBulkString() {

        String message =
                "*1\r\n" +
                "$5\r\n" +
                "hey";

        assertThrows(
                IOException.class,
                () -> parser.readCommand(
                        new ByteArrayInputStream(
                                message.getBytes(StandardCharsets.UTF_8)
                        )
                )
        );
    }
}