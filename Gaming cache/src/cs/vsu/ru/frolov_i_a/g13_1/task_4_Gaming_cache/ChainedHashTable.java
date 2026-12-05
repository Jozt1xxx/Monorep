package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

public class ChainedHashTable<K, V> {
    private HashChainList<K, V>[] buckets;
    private int size;
    private final double loadFactor;
    private final ToIntFunction<K> hashFn;
    private final BiPredicate<K, K> equalsFn;


    @SuppressWarnings("unchecked")
    public ChainedHashTable(
            int initialCapacity,
            double loadFactor,
            ToIntFunction<K> hashFn,
            BiPredicate<K, K> equalsFn
    ) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Пусто");
        }
        if (hashFn == null) {
            throw new IllegalArgumentException("нет значения");
        }
        if (equalsFn == null) {
            throw new IllegalArgumentException("нельзя сравнить ключи");
        }

        this.buckets = (HashChainList<K, V>[]) new HashChainList[initialCapacity];
        for (int i = 0; i < this.buckets.length; i++) {
            this.buckets[i] = new HashChainList<>();
        }
        this.size = 0;
        this.loadFactor = loadFactor;
        this.hashFn = hashFn;
        this.equalsFn = equalsFn;
    }

    private int indexFor(K key, int capacity) {
        int rawHash = hashFn.applyAsInt(key);
        int positiveHash = Math.abs(rawHash);
        return positiveHash % capacity;
    }

    public V get(K key) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }
        int idx = indexFor(key, buckets.length);
        return buckets[idx].get(key, equalsFn);
    }

    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }

        int idx = indexFor(key, buckets.length);
        boolean inserted = buckets[idx].put(key, value, equalsFn);
        if (inserted) {
            size++;
            if ((double) size / buckets.length > loadFactor) {
                resize();
            }
        }
    }

    public V remove(K key) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }
        int idx = indexFor(key, buckets.length);
        V removed = buckets[idx].remove(key, equalsFn);
        if (removed != null) {
            size--;
        }
        return removed;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int newCapacity = buckets.length * 2;
        HashChainList<K, V>[] newBuckets = (HashChainList<K, V>[]) new HashChainList[newCapacity];
        for (int i = 0; i < newBuckets.length; i++) {
            newBuckets[i] = new HashChainList<>();
        }

        for (int i = 0; i < buckets.length; i++) {
            HashChainList.ChainNode<K, V> current = buckets[i].getHead();
            while (current != null) {
                int newIdx = indexFor(current.getKey(), newCapacity);
                newBuckets[newIdx].put(current.getKey(), current.getValue(), equalsFn);
                current = current.getNext();
            }
        }

        this.buckets = newBuckets;
    }
}