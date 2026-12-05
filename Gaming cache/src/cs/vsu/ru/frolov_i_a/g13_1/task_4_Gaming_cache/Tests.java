package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LruGamingCacheTest {

    private LruGamingCache<String, String> cache;

    @BeforeEach
    void setUp() {
        ToIntFunction<String> hashFn = new ToIntFunction<String>() {
            @Override
            public int applyAsInt(String key) {
                return Objects.hashCode(key);
            }
        };

        BiPredicate<String, String> equalsFn = new BiPredicate<String, String>() {
            @Override
            public boolean test(String first, String second) {
                return Objects.equals(first, second);
            }
        };

        cache = new LruGamingCache<>(1000L, 4, 0.75, hashFn, equalsFn);
    }

    // 1. Пустой кеш при старте
    @Test
    void shouldStartEmptyWithZeroBytes() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertEquals(0L, cache.getCurrentBytes());
        assertEquals(1000L, cache.getMaxBytes());
        assertNull(cache.get("missing_key"));
    }

    // 2. Добавление, получение и подсчёт байт
    @Test
    void shouldPutAndGetResourcesAndTrackBytes() {
        cache.put("tex_grass", "GrassTexture", 400L);
        cache.put("mesh_tree", "TreeMesh", 350L);

        assertFalse(cache.isEmpty());
        assertEquals(2, cache.size());
        assertEquals(750L, cache.getCurrentBytes());
        assertEquals("GrassTexture", cache.get("tex_grass"));
        assertEquals("TreeMesh", cache.get("mesh_tree"));
    }

    // 3. LRU-вытеснение старого элемента при превышении лимита байт
    @Test
    void shouldEvictLeastRecentlyUsedWhenExceedingMaxBytes() {
        cache.put("res_1", "Resource1", 400L);
        cache.put("res_2", "Resource2", 400L);

        assertEquals("Resource1", cache.get("res_1"));

        cache.put("res_3", "Resource3", 300L);

        assertNull(cache.get("res_2"));
        assertEquals("Resource1", cache.get("res_1"));
        assertEquals("Resource3", cache.get("res_3"));
        assertEquals(2, cache.size());
        assertEquals(700L, cache.getCurrentBytes());
    }

    // 4. Перезапись существующего ключа (обновление значения и байт без дублей)
    @Test
    void shouldUpdateExistingKeyValueAndByteSizeWithoutDuplicates() {
        cache.put("shader_water", "WaterV1", 300L);
        cache.put("shader_water", "WaterV2", 550L);

        assertEquals(1, cache.size());
        assertEquals(550L, cache.getCurrentBytes());
        assertEquals("WaterV2", cache.get("shader_water"));
    }

    // 5. Удаление элемента и уменьшение счётчика байт
    @Test
    void shouldRemoveExistingKeyAndDecreaseBytes() {
        cache.put("sound_jump", "JumpWav", 250L);
        cache.put("sound_land", "LandWav", 200L);

        String removed = cache.remove("sound_jump");

        assertEquals("JumpWav", removed);
        assertNull(cache.get("sound_jump"));
        assertEquals("LandWav", cache.get("sound_land"));
        assertEquals(1, cache.size());
        assertEquals(200L, cache.getCurrentBytes());
        assertNull(cache.remove("non_existent"));
    }

    // 6. Проверка ошибок при некорректных аргументах
    @Test
    void shouldValidateConstructorAndOperationArguments() {
        ToIntFunction<String> hashFn = new ToIntFunction<String>() {
            @Override
            public int applyAsInt(String key) {
                return Objects.hashCode(key);
            }
        };
        BiPredicate<String, String> equalsFn = new BiPredicate<String, String>() {
            @Override
            public boolean test(String first, String second) {
                return Objects.equals(first, second);
            }
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> new LruGamingCache<>(0L, 4, 0.75, hashFn, equalsFn)
        );
        assertThrows(IllegalArgumentException.class, () -> cache.get(null));
        assertThrows(IllegalArgumentException.class, () -> cache.remove(null));
        assertThrows(IllegalArgumentException.class, () -> cache.put(null, "Val", 10L));
        assertThrows(IllegalArgumentException.class, () -> cache.put("k", "Val", -1L));
        assertThrows(IllegalArgumentException.class, () -> cache.put("k", "Val", 1001L));
    }

    // 7. Прогрев
    @Test
    void benchmarkDifferentSizes() {
        ToIntFunction<String> hashFn = new ToIntFunction<String>() {
            @Override
            public int applyAsInt(String key) {
                return Objects.hashCode(key);
            }
        };
        BiPredicate<String, String> equalsFn = new BiPredicate<String, String>() {
            @Override
            public boolean test(String first, String second) {
                return Objects.equals(first, second);
            }
        };

        // Прогрев
        LruGamingCache<String, String> warmupCache = new LruGamingCache<>(5_000L, 32, 0.75, hashFn, equalsFn);
        for (int i = 0; i < 10_000; i++) {
            String key = "k" + (i % 100);
            warmupCache.put(key, "val" + i, 50L);
            warmupCache.get(key);
            if (i % 5 == 0) {
                warmupCache.remove(key);
            }
        }

        // Замеры при разных N
        int[] sizes = {10000, 100000, 250000, 700000};
        for (int s = 0; s < sizes.length; s++) {
            int n = sizes[s];
            long maxBytes = n * 45L;
            LruGamingCache<String, String> benchCache = new LruGamingCache<>(maxBytes, 64, 0.75, hashFn, equalsFn);

            long t1 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                long bytes = 10L + (i % 90);
                benchCache.put("key_" + i, "value_" + i, bytes);
            }
            long putMs = (System.nanoTime() - t1) / 1_000_000L;

            long t2 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                benchCache.get("key_" + i);
            }
            long getMs = (System.nanoTime() - t2) / 1_000_000L;

            long t3 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                benchCache.remove("key_" + i);
            }
            long removeMs = (System.nanoTime() - t3) / 1_000_000L;

            System.out.println(
                    "N=" + n
                            + " | PUT: " + putMs + " мс"
                            + " | GET: " + getMs + " мс"
                            + " | REMOVE: " + removeMs + " мс"
            );
        }
    }
}