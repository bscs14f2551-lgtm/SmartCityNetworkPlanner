import java.util.ArrayList;

public class MinHeap {
    private ArrayList<Edge> heap;

    public MinHeap() {
        heap = new ArrayList<>();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public void insert(Edge edge) {
        heap.add(edge);
        siftUp(heap.size() - 1);
    }

    public Edge extractMin() {
        if (heap.isEmpty()) return null;
        Edge min = heap.get(0);
        Edge last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return min;
    }

    private void siftUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (heap.get(idx).weight < heap.get(parent).weight) {
                swap(idx, parent);
                idx = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int idx) {
        int n = heap.size();
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int smallest = idx;

            if (left < n && heap.get(left).weight < heap.get(smallest).weight) {
                smallest = left;
            }
            if (right < n && heap.get(right).weight < heap.get(smallest).weight) {
                smallest = right;
            }
            if (smallest != idx) {
                swap(idx, smallest);
                idx = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        Edge temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}