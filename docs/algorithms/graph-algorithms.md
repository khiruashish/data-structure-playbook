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

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="dijkstra,bellmanford,floyd,bfs,dfs"></div>

<div class="algo-viz" data-algos="prim,kruskal"></div>

<div class="algo-viz" data-algos="topo,cycle,bipartite"></div>
<!-- dsp:viz:end -->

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

<!-- dsp:pc:start -->
## :material-scale-balance: Pros, cons & when to use

<div class="pc-grid">
<div class="pc-card"><h4>BFS <small>O(V + E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Shortest path in unweighted graphs; level order.</p><p class="pc-con"><b>Cons:</b> Memory grows with the frontier width.</p><p class="pc-use"><b>Use when:</b> Fewest moves or edges, word ladder, multi-source spreading (rotting oranges).</p></div>
<div class="pc-card"><h4>DFS <small>O(V + E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Simple; low memory on deep, narrow graphs; the basis of topo sort, SCC and bridges.</p><p class="pc-con"><b>Cons:</b> No shortest paths; recursion can overflow the stack.</p><p class="pc-use"><b>Use when:</b> Connectivity, cycle detection, components, backtracking over graphs.</p></div>
<div class="pc-card"><h4>Dijkstra <small>O((V + E) log V) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Fast single-source shortest paths.</p><p class="pc-con"><b>Cons:</b> Wrong with negative edges.</p><p class="pc-use"><b>Use when:</b> Road networks, network latency, any non-negative weights.</p></div>
<div class="pc-card"><h4>Bellman-Ford <small>O(V·E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Handles negative edges; detects negative cycles; limits hop count.</p><p class="pc-con"><b>Cons:</b> Much slower than Dijkstra.</p><p class="pc-use"><b>Use when:</b> Negative weights, currency arbitrage, &quot;at most k stops&quot;.</p></div>
<div class="pc-card"><h4>Floyd-Warshall <small>O(V³) · O(V²)</small></h4><p class="pc-pro"><b>Pros:</b> All pairs in three loops; handles negative edges.</p><p class="pc-con"><b>Cons:</b> Cubic: only for V ≲ 400.</p><p class="pc-use"><b>Use when:</b> Small dense graphs, transitive closure, all-pairs queries.</p></div>
<div class="pc-card"><h4>0-1 BFS <small>O(V + E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Dijkstra speed without a heap.</p><p class="pc-con"><b>Cons:</b> Only for weights of 0 or 1.</p><p class="pc-use"><b>Use when:</b> Grids where some moves are free (min obstacles to remove).</p></div>
<div class="pc-card"><h4>Topological sort (Kahn) <small>O(V + E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Orders dependencies and detects cycles at the same time.</p><p class="pc-con"><b>Cons:</b> Only defined for DAGs.</p><p class="pc-use"><b>Use when:</b> Build systems, course schedule, task scheduling.</p></div>
<div class="pc-card"><h4>Prim&#x27;s MST <small>O(E log V) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Good on dense graphs; grows one tree.</p><p class="pc-con"><b>Cons:</b> Needs an adjacency list and a heap.</p><p class="pc-use"><b>Use when:</b> Dense graphs, when you already have adjacency lists.</p></div>
<div class="pc-card"><h4>Kruskal&#x27;s MST <small>O(E log E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Simple with Union-Find; good on sparse graphs.</p><p class="pc-con"><b>Cons:</b> Sorting all edges first.</p><p class="pc-use"><b>Use when:</b> Sparse graphs, edge lists, clustering.</p></div>
<div class="pc-card"><h4>Kosaraju / Tarjan <small>O(V + E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Linear-time SCCs, bridges and articulation points.</p><p class="pc-con"><b>Cons:</b> Tricky to implement correctly under pressure.</p><p class="pc-use"><b>Use when:</b> Critical connections, 2-SAT, condensing a graph into a DAG.</p></div>
<div class="pc-card"><h4>Bipartite check <small>O(V + E) · O(V)</small></h4><p class="pc-pro"><b>Pros:</b> Simple 2-colouring.</p><p class="pc-con"><b>Cons:</b> Only answers yes/no (plus a colouring).</p><p class="pc-use"><b>Use when:</b> Possible bipartition, two teams, odd-cycle detection.</p></div>
</div>
<!-- dsp:pc:end -->

<!-- dsp:java:start -->
## :material-language-java: Complete runnable Java program

Every algorithm on this page is a separate `static` method in **[`java/GraphAlgorithms.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/GraphAlgorithms.java)**. `main` calls each one with a sample input and prints the input and the result. It's one file with no dependencies, so it runs directly (Java 21 or newer):

```bash
java GraphAlgorithms.java
```

??? example "GraphAlgorithms.java: full source (click to expand)"

    ```java
    --8<-- "java/GraphAlgorithms.java"
    ```

**Output** (captured from a real run):

```text
--8<-- "java/output/GraphAlgorithms.txt"
```
<!-- dsp:java:end -->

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
