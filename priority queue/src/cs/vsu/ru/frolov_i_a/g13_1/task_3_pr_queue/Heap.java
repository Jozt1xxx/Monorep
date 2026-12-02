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
        } else order = Long.compare(first.getFirstIndexRec(), second.getFirstIndexRec());
        if(minheap){
            return order < 0;
        }else return order > 0;
    }
    private void swap(int i, int j){
        Lenta t = value[i];
        value[i] = value[j];
        value[j] = t;
    }
    private void shiftUp(int index){
        while(index > 0){
            int parentIndex = parent(index);
            if(!priority(value[index], value[parentIndex])){
                break;
            }
            swap(index, parentIndex);
            index = parentIndex;
        }

    }
    private void shiftDown(int index){
        while(true){
            int left = leftChild(index);
            int right = rightChild(index);
            int best = index;

            if(left < quantityRec && priority(value[left], value[best])){
                best = left;
            }
            if(right < quantityRec && priority(value[right], value[best])){
                best = right;
            }
            if(best == index){
                break;
            }
            swap(index, best);
            index = best;
        }
    }
    private void sizeInc(){
        Lenta[] neww = new Lenta[value.length * 2];
        for (int i = 0; i < value.length; i++) {
            neww[i] = value[i];
        }
        value = neww;
    }
    public void push(Lenta node){
        if(quantityRec == value.length){
            sizeInc();
        }
        value[quantityRec] = node;
        quantityRec++;
        shiftUp(quantityRec - 1);

    }
    public Lenta pop(){
        if(quantityRec == 0){
            throw new IllegalStateException("isEmpt");
        }
        Lenta top = value[0];
        quantityRec --;
        if(quantityRec > 0){
            value[0] = value[quantityRec];
            shiftDown(0);
        }
        return top;
    }
    public Lenta replaceTop(Lenta newNode) {
        if (quantityRec == 0) {
            throw new IllegalStateException("Heap is empty");
        }
        Lenta oldTop = value[0];
        value[0] = newNode;
        shiftDown(0);
        return oldTop;
    }
    public void heapify(Lenta[] nodes) {
        if (nodes == null || nodes.length == 0) {
            this.quantityRec = 0;
            return;
        }
        while (value.length < nodes.length) {
            sizeInc();
        }
        for (int i = 0; i < nodes.length; i++) {
            value[i] = nodes[i];
        }
        this.quantityRec = nodes.length;

        for (int i = parent(quantityRec - 1); i >= 0; i--) {
            shiftDown(i);
        }
    }



}
