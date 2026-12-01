package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

public class Main {
    public static void main(String[] args) {
        Heap minHeap = new Heap(true);

        minHeap.push(new Lenta(20, 0, 1));
        minHeap.push(new Lenta(5, 1, 2 ));
        minHeap.push(new Lenta(5, 0, 3));
        minHeap.push(new Lenta(12, 2, 4));

        System.out.println("Вершина (peek): " + minHeap.peek());
        System.out.println("Замена вершины: " + minHeap.replaceTop(new Lenta(15, 3, 4)));

        System.out.println("\nИзвлечение всех элементов по порядку:");
        while (!minHeap.isEmpty()) {
            System.out.println(minHeap.pop());
        }

        Lenta[] l = {
                new Lenta(30, 0, 1),
                new Lenta(10, 1, 2),
                new Lenta(25, 2, 3),
                new Lenta(10, 0, 4)
        };

        Heap maxHeap = new Heap(false);
        maxHeap.heapify(l);

        System.out.println("\nMax-heap после heapify:");
        while (!maxHeap.isEmpty()) {
            System.out.println(maxHeap.pop());
        }
    }
}