package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

import cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue.HeapMergeIterator;
import cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue.Lenta;

import java.util.ArrayList;
import java.util.List;

public class Main {

    private static List toIterators(List feeds) {
        List iterators = new ArrayList();
        for (int i = 0; i < feeds.size(); i++) {
            List feed = (List) feeds.get(i);
            iterators.add(feed.iterator());
        }
        return iterators;
    }

    public static void main(String[] args) {
        List feeds = new ArrayList();

        List f0 = new ArrayList();
        f0.add(new Lenta(10L, 1L, 0));
        f0.add(new Lenta(25L, 2L, 0));
        feeds.add(f0);

        List f1 = new ArrayList();
        f1.add(new Lenta(10L, 3L, 1));
        f1.add(new Lenta(15L, 4L, 1));
        feeds.add(f1);

        List f2 = new ArrayList();
        f2.add(new Lenta(5L, 5L, 2));
        feeds.add(f2);

        HeapMergeIterator it = new HeapMergeIterator(toIterators(feeds));
        while (it.hasNext()) {
            Lenta item = (Lenta) it.next();
            System.out.println(item);
        }
    }
}