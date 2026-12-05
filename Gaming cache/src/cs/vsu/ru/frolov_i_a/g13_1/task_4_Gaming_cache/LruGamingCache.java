package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

public class LruGamingCache<K, V> {

    private final long maxBytes;
    private long currentBytes;
    private final ChainedHashTable<K, LruNode<K, V>> table;
    private final DoublyLinkedLruList<K, V> lruList;

    public LruGamingCache(
            long maxBytes,
            int initialCapacity,
            double loadFactor,
            ToIntFunction<K> hashFn,
            BiPredicate<K, K> equalsFn
    ) {
        if (maxBytes <= 0) {
            throw new IllegalArgumentException("максимальный обьем памяти кэша не может быть <= 0");
        }
        this.maxBytes = maxBytes;
        this.currentBytes = 0L;
        this.table = new ChainedHashTable<>(initialCapacity, loadFactor, hashFn, equalsFn);
        this.lruList = new DoublyLinkedLruList<>();
    }

    public V get(K key) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }
        LruNode<K, V> node = table.get(key);
        if (node == null) {
            return null;
        }
        lruList.moveToHead(node);
        return node.getValue();
    }

    public void put(K key, V value, long byteSize) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }
        if (byteSize < 0) {
            throw new IllegalArgumentException("обьем не может быть < 0");
        }
        if (byteSize > maxBytes) {
            throw new IllegalArgumentException("обьем ресурса не должен выходить за рамки макимального обьема памяти кэша");
        }

        LruNode<K, V> existing = table.get(key);
        if (existing != null) {
            lruList.removeNode(existing);
            table.remove(key);
            currentBytes -= existing.getByteSize();
        }

        LruNode<K, V> newNode = new LruNode<>(key, value, byteSize);
        table.put(key, newNode);
        lruList.addFirst(newNode);
        currentBytes += byteSize;
        evictIfNeeded();
    }

    public V remove(K key) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }
        LruNode<K, V> node = table.remove(key);
        if (node == null) {
            return null;
        }
        lruList.removeNode(node);
        currentBytes -= node.getByteSize();
        return node.getValue();
    }

    private void evictIfNeeded() {
        while (currentBytes > maxBytes && !lruList.isEmpty()) {
            LruNode<K, V> oldest = lruList.removeLast();
            if (oldest != null) {
                table.remove(oldest.getKey());
                currentBytes -= oldest.getByteSize();
            }
        }
    }

    public long getMaxBytes() {
        return maxBytes;
    }

    public long getCurrentBytes() {
        return currentBytes;
    }

    public int size() {
        return table.size();
    }

    public boolean isEmpty() {
        return table.isEmpty();
    }
    public boolean containsKey(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key must not be null");
        }
        return table.get(key) != null;
    }

    public String dumpOrderMruToLru() {
        int count = size();
        if (count == 0) {
            return "[]";
        }
        @SuppressWarnings("unchecked")
        K[] keys = (K[]) new Object[count];
        lruList.fillKeysMruToLru(keys);

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(keys[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}