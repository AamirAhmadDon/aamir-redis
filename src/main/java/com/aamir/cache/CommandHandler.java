
package com.aamir.cache;

public class CommandHandler {

    private final Cache cache;

    public CommandHandler(Cache cache) {
        this.cache = cache;
    }

    public String execute(String message) {

        if (message == null || message.trim().isEmpty()) {
            return "ERR Empty command";
        }

        String[] parts = message.trim().split("\\s+", 3);
        String command = parts[0].toUpperCase();

        try {

            switch (command) {

                case "PING":
                    return "PONG";

                case "SET":
                    if (parts.length < 3) {
                        return "ERR Usage: SET key value";
                    }

                    cache.set(parts[1], parts[2]);
                    return "OK";

                case "GET":
                    if (parts.length != 2) {
                        return "ERR Usage: GET key";
                    }

                    Object value = cache.get(parts[1]);

                    if (value == null) {
                        return "(nil)";
                    }

                    return String.valueOf(value);

                case "DEL":
                    if (parts.length != 2) {
                        return "ERR Usage: DEL key";
                    }

                    boolean existed = cache.exists(parts[1]);
                    cache.delete(parts[1]);

                    return existed ? "1" : "0";

                case "EXISTS":
                    if (parts.length != 2) {
                        return "ERR Usage: EXISTS key";
                    }

                    return cache.exists(parts[1]) ? "1" : "0";

                case "SIZE":
                    if (parts.length != 1) {
                        return "ERR Usage: SIZE";
                    }

                    return String.valueOf(cache.size());

                case "EXPIRE":
                    if (parts.length != 3) {
                        return "ERR Usage: EXPIRE key seconds";
                    }

                    long seconds = Long.parseLong(parts[2]);

                    return cache.expire(parts[1], seconds) ? "1" : "0";

                case "TTL":
                    if (parts.length != 2) {
                        return "ERR Usage: TTL key";
                    }

                    return String.valueOf(cache.ttl(parts[1]));

                case "QUIT":
                    return "BYE";

                default:
                    return "ERR Unknown command: " + command;
            }

        } catch (NumberFormatException e) {
            return "ERR Invalid number";
        }
    }
}
