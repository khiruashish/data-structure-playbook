# :material-table-large: Dynamic Programming

## Intuition

DP is **recursion plus memory**. It applies when a problem has:

1. **Optimal substructure**: the best answer is built from the best answers to subproblems.
2. **Overlapping subproblems**: the same subproblems are solved again and again.

## The 5-step framework (say this out loud in interviews)

1. **State**: what does `dp[i]` (or `dp[i][j]`) *mean*? Write it in words.
2. **Transition**: how is `dp[i]` computed from smaller states?
3. **Base cases**: the smallest states.
4. **Order**: compute so that dependencies are ready (or memoize top-down).
5. **Answer**: which state holds the final answer? Then **optimize space** if only the previous row or two values are needed.

| Approach | Pros | Cons |
|---|---|---|
| Top-down (memoization) | natural from recursion; computes only reachable states | recursion depth, overhead |
| Bottom-up (tabulation) | no stack, easy to optimize space | must work out the iteration order |

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="fib,coinchange,knapsack,lis,lcs,editdistance,uniquepaths"></div>
<!-- dsp:viz:end -->

## The 10 DP families

### 1. Linear DP: Climbing Stairs / House Robber

```java
// House Robber: dp[i] = max(dp[i-1], dp[i-2] + a[i]), O(1) space
static int rob(int[] a) {
    int prev2 = 0, prev1 = 0;
    for (int x : a) { int cur = Math.max(prev1, prev2 + x); prev2 = prev1; prev1 = cur; }
    return prev1;
}
```

### 2. 0/1 knapsack: each item used at most once

```java
// dp[w] = best value with capacity w; iterate w DOWNWARD so each item is used once
static int knapsack(int[] wt, int[] val, int W) {
    int[] dp = new int[W + 1];
    for (int i = 0; i < wt.length; i++)
        for (int w = W; w >= wt[i]; w--)
            dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
    return dp[W];
}
// Variants: Partition Equal Subset Sum (416), Target Sum (494), Last Stone Weight II (1049)
```

### 3. Unbounded knapsack: unlimited items

```java
// Coin Change (LC 322): fewest coins. Iterate amount UPWARD to allow reuse
static int coinChange(int[] coins, int amount) {
    int[] dp = new int[amount + 1];
    Arrays.fill(dp, amount + 1); dp[0] = 0;
    for (int a = 1; a <= amount; a++)
        for (int c : coins) if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
    return dp[amount] > amount ? -1 : dp[amount];
}

// Coin Change II (LC 518): number of combinations. Coins in the OUTER loop counts combinations, not permutations
static int change(int amount, int[] coins) {
    int[] dp = new int[amount + 1]; dp[0] = 1;
    for (int c : coins) for (int a = c; a <= amount; a++) dp[a] += dp[a - c];
    return dp[amount];
}
```

### 4. Longest Increasing Subsequence: O(n log n) with patience sorting

```java
static int lengthOfLIS(int[] a) {
    int[] tails = new int[a.length]; int len = 0;      // tails[k] = smallest tail of an IS of length k+1
    for (int x : a) {
        int i = Arrays.binarySearch(tails, 0, len, x);
        if (i < 0) i = -(i + 1);
        tails[i] = x;
        if (i == len) len++;
    }
    return len;
}
```

### 5. Two-sequence DP: LCS / edit distance

```java
// Longest Common Subsequence
static int lcs(String a, String b) {
    int m = a.length(), n = b.length();
    int[][] dp = new int[m + 1][n + 1];
    for (int i = 1; i <= m; i++)
        for (int j = 1; j <= n; j++)
            dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1
                                                          : Math.max(dp[i - 1][j], dp[i][j - 1]);
    return dp[m][n];
}

// Edit Distance (LC 72): insert / delete / replace
static int minDistance(String a, String b) {
    int m = a.length(), n = b.length();
    int[][] dp = new int[m + 1][n + 1];
    for (int i = 0; i <= m; i++) dp[i][0] = i;
    for (int j = 0; j <= n; j++) dp[0][j] = j;
    for (int i = 1; i <= m; i++)
        for (int j = 1; j <= n; j++)
            dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1]
                     : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
    return dp[m][n];
}
```

### 6. Grid DP

```java
// Unique Paths with obstacles: dp[j] += dp[j-1] row by row
static int uniquePathsWithObstacles(int[][] g) {
    int n = g[0].length; int[] dp = new int[n]; dp[0] = 1;
    for (int[] row : g)
        for (int j = 0; j < n; j++) {
            if (row[j] == 1) dp[j] = 0;
            else if (j > 0) dp[j] += dp[j - 1];
        }
    return dp[n - 1];
}
```

### 7. Interval DP: `dp[i][j]` over a substring or subarray

```java
// Burst Balloons (LC 312): k is the LAST balloon to burst in (i, j)
static int maxCoins(int[] nums) {
    int n = nums.length + 2; int[] a = new int[n];
    a[0] = a[n - 1] = 1;
    System.arraycopy(nums, 0, a, 1, nums.length);
    int[][] dp = new int[n][n];
    for (int len = 2; len < n; len++)
        for (int i = 0; i + len < n; i++) {
            int j = i + len;
            for (int k = i + 1; k < j; k++)
                dp[i][j] = Math.max(dp[i][j], dp[i][k] + dp[k][j] + a[i] * a[k] * a[j]);
        }
    return dp[0][n - 1];
}
// Also: Matrix Chain Multiplication, Palindrome Partitioning II, Minimum Cost to Cut a Stick
```

### 8. Tree DP

```java
// House Robber III: return {robThis, skipThis}
static int[] robTree(TreeNode n) {
    if (n == null) return new int[2];
    int[] l = robTree(n.left), r = robTree(n.right);
    return new int[]{ n.val + l[1] + r[1], Math.max(l[0], l[1]) + Math.max(r[0], r[1]) };
}
```

### 9. Bitmask DP: subsets as states (n ≤ 20)

```java
// Travelling Salesman: dp[mask][i] = min cost to visit `mask`, ending at i. O(2ⁿ · n²)
static int tsp(int[][] d) {
    int n = d.length, FULL = 1 << n, INF = Integer.MAX_VALUE / 2;
    int[][] dp = new int[FULL][n];
    for (int[] row : dp) Arrays.fill(row, INF);
    dp[1][0] = 0;
    for (int mask = 1; mask < FULL; mask++)
        for (int i = 0; i < n; i++) {
            if (dp[mask][i] == INF || (mask >> i & 1) == 0) continue;
            for (int j = 0; j < n; j++)
                if ((mask >> j & 1) == 0)
                    dp[mask | 1 << j][j] = Math.min(dp[mask | 1 << j][j], dp[mask][i] + d[i][j]);
        }
    int best = INF;
    for (int i = 0; i < n; i++) best = Math.min(best, dp[FULL - 1][i] + d[i][0]);
    return best;
}
```

### 10. State-machine DP: stock problems

```java
// Best Time to Buy/Sell with Cooldown (LC 309)
static int maxProfit(int[] p) {
    int hold = Integer.MIN_VALUE, sold = 0, rest = 0;
    for (int x : p) {
        int prevSold = sold;
        sold = hold + x;                     // sell today
        hold = Math.max(hold, rest - x);     // buy today (only from rest)
        rest = Math.max(rest, prevSold);     // cooldown
    }
    return Math.max(sold, rest);
}
```

Other families: **digit DP** (count numbers ≤ N with a property), **DP on DAGs**, **probability DP**, and **DP + monotonic queue / convex hull trick** for optimization.

<!-- dsp:pc:start -->
## :material-scale-balance: Pros, cons & when to use

<div class="pc-grid">
<div class="pc-card"><h4>Top-down (memoization) <small>states × transition</small></h4><p class="pc-pro"><b>Pros:</b> Natural to write from the recursion; only computes the states it needs.</p><p class="pc-con"><b>Cons:</b> Recursion overhead and stack depth.</p><p class="pc-use"><b>Use when:</b> When the state space is sparse or the recurrence is easiest to state recursively.</p></div>
<div class="pc-card"><h4>Bottom-up (tabulation) <small>states × transition</small></h4><p class="pc-pro"><b>Pros:</b> No recursion; easy to shrink space to 1–2 rows.</p><p class="pc-con"><b>Cons:</b> Computes every state, even unused ones; the order must be right.</p><p class="pc-use"><b>Use when:</b> Production code, large n, when space optimisation matters.</p></div>
<div class="pc-card"><h4>0/1 &amp; unbounded knapsack <small>O(n·W)</small></h4><p class="pc-pro"><b>Pros:</b> Solves subset/partition/target-sum problems exactly.</p><p class="pc-con"><b>Cons:</b> Pseudo-polynomial: W must be small.</p><p class="pc-use"><b>Use when:</b> Budget or capacity choices, partition equal subset, coin change.</p></div>
<div class="pc-card"><h4>LIS <small>O(n log n)</small></h4><p class="pc-pro"><b>Pros:</b> Patience sorting is short and fast.</p><p class="pc-con"><b>Cons:</b> Rebuilding the actual sequence needs extra arrays.</p><p class="pc-use"><b>Use when:</b> Russian dolls, box stacking, longest chains.</p></div>
<div class="pc-card"><h4>LCS / edit distance <small>O(m·n)</small></h4><p class="pc-pro"><b>Pros:</b> The classic two-sequence table; easy to trace back.</p><p class="pc-con"><b>Cons:</b> O(m·n) memory unless you roll rows.</p><p class="pc-use"><b>Use when:</b> Diff tools, spell checking, DNA alignment.</p></div>
<div class="pc-card"><h4>Grid DP <small>O(m·n)</small></h4><p class="pc-pro"><b>Pros:</b> Direct, visual recurrences.</p><p class="pc-con"><b>Cons:</b> Only works when moves are acyclic (right/down).</p><p class="pc-use"><b>Use when:</b> Unique paths, min path sum, dungeon game.</p></div>
<div class="pc-card"><h4>Interval DP <small>O(n³)</small></h4><p class="pc-pro"><b>Pros:</b> Solves &quot;best way to split or merge a range&quot;.</p><p class="pc-con"><b>Cons:</b> Cubic time.</p><p class="pc-use"><b>Use when:</b> Burst balloons, matrix chain, palindrome partitioning.</p></div>
<div class="pc-card"><h4>Bitmask DP <small>O(2ⁿ·n²)</small></h4><p class="pc-pro"><b>Pros:</b> Exact answers for small n (≤ 20).</p><p class="pc-con"><b>Cons:</b> Exponential.</p><p class="pc-use"><b>Use when:</b> TSP, assigning tasks to people, visiting all nodes.</p></div>
</div>
<!-- dsp:pc:end -->

<!-- dsp:java:start -->
## :material-language-java: Complete runnable Java program

Every algorithm on this page is a separate `static` method in **[`java/DynamicProgramming.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/DynamicProgramming.java)**. `main` calls each one with a sample input and prints the input and the result. It's one file with no dependencies, so it runs directly (Java 21 or newer):

```bash
java DynamicProgramming.java
```

??? example "DynamicProgramming.java: full source (click to expand)"

    ```java
    --8<-- "java/DynamicProgramming.java"
    ```

**Output** (captured from a real run):

```text
--8<-- "java/output/DynamicProgramming.txt"
```
<!-- dsp:java:end -->

## Problem ladder (the "DP 30")

| # | Problem | Level | Family | Companies |
|---|---|---|---|---|
| 70 | Climbing Stairs | <span class="e">Easy</span> | linear | All |
| 746 | Min Cost Climbing Stairs | <span class="e">Easy</span> | linear | Amazon |
| 198 | House Robber | <span class="m">Medium</span> | linear | Amazon, Google |
| 213 | House Robber II | <span class="m">Medium</span> | circular | Microsoft |
| 322 | Coin Change | <span class="m">Medium</span> | unbounded | Amazon, Google |
| 518 | Coin Change II | <span class="m">Medium</span> | unbounded count | Amazon |
| 416 | Partition Equal Subset Sum | <span class="m">Medium</span> | 0/1 knapsack | Meta, Amazon |
| 494 | Target Sum | <span class="m">Medium</span> | 0/1 knapsack | Meta, Google |
| 300 | Longest Increasing Subsequence | <span class="m">Medium</span> | LIS | Microsoft, Google |
| 1143 | Longest Common Subsequence | <span class="m">Medium</span> | two-sequence | Amazon, Google |
| 139 | Word Break | <span class="m">Medium</span> | linear + set | Amazon, Meta, Google |
| 62 / 63 | Unique Paths I/II | <span class="m">Medium</span> | grid | Amazon, Google |
| 64 | Minimum Path Sum | <span class="m">Medium</span> | grid | Amazon |
| 221 | Maximal Square | <span class="m">Medium</span> | grid | Amazon, Apple |
| 91 | Decode Ways | <span class="m">Medium</span> | linear | Meta, Google |
| 152 | Maximum Product Subarray | <span class="m">Medium</span> | min/max tracking | Amazon, LinkedIn |
| 309 | Stock with Cooldown | <span class="m">Medium</span> | state machine | Google |
| 337 | House Robber III | <span class="m">Medium</span> | tree DP | Uber |
| 516 | Longest Palindromic Subsequence | <span class="m">Medium</span> | interval | Amazon |
| 72 | Edit Distance | <span class="m">Medium</span> | two-sequence | Google, Amazon, Microsoft |
| 115 | Distinct Subsequences | <span class="h">Hard</span> | two-sequence | Google |
| 10 | Regular Expression Matching | <span class="h">Hard</span> | two-sequence | Google, Meta |
| 44 | Wildcard Matching | <span class="h">Hard</span> | two-sequence | Google, Amazon |
| 312 | Burst Balloons | <span class="h">Hard</span> | interval | Google |
| 132 | Palindrome Partitioning II | <span class="h">Hard</span> | interval | Amazon |
| 123 / 188 | Stock III / IV | <span class="h">Hard</span> | state machine | Amazon, Apple |
| 354 | Russian Doll Envelopes | <span class="h">Hard</span> | LIS 2D | Google |
| 1335 | Min Difficulty of a Job Schedule | <span class="h">Hard</span> | partition DP | Amazon |
| 943 | Shortest Superstring | <span class="h">Hard</span> | bitmask | Google |
| 2376 | Count Special Integers | <span class="h">Hard</span> | digit DP | Google |
