
package com.aamir.cache;

import java.util.List;

public class CommandHandler {

    private final Cache cache;

    public CommandHandler(Cache cache) {
        this.cache = cache;
    }

    public byte[] execute(List<String> arguments) {

        if (arguments == null || arguments.isEmpty()) {
            return RespSerializer.error("ERR Empty command");
        }

        String command = arguments.get(0).toUpperCase();

        try {

            switch (command) {

                case "PING":
                    if (arguments.size() != 1) {
                        return RespSerializer.error("ERR Usage: PING");
                    }
                    return RespSerializer.simpleString("PONG");

                case "SET":
                    if (arguments.size() != 3) {
                        return RespSerializer.error(
                                "ERR Usage: SET key value"
                        );
                    }

                    cache.set(arguments.get(1), arguments.get(2));
                    return RespSerializer.simpleString("OK");

                case "GET":
                    if (arguments.size() != 2) {
                        return RespSerializer.error("ERR Usage: GET key");
                    }

                    Object value = cache.get(arguments.get(1));

                    return RespSerializer.bulkString(
                            value == null ? null : String.valueOf(value)
                    );

                case "DEL":
                    if (arguments.size() != 2) {
                        return RespSerializer.error("ERR Usage: DEL key");
                    }

                    boolean existed = cache.exists(arguments.get(1));
                    cache.delete(arguments.get(1));

                    return RespSerializer.integer(existed ? 1 : 0);

                case "EXISTS":
                    if (arguments.size() != 2) {
                        return RespSerializer.error(
                                "ERR Usage: EXISTS key"
                        );
                    }

                    return RespSerializer.integer(
                            cache.exists(arguments.get(1)) ? 1 : 0
                    );

                case "SIZE":
                    if (arguments.size() != 1) {
                        return RespSerializer.error("ERR Usage: SIZE");
                    }

                    return RespSerializer.integer(cache.size());

                case "EXPIRE":
                    if (arguments.size() != 3) {
                        return RespSerializer.error(
                                "ERR Usage: EXPIRE key seconds"
                        );
                    }

                    long seconds = Long.parseLong(arguments.get(2));

                    return RespSerializer.integer(
                            cache.expire(arguments.get(1), seconds) ? 1 : 0
                    );

                case "TTL":
                    if (arguments.size() != 2) {
                        return RespSerializer.error("ERR Usage: TTL key");
                    }

                    return RespSerializer.integer(
                            cache.ttl(arguments.get(1))
                    );

                case "QUIT":
                    if (arguments.size() != 1) {
                        return RespSerializer.error("ERR Usage: QUIT");
                    }

                    return RespSerializer.simpleString("BYE");

                default:
                    return RespSerializer.error(
                            "ERR Unknown command: " + command
                    );
            }

        } catch (NumberFormatException e) {
            return RespSerializer.error("ERR Invalid number");
        }
    }
}
