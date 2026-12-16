# :material-graph: Graphs: Solved Interview Questions

First name what the nodes and edges are; often the graph is implicit (grid cells, words, equations). Then choose: **BFS** for fewest steps, **DFS** for reachability and structure, **topological sort** for dependencies, **Dijkstra** for weighted shortest paths. Mark a node visited when you **enqueue** it, not when you dequeue it.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 200 | [Number of Islands](#lc-200) | <span class="m">Medium</span> | Grid flood fill (BFS/DFS) | O(m·n) | Amazon, Google, Microsoft, Apple |
| 207 | [Course Schedule](#lc-207) | <span class="m">Medium</span> | Topological sort (Kahn) | O(V + E) | Microsoft |
| 994 | [Rotting Oranges](#lc-994) | <span class="m">Medium</span> | Multi-source BFS | O(m·n) | Amazon |
| 332 | [Reconstruct Itinerary](#lc-332) | <span class="h">Hard</span> | Eulerian path (Hierholzer) | O(E log E) | Google, Uber / Lyft |
| 399 | [Evaluate Division](#lc-399) | <span class="m">Medium</span> | Weighted graph + DFS (or Union-Find) | O(Q · | Google, Uber / Lyft |
| 1192 | [Critical Connections in a Network](#lc-1192) | <span class="h">Hard</span> | Bridges (Tarjan low-link) | O(V + E) | Amazon, Google |
| 1293 | [Shortest Path in a Grid with Obstacles Elimination](#lc-1293) | <span class="h">Hard</span> | BFS over (cell, state) | O(m·n·k) | Google, Uber / Lyft |
| 127 | [Word Ladder](#lc-127) | <span class="h">Hard</span> | BFS on an implicit graph | O(N · L · 26) | Amazon |
| 133 | [Clone Graph](#lc-133) | <span class="m">Medium</span> | DFS + hash map original → copy | O(V + E) | Microsoft |
| 547 | [Number of Provinces](#lc-547) | <span class="m">Medium</span> | Union-Find (or DFS) | O(n² · α(n)) | Goldman Sachs / Morgan Stanley / JPMorgan |
| 743 | [Network Delay Time](#lc-743) | <span class="m">Medium</span> | Dijkstra | O(E log V) | Google |
| 787 | [Cheapest Flights Within K Stops](#lc-787) | <span class="m">Medium</span> | Bellman-Ford limited to k+1 rounds | O(k · E) | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 417 | [Pacific Atlantic Water Flow](#lc-417) | <span class="m">Medium</span> | Reverse multi-source BFS | O(m·n) | Google |
| 269 | [Alien Dictionary](#lc-269) | <span class="h">Hard</span> | Build the graph from adjacent words + topological sort | O(total characters) | Google |
| 1631 | [Path With Minimum Effort](#lc-1631) | <span class="m">Medium</span> | Dijkstra on the maximum edge | O(m·n · log(m·n)) | Google |
| 305 | [Number of Islands II](#lc-305) | <span class="h">Hard</span> | Union-find (online) | O(k · α(mn)) | Google |
| 778 | [Swim in Rising Water](#lc-778) | <span class="h">Hard</span> | Dijkstra on the bottleneck (minimax path) | O(n² log n) | Google |
| 815 | [Bus Routes](#lc-815) | <span class="h">Hard</span> | BFS over buses | O(Σ route lengths) | Uber / Lyft |
| 1101 | [The Earliest Moment When Everyone Become Friends](#lc-1101) | <span class="m">Medium</span> | Sort by time + union-find | O(L log L) | Google |
| 1197 | [Minimum Knight Moves](#lc-1197) | <span class="m">Medium</span> | BFS with symmetry | O(max(|x|,|y|)²) | Google |
| 1376 | [Time Needed to Inform All Employees](#lc-1376) | <span class="m">Medium</span> | Tree DFS (longest weighted path) | O(n) | Google |

## 200. Number of Islands {#lc-200}

<span class="m">Medium</span> · **Pattern:** Grid flood fill (BFS/DFS) · **Asked at:** Amazon, Google, Microsoft, Apple

**Problem.** Count the islands of '1's, connected 4-directionally.

**Brute force.** This is already optimal. The interviewer is testing clean traversal code.

**Key insight.** Each unvisited land cell starts a new island. Flood-fill it so that none of its cells is counted again. Every cell is processed once.

**Approach.**

1. Scan the grid. On a '1': `count++`, then BFS, setting each reached cell to '0' **when you enqueue it**.
2. Return the count.

```java
--8<-- "java/solutions/Graphs.java:numIslands"
```

**Complexity.** Time **O(m·n)** · Space **O(min(m, n)) for the BFS queue**

**Edge cases & follow-ups.**

- Ask whether you may modify the grid; if not, use `visited[][]`.
- Recursive DFS can overflow the stack on a 1000×1000 all-land grid; BFS avoids that.
- Follow-ups: Max Area (LC 695); Number of Islands II (LC 305, online: Union-Find); Number of Distinct Islands (LC 694: shape signature).

## 207. Course Schedule {#lc-207}

<span class="m">Medium</span> · **Pattern:** Topological sort (Kahn) · **Asked at:** Microsoft

**Problem.** Given prerequisite pairs, can you finish every course?

**Brute force.** DFS from every node looking for a cycle, without memoisation: exponential in the worst case.

**Key insight.** Courses are nodes and `b → a` means take b before a. All courses can be finished exactly when there's **no cycle**. Kahn's algorithm takes courses whose remaining prerequisites are zero; anything left over is in a cycle.

**Approach.**

1. Build the adjacency list and in-degree array.
2. Queue every course with in-degree 0.
3. Pop, count it, and decrement each neighbour's in-degree, queueing any that reach 0.
4. Return `taken == n`.

```java
--8<-- "java/solutions/Graphs.java:canFinish"
```

**Complexity.** Time **O(V + E)** · Space **O(V + E)**

**Edge cases & follow-ups.**

- Get the edge direction right (`[a, b]` means b comes first).
- Course Schedule II (LC 210): return the pop order.
- DFS alternative: 3-colour cycle detection (white, gray, black).

## 994. Rotting Oranges {#lc-994}

<span class="m">Medium</span> · **Pattern:** Multi-source BFS · **Asked at:** Amazon

**Problem.** Each minute, rotten oranges rot their 4 neighbours. How many minutes until none are fresh (-1 if never)?

**Brute force.** Simulate minute by minute, scanning the whole grid each time: O((m·n)²).

**Key insight.** Every rotten orange spreads at the same time, so put **all of them in the queue at minute 0**. Each BFS level is one minute. Count the fresh oranges so you can stop early and detect unreachable ones.

**Approach.**

1. Queue every 2 and count every 1.
2. Process the queue level by level, rotting fresh neighbours and decrementing `fresh`.
3. Return the minutes if `fresh == 0`, else -1.

```java
--8<-- "java/solutions/Graphs.java:orangesRotting"
```

**Complexity.** Time **O(m·n)** · Space **O(m·n)**

**Edge cases & follow-ups.**

- No fresh oranges at the start → 0, not -1.
- The same multi-source pattern solves Walls and Gates (LC 286) and 01 Matrix (LC 542).

## 332. Reconstruct Itinerary {#lc-332}

<span class="h">Hard</span> · **Pattern:** Eulerian path (Hierholzer) · **Asked at:** Google, Uber / Lyft

**Problem.** Use every ticket exactly once, starting from JFK. Return the lexicographically smallest itinerary.

**Brute force.** Backtracking DFS that tries destinations in order and undoes on dead ends: correct, but can be exponential.

**Key insight.** Using every edge once is an **Eulerian path**. In Hierholzer's algorithm you keep taking the smallest remaining edge, and add an airport to the route only once it has no edges left (post-order). Reversing that order gives the itinerary. A dead end hit early gets placed at the end automatically.

**Approach.**

1. Map each airport to a min-heap of its destinations.
2. `visit(a)`: while `a` has tickets, `visit(poll())`; then `route.addFirst(a)`.
3. Start from JFK.

```java
--8<-- "java/solutions/Graphs.java:findItinerary"
```

**Complexity.** Time **O(E log E)** · Space **O(E)**

**Edge cases & follow-ups.**

- `[[JFK,KUL],[JFK,NRT],[NRT,JFK]]`: greedy takes KUL first and gets stuck, but post-order still produces JFK→NRT→JFK→KUL.
- Explain why the post-order works. That explanation is what the interviewer is listening for.

## 399. Evaluate Division {#lc-399}

<span class="m">Medium</span> · **Pattern:** Weighted graph + DFS (or Union-Find) · **Asked at:** Google, Uber / Lyft

**Problem.** Given equations like `a / b = 2.0`, answer queries like `a / c`, or -1.0 if they can't be determined.

**Brute force.** There's no simpler correct method: you must chain the ratios.

**Key insight.** Model each variable as a node. `a / b = k` is an edge a→b with weight k and b→a with weight 1/k. A query is a path, and its answer is the **product of the weights** along it.

**Approach.**

1. Build both edge directions.
2. For each query: if either variable is unknown, return -1. Otherwise DFS from a to b, multiplying the weights.
3. `x / x` for an unknown x is -1, but for a known x it's 1.

```java
--8<-- "java/solutions/Graphs.java:calcEquation"
```

**Complexity.** Time **O(Q · (V + E))** · Space **O(V + E)**

**Edge cases & follow-ups.**

- Follow-up for many queries: weighted Union-Find stores the ratio to the root, giving near-O(1) per query.
- Floyd–Warshall over the ratios also works for small V.

## 1192. Critical Connections in a Network {#lc-1192}

<span class="h">Hard</span> · **Pattern:** Bridges (Tarjan low-link) · **Asked at:** Amazon, Google

**Problem.** Return every connection whose removal disconnects the network.

**Brute force.** Remove each edge and check connectivity: O(E · (V + E)).

**Key insight.** In a DFS tree, `disc[u]` is when u was discovered and `low[u]` is the earliest discovery time u's subtree can reach using **one back edge**. The tree edge u–v is a bridge exactly when `low[v] > disc[u]`: v's subtree has no other way back.

**Approach.**

1. DFS assigning `disc` and `low`.
2. Tree edge: recurse, then `low[u] = min(low[u], low[v])`; it's a bridge if `low[v] > disc[u]`.
3. Back edge (an already-visited node that isn't the parent): `low[u] = min(low[u], disc[v])`.

```java
--8<-- "java/solutions/Graphs.java:criticalConnections"
```

**Complexity.** Time **O(V + E)** · Space **O(V + E)**

**Edge cases & follow-ups.**

- Skip the parent edge, or every edge would look like a cycle. With parallel edges, skip by edge id instead.
- Articulation points use `≥` instead of `>`, plus a special rule for the root.

## 1293. Shortest Path in a Grid with Obstacles Elimination {#lc-1293}

<span class="h">Hard</span> · **Pattern:** BFS over (cell, state) · **Asked at:** Google, Uber / Lyft

**Problem.** Find the fewest steps from the top-left to the bottom-right corner, removing at most k walls.

**Brute force.** DFS over all paths: exponential.

**Key insight.** Plain BFS fails because arriving at a cell with **more removals left** is a better state. So the BFS state is `(row, col, removalsLeft)`, and each state is visited at most once.

**Approach.**

1. Shortcut: if `k ≥ m + n - 2`, return the Manhattan distance.
2. BFS from `(0, 0, k)`. Stepping onto a wall uses up one removal.
3. Mark `seen[r][c][left]`. The first time you reach the target is the answer.

```java
--8<-- "java/solutions/Graphs.java:shortestPath"
```

**Complexity.** Time **O(m·n·k)** · Space **O(m·n·k)**

**Edge cases & follow-ups.**

- Shrink the state space: keep only the best `left` per cell, and skip a state when a better `left` has already reached that cell.
- This 'add a dimension to the state' trick also solves key-and-door grids (LC 864) and flights with at most k stops.

## 127. Word Ladder {#lc-127}

<span class="h">Hard</span> · **Pattern:** BFS on an implicit graph · **Asked at:** Amazon

**Problem.** Find the length of the shortest transformation from `begin` to `end`, changing one letter at a time, where every intermediate word must be in the list.

**Brute force.** Compare every pair of words to build the edges: O(N² · L).

**Key insight.** Words are nodes and one-letter changes are edges, so fewest steps means BFS. Generate the neighbours by trying all 26 letters at each position, which is much faster than comparing all pairs when N is large.

**Approach.**

1. Put the words in a set; if `end` isn't there, return 0.
2. BFS level by level; for each word try every `(position, letter)`.
3. Removing a word from the set when it's enqueued doubles as the visited mark.

```java
--8<-- "java/solutions/Graphs.java:ladderLength"
```

**Complexity.** Time **O(N · L · 26)** · Space **O(N · L)**

**Edge cases & follow-ups.**

- The answer counts **words**, not edges (hit→hot→dot→dog→cog is 5).
- Bidirectional BFS (from both ends) cuts the explored states hugely, which is a good senior-level follow-up.
- Word Ladder II (LC 126): BFS to build parent links, then DFS to list every shortest path.

## 133. Clone Graph {#lc-133}

<span class="m">Medium</span> · **Pattern:** DFS + hash map original → copy · **Asked at:** Microsoft

**Problem.** Deep-copy a connected undirected graph.

**Brute force.** There's no simpler correct method; the trap is infinite recursion on cycles.

**Key insight.** Map each original node to its copy. Create the copy **before** visiting the neighbours, so a cycle that comes back to this node finds the copy and stops.

**Approach.**

1. If `n` is already in the map, return its copy.
2. Otherwise create the copy, map it, then add `clone(neighbor)` for every neighbour.

```java
--8<-- "java/solutions/Graphs.java:cloneGraph"
```

**Complexity.** Time **O(V + E)** · Space **O(V)**

**Edge cases & follow-ups.**

- A null input returns null.
- BFS works the same way.
- This is the same pattern as Copy List with Random Pointer (LC 138).

## 547. Number of Provinces {#lc-547}

<span class="m">Medium</span> · **Pattern:** Union-Find (or DFS) · **Asked at:** Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Given an adjacency matrix of cities, count the connected groups.

**Brute force.** DFS from every unvisited city, counting how many times you start: O(n²). That's equally good, so mention it.

**Key insight.** Union-Find: start with n groups, and each union that joins **two different** groups reduces the count by one. Path compression plus union by size makes each operation nearly O(1).

**Approach.**

1. `parent[i] = i`, `size[i] = 1`, `groups = n`.
2. For each connected pair: find both roots; if they differ, attach the smaller tree to the larger and decrease `groups`.

```java
--8<-- "java/solutions/Graphs.java:findCircleNum"
```

**Complexity.** Time **O(n² · α(n))** · Space **O(n)**

**Edge cases & follow-ups.**

- Only scan `j > i`: the matrix is symmetric.
- Union-Find shines when edges arrive **online** (LC 305 Number of Islands II, LC 1101 Earliest Moment Friends).

## 743. Network Delay Time {#lc-743}

<span class="m">Medium</span> · **Pattern:** Dijkstra · **Asked at:** Google

**Problem.** A signal starts at node k. How long until every node receives it (or -1)?

**Brute force.** Bellman-Ford: O(V · E). It's correct, but slower than needed with non-negative weights.

**Key insight.** Every node gets the signal at its **shortest-path** time. Run Dijkstra from k; the answer is the **largest** of those times, because the last node to hear decides.

**Approach.**

1. Build an adjacency list.
2. Dijkstra with a min-heap, skipping stale heap entries.
3. Return the maximum distance, or -1 if any node is still at infinity.

```java
--8<-- "java/solutions/Graphs.java:networkDelayTime"
```

**Complexity.** Time **O(E log V)** · Space **O(V + E)**

**Edge cases & follow-ups.**

- Nodes are numbered 1..n, so size the arrays n + 1.
- Negative weights rule out Dijkstra: say so, and fall back to Bellman-Ford.

## 787. Cheapest Flights Within K Stops {#lc-787}

<span class="m">Medium</span> · **Pattern:** Bellman-Ford limited to k+1 rounds · **Asked at:** Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Find the cheapest price from src to dst using at most k stops.

**Brute force.** DFS over all routes: exponential. Plain Dijkstra on cost alone can discard a pricier route that has fewer stops.

**Key insight.** k stops means at most k + 1 flights, and Bellman-Ford's round r finds the cheapest routes using at most r edges. Run k + 1 rounds, relaxing from a **copy** of the previous round so one round can't chain two flights.

**Approach.**

1. `price[src] = 0`, everything else ∞.
2. Repeat k + 1 times: `next = price.clone()`; relax every flight from `price` into `next`.
3. Return `price[dst]`, or -1.

```java
--8<-- "java/solutions/Graphs.java:findCheapestPrice"
```

**Complexity.** Time **O(k · E)** · Space **O(n)**

**Edge cases & follow-ups.**

- Without the copy you'd count too many flights in one round, which is the classic bug.
- Alternative: Dijkstra or BFS over the state (city, stops used).

## 417. Pacific Atlantic Water Flow {#lc-417}

<span class="m">Medium</span> · **Pattern:** Reverse multi-source BFS · **Asked at:** Google

**Problem.** Water flows to neighbours with height ≤ the current cell. Which cells can reach both oceans?

**Brute force.** DFS from every cell to see which oceans it reaches: O((m·n)²).

**Key insight.** Reverse the question. Start from each ocean's border cells and climb **uphill** (to neighbours ≥ the current height). Those are exactly the cells that can drain into that ocean. Intersect the two sets.

**Approach.**

1. Pacific starts: the top row and left column. Atlantic starts: the bottom row and right column.
2. BFS from each set into neighbours of greater or equal height.
3. Collect the cells marked by both.

```java
--8<-- "java/solutions/Graphs.java:pacificAtlantic"
```

**Complexity.** Time **O(m·n)** · Space **O(m·n)**

**Edge cases & follow-ups.**

- The reversed condition is `≥`, not `>`, because water flows across equal heights.
- This multi-source reverse search is the same idea as Surrounded Regions (LC 130) and Walls and Gates.

## 269. Alien Dictionary {#lc-269}

<span class="h">Hard</span> · **Pattern:** Build the graph from adjacent words + topological sort · **Asked at:** Google

**Problem.** Given words sorted in an unknown alphabet, find a valid letter order ("" if none exists).

**Brute force.** Try letter permutations: factorial.

**Key insight.** Each **adjacent pair** of words gives at most one rule: the first position where they differ (`a[j]` comes before `b[j]`). Those rules form a graph, and any topological order is a valid alphabet.

**Approach.**

1. Add every letter as a node (even letters with no rules).
2. For each adjacent pair: if the longer word comes first and the shorter is its prefix ("abc" then "ab"), return "". Otherwise add an edge for the first difference.
3. Run Kahn's algorithm. If some letters are never output, there's a cycle, so return "".

```java
--8<-- "java/solutions/Graphs.java:alienOrder"
```

**Complexity.** Time **O(total characters)** · Space **O(alphabet²)**

**Edge cases & follow-ups.**

- Only the **first** differing character gives information; later characters say nothing.
- Use a set for each letter's edges so duplicate rules don't inflate the in-degrees.
- Any valid order is accepted, so say this to the interviewer.

## 1631. Path With Minimum Effort {#lc-1631}

<span class="m">Medium</span> · **Pattern:** Dijkstra on the maximum edge · **Asked at:** Google

**Problem.** A path's effort is its largest height difference between adjacent cells. Find the minimum effort to go from the top-left to the bottom-right.

**Brute force.** Try every path: exponential.

**Key insight.** This is Dijkstra with a different path cost: `max(effort so far, this step)` instead of a sum. It still works because the cost never decreases along a path, so the cheapest frontier cell can be settled safely.

**Approach.**

1. Min-heap ordered by effort, starting with `(0, 0, 0)`.
2. Pop; if it's the target, return its effort.
3. For each neighbour, `e = max(cur, |Δh|)`; push it if that improves the neighbour.

```java
--8<-- "java/solutions/Graphs.java:minimumEffortPath"
```

**Complexity.** Time **O(m·n · log(m·n))** · Space **O(m·n)**

**Edge cases & follow-ups.**

- Alternatives: binary search on the effort plus a BFS check, or Kruskal with Union-Find until the corners connect. All three are worth naming.
- Swim in Rising Water (LC 778) is the same problem with node weights.

## 305. Number of Islands II {#lc-305}

<span class="h">Hard</span> · **Pattern:** Union-find (online) · **Asked at:** Google

**Problem.** Land is added one cell at a time. After each addition, report the number of islands.

**Brute force.** Run a full island count (LC 200) after each addition: O(k · m · n).

**Key insight.** Connectivity that only grows is exactly what **union-find** handles. Each new land cell is its own island (+1). Each union with a neighbour from a different set merges two islands into one (−1).

**Approach.**

1. `parent[] = -1` means water.
2. On adding a cell: if it's already land, report the same count. Otherwise make it its own parent and increment `islands`.
3. For each land neighbour with a different root: union them and decrement `islands`.

```java
--8<-- "java/solutions/Graphs.java:numIslands2"
```

**Complexity.** Time **O(k · α(mn))** · Space **O(mn)**

**Edge cases & follow-ups.**

- A repeated position must not count twice; that's the test's second step.
- Path compression (and union by rank) keeps each operation almost O(1).
- Removing land breaks union-find: you'd need offline reverse processing or a different structure.

## 778. Swim in Rising Water {#lc-778}

<span class="h">Hard</span> · **Pattern:** Dijkstra on the bottleneck (minimax path) · **Asked at:** Google

**Problem.** At time t you can swim through any cells with elevation ≤ t. What's the earliest time you can reach the bottom-right corner?

**Brute force.** Try each t from 0 upward and run a BFS: O(n² · max).

**Key insight.** The answer is the path whose **highest** cell is as low as possible. Run Dijkstra where a path's cost is `max(cost so far, cell)` instead of a sum: always expand the lowest reachable cell. When the corner is popped, its cost is the answer.

**Approach.**

1. Min-heap of `{time, r, c}`, seeded with `grid[0][0]`.
2. Pop. If it's the corner, return. Otherwise push each unseen neighbour with `max(time, grid[nr][nc])`.
3. Marking cells as seen when pushed is safe here, because the popped times never decrease.

```java
--8<-- "java/solutions/Graphs.java:swimInWater"
```

**Complexity.** Time **O(n² log n)** · Space **O(n²)**

**Edge cases & follow-ups.**

- Other answers: binary search on t with a BFS (O(n² log n)), or union-find adding cells in height order until the corners connect.
- LC 1631 (Path With Minimum Effort) is the same minimax Dijkstra using height differences.
- 1 × 1 grid → `grid[0][0]`.

## 815. Bus Routes {#lc-815}

<span class="h">Hard</span> · **Pattern:** BFS over buses · **Asked at:** Uber / Lyft

**Problem.** Given each bus's loop of stops, what's the fewest buses to get from `source` to `target`?

**Brute force.** BFS over stops, with an edge between every pair of stops on the same route: O(sum of len²) edges, which is too many.

**Key insight.** The answer counts **buses**, so make each BFS level a bus ride. Map each stop to the buses that serve it. From the frontier stops, board every **unused** bus and reach all of its stops. Marking each bus as used keeps the work linear.

**Approach.**

1. If `source == target`, return 0.
2. Build `stop → buses`.
3. BFS by levels: for each stop, for each unused bus, mark it and scan its stops. Hitting `target` returns the current level.

```java
--8<-- "java/solutions/Graphs.java:numBusesToDestination"
```

**Complexity.** Time **O(Σ route lengths)** · Space **O(Σ route lengths)**

**Edge cases & follow-ups.**

- Unreachable → -1.
- Marking **buses** (not just stops) is the key to performance. Without it you rescan long routes again and again.
- Modelling buses as the graph's nodes (connected when they share a stop) is the other way to think about it.

## 1101. The Earliest Moment When Everyone Become Friends {#lc-1101}

<span class="m">Medium</span> · **Pattern:** Sort by time + union-find · **Asked at:** Google

**Problem.** Friendship is transitive. Return the earliest log time at which everyone is connected, or -1.

**Brute force.** After each log, BFS to check whether everyone is connected: O(L · (n + L)).

**Key insight.** Process the logs in **time order** with union-find, counting the groups. The first union that brings the count down to 1 gives the answer.

**Approach.**

1. Sort the logs by timestamp.
2. `groups = n`. For each log, union the two people. If they were in different sets, `groups--`.
3. When `groups == 1`, return that timestamp.

```java
--8<-- "java/solutions/Graphs.java:earliestAcq"
```

**Complexity.** Time **O(L log L)** · Space **O(n)**

**Edge cases & follow-ups.**

- Never fully connected → -1.
- Repeated friendships don't decrement, because the roots are already the same.
- This is Kruskal's idea: the moment everyone connects is when the spanning tree is complete.

## 1197. Minimum Knight Moves {#lc-1197}

<span class="m">Medium</span> · **Pattern:** BFS with symmetry · **Asked at:** Google

**Problem.** On an infinite chessboard, what's the minimum number of knight moves from (0,0) to (x,y)?

**Brute force.** BFS with no limits: it works, but it explores all four quadrants for nothing.

**Key insight.** It's a shortest path in an unweighted graph, so use BFS. The board is symmetric, so solve for `(|x|, |y|)` and stop the search from wandering into negative space, except for a margin of 2: near the origin, a shortest path can dip slightly below zero (e.g. to (1,1) takes 2 moves via (2,-1)).

**Approach.**

1. Target `(|x|, |y|)`.
2. BFS by levels from (0,0), skipping cells with a coordinate < -2.
3. Return the level at which the target is dequeued.

```java
--8<-- "java/solutions/Graphs.java:minKnightMoves"
```

**Complexity.** Time **O(max(|x|,|y|)²)** · Space **O(max(|x|,|y|)²)**

**Edge cases & follow-ups.**

- Encode a cell as one `long` key so the `HashSet` stays fast.
- Bidirectional BFS roughly halves the search. There's also an O(1)-ish formula and a memoized DFS, but BFS is what's expected.
- (0,0) → 0, (1,1) → 2, (-1,0) → 3.

## 1376. Time Needed to Inform All Employees {#lc-1376}

<span class="m">Medium</span> · **Pattern:** Tree DFS (longest weighted path) · **Asked at:** Google

**Problem.** Each manager takes `informTime[m]` minutes to tell their direct reports. How long until everyone knows?

**Brute force.** For each employee, walk up the manager chain to the head and add the times: O(n · depth), up to O(n²).

**Key insight.** The company is a tree. An employee hears the news at the sum of `informTime` along the path from the head, so the answer is the **longest weighted root-to-node path**. Build the children lists and DFS from the head.

**Approach.**

1. Build `reports[manager]` lists.
2. DFS (stack) from `{head, 0}`. Each report gets `time + informTime[manager]`.
3. Track the maximum.

```java
--8<-- "java/solutions/Graphs.java:numOfMinutes"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- A single employee → 0.
- A chain of 10⁵ employees would overflow a recursive DFS; the explicit stack avoids that.
- The walk-up version with memo (`time[i] = informTime[manager] + time[manager]`) is also O(n).

## Run every solution on this page

All of these are methods in [`java/solutions/Graphs.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Graphs.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Graphs.java
```

```text
--8<-- "java/output/solutions/Graphs.txt"
```
