package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;


public class HashChainList<K, V>{
    public class ChainNode<K,V>{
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

}
