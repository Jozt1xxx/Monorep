package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

public class Main {

    public static void main(String[] args) {
        long capacityC = 100L;

        Map<String, Long> catalog = new HashMap<>();
        catalog.put("tex_a", 40L);
        catalog.put("tex_b", 30L);
        catalog.put("tex_c", 50L);
        catalog.put("big_asset", 150L);

        String[] requests = {
                "tex_a",
                "tex_b",
                "tex_a",
                "big_asset",
                "tex_c"
        };

        ToIntFunction<String> hashFn = new ToIntFunction<String>() {
            @Override
            public int applyAsInt(String key) {
                return Objects.hashCode(key);
            }
        };

        BiPredicate<String, String> equalsFn = new BiPredicate<String, String>() {
            @Override
            public boolean test(String a, String b) {
                return Objects.equals(a, b);
            }
        };

        long internalLimit = (capacityC == 0L) ? 1L : capacityC;
        LruGamingCache<String, Long> cache = new LruGamingCache<>(
                internalLimit,
                16,
                0.75,
                hashFn,
                equalsFn
        );

        long hits = 0L;
        long misses = 0L;

        for (int i = 0; i < requests.length; i++) {
            String id = requests[i];
            Long sizeObj = catalog.get(id);
            if (sizeObj == null || sizeObj <= 0L) {
                throw new IllegalArgumentException("Неизвестный или некорректный размер ресурса: " + id);
            }
            long size = sizeObj;

            if (capacityC == 0L || size > capacityC) {
                misses++;
                System.out.println("Запрос " + id + " (" + size + " Б) -> мимо кеша");
                continue;
            }

            if (cache.containsKey(id)) {
                hits++;
                cache.get(id);
                System.out.println("Запрос " + id + " -> HIT");
            } else {
                misses++;
                cache.put(id, size, size);
                System.out.println("Запрос " + id + " -> MISS");
            }
        }

        long usedBytes = (capacityC == 0L) ? 0L : cache.getCurrentBytes();
        String order = (capacityC == 0L) ? "[]" : cache.dumpOrderMruToLru();

        System.out.println("ЫИтог");
        System.out.println("Попадания: " + hits);
        System.out.println("Промахи: " + misses);
        System.out.println("Итоговый состав кеша: " + order);
        System.out.println("Занятый объём: " + usedBytes + " / " + capacityC);
    }
}