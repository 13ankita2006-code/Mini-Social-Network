package algo;

import ds.Graph;
import ds.Queue;

/**
 * BFS (Breadth-First Search): explores the graph level by level.
 *
 *   level 0: the starting user
 *   level 1: their friends
 *   level 2: friends of friends ... and so on
 *
 * The first time BFS reaches the target it has used the FEWEST possible
 * friendship hops, so the path is the shortest one (graph is unweighted).
 * A parent[] array remembers who discovered each user, so the path can be
 * rebuilt backwards from the target.
 *
 * Time O(V + E), Space O(V).
 */
public class BFS {

    /**
     * @return user IDs from source to target (both included),
     *         or null if the two users are not connected.
     */
    public static int[] shortestPath(Graph graph, int source, int target) {
        if (!graph.hasVertex(source) || !graph.hasVertex(target)) {
            return null;
        }
        int n = graph.vertexCount();
        boolean[] visited = new boolean[n + 1];
        int[] parent = new int[n + 1];          // 0 = no parent (IDs start at 1)
        Queue queue = new Queue();

        visited[source] = true;
        queue.enqueue(source);

        while (!queue.isEmpty()) {
            int current = queue.dequeue();
            if (current == target) {
                break;                           // reached the goal
            }
            int[] friends = graph.neighbors(current);
            for (int i = 0; i < friends.length; i++) {
                int friend = friends[i];
                if (!visited[friend]) {
                    visited[friend] = true;
                    parent[friend] = current;
                    queue.enqueue(friend);
                }
            }
        }

        if (!visited[target]) {
            return null;                         // no connection exists
        }

        // Rebuild the path by walking parent pointers from target back to source.
        int length = 1;
        for (int at = target; at != source; at = parent[at]) {
            length++;
        }
        int[] path = new int[length];
        int position = length - 1;
        for (int at = target; ; at = parent[at]) {
            path[position--] = at;
            if (at == source) {
                break;
            }
        }
        return path;
    }
}
