
package com.aamir.cache;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Cache {

    private final Map<String, Object> storage;
    private final Map<String, Long> expirationTimes;

    public Cache() {
        storage = new HashMap<>();
        expirationTimes = new HashMap<>();
    }

    public synchronized void set(String key, Object value) {
        storage.put(key, value);
        expirationTimes.remove(key);
    }

    public synchronized Object get(String key) {
        removeIfExpired(key);
        return storage.get(key);
    }

    public synchronized void delete(String key) {
        storage.remove(key);
        expirationTimes.remove(key);
    }

    public synchronized boolean exists(String key) {
        removeIfExpired(key);
        return storage.containsKey(key);
    }

    public synchronized int size() {
        cleanExpiredKeys();
        return storage.size();
    }

    public synchronized boolean expire(String key, long seconds) {
        if (!storage.containsKey(key)) {
            return false;
        }

        if (seconds <= 0) {
            delete(key);
            return true;
        }

        long expirationTime =
                System.currentTimeMillis() + (seconds * 1000);

        expirationTimes.put(key, expirationTime);
        return true;
    }

    public synchronized long ttl(String key) {
        removeIfExpired(key);

        if (!storage.containsKey(key)) {
            return -2;
        }

        if (!expirationTimes.containsKey(key)) {
            return -1;
        }

        long remainingTime =
                expirationTimes.get(key) - System.currentTimeMillis();

        return remainingTime / 1000;
    }

    private void removeIfExpired(String key) {
        Long expirationTime = expirationTimes.get(key);

        if (expirationTime != null &&
                System.currentTimeMillis() >= expirationTime) {
            delete(key);
        }
    }

    private void cleanExpiredKeys() {
        long currentTime = System.currentTimeMillis();

        Iterator<Map.Entry<String, Long>> iterator =
                expirationTimes.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();

            if (currentTime >= entry.getValue()) {
                storage.remove(entry.getKey());
                iterator.remove();
            }
        }
    }

    public synchronized void save(Path file) throws IOException {
        PersistenceManager manager = new PersistenceManager();

        manager.save(storage, expirationTimes, file);
    }

    public synchronized void load(Path file) throws IOException {
        PersistenceManager manager = new PersistenceManager();

        PersistenceManager.CacheSnapshot snapshot =
                manager.load(file);

        storage.clear();
        storage.putAll(snapshot.getStorage());

        expirationTimes.clear();
        expirationTimes.putAll(snapshot.getExpirationTimes());
    }
}
