package ds;

/**
 * Queue: hand-written FIFO queue of ints, built from linked nodes.
 * First in, first out. BFS uses it to visit users level by level.
 *
 *   front -> [a] -> [b] -> [c] <- rear
 *   dequeue removes at front, enqueue adds at rear. Both O(1).
 */
public class Queue {

    private static class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public void enqueue(int value) {
        Node node = new Node(value);
        if (rear == null) {
            front = node;
            rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    public int dequeue() {
        if (front == null) {
            throw new IllegalStateException("Queue is empty.");
        }
        int value = front.value;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return value;
    }

    public boolean isEmpty() { return size == 0; }
    public int size()        { return size; }
}
