# :material-graph: Graphs

## Intuition

A graph is a set of **vertices** (entities) connected by **edges** (relationships). Cities and roads, users and friendships, tasks and dependencies, and web pages and links are all graphs. Trees, linked lists and grids are special cases.

| Kind | Meaning |
|---|---|
| Directed / undirected | Edges are one-way (follows) or two-way (friendship) |
| Weighted / unweighted | Edges carry a cost |
| Cyclic / acyclic | **DAG** = directed acyclic, which allows topological ordering |
| Connected | A path exists between every pair (strongly connected for directed graphs) |
| Sparse / dense | E ≈ V versus E ≈ V² |
| Bipartite | 2-colorable; contains no odd cycle |

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="bfs,dfs,topo,cycle,bipartite"></div>
<!-- dsp:viz:end -->

## Representations

| | Adjacency matrix | Adjacency list | Edge list |
|---|---|---|---|
| Space | O(V²) | O(V + E) | O(E) |
| Edge (u,v)? | O(1) | O(deg u) | O(E) |
| Iterate neighbours | O(V) | O(deg u) | O(E) |
| Best for | dense, Floyd-Warshall | **almost everything** | Kruskal, Bellman-Ford |

```java
// Build an adjacency list from an edge array
List<List<Integer>> g = new ArrayList<>();
for (int i = 0; i < n; i++) g.add(new ArrayList<>());
for (int[] e : edges) { g.get(e[0]).add(e[1]); g.get(e[1]).add(e[0]); }  // undirected

// Weighted graph with records
record Edge(int to, int w) {}
List<List<Edge>> wg = new ArrayList<>();
```

## BFS: shortest path in an unweighted graph, O(V + E)

```java
static int[] bfs(List<List<Integer>> g, int src) {
    int[] dist = new int[g.size()];
    Arrays.fill(dist, -1);
    dist[src] = 0;
    Queue<Integer> q = new ArrayDeque<>(List.of(src));
    while (!q.isEmpty()) {
        int u = q.poll();
        for (int v : g.get(u))
            if (dist[v] == -1) { dist[v] = dist[u] + 1; q.offer(v); }   // mark when ENQUEUED
    }
    return dist;
}
```

## DFS: reachability, components, cycles, O(V + E)

```java
static void dfs(List<List<Integer>> g, int u, boolean[] seen) {
    seen[u] = true;
    for (int v : g.get(u)) if (!seen[v]) dfs(g, v, seen);
}

// Count connected components
int components = 0;
boolean[] seen = new boolean[n];
for (int i = 0; i < n; i++) if (!seen[i]) { dfs(g, i, seen); components++; }
```

### Grid as a graph: number of islands

```java
static int numIslands(char[][] grid) {
    int count = 0;
    for (int r = 0; r < grid.length; r++)
        for (int c = 0; c < grid[0].length; c++)
            if (grid[r][c] == '1') { sink(grid, r, c); count++; }
    return count;
}
static void sink(char[][] g, int r, int c) {
    if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') return;
    g[r][c] = '0';
    sink(g, r + 1, c); sink(g, r - 1, c); sink(g, r, c + 1); sink(g, r, c - 1);
}
```

### Multi-source BFS: rotting oranges

Push **all** sources into the queue at time 0. Then each BFS layer is one minute.

## Cycle detection

=== "Undirected (parent tracking)"

    ```java
    boolean hasCycle(List<List<Integer>> g, int u, int parent, boolean[] seen) {
        seen[u] = true;
        for (int v : g.get(u)) {
            if (!seen[v]) { if (hasCycle(g, v, u, seen)) return true; }
            else if (v != parent) return true;
        }
        return false;
    }
    ```

=== "Directed (3 colors)"

    ```java
    // 0 = white (unvisited), 1 = gray (on the stack), 2 = black (done)
    boolean hasCycle(List<List<Integer>> g, int u, int[] color) {
        color[u] = 1;
        for (int v : g.get(u)) {
            if (color[v] == 1) return true;              // back edge
            if (color[v] == 0 && hasCycle(g, v, color)) return true;
        }
        color[u] = 2;
        return false;
    }
    ```

## Topological sort (DAG)

=== "Kahn's algorithm (BFS on in-degree)"

    ```java
    static List<Integer> topoSort(int n, int[][] edges) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        int[] indeg = new int[n];
        for (int[] e : edges) { g.get(e[0]).add(e[1]); indeg[e[1]]++; }
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.offer(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll(); order.add(u);
            for (int v : g.get(u)) if (--indeg[v] == 0) q.offer(v);
        }
        return order.size() == n ? order : List.of();   // empty means there is a cycle
    }
    ```

=== "DFS postorder"

    ```java
    void dfs(int u, List<List<Integer>> g, boolean[] seen, Deque<Integer> st) {
        seen[u] = true;
        for (int v : g.get(u)) if (!seen[v]) dfs(v, g, seen, st);
        st.push(u);    // push after all descendants; the stack order is the topological order
    }
    ```

## Bipartite check (2-coloring with BFS)

```java
static boolean isBipartite(int[][] g) {
    int[] color = new int[g.length];          // 0 = uncolored, 1 / −1
    for (int s = 0; s < g.length; s++) {
        if (color[s] != 0) continue;
        Queue<Integer> q = new ArrayDeque<>(List.of(s));
        color[s] = 1;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v : g[u]) {
                if (color[v] == color[u]) return false;
                if (color[v] == 0) { color[v] = -color[u]; q.offer(v); }
            }
        }
    }
    return true;
}
```

➡️ Weighted shortest paths, MST, SCC, bridges and more: see [Graph Algorithms](../algorithms/graph-algorithms.md).

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 733 | Flood Fill | <span class="e">Easy</span> | DFS | Amazon |
| 1971 | Find if Path Exists | <span class="e">Easy</span> | BFS/DSU | Service-based |
| 200 | Number of Islands | <span class="m">Medium</span> | grid DFS | Amazon (top), Google, Microsoft |
| 133 | Clone Graph | <span class="m">Medium</span> | DFS + map | Meta, Google |
| 994 | Rotting Oranges | <span class="m">Medium</span> | multi-source BFS | Amazon |
| 207 | Course Schedule | <span class="m">Medium</span> | cycle / Kahn | Amazon, Google, Meta |
| 210 | Course Schedule II | <span class="m">Medium</span> | topo order | Amazon, Google |
| 785 | Is Graph Bipartite? | <span class="m">Medium</span> | 2-color | Meta |
| 417 | Pacific Atlantic Water Flow | <span class="m">Medium</span> | reverse BFS | Google |
| 130 | Surrounded Regions | <span class="m">Medium</span> | border DFS | Google |
| 695 | Max Area of Island | <span class="m">Medium</span> | DFS size | Amazon |
| 127 | Word Ladder | <span class="h">Hard</span> | BFS on implicit graph | Amazon, Google, Meta |
| 269 | Alien Dictionary | <span class="h">Hard</span> | topo sort | Google, Meta, Airbnb |
| 329 | Longest Increasing Path in Matrix | <span class="h">Hard</span> | DFS + memo | Google |
