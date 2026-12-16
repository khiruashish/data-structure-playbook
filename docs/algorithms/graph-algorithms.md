# :material-map-marker-path: Graph Algorithms

## Which shortest-path algorithm?

| Situation | Algorithm | Time | Notes |
|---|---|---|---|
| Unweighted | BFS | O(V + E) | |
| Weights are 0 or 1 | 0-1 BFS (deque) | O(V + E) | 0-weight edges go to the front |
| Non-negative weights | **Dijkstra** (binary heap) | O((V + E) log V) | fails with negative edges |
| Negative weights, single source | Bellman-Ford | O(V · E) | detects negative cycles |
| All pairs, small V (≤ 400) | Floyd-Warshall | O(V³) | handles negative edges (no negative cycles) |
| DAG | topological order + relax | O(V + E) | negative weights are fine |
| Heuristic available (grid / map) | A* | ≤ Dijkstra | admissible heuristic |
| At most K edges | Bellman-Ford, K rounds | O(K · E) | Cheapest Flights (LC 787) |

## Dijkstra

```java
record Edge(int to, int w) {}

static long[] dijkstra(List<List<Edge>> g, int src) {
    long[] dist = new long[g.size()];
    Arrays.fill(dist, Long.MAX_VALUE);
    dist[src] = 0;
    var pq = new PriorityQueue<long[]>(Comparator.comparingLong(a -> a[1]));   // {node, dist}
    pq.offer(new long[]{src, 0});
    while (!pq.isEmpty()) {
        long[] top = pq.poll();
        int u = (int) top[0];
        if (top[1] > dist[u]) continue;                // stale entry (lazy deletion)
        for (Edge e : g.get(u)) {
            long nd = dist[u] + e.w();
            if (nd < dist[e.to()]) { dist[e.to()] = nd; pq.offer(new long[]{e.to(), nd}); }
        }
    }
    return dist;
}
```

**Why it works:** once a node is popped with the smallest tentative distance, no other path can be shorter, because every remaining path is at least as long and edges are non-negative. **Proof sketch:** by induction on the set of finalized nodes.

## Bellman-Ford

```java
static long[] bellmanFord(int n, int[][] edges, int src) {     // edge = {u, v, w}
    long[] d = new long[n];
    Arrays.fill(d, Long.MAX_VALUE); d[src] = 0;
    for (int i = 0; i < n - 1; i++) {
        boolean changed = false;
        for (int[] e : edges)
            if (d[e[0]] != Long.MAX_VALUE && d[e[0]] + e[2] < d[e[1]]) { d[e[1]] = d[e[0]] + e[2]; changed = true; }
        if (!changed) break;
    }
    for (int[] e : edges)                                       // an n-th relaxation means a negative cycle
        if (d[e[0]] != Long.MAX_VALUE && d[e[0]] + e[2] < d[e[1]]) throw new IllegalStateException("negative cycle");
    return d;
}
```

## Floyd-Warshall

```java
static void floyd(long[][] d) {                               // d[i][j] = weight or INF, d[i][i] = 0
    int n = d.length;
    for (int k = 0; k < n; k++)                               // k MUST be the outer loop
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];   // use INF = Long.MAX_VALUE / 4 so this can't overflow
}
```

## 0-1 BFS

```java
Deque<Integer> dq = new ArrayDeque<>(List.of(src));
dist[src] = 0;
while (!dq.isEmpty()) {
    int u = dq.pollFirst();
    for (Edge e : g.get(u)) {
        if (dist[u] + e.w() < dist[e.to()]) {
            dist[e.to()] = dist[u] + e.w();
            if (e.w() == 0) dq.offerFirst(e.to()); else dq.offerLast(e.to());
        }
    }
}
```

## Minimum spanning tree

| | Kruskal | Prim |
|---|---|---|
| Idea | sort edges, add the cheapest edge that doesn't form a cycle (DSU) | grow from a node, always taking the cheapest crossing edge (heap) |
| Time | O(E log E) | O(E log V) |
| Best for | sparse graphs, edge lists | dense graphs, adjacency lists |

```java
static long kruskal(int n, int[][] edges) {                 // {u, v, w}
    Arrays.sort(edges, Comparator.comparingInt(e -> e[2]));
    DSU dsu = new DSU(n);
    long cost = 0; int used = 0;
    for (int[] e : edges)
        if (dsu.union(e[0], e[1])) { cost += e[2]; if (++used == n - 1) break; }
    return used == n - 1 ? cost : -1;                       // −1 means the graph is disconnected
}

static long prim(List<List<Edge>> g) {
    int n = g.size(); boolean[] in = new boolean[n];
    var pq = new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[1]));  // {node, w}
    pq.offer(new int[]{0, 0});
    long cost = 0; int count = 0;
    while (!pq.isEmpty() && count < n) {
        int[] t = pq.poll();
        if (in[t[0]]) continue;
        in[t[0]] = true; cost += t[1]; count++;
        for (Edge e : g.get(t[0])) if (!in[e.to()]) pq.offer(new int[]{e.to(), e.w()});
    }
    return count == n ? cost : -1;
}
```

## Strongly connected components (Kosaraju)

1. DFS on G and push each vertex when it finishes.
2. Reverse every edge.
3. Pop vertices in finish order and DFS on the reversed graph; each tree is one SCC.

O(V + E). **Tarjan's** algorithm does it in one pass using `disc[]`, `low[]` and a stack.

## Bridges & articulation points (Tarjan)

```java
int timer = 0; int[] disc, low; List<List<Integer>> bridges = new ArrayList<>();

void dfs(List<List<Integer>> g, int u, int parent) {
    disc[u] = low[u] = ++timer;
    for (int v : g.get(u)) {
        if (v == parent) continue;
        if (disc[v] == 0) {
            dfs(g, v, u);
            low[u] = Math.min(low[u], low[v]);
            if (low[v] > disc[u]) bridges.add(List.of(u, v));   // v can't reach u or above without this edge
        } else low[u] = Math.min(low[u], disc[v]);              // back edge
    }
}
// Articulation point: a non-root u with a child v where low[v] >= disc[u], or a root with ≥ 2 DFS children.
```

## Other algorithms worth knowing

| Algorithm | Purpose | Complexity |
|---|---|---|
| Hierholzer | Eulerian path/circuit (Reconstruct Itinerary, LC 332) | O(E) |
| Ford-Fulkerson / Edmonds-Karp | max flow, bipartite matching | O(V·E²) |
| Hopcroft-Karp | max bipartite matching | O(E√V) |
| LCA with binary lifting | ancestor queries on trees | O(n log n) build, O(log n) query |
| Johnson's | all-pairs on sparse graphs with negative edges | O(V·E log V) |
| A* | heuristic shortest path | depends on the heuristic |

## Problem ladder

| # | Problem | Level | Algorithm | Companies |
|---|---|---|---|---|
| 743 | Network Delay Time | <span class="m">Medium</span> | Dijkstra | Amazon, Google |
| 1631 | Path With Minimum Effort | <span class="m">Medium</span> | Dijkstra on a grid | Google |
| 787 | Cheapest Flights Within K Stops | <span class="m">Medium</span> | Bellman-Ford / BFS | Amazon, Airbnb |
| 1514 | Path with Maximum Probability | <span class="m">Medium</span> | max-Dijkstra | Google |
| 1584 | Min Cost to Connect All Points | <span class="m">Medium</span> | Prim / Kruskal | Amazon |
| 1334 | City With Smallest Number of Neighbors | <span class="m">Medium</span> | Floyd | Uber |
| 1091 | Shortest Path in Binary Matrix | <span class="m">Medium</span> | BFS | Amazon, Meta |
| 1368 | Min Cost to Make Valid Path in Grid | <span class="h">Hard</span> | 0-1 BFS | Google |
| 1192 | Critical Connections | <span class="h">Hard</span> | Tarjan bridges | Amazon (classic) |
| 332 | Reconstruct Itinerary | <span class="h">Hard</span> | Hierholzer | Google, Uber |
| 778 | Swim in Rising Water | <span class="h">Hard</span> | Dijkstra / DSU | Google |
| 882 | Reachable Nodes in Subdivided Graph | <span class="h">Hard</span> | Dijkstra | Google |
