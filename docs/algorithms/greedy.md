# :material-hand-coin: Greedy Algorithms

## Intuition

Greedy means making the **locally best choice** at each step and never reconsidering it. It works only when the problem has the **greedy-choice property**: some optimal solution begins with the greedy choice.

!!! question "How do I know greedy is correct?"
    Use an **exchange argument**. Take any optimal solution that disagrees with the greedy choice, swap in the greedy choice, and show the result is no worse. If you can't prove it, test small counterexamples, or fall back to DP.

| Greedy works | Greedy fails (use DP) |
|---|---|
| Activity selection (earliest finish) | 0/1 knapsack |
| Fractional knapsack | Coin change with arbitrary denominations (e.g. {1, 3, 4}, amount 6) |
| Huffman coding | Longest path |
| Dijkstra, Prim, Kruskal | Shortest path with negative edges |
| Jump Game | Weighted interval scheduling |

## Interval patterns

```java
// Non-overlapping Intervals (LC 435): sort by END, keep the earliest-finishing one
static int eraseOverlapIntervals(int[][] iv) {
    Arrays.sort(iv, Comparator.comparingInt(a -> a[1]));
    int keep = 0, end = Integer.MIN_VALUE;
    for (int[] x : iv) if (x[0] >= end) { keep++; end = x[1]; }
    return iv.length - keep;
}

// Merge Intervals (LC 56): sort by START
static int[][] merge(int[][] iv) {
    Arrays.sort(iv, Comparator.comparingInt(a -> a[0]));
    List<int[]> res = new ArrayList<>();
    for (int[] x : iv) {
        if (res.isEmpty() || res.getLast()[1] < x[0]) res.add(x);
        else res.getLast()[1] = Math.max(res.getLast()[1], x[1]);
    }
    return res.toArray(int[][]::new);
}
```

| Sort by | When |
|---|---|
| **End** | maximize the count of non-overlapping intervals, minimum arrows to burst balloons |
| **Start** | merging, inserting, meeting rooms |

## Jump Game

```java
// LC 55: can you reach the end?
static boolean canJump(int[] a) {
    int reach = 0;
    for (int i = 0; i < a.length; i++) {
        if (i > reach) return false;
        reach = Math.max(reach, i + a[i]);
    }
    return true;
}

// LC 45: minimum jumps (implicit BFS by levels)
static int jump(int[] a) {
    int jumps = 0, curEnd = 0, farthest = 0;
    for (int i = 0; i < a.length - 1; i++) {
        farthest = Math.max(farthest, i + a[i]);
        if (i == curEnd) { jumps++; curEnd = farthest; }
    }
    return jumps;
}
```

## Gas Station & Candy

```java
// LC 134: if total gas ≥ total cost, a solution exists; restart after any deficit
static int canCompleteCircuit(int[] gas, int[] cost) {
    int total = 0, tank = 0, start = 0;
    for (int i = 0; i < gas.length; i++) {
        int d = gas[i] - cost[i];
        total += d; tank += d;
        if (tank < 0) { start = i + 1; tank = 0; }
    }
    return total < 0 ? -1 : start;
}

// LC 135 Candy: two passes
static int candy(int[] r) {
    int n = r.length; int[] c = new int[n]; Arrays.fill(c, 1);
    for (int i = 1; i < n; i++) if (r[i] > r[i - 1]) c[i] = c[i - 1] + 1;
    for (int i = n - 2; i >= 0; i--) if (r[i] > r[i + 1]) c[i] = Math.max(c[i], c[i + 1] + 1);
    return Arrays.stream(c).sum();
}
```

## Huffman coding (optimal prefix codes)

Repeatedly merge the two least frequent nodes using a min-heap. This takes O(n log n) and is the basis of the "minimum cost to connect ropes" problem (LC 1167).

## Problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 455 | Assign Cookies | <span class="e">Easy</span> | Amazon |
| 860 | Lemonade Change | <span class="e">Easy</span> | Service-based |
| 122 | Best Time to Buy/Sell II | <span class="m">Medium</span> | Amazon, Microsoft |
| 55 | Jump Game | <span class="m">Medium</span> | Amazon, Microsoft |
| 45 | Jump Game II | <span class="m">Medium</span> | Amazon, Google |
| 56 | Merge Intervals | <span class="m">Medium</span> | Google, Meta, Amazon |
| 435 | Non-overlapping Intervals | <span class="m">Medium</span> | Google |
| 452 | Min Arrows to Burst Balloons | <span class="m">Medium</span> | Microsoft |
| 134 | Gas Station | <span class="m">Medium</span> | Amazon, Google |
| 763 | Partition Labels | <span class="m">Medium</span> | Amazon |
| 846 | Hand of Straights | <span class="m">Medium</span> | Google |
| 1167 | Min Cost to Connect Sticks | <span class="m">Medium</span> | Amazon |
| 135 | Candy | <span class="h">Hard</span> | Amazon, Google |
| 630 | Course Schedule III | <span class="h">Hard</span> | Google (greedy + heap) |
| 871 | Minimum Number of Refueling Stops | <span class="h">Hard</span> | Google |
