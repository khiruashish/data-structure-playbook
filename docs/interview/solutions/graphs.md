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

## Run every solution on this page

All of these are methods in [`java/solutions/Graphs.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Graphs.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Graphs.java
```

```text
--8<-- "java/output/solutions/Graphs.txt"
```
