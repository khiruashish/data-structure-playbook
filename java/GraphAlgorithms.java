import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * Graph algorithms, each a separate method, on the same sample graph used by the animations.
 * Nodes A..G are numbered 0..6.
 *
 * Run it (Java 21+):   java GraphAlgorithms.java
 */
public class GraphAlgorithms {

    record Edge(int to, int w) {}

    static final String NAMES = "ABCDEFG";

    static List<List<Edge>> undirected(int n, int[][] edges) {
        List<List<Edge>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) {
            g.get(e[0]).add(new Edge(e[1], e[2]));
            g.get(e[1]).add(new Edge(e[0], e[2]));
        }
        return g;
    }

    static List<List<Integer>> directed(int n, int[][] edges) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) g.get(e[0]).add(e[1]);
        return g;
    }

    // ---------------------------------------------------------------- traversal
    /** BFS — fewest edges from src to every node (-1 = unreachable). O(V + E). */
    static int[] bfs(List<List<Edge>> g, int src) {
        int[] dist = new int[g.size()];
        Arrays.fill(dist, -1);
        dist[src] = 0;
        Queue<Integer> q = new ArrayDeque<>(List.of(src));
        while (!q.isEmpty()) {
            int u = q.poll();
            for (Edge e : g.get(u)) if (dist[e.to()] == -1) { dist[e.to()] = dist[u] + 1; q.offer(e.to()); }
        }
        return dist;
    }

    /** Iterative DFS — visit order. O(V + E), no recursion-depth limit. */
    static List<Integer> dfs(List<List<Edge>> g, int src) {
        List<Integer> order = new ArrayList<>();
        boolean[] seen = new boolean[g.size()];
        Deque<Integer> stack = new ArrayDeque<>(List.of(src));
        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (seen[u]) continue;
            seen[u] = true;
            order.add(u);
            List<Edge> nb = g.get(u);
            for (int i = nb.size() - 1; i >= 0; i--) if (!seen[nb.get(i).to()]) stack.push(nb.get(i).to());
        }
        return order;
    }

    /** Number of connected components (undirected). O(V + E). */
    static int countComponents(List<List<Edge>> g) {
        boolean[] seen = new boolean[g.size()];
        int count = 0;
        for (int s = 0; s < g.size(); s++) {
            if (seen[s]) continue;
            count++;
            for (int v : dfs(g, s)) seen[v] = true;
        }
        return count;
    }

    // ---------------------------------------------------------------- shortest paths
    /** Dijkstra with a binary heap — O((V + E) log V). Non-negative weights only. */
    static long[] dijkstra(List<List<Edge>> g, int src) {
        long[] dist = new long[g.size()];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[src] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a[1]));
        pq.offer(new long[]{src, 0});
        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            int u = (int) top[0];
            if (top[1] > dist[u]) continue;                         // stale heap entry
            for (Edge e : g.get(u)) {
                long nd = dist[u] + e.w();
                if (nd < dist[e.to()]) { dist[e.to()] = nd; pq.offer(new long[]{e.to(), nd}); }
            }
        }
        return dist;
    }

    /** Bellman-Ford — O(V·E); handles negative edges and detects negative cycles. Edge = {u, v, w}. */
    static long[] bellmanFord(int n, int[][] edges, int src) {
        long INF = Long.MAX_VALUE / 4;
        long[] d = new long[n];
        Arrays.fill(d, INF);
        d[src] = 0;
        for (int round = 0; round < n - 1; round++) {
            boolean changed = false;
            for (int[] e : edges) if (d[e[0]] != INF && d[e[0]] + e[2] < d[e[1]]) { d[e[1]] = d[e[0]] + e[2]; changed = true; }
            if (!changed) break;
        }
        for (int[] e : edges)
            if (d[e[0]] != INF && d[e[0]] + e[2] < d[e[1]]) throw new IllegalStateException("negative cycle");
        return d;
    }

    /** Floyd-Warshall — all-pairs shortest paths, O(V³). INF entries = no edge. */
    static long[][] floydWarshall(long[][] w) {
        int n = w.length;
        long[][] d = new long[n][];
        for (int i = 0; i < n; i++) d[i] = w[i].clone();
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
        return d;
    }

    /** 0-1 BFS — shortest paths when every weight is 0 or 1, O(V + E). */
    static int[] zeroOneBfs(List<List<Edge>> g, int src) {
        int[] dist = new int[g.size()];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[src] = 0;
        Deque<Integer> dq = new ArrayDeque<>(List.of(src));
        while (!dq.isEmpty()) {
            int u = dq.pollFirst();
            for (Edge e : g.get(u)) {
                if (dist[u] + e.w() < dist[e.to()]) {
                    dist[e.to()] = dist[u] + e.w();
                    if (e.w() == 0) dq.offerFirst(e.to()); else dq.offerLast(e.to());
                }
            }
        }
        return dist;
    }

    // ---------------------------------------------------------------- DAGs & cycles
    /** Kahn's topological sort — O(V + E). Returns an empty list if there is a cycle. */
    static List<Integer> topoSort(int n, int[][] edges) {
        List<List<Integer>> g = directed(n, edges);
        int[] indeg = new int[n];
        for (int[] e : edges) indeg[e[1]]++;
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.offer(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int v : g.get(u)) if (--indeg[v] == 0) q.offer(v);
        }
        return order.size() == n ? order : List.of();
    }

    /** Directed cycle detection with 3 colours (0 white, 1 gray, 2 black) — O(V + E). */
    static boolean hasDirectedCycle(int n, int[][] edges) {
        List<List<Integer>> g = directed(n, edges);
        int[] color = new int[n];
        for (int s = 0; s < n; s++) if (color[s] == 0 && cycleDfs(g, s, color)) return true;
        return false;
    }

    private static boolean cycleDfs(List<List<Integer>> g, int u, int[] color) {
        color[u] = 1;
        for (int v : g.get(u)) {
            if (color[v] == 1) return true;                         // back edge
            if (color[v] == 0 && cycleDfs(g, v, color)) return true;
        }
        color[u] = 2;
        return false;
    }

    /** Bipartite check by BFS 2-colouring — O(V + E). */
    static boolean isBipartite(List<List<Edge>> g) {
        int[] color = new int[g.size()];
        for (int s = 0; s < g.size(); s++) {
            if (color[s] != 0) continue;
            color[s] = 1;
            Queue<Integer> q = new ArrayDeque<>(List.of(s));
            while (!q.isEmpty()) {
                int u = q.poll();
                for (Edge e : g.get(u)) {
                    if (color[e.to()] == color[u]) return false;
                    if (color[e.to()] == 0) { color[e.to()] = -color[u]; q.offer(e.to()); }
                }
            }
        }
        return true;
    }

    // ---------------------------------------------------------------- MST
    /** Prim — MST cost with a heap, O(E log V). Returns -1 if disconnected. */
    static long prim(List<List<Edge>> g) {
        boolean[] in = new boolean[g.size()];
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{0, 0});
        long cost = 0;
        int count = 0;
        while (!pq.isEmpty() && count < g.size()) {
            int[] t = pq.poll();
            if (in[t[0]]) continue;
            in[t[0]] = true;
            cost += t[1];
            count++;
            for (Edge e : g.get(t[0])) if (!in[e.to()]) pq.offer(new int[]{e.to(), e.w()});
        }
        return count == g.size() ? cost : -1;
    }

    /** Kruskal — sort edges + Union-Find, O(E log E). Returns -1 if disconnected. */
    static long kruskal(int n, int[][] edges) {
        int[][] sorted = edges.clone();
        Arrays.sort(sorted, Comparator.comparingInt(e -> e[2]));
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        long cost = 0;
        int used = 0;
        for (int[] e : sorted) {
            int a = find(parent, e[0]), b = find(parent, e[1]);
            if (a == b) continue;                                   // would form a cycle
            parent[a] = b;
            cost += e[2];
            if (++used == n - 1) break;
        }
        return used == n - 1 ? cost : -1;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    // ---------------------------------------------------------------- SCC & bridges
    /** Kosaraju — number of strongly connected components, O(V + E). */
    static int kosarajuSCC(int n, int[][] edges) {
        List<List<Integer>> g = directed(n, edges), rg = new ArrayList<>();
        for (int i = 0; i < n; i++) rg.add(new ArrayList<>());
        for (int[] e : edges) rg.get(e[1]).add(e[0]);
        boolean[] seen = new boolean[n];
        Deque<Integer> finished = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (!seen[i]) fillOrder(g, i, seen, finished);
        Arrays.fill(seen, false);
        int count = 0;
        while (!finished.isEmpty()) {
            int v = finished.pop();
            if (seen[v]) continue;
            count++;
            Deque<Integer> st = new ArrayDeque<>(List.of(v));
            seen[v] = true;
            while (!st.isEmpty()) for (int w : rg.get(st.pop())) if (!seen[w]) { seen[w] = true; st.push(w); }
        }
        return count;
    }

    private static void fillOrder(List<List<Integer>> g, int u, boolean[] seen, Deque<Integer> out) {
        seen[u] = true;
        for (int v : g.get(u)) if (!seen[v]) fillOrder(g, v, seen, out);
        out.push(u);
    }

    /** Tarjan — bridges (critical connections) in an undirected graph, O(V + E). */
    static List<int[]> bridges(int n, int[][] edges) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) { g.get(e[0]).add(e[1]); g.get(e[1]).add(e[0]); }
        int[] disc = new int[n], low = new int[n], timer = {0};
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if (disc[i] == 0) bridgeDfs(g, i, -1, disc, low, timer, out);
        return out;
    }

    private static void bridgeDfs(List<List<Integer>> g, int u, int parent, int[] disc, int[] low, int[] timer, List<int[]> out) {
        disc[u] = low[u] = ++timer[0];
        for (int v : g.get(u)) {
            if (v == parent) continue;
            if (disc[v] == 0) {
                bridgeDfs(g, v, u, disc, low, timer, out);
                low[u] = Math.min(low[u], low[v]);
                if (low[v] > disc[u]) out.add(new int[]{u, v});
            } else low[u] = Math.min(low[u], disc[v]);
        }
    }

    // ---------------------------------------------------------------- demo
    static String named(List<Integer> ids) {
        StringBuilder sb = new StringBuilder();
        for (int id : ids) sb.append(sb.isEmpty() ? "" : " -> ").append(NAMES.charAt(id));
        return sb.toString();
    }

    static String namedDist(long[] d) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.length; i++) sb.append(i == 0 ? "" : ", ").append(NAMES.charAt(i)).append('=').append(d[i]);
        return sb.toString();
    }

    public static void main(String[] args) {
        // Same weighted graph as the animations: A-B 4, A-C 3, B-C 1, B-D 2, C-D 4, C-F 7, B-E 6, D-E 3, D-F 2, E-G 2, F-G 5
        int[][] und = {{0, 1, 4}, {0, 2, 3}, {1, 2, 1}, {1, 3, 2}, {2, 3, 4}, {2, 5, 7}, {1, 4, 6}, {3, 4, 3}, {3, 5, 2}, {4, 6, 2}, {5, 6, 5}};
        List<List<Edge>> g = undirected(7, und);

        System.out.println("BFS levels from A : " + namedDist(Arrays.stream(bfs(g, 0)).asLongStream().toArray()));
        System.out.println("DFS order from A  : " + named(dfs(g, 0)));
        System.out.println("Components        : " + countComponents(g));
        System.out.println("Dijkstra from A   : " + namedDist(dijkstra(g, 0)));

        // Directed graph with negative edges (same as the Bellman-Ford animation)
        int[][] neg = {{0, 1, 6}, {0, 2, 5}, {0, 3, 5}, {2, 1, -2}, {3, 2, -2}, {1, 4, -1}, {2, 4, 1}, {3, 5, -1}, {4, 6, 3}, {5, 6, 3}};
        System.out.println("Bellman-Ford      : " + namedDist(bellmanFord(7, neg, 0)));

        long I = Long.MAX_VALUE / 4;
        long[][] fw = floydWarshall(new long[][]{{0, 3, I, 7}, {8, 0, 2, I}, {5, I, 0, 1}, {2, I, I, 0}});
        System.out.println("Floyd-Warshall    : " + Arrays.deepToString(fw));

        List<List<Edge>> zeroOne = undirected(4, new int[][]{{0, 1, 1}, {0, 2, 0}, {2, 1, 0}, {1, 3, 1}});
        System.out.println("0-1 BFS from 0    : " + Arrays.toString(zeroOneBfs(zeroOne, 0)));

        int[][] dag = {{0, 2}, {0, 3}, {1, 3}, {2, 4}, {3, 4}, {2, 5}, {4, 5}, {4, 6}, {5, 6}};
        System.out.println("Topological order : " + named(topoSort(7, dag)));

        int[][] cyclic = {{0, 1}, {1, 2}, {2, 5}, {2, 3}, {3, 4}, {4, 1}};
        System.out.println("Has cycle (DAG)   : " + hasDirectedCycle(7, dag));
        System.out.println("Has cycle (B>C>D>E>B): " + hasDirectedCycle(6, cyclic));

        System.out.println("Bipartite?        : " + isBipartite(g) + " (triangle A-B-C is an odd cycle)");
        System.out.println("Prim MST cost     : " + prim(g));
        System.out.println("Kruskal MST cost  : " + kruskal(7, und));

        int[][] sccEdges = {{0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}, {4, 5}, {5, 3}, {6, 5}};
        System.out.println("SCC count         : " + kosarajuSCC(7, sccEdges) + "  ({A,B,C}, {D,E,F}, {G})");

        List<int[]> br = bridges(5, new int[][]{{0, 1}, {1, 2}, {2, 0}, {1, 3}, {3, 4}});
        StringBuilder sb = new StringBuilder();
        for (int[] e : br) sb.append(sb.isEmpty() ? "" : ", ").append(e[0]).append('-').append(e[1]);
        System.out.println("Bridges           : " + sb);
    }
}
