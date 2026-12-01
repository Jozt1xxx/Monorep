package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

public class Heap {
    private static final int size_arr = 16;
    private Lenta[] value;
    private int quantityRec;
    private final boolean minheap;

    public Heap(boolean minheap){
        this.minheap = minheap;
        this.value = new Lenta[size_arr];
        this.quantityRec = 0;
    }
    public int getQuantityRec(){
        return quantityRec;
    }
    public boolean isEmpty(){
        return quantityRec == 0;
    }
    public Lenta peek(){
        if(quantityRec == 0){
            throw new IllegalStateException("Heap isEmpty");
        }
        return value[0];
    }
    private int parent(int index){
        return (index - 1)/2;
    }
    private int leftChild(int index){
        return 2 * index + 1;
    }
    private int rightChild(int index){
        return 2 * index + 2;
    }
    public boolean priority(Lenta first, Lenta second){
        int order;
        if(first.getTime() != second.getTime()){
            order = Long.compare(first.getTime(), second.getTime());
        } else order = Long.compare(first.getFirstIndex(), second.getFirstIndex());
        if(minheap){
            return order < 0;
        }else return order > 0;

    }


}
