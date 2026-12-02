package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class HeapMergeIterator implements Iterator {
    private final List sources;
    private final Heap heap;

    public HeapMergeIterator(List sources) {
        this.sources = new ArrayList(sources);
        this.heap = new Heap(true);

        List heads = new ArrayList();
        for (int i = 0; i < this.sources.size(); i++) {
            Iterator it = (Iterator) this.sources.get(i);
            if (it.hasNext()) {
                heads.add(it.next());
            }
        }
        if (!heads.isEmpty()) {
            heap.heapify((Lenta[]) heads.toArray(new Lenta[0]));
        }
    }

    @Override
    public boolean hasNext() {
        return !heap.isEmpty();
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        Lenta top = heap.peek();
        int srcIdx = ((Number) top.getFirstIndexRec()).intValue();
        Iterator srcIt = (Iterator) sources.get(srcIdx);

        if (srcIt.hasNext()) {
            heap.replaceTop((Lenta) srcIt.next());
        } else {
            heap.pop();
        }
        return top;
    }
}
