package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

public class LruNode<K, V> {

    private final K key;
    private V value;
    private final long byteSize;
    private LruNode<K, V> prev;
    private LruNode<K, V> next;

    public LruNode(K key, V value, long byteSize) {
        if (key == null) {
            throw new IllegalArgumentException("нет ключа");
        }
        if (byteSize < 0) {
            throw new IllegalArgumentException("размер ресурса не может быть < 0");
        }
        this.key = key;
        this.value = value;
        this.byteSize = byteSize;
        this.prev = null;
        this.next = null;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public void setValue(V value) {
        this.value = value;
    }

    public long getByteSize() {
        return byteSize;
    }

    public LruNode<K, V> getPrev() {
        return prev;
    }

    public void setPrev(LruNode<K, V> prev) {
        this.prev = prev;
    }

    public LruNode<K, V> getNext() {
        return next;
    }

    public void setNext(LruNode<K, V> next) {
        this.next = next;
    }
}