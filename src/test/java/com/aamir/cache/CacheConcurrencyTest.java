
package com.aamir.cache;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class CacheConcurrencyTest {

    @Test
    void shouldHandleConcurrentWritesAndReads() throws Exception {

        Cache cache = new Cache();

        int threadCount = 10;
        int entriesPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch ready =
                new CountDownLatch(threadCount);

        CountDownLatch start =
                new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        try {

            for (int i = 0; i < threadCount; i++) {

                final int threadId = i;

                Future<?> future = executor.submit(() -> {

                    ready.countDown();
                    start.await();

                    for (int j = 0; j < entriesPerThread; j++) {

                        String key =
                                "thread-" + threadId + "-key-" + j;

                        String value =
                                "value-" + threadId + "-" + j;

                        cache.set(key, value);

                        assertEquals(value, cache.get(key));
                    }

                    return null;
                });

                futures.add(future);
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }

            assertEquals(
                    threadCount * entriesPerThread,
                    cache.size()
            );

        } finally {

            executor.shutdownNow();
        }
    }

    @Test
    void shouldHandleConcurrentAccessToSameKey() throws Exception {

        Cache cache = new Cache();

        int threadCount = 10;
        int operationsPerThread = 500;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch ready =
                new CountDownLatch(threadCount);

        CountDownLatch start =
                new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        try {

            for (int i = 0; i < threadCount; i++) {

                final int threadId = i;

                Future<?> future = executor.submit(() -> {

                    ready.countDown();
                    start.await();

                    for (int j = 0; j < operationsPerThread; j++) {

                        cache.set("shared-key", "thread-" + threadId);

                        assertNotNull(cache.get("shared-key"));
                        assertTrue(cache.exists("shared-key"));
                    }

                    return null;
                });

                futures.add(future);
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }

            assertTrue(cache.exists("shared-key"));
            assertNotNull(cache.get("shared-key"));

        } finally {

            executor.shutdownNow();
        }
    }
}
