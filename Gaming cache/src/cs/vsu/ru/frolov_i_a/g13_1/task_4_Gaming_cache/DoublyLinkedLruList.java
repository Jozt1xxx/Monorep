package cs.vsu.ru.frolov_i_a.g13_1.task_4_Gaming_cache;

public class DoublyLinkedLruList<K, V> {

    private LruNode<K, V> head;
    private LruNode<K, V> tail;

    public DoublyLinkedLruList() {
        this.head = null;
        this.tail = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public LruNode<K, V> getLast() {
        return tail;
    }

    public void addFirst(LruNode<K, V> node) {
        if (node == null) {
            throw new IllegalArgumentException("узел не должен быть null");
        }
        node.setPrev(null);
        node.setNext(head);

        if (head != null) {
            head.setPrev(node);
        }
        head = node;

        if (tail == null) {
            tail = node;
        }
    }
    public void fillKeysMruToLru(K[] keys) {
        int i = 0;
        LruNode<K, V> current = head;
        while (current != null && i < keys.length) {
            keys[i] = current.getKey();
            i++;
            current = current.getNext();
        }
    }

    public void removeNode(LruNode<K, V> node) {
        if (node == null) {
            return;
        }

        LruNode<K, V> prevNode = node.getPrev();
        LruNode<K, V> nextNode = node.getNext();

        if (prevNode != null) {
            prevNode.setNext(nextNode);
        } else {
            head = nextNode;
        }

        if (nextNode != null) {
            nextNode.setPrev(prevNode);
        } else {
            tail = prevNode;
        }

    }

    public void moveToHead(LruNode<K, V> node) {
        if (node == null || node == head) {
            return;
        }
        removeNode(node);
        addFirst(node);
    }

    public LruNode<K, V> removeLast() {
        if (tail == null) {
            return null;
        }
        LruNode<K, V> last = tail;
        removeNode(last);
        return last;
    }

}