package ds;

/**
 * FriendLinkedList: a hand-written SINGLY LINKED LIST of friend IDs.
 * One list is kept per user and is used as that user's adjacency list.
 *
 * Node layout:   [id | next] -> [id | next] -> ... -> null
 * New friends are added at the TAIL so friends appear in the order added.
 */
public class FriendLinkedList {

    /** Inner node class: one friend ID plus a pointer to the next node. */
    private static class Node {
        int friendId;
        Node next;

        Node(int friendId) {
            this.friendId = friendId;
            this.next = null;
        }
    }

    private Node head;   // first node (null when list is empty)
    private Node tail;   // last node (makes insertion O(1))
    private int size;

    public FriendLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Insert at the end. O(1) because we keep a tail pointer.
     * Does NOT check duplicates; use contains() first (the service layer does).
     */
    public void insert(int friendId) {
        Node newNode = new Node(friendId);
        if (head == null) {          // empty list
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    /**
     * Delete the node holding friendId.
     * @return true if found and removed, false if not present. O(d)
     */
    public boolean delete(int friendId) {
        if (head == null) {
            return false;
        }
        // Case 1: the node to delete is the head
        if (head.friendId == friendId) {
            head = head.next;
            if (head == null) {      // list became empty
                tail = null;
            }
            size--;
            return true;
        }
        // Case 2: find the node BEFORE the one to delete
        Node current = head;
        while (current.next != null && current.next.friendId != friendId) {
            current = current.next;
        }
        if (current.next == null) {  // reached the end: not found
            return false;
        }
        if (current.next == tail) {  // deleting the tail
            tail = current;
        }
        current.next = current.next.next;   // skip over the deleted node
        size--;
        return true;
    }

    /** Linear search. O(d) */
    public boolean contains(int friendId) {
        Node current = head;
        while (current != null) {
            if (current.friendId == friendId) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /** Traversal: copy all IDs into an int array (in insertion order). O(d) */
    public int[] toArray() {
        int[] result = new int[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            result[index++] = current.friendId;
            current = current.next;
        }
        return result;
    }

    public int size()        { return size; }
    public boolean isEmpty() { return size == 0; }
}
