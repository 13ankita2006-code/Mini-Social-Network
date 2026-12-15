package ds;

import model.User;

/**
 * HashTable: hand-written hash map  (username -> User).
 *
 * HASHING IDEA: turn a String key into a number, then use  number % capacity
 * to pick a "bucket" (array slot). Finding a user needs no loop over all users.
 *
 * COLLISIONS: two different usernames may land in the same bucket. We use
 * SEPARATE CHAINING: every bucket is a small linked list of entries.
 *
 * RESIZING: when entries/capacity > 0.75 the table doubles and every entry is
 * re-hashed, so the chains stay short and operations stay O(1) on average.
 */
public class HashTable {

    private static class Entry {
        final String key;
        User value;
        Entry next;

        Entry(String key, User value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private Entry[] buckets;
    private int size;

    public HashTable() {
        buckets = new Entry[INITIAL_CAPACITY];
        size = 0;
    }

    /** Polynomial hash: h = h*31 + char. Result is mapped into [0, capacity). */
    private int indexFor(String key, int capacity) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = 31 * h + key.charAt(i);
        }
        return (h & 0x7fffffff) % capacity;   // & 0x7fffffff makes it non-negative
    }

    /** Insert, or replace the value if the key already exists. Average O(1). */
    public void put(String key, User value) {
        int index = indexFor(key, buckets.length);
        Entry current = buckets[index];
        while (current != null) {
            if (current.key.equals(key)) {   // key exists: update
                current.value = value;
                return;
            }
            current = current.next;
        }
        buckets[index] = new Entry(key, value, buckets[index]);  // insert at chain head
        size++;
        if ((double) size / buckets.length > MAX_LOAD_FACTOR) {
            resize();
        }
    }

    /** @return the User, or null if the key is absent. Average O(1). */
    public User get(String key) {
        Entry current = buckets[indexFor(key, buckets.length)];
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    /** Remove a key. @return true if it existed. Average O(1). */
    public boolean remove(String key) {
        int index = indexFor(key, buckets.length);
        Entry current = buckets[index];
        Entry previous = null;
        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    /** Double the capacity and re-hash every entry. O(n), but happens rarely. */
    private void resize() {
        Entry[] old = buckets;
        buckets = new Entry[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Entry current = old[i];
            while (current != null) {
                Entry next = current.next;               // save before relinking
                int index = indexFor(current.key, buckets.length);
                current.next = buckets[index];
                buckets[index] = current;
                current = next;
            }
        }
    }

    public int size()     { return size; }
    public int capacity() { return buckets.length; }
}
