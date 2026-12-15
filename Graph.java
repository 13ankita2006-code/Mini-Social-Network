package ds;

/**
 * Graph: undirected graph stored as an ADJACENCY LIST.
 *
 *   vertex  = a registered user (vertex IDs are 1, 2, 3, ...)
 *   edge    = a friendship (undirected: A-B means A is B's friend AND B is A's friend)
 *   adjacency list = adj[id] is a FriendLinkedList holding that user's friend IDs
 *
 * Because addEdge/removeEdge always update BOTH ends together, friendships can
 * never become one-sided.
 */
public class Graph {

    private FriendLinkedList[] adj;   // index = vertex id; index 0 is unused
    private int vertexCount;
    private int edgeCount;

    public Graph() {
        adj = new FriendLinkedList[16];
        vertexCount = 0;
        edgeCount = 0;
    }

    /** Add a new vertex and return its auto-assigned ID. O(1) amortized. */
    public int addVertex() {
        vertexCount++;
        if (vertexCount >= adj.length) {        // grow the array when full
            FriendLinkedList[] bigger = new FriendLinkedList[adj.length * 2];
            for (int i = 0; i < adj.length; i++) {
                bigger[i] = adj[i];
            }
            adj = bigger;
        }
        adj[vertexCount] = new FriendLinkedList();
        return vertexCount;
    }

    public boolean hasVertex(int id) {
        return id >= 1 && id <= vertexCount;
    }

    public boolean hasEdge(int a, int b) {
        return hasVertex(a) && hasVertex(b) && adj[a].contains(b);
    }

    /**
     * Add an undirected edge.
     * @return false if it is a self-loop, a vertex is missing, or the edge already exists.
     * O(d)
     */
    public boolean addEdge(int a, int b) {
        if (a == b || !hasVertex(a) || !hasVertex(b) || hasEdge(a, b)) {
            return false;
        }
        adj[a].insert(b);
        adj[b].insert(a);
        edgeCount++;
        return true;
    }

    /** Remove an undirected edge. @return false if it did not exist. O(d) */
    public boolean removeEdge(int a, int b) {
        if (!hasEdge(a, b)) {
            return false;
        }
        adj[a].delete(b);
        adj[b].delete(a);
        edgeCount--;
        return true;
    }

    /** Friend IDs of a vertex (empty array if the vertex does not exist). O(d) */
    public int[] neighbors(int id) {
        if (!hasVertex(id)) {
            return new int[0];
        }
        return adj[id].toArray();
    }

    public int degree(int id) {
        return hasVertex(id) ? adj[id].size() : 0;
    }

    public int vertexCount() { return vertexCount; }
    public int edgeCount()   { return edgeCount; }
}
