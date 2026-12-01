package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Tests {

    private static final Comparator ETALON_CMP = new Comparator() {
        @Override
        public int compare(Object o1, Object o2) {
            Lenta a = (Lenta) o1;
            Lenta b = (Lenta) o2;
            int t = Long.compare(a.getTime(), b.getTime());
            if (t != 0) {
                return t;
            }
            long idxA = ((Number) a.getFirstIndexRec()).longValue();
            long idxB = ((Number) b.getFirstIndexRec()).longValue();
            return Long.compare(idxA, idxB);
        }
    };

    public static void main(String[] args) {
        runTests();
        System.out.println();
        runBenchmarks();
    }

    public static class HeapMergeIterator implements Iterator {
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

    public static List mergeEtalon(List sources) {
        List all = new ArrayList();
        for (int i = 0; i < sources.size(); i++) {
            List src = (List) sources.get(i);
            all.addAll(src);
        }
        Collections.sort(all, ETALON_CMP);
        return all;
    }

    private static Iterator counted(List list, AtomicInteger reads) {
        final Iterator base = list.iterator();
        return new Iterator() {
            @Override
            public boolean hasNext() {
                return base.hasNext();
            }

            @Override
            public Object next() {
                reads.incrementAndGet();
                return base.next();
            }
        };
    }

    private static Lenta rec(long time, long id, int src) {
        return new Lenta(time, id, src);
    }

    private static List drain(HeapMergeIterator it) {
        List res = new ArrayList();
        while (it.hasNext()) {
            res.add(it.next());
        }
        return res;
    }

    public static void runTests() {
        // 1. Пустые источники
        List emptyAll = Arrays.asList(Collections.emptyList(), Collections.emptyList());
        List emptyIts = Arrays.asList(((List) emptyAll.get(0)).iterator(), ((List) emptyAll.get(1)).iterator());
        if (!drain(new HeapMergeIterator(emptyIts)).isEmpty()) {
            throw new AssertionError("Пустые источники должны дать пустой список");
        }

        // 2. Один источник
        List one = Arrays.asList(rec(5, 1, 0), rec(10, 2, 0), rec(10, 3, 0), rec(15, 4, 0));
        List outOne = drain(new HeapMergeIterator(Collections.singletonList(one.iterator())));
        if (outOne.size() != 4 || ((Lenta) outOne.get(1)).getId() != 2 || ((Lenta) outOne.get(2)).getId() != 3) {
            throw new AssertionError("Ошибка на одном источнике");
        }

        // 3. Разные длины и равные времена
        List diff = Arrays.asList(
                Arrays.asList(rec(10, 1, 0), rec(20, 2, 0), rec(30, 3, 0), rec(40, 4, 0)),
                Arrays.asList(rec(10, 10, 1)),
                Arrays.asList(rec(10, 20, 2), rec(20, 21, 2))
        );
        List outDiff = drain(new HeapMergeIterator(Arrays.asList(
                ((List) diff.get(0)).iterator(),
                ((List) diff.get(1)).iterator(),
                ((List) diff.get(2)).iterator()
        )));
        List expDiff = mergeEtalon(diff);
        if (outDiff.size() != expDiff.size()) {
            throw new AssertionError("Разные длины: не совпал размер");
        }
        for (int i = 0; i < expDiff.size(); i++) {
            if (((Lenta) outDiff.get(i)).getId() != ((Lenta) expDiff.get(i)).getId()) {
                throw new AssertionError("Нарушен порядок на шаге " + i);
            }
        }

        // 4. Счётчик чтений и ранняя остановка
        AtomicInteger r0 = new AtomicInteger();
        AtomicInteger r1 = new AtomicInteger();
        AtomicInteger r2 = new AtomicInteger();
        HeapMergeIterator lazy = new HeapMergeIterator(Arrays.asList(
                counted(Arrays.asList(rec(1, 1, 0), rec(100, 2, 0), rec(200, 3, 0)), r0),
                counted(Arrays.asList(rec(2, 4, 1), rec(110, 5, 1), rec(210, 6, 1)), r1),
                counted(Arrays.asList(rec(50, 7, 2), rec(120, 8, 2), rec(220, 9, 2)), r2)
        ));
        if (r0.get() != 1 || r1.get() != 1 || r2.get() != 1) {
            throw new AssertionError("До первого next() должно быть по 1 чтению с источника");
        }

        lazy.next();
        lazy.next();

        if (r0.get() != 2 || r1.get() != 2 || r2.get() != 1) {
            throw new AssertionError("Ожидалось чтений: 2, 2, 1; получено: " + r0.get() + ", " + r1.get() + ", " + r2.get());
        }

        System.out.println("Все тесты ОК");
    }

    public static void runBenchmarks() {
        int[] ns = {10_000, 50_000, 100_000, 250_000, 500_000};
        int k = 10;

        int warmupRuns = 10;
        List warm = gen(k, 10_000);
        for (int i = 0; i < warmupRuns; i++) {
            mergeEtalon(warm);
            List warmIts = new ArrayList(k);
            for (int s = 0; s < warm.size(); s++) {
                warmIts.add(((List) warm.get(s)).iterator());
            }
            drain(new HeapMergeIterator(warmIts));
        }

        System.out.printf("%-10s %-14s %-14s %-14s %-14s%n",
                "N", "Heap_ms", "Etalon_ms", "Heap_KB", "Etalon_KB");

        for (int n : ns) {
            List data = gen(k, n);
            List its = new ArrayList(k);
            for (int s = 0; s < data.size(); s++) {
                its.add(((List) data.get(s)).iterator());
            }

            long m1 = memUsed();
            long t1 = System.nanoTime();
            drain(new HeapMergeIterator(its));
            long t2 = System.nanoTime();
            long m2 = memUsed();

            long m3 = memUsed();
            long t3 = System.nanoTime();
            List sorted = mergeEtalon(data);
            long t4 = System.nanoTime();
            long m4 = memUsed();
            if (sorted.isEmpty()) {
                System.out.print("");
            }

            System.out.printf("%-10d %-14.3f %-14.3f %-14d %-14d%n",
                    n,
                    (t2 - t1) / 1_000_000.0,
                    (t4 - t3) / 1_000_000.0,
                    Math.max(0L, (m2 - m1) / 1024L),
                    Math.max(0L, (m4 - m3) / 1024L));
        }
    }

    private static List gen(int k, int totalN) {
        Random rnd = new Random(1);
        List res = new ArrayList(k);
        int each = totalN / k;
        long id = 1;
        for (int s = 0; s < k; s++) {
            List list = new ArrayList(each);
            long t = 0;
            for (int i = 0; i < each; i++) {
                t += rnd.nextInt(4);
                list.add(new Lenta(t, id++, s));
            }
            res.add(list);
        }
        return res;
    }

    private static long memUsed() {
        System.gc();
        try {
            Thread.sleep(20);
        } catch (InterruptedException ignored) {
        }
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}