import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The 10 dynamic-programming families, one method per problem.
 *
 * Run it (Java 21+):   java DynamicProgramming.java
 */
public class DynamicProgramming {

    // 1. Linear DP -------------------------------------------------------
    /** Fibonacci with two variables — O(n) time, O(1) space. */
    static long fib(int n) {
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }
        return a;
    }

    /** Fibonacci top-down with memoization — O(n) time, O(n) space. */
    static long fibMemo(int n, long[] memo) {
        if (n <= 1) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    /** Climbing stairs (1 or 2 steps) — O(n). */
    static int climbStairs(int n) {
        int a = 1, b = 1;
        for (int i = 2; i <= n; i++) { int t = a + b; a = b; b = t; }
        return b;
    }

    /** House Robber — no two adjacent houses. O(n) time, O(1) space. */
    static int rob(int[] a) {
        int prev2 = 0, prev1 = 0;
        for (int x : a) { int cur = Math.max(prev1, prev2 + x); prev2 = prev1; prev1 = cur; }
        return prev1;
    }

    // 2. 0/1 knapsack ----------------------------------------------------
    /** 0/1 knapsack — O(n·W) time, O(W) space (iterate capacity downward). */
    static int knapsack(int[] wt, int[] val, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < wt.length; i++)
            for (int w = W; w >= wt[i]; w--) dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
        return dp[W];
    }

    /** Partition Equal Subset Sum — a 0/1 knapsack on booleans. */
    static boolean canPartition(int[] nums) {
        int sum = Arrays.stream(nums).sum();
        if (sum % 2 == 1) return false;
        boolean[] dp = new boolean[sum / 2 + 1];
        dp[0] = true;
        for (int x : nums) for (int s = sum / 2; s >= x; s--) dp[s] |= dp[s - x];
        return dp[sum / 2];
    }

    // 3. Unbounded knapsack ---------------------------------------------
    /** Coin Change — fewest coins, -1 if impossible. O(amount·coins). */
    static int coinChange(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins) if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[amount] > amount ? -1 : dp[amount];
    }

    /** Coin Change II — number of combinations (coins in the outer loop). */
    static int coinCombinations(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;
        for (int c : coins) for (int a = c; a <= amount; a++) dp[a] += dp[a - c];
        return dp[amount];
    }

    // 4. LIS -------------------------------------------------------------
    /** Longest Increasing Subsequence — O(n²) DP. */
    static int lisQuadratic(int[] a) {
        int[] dp = new int[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (a[j] < a[i]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    /** Longest Increasing Subsequence — O(n log n) patience sorting. */
    static int lis(int[] a) {
        int[] tails = new int[a.length];
        int len = 0;
        for (int x : a) {
            int i = Arrays.binarySearch(tails, 0, len, x);
            if (i < 0) i = -(i + 1);
            tails[i] = x;
            if (i == len) len++;
        }
        return len;
    }

    // 5. Two-sequence DP -------------------------------------------------
    /** Longest Common Subsequence — returns one LCS string. O(m·n). */
    static String lcs(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        StringBuilder sb = new StringBuilder();
        for (int i = m, j = n; i > 0 && j > 0; ) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) { sb.append(a.charAt(i - 1)); i--; j--; }
            else if (dp[i - 1][j] >= dp[i][j - 1]) i--;
            else j--;
        }
        return sb.reverse().toString();
    }

    /** Edit distance (insert / delete / replace) — O(m·n). */
    static int editDistance(String a, String b) {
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

    // 6. Grid DP ---------------------------------------------------------
    /** Unique paths with obstacles (1 = blocked) — O(m·n) time, O(n) space. */
    static int uniquePaths(int[][] grid) {
        int n = grid[0].length;
        int[] dp = new int[n];
        dp[0] = 1;
        for (int[] row : grid)
            for (int j = 0; j < n; j++) {
                if (row[j] == 1) dp[j] = 0;
                else if (j > 0) dp[j] += dp[j - 1];
            }
        return dp[n - 1];
    }

    /** Minimum path sum, moving right/down — O(m·n). */
    static int minPathSum(int[][] g) {
        int m = g.length, n = g[0].length;
        int[] dp = new int[n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) dp[j] = g[0][0];
                else if (i == 0) dp[j] = dp[j - 1] + g[i][j];
                else if (j == 0) dp[j] = dp[j] + g[i][j];
                else dp[j] = Math.min(dp[j], dp[j - 1]) + g[i][j];
            }
        return dp[n - 1];
    }

    // 7. Interval DP -----------------------------------------------------
    /** Burst Balloons — k is the LAST balloon burst in (i, j). O(n³). */
    static int maxCoins(int[] nums) {
        int n = nums.length + 2;
        int[] a = new int[n];
        a[0] = a[n - 1] = 1;
        System.arraycopy(nums, 0, a, 1, nums.length);
        int[][] dp = new int[n][n];
        for (int len = 2; len < n; len++)
            for (int i = 0; i + len < n; i++) {
                int j = i + len;
                for (int k = i + 1; k < j; k++) dp[i][j] = Math.max(dp[i][j], dp[i][k] + dp[k][j] + a[i] * a[k] * a[j]);
            }
        return dp[0][n - 1];
    }

    /** Matrix-chain multiplication — minimum scalar multiplications. O(n³). */
    static int matrixChain(int[] dims) {
        int n = dims.length - 1;
        int[][] dp = new int[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++)
                    dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k + 1][j] + dims[i] * dims[k + 1] * dims[j + 1]);
            }
        return dp[0][n - 1];
    }

    // 8. Tree DP ---------------------------------------------------------
    static final class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v, TreeNode l, TreeNode r) { val = v; left = l; right = r; }
    }

    /** House Robber III — returns {robThis, skipThis}. O(n). */
    static int[] robTree(TreeNode n) {
        if (n == null) return new int[2];
        int[] l = robTree(n.left), r = robTree(n.right);
        return new int[]{n.val + l[1] + r[1], Math.max(l[0], l[1]) + Math.max(r[0], r[1])};
    }

    // 9. Bitmask DP ------------------------------------------------------
    /** Travelling Salesman — O(2ⁿ·n²). */
    static int tsp(int[][] d) {
        int n = d.length, full = 1 << n, INF = Integer.MAX_VALUE / 2;
        int[][] dp = new int[full][n];
        for (int[] row : dp) Arrays.fill(row, INF);
        dp[1][0] = 0;
        for (int mask = 1; mask < full; mask++)
            for (int i = 0; i < n; i++) {
                if (dp[mask][i] == INF || (mask >> i & 1) == 0) continue;
                for (int j = 0; j < n; j++)
                    if ((mask >> j & 1) == 0)
                        dp[mask | 1 << j][j] = Math.min(dp[mask | 1 << j][j], dp[mask][i] + d[i][j]);
            }
        int best = INF;
        for (int i = 0; i < n; i++) best = Math.min(best, dp[full - 1][i] + d[i][0]);
        return best;
    }

    // 10. State-machine DP ----------------------------------------------
    /** Best Time to Buy/Sell Stock with Cooldown — O(n). */
    static int maxProfitCooldown(int[] p) {
        int hold = Integer.MIN_VALUE / 2, sold = 0, rest = 0;
        for (int x : p) {
            int prevSold = sold;
            sold = hold + x;
            hold = Math.max(hold, rest - x);
            rest = Math.max(rest, prevSold);
        }
        return Math.max(sold, rest);
    }

    // Bonus: Word Break --------------------------------------------------
    /** Word Break — can s be split into dictionary words? O(n²). */
    static boolean wordBreak(String s, List<String> words) {
        Set<String> dict = new HashSet<>(words);
        boolean[] dp = new boolean[s.length() + 1];
        dp[0] = true;
        for (int i = 1; i <= s.length(); i++)
            for (int j = 0; j < i && !dp[i]; j++) dp[i] = dp[j] && dict.contains(s.substring(j, i));
        return dp[s.length()];
    }

    public static void main(String[] args) {
        System.out.println("Fibonacci(40)            -> " + fib(40) + " (memo: " + fibMemo(40, new long[41]) + ")");
        System.out.println("Climb stairs n=10        -> " + climbStairs(10));
        System.out.println("House robber [2,7,9,3,1] -> " + rob(new int[]{2, 7, 9, 3, 1}));
        System.out.println("0/1 knapsack w=[1,3,4,5] v=[1,4,5,7] W=7 -> " + knapsack(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7));
        System.out.println("Can partition [1,5,11,5] -> " + canPartition(new int[]{1, 5, 11, 5}));
        System.out.println("Coin change [1,3,4], 6   -> " + coinChange(new int[]{1, 3, 4}, 6) + " coins (greedy would use 3)");
        System.out.println("Coin combos [1,2,5], 5   -> " + coinCombinations(5, new int[]{1, 2, 5}));
        int[] seq = {10, 9, 2, 5, 3, 7, 101, 18};
        System.out.println("LIS " + Arrays.toString(seq) + " -> " + lis(seq) + " (O(n^2) check: " + lisQuadratic(seq) + ")");
        System.out.println("LCS ABCBDAB / BDCABA     -> \"" + lcs("ABCBDAB", "BDCABA") + "\"");
        System.out.println("Edit distance horse/ros  -> " + editDistance("horse", "ros"));
        int[][] grid = {{0, 0, 0, 0, 0, 0}, {0, 1, 0, 0, 0, 0}, {0, 0, 0, 1, 0, 0}, {0, 0, 0, 0, 0, 0}};
        System.out.println("Unique paths 4x6, 2 walls -> " + uniquePaths(grid));
        System.out.println("Min path sum             -> " + minPathSum(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}));
        System.out.println("Burst balloons [3,1,5,8] -> " + maxCoins(new int[]{3, 1, 5, 8}));
        System.out.println("Matrix chain 10x30x5x60  -> " + matrixChain(new int[]{10, 30, 5, 60}));
        TreeNode t = new TreeNode(3, new TreeNode(2, null, new TreeNode(3, null, null)), new TreeNode(3, null, new TreeNode(1, null, null)));
        int[] r = robTree(t);
        System.out.println("House robber III         -> " + Math.max(r[0], r[1]));
        int[][] dist = {{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}};
        System.out.println("TSP 4 cities             -> " + tsp(dist));
        System.out.println("Stock cooldown [1,2,3,0,2] -> " + maxProfitCooldown(new int[]{1, 2, 3, 0, 2}));
        System.out.println("Word break leetcode      -> " + wordBreak("leetcode", new ArrayList<>(List.of("leet", "code"))));
    }
}
