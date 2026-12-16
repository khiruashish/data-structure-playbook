# :material-set-merge: Union-Find (Disjoint Set Union)

## Intuition

Each group elects a **leader** (root). `find(x)` follows parent pointers up to the leader, and `union(a, b)` makes one leader report to the other. Two optimizations together make each operation **almost O(1)**:

- **Path compression**: during `find`, point every visited node directly at the root.
- **Union by rank or size**: attach the shorter tree under the taller one.

| Operation | Naive | With both optimizations |
|---|---|---|
| find | O(n) | O(α(n)), where α ≤ 4 for any realistic n |
| union | O(n) | O(α(n)) |
| Space | O(n) | O(n) |

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="unionfind"></div>
<!-- dsp:viz:end -->

## Implementation

```java
public final class DSU {
    private final int[] parent, size;
    private int components;

    public DSU(int n) {
        parent = new int[n]; size = new int[n]; components = n;
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
    }

    public int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];   // path halving (iterative, no stack overflow)
            x = parent[x];
        }
        return x;
    }

    public boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false;           // already connected: this edge would form a cycle
        if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        size[ra] += size[rb];
        components--;
        return true;
    }

    public boolean connected(int a, int b) { return find(a) == find(b); }
    public int components() { return components; }
    public int sizeOf(int x) { return size[find(x)]; }
}
```

## When to reach for DSU

- **Dynamic connectivity**: edges arrive over time and you need "are these connected?"
- **Cycle detection in undirected graphs** (`union` returns false).
- **Kruskal's MST**.
- **Grouping by equivalence**: accounts merge, similar strings, equations.
- **Offline queries**: sort the queries and edges by weight, then union incrementally.

```java
// Redundant Connection (LC 684): the first edge that closes a cycle
static int[] findRedundantConnection(int[][] edges) {
    DSU d = new DSU(edges.length + 1);
    for (int[] e : edges) if (!d.union(e[0], e[1])) return e;
    return new int[0];
}
```

## Problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 547 | Number of Provinces | <span class="m">Medium</span> | Amazon, Goldman |
| 684 | Redundant Connection | <span class="m">Medium</span> | Google |
| 323 | Number of Connected Components | <span class="m">Medium</span> | LinkedIn, Google |
| 261 | Graph Valid Tree | <span class="m">Medium</span> | Google, Meta |
| 721 | Accounts Merge | <span class="m">Medium</span> | Meta, Google, Amazon |
| 990 | Satisfiability of Equality Equations | <span class="m">Medium</span> | Google |
| 1319 | Number of Operations to Make Network Connected | <span class="m">Medium</span> | Amazon |
| 399 | Evaluate Division | <span class="m">Medium</span> | Google, Uber (weighted DSU) |
| 1584 | Min Cost to Connect All Points | <span class="m">Medium</span> | Amazon (Kruskal) |
| 305 | Number of Islands II | <span class="h">Hard</span> | Google, Uber |
| 1697 | Edge-Length-Limited Paths | <span class="h">Hard</span> | Google (offline) |
| 778 | Swim in Rising Water | <span class="h">Hard</span> | Google |
