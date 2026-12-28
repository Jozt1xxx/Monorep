package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

public interface Par <K, V> {
    V get(K key);
    void put(K key, V value, long sizeBytes);
    boolean containsKey(K key);
    long getCurrentBytes();
    String dumpOrderMruToLru();
}

