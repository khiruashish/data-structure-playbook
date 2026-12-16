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

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="activity,mergeintervals,meetingrooms"></div>

<div class="algo-viz" data-algos="jumpgame,gasstation,fractionalknapsack"></div>
<!-- dsp:viz:end -->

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

<!-- dsp:pc:start -->
## :material-scale-balance: Pros, cons & when to use

<div class="pc-grid">
<div class="pc-card"><h4>Activity selection <small>O(n log n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Provably optimal by an exchange argument; very fast.</p><p class="pc-con"><b>Cons:</b> Only works when sorting by end time; weighted versions need DP.</p><p class="pc-use"><b>Use when:</b> Max non-overlapping meetings, erase overlapping intervals, min arrows.</p></div>
<div class="pc-card"><h4>Merge intervals <small>O(n log n) · O(n)</small></h4><p class="pc-pro"><b>Pros:</b> One sort plus one pass.</p><p class="pc-con"><b>Cons:</b> Sorting dominates.</p><p class="pc-use"><b>Use when:</b> Calendar merging, insert interval, union of ranges.</p></div>
<div class="pc-card"><h4>Meeting rooms (min-heap) <small>O(n log n) · O(n)</small></h4><p class="pc-pro"><b>Pros:</b> Gives the exact peak overlap.</p><p class="pc-con"><b>Cons:</b> Needs a heap (or sweep with two sorted arrays).</p><p class="pc-use"><b>Use when:</b> Minimum rooms, platforms, CPUs, concurrent sessions.</p></div>
<div class="pc-card"><h4>Jump game <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> One pass tracking the furthest reach.</p><p class="pc-con"><b>Cons:</b> Only the yes/no or min-jumps form is greedy.</p><p class="pc-use"><b>Use when:</b> Reachability on arrays, min jumps (BFS by levels).</p></div>
<div class="pc-card"><h4>Gas station <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> One pass, using the &quot;reset start&quot; insight.</p><p class="pc-con"><b>Cons:</b> The proof is not obvious and must be explained.</p><p class="pc-use"><b>Use when:</b> Circular tours with a running balance.</p></div>
<div class="pc-card"><h4>Fractional knapsack <small>O(n log n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Optimal by value/weight ratio.</p><p class="pc-con"><b>Cons:</b> Wrong for the 0/1 version (use DP).</p><p class="pc-use"><b>Use when:</b> Divisible resources: bandwidth, liquids, time.</p></div>
<div class="pc-card"><h4>Huffman coding <small>O(n log n) · O(n)</small></h4><p class="pc-pro"><b>Pros:</b> Optimal prefix codes.</p><p class="pc-con"><b>Cons:</b> Needs the frequencies first; the tree must be stored.</p><p class="pc-use"><b>Use when:</b> Compression, merging ropes or files at minimum cost.</p></div>
</div>
<!-- dsp:pc:end -->

<!-- dsp:java:start -->
## :material-language-java: Complete runnable Java program

Every algorithm on this page is a separate `static` method in **[`java/GreedyAlgorithms.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/GreedyAlgorithms.java)**. `main` calls each one with a sample input and prints the input and the result. It's one file with no dependencies, so it runs directly (Java 21 or newer):

```bash
java GreedyAlgorithms.java
```

??? example "GreedyAlgorithms.java: full source (click to expand)"

    ```java
    --8<-- "java/GreedyAlgorithms.java"
    ```

**Output** (captured from a real run):

```text
--8<-- "java/output/GreedyAlgorithms.txt"
```
<!-- dsp:java:end -->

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
