package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

import java.util.function.BiPredicate;

public class HashChainList<K, V>{
    public static class ChainNode<K,V>{
        private K key;
        private V value;
        private ChainNode<K, V> next;

        public ChainNode(K key, V value, ChainNode<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }

        public ChainNode<K, V> getNext() {
            return next;
        }

        public V getValue() {
            return value;
        }

        public K getKey() {
            return key;
        }

        public void setValue(V value) {
            this.value = value;
        }

    }
    private ChainNode<K, V> head;
    public  HashChainList(){
        this.head = null;
    }
    public ChainNode findNode(K key, BiPredicate<K, K> equals){
        ChainNode<K, V> curr = head;
        while (curr != null){
            if (equals.test(curr.key, key)){
                return curr;
            }
            curr = curr.next;
        }
        return null;

    }
    public V get(K key, BiPredicate<K,K> equals){
        ChainNode<K,V> found = findNode(key, equals);
        if (found == null){
            return null;
        }
        return found.value;
    }
    public boolean put(K key, V value, BiPredicate<K, K> equalsFn) {
        ChainNode<K, V> existing = findNode(key, equalsFn);
        if (existing != null) {
            existing.value = value;
            return false;
        }

        ChainNode<K, V> newNode = new ChainNode<>(key, value, head);
        head = newNode;
        return true;
    }

    public V remove(K key, BiPredicate<K, K> equalsFn) {
        ChainNode<K, V> current = head;
        ChainNode<K, V> prev = null;

        while (current != null) {
            if (equalsFn.test(current.key, key)) {
                if (prev == null) {
                    head = current.next;
                } else {
                    prev.next = current.next;
                }
                return current.value;
            }
            prev = current;
            current = current.next;
        }

        return null;
    }

    public ChainNode<K, V> getHead() {
        return head;
    }
}


