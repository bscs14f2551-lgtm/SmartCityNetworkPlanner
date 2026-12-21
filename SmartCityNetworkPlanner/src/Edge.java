public class Edge implements Comparable<Edge> {
    int from;
    int to;
    double weight;
    boolean isClosed;

    public Edge(int from, int to, double weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
        this.isClosed = false;
    }

    @Override
    public int compareTo(Edge other) {
        return Double.compare(this.weight, other.weight);
    }
}