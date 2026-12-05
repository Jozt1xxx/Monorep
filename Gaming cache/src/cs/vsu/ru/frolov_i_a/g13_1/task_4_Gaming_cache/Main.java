package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

import java.util.Objects;
import java.util.Scanner;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

public class Main {

    public static void main(String[] args) {
        ToIntFunction<String> stringHashFn = new ToIntFunction<String>() {
            @Override
            public int applyAsInt(String key) {
                return Objects.hashCode(key);
            }
        };

        BiPredicate<String, String> stringEqualsFn = new BiPredicate<String, String>() {
            @Override
            public boolean test(String first, String second) {
                return Objects.equals(first, second);
            }
        };

        LruGamingCache<String, String> cache = new LruGamingCache<>(
                1000L,
                8,
                0.75,
                stringHashFn,
                stringEqualsFn
        );

        runDemoScenario(cache);
        runInteractiveConsole(cache);
    }

    private static void runDemoScenario(LruGamingCache<String, String> cache) {
        System.out.println("LruGamingCache (лимит: " + cache.getMaxBytes() + " байт)");

        cache.put("hero_mesh", "Hero", 400L);
        cache.put("sky_tex", "Texture: Skybox", 500L);
        printCacheState(cache, "добавили hero_mesh (400) и sky_tex (500)");

        String hero = cache.get("hero_mesh");
        System.out.println("Запрошен hero_mesh -> " + hero + " (теперь он свежее sky_tex)");

        // Суммарный вес станет 900 + 300 = 1200 > 1000: должен вытесниться самый старый — sky_tex
        cache.put("forest_sound", "Audio: Forest", 300L);
        printCacheState(cache, "добавили forest_sound (300) с вытеснением");

        System.out.println("Проверка sky_tex после вытеснения -> " + cache.get("sky_tex"));
        System.out.println("Проверка hero_mesh после вытеснения -> " + cache.get("hero_mesh"));
    }

    private static void runInteractiveConsole(LruGamingCache<String, String> cache) {
        Scanner scanner = new Scanner(System.in);
        System.out.println();
        System.out.println("Команды: PUT <key> <value> <bytes> | GET <key> | REMOVE <key> | STATUS | EXIT");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0].toUpperCase();

            if ("EXIT".equals(command)) {
                System.out.println("Выход из программы.");
                break;
            }

            if ("STATUS".equals(command)) {
                printCacheState(cache, "Текущее состояние");
                continue;
            }

            if ("GET".equals(command) && parts.length == 2) {
                try {
                    String value = cache.get(parts[1]);
                    System.out.println("Результат GET [" + parts[1] + "] -> " + value);
                } catch (IllegalArgumentException ex) {
                    System.out.println("Ошибка: " + ex.getMessage());
                }
                continue;
            }

            if ("REMOVE".equals(command) && parts.length == 2) {
                try {
                    String removed = cache.remove(parts[1]);
                    System.out.println("Удалено [" + parts[1] + "] -> " + removed);
                } catch (IllegalArgumentException ex) {
                    System.out.println("Ошибка: " + ex.getMessage());
                }
                continue;
            }

            if ("PUT".equals(command) && parts.length >= 4) {
                String key = parts[1];
                long byteSize;
                try {
                    byteSize = Long.parseLong(parts[parts.length - 1]);
                } catch (NumberFormatException ex) {
                    System.out.println("Ошибка: размер в байтах должен быть целым числом.");
                    continue;
                }

                StringBuilder valueBuilder = new StringBuilder();
                for (int i = 2; i < parts.length - 1; i++) {
                    if (i > 2) {
                        valueBuilder.append(" ");
                    }
                    valueBuilder.append(parts[i]);
                }

                try {
                    cache.put(key, valueBuilder.toString(), byteSize);
                    printCacheState(cache, "После PUT [" + key + "]");
                } catch (IllegalArgumentException ex) {
                    System.out.println("Ошибка: " + ex.getMessage());
                }
                continue;
            }

            System.out.println("Неизвестная команда или неверные аргументы.");
        }
    }

    private static void printCacheState(LruGamingCache<String, String> cache, String title) {
        System.out.println(
                title
                        + " | элементов: " + cache.size()
                        + ", занято байт: " + cache.getCurrentBytes() + "/" + cache.getMaxBytes()
                        + ", пуст: " + cache.isEmpty()
        );
    }
}