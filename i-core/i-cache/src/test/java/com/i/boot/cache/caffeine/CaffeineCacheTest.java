package com.i.boot.cache.caffeine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CaffeineCacheTest {

    @Test
    void incrementAndExpireStoresReadableCounterValue() throws InterruptedException {
        CaffeineCache cache = new CaffeineCache();

        assertEquals(1L, cache.incrementAndExpire("login:error", 1L, 1L));
        assertEquals("1", cache.getString("login:error"));
        assertEquals(1L, cache.getObject("login:error", Long.class));

        Thread.sleep(1300L);

        assertNull(cache.getString("login:error"));
        assertFalse(cache.hasKey("login:error"));
    }

    @Test
    void removingOneSessionPreservesOtherSessionsAndExpiry() {
        CaffeineCache cache = new CaffeineCache();
        cache.setHash("sessions", java.util.Map.of("mobile", "a", "web", "b"), 60L);

        assertEquals(1L, cache.delMapKey("sessions", "mobile"));
        assertFalse(cache.hasHashKey("sessions", "mobile"));
        assertEquals("b", cache.getHashValue("sessions", "web"));
        assertTrue(cache.getKeyExpiration("sessions") > 0);
        assertEquals(0L, cache.delMapKey("sessions", "mobile"));
    }

    @Test
    void setStringHonorsCustomExpiration() throws InterruptedException {
        CaffeineCache cache = new CaffeineCache();

        cache.setString("short:lived", "value", 1L);
        assertEquals("value", cache.getString("short:lived"));

        Thread.sleep(1300L);

        assertNull(cache.getString("short:lived"));
    }
}
