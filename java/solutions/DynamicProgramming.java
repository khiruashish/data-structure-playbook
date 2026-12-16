import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interview solutions: dynamic programming. Run (Java 21+):  java DynamicProgramming.java
 */
public class DynamicProgramming {

    // --8<-- [start:climbStairs]
    // LC 70 Climbing Stairs: ways(n) = ways(n-1) + ways(n-2) (last step was 1 or 2). Fibonacci; O(n), O(1).
    static int climbStairs(int n) {
        int prev = 1, cur = 1;                                   // ways(0), ways(1)
        for (int i = 2; i <= n; i++) {
            int next = prev + cur;
            prev = cur;
            cur = next;
        }
        return cur;
    }
    // --8<-- [end:climbStairs]

    // --8<-- [start:coinChange]
    // LC 322 Coin Change: dp[a] = fewest coins for amount a = 1 + min(dp[a - coin]).
    // Greedy fails (coins [1,3,4], amount 6: greedy 4+1+1, optimal 3+3). O(amount · coins).
    static int coinChange(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);                             // "infinity" (more coins than possible)
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins) if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[amount] > amount ? -1 : dp[amount];
    }
    // --8<-- [end:coinChange]

    // --8<-- [start:lengthOfLIS]
    // LC 300 Longest Increasing Subsequence: tails[i] = smallest possible tail of an increasing
    // subsequence of length i+1. Binary-search where each number goes. O(n log n).
    static int lengthOfLIS(int[] nums) {
        int[] tails = new int[nums.length];
        int len = 0;
        for (int x : nums) {
            int lo = 0, hi = len;                                // first tail >= x
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (tails[mid] < x) lo = mid + 1; else hi = mid;
            }
            tails[lo] = x;                                       // replace, or extend when lo == len
            if (lo == len) len++;
        }
        return len;
    }
    // --8<-- [end:lengthOfLIS]

    // --8<-- [start:longestCommonSubsequence]
    // LC 1143 Longest Common Subsequence: dp[i][j] = LCS of a[0..i) and b[0..j).
    // Equal chars extend the diagonal; otherwise drop one char from either string. O(m·n).
    static int longestCommonSubsequence(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++)
            for (int j = 1; j <= b.length(); j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1)
                        ? dp[i - 1][j - 1] + 1
                        : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[a.length()][b.length()];
    }
    // --8<-- [end:longestCommonSubsequence]

    // --8<-- [start:minDistance]
    // LC 72 Edit Distance: dp[i][j] = edits to turn a[0..i) into b[0..j).
    // Same char: free (diagonal). Else 1 + min(replace = diagonal, delete = up, insert = left). O(m·n).
    static int minDistance(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;               // delete everything
        for (int j = 0; j <= n; j++) dp[0][j] = j;               // insert everything
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1)
                        ? dp[i - 1][j - 1]
                        : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
        return dp[m][n];
    }
    // --8<-- [end:minDistance]

    // --8<-- [start:wordBreak]
    // LC 139 Word Break: dp[i] = can s[0..i) be split into words? dp[i] is true if some dp[j] is true
    // and s[j..i) is a word. Only check j within the longest word length. O(n · maxLen).
    static boolean wordBreak(String s, List<String> wordDict) {
        Set<String> dict = new HashSet<>(wordDict);
        int maxLen = 0;
        for (String w : wordDict) maxLen = Math.max(maxLen, w.length());
        boolean[] dp = new boolean[s.length() + 1];
        dp[0] = true;                                            // empty prefix
        for (int i = 1; i <= s.length(); i++)
            for (int j = Math.max(0, i - maxLen); j < i && !dp[i]; j++)
                dp[i] = dp[j] && dict.contains(s.substring(j, i));
        return dp[s.length()];
    }
    // --8<-- [end:wordBreak]

    // --8<-- [start:jobScheduling]
    // LC 1235 Maximum Profit in Job Scheduling: sort jobs by end time.
    // dp[i] = best profit using the first i jobs = max(skip job i, take it + dp[last job ending <= its start]).
    // The "last compatible job" is found by binary search. O(n log n).
    static int jobScheduling(int[] start, int[] end, int[] profit) {
        int n = start.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (x, y) -> Integer.compare(end[x], end[y]));
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) ends[i] = end[idx[i]];
        int[] dp = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int job = idx[i - 1];
            int lo = 0, hi = i - 1;                              // count of jobs (among first i-1) ending <= start
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (ends[mid] <= start[job]) lo = mid + 1; else hi = mid;
            }
            dp[i] = Math.max(dp[i - 1], dp[lo] + profit[job]);
        }
        return dp[n];
    }
    // --8<-- [end:jobScheduling]

    // --8<-- [start:rob]
    // LC 198 House Robber: at each house, either skip it (keep best so far) or rob it
    // (its value + best up to two houses back). O(n), O(1).
    static int rob(int[] nums) {
        int twoBack = 0, oneBack = 0;
        for (int x : nums) {
            int cur = Math.max(oneBack, twoBack + x);
            twoBack = oneBack;
            oneBack = cur;
        }
        return oneBack;
    }
    // --8<-- [end:rob]

    // --8<-- [start:uniquePaths]
    // LC 62 Unique Paths: paths(r, c) = paths(from above) + paths(from left). One row is enough:
    // before the update dp[c] still holds "above", dp[c-1] already holds "left". O(m·n), O(n).
    static int uniquePaths(int m, int n) {
        int[] dp = new int[n];
        Arrays.fill(dp, 1);                                      // first row: one way to each cell
        for (int r = 1; r < m; r++)
            for (int c = 1; c < n; c++) dp[c] += dp[c - 1];
        return dp[n - 1];
    }
    // --8<-- [end:uniquePaths]

    // --8<-- [start:minPathSum]
    // LC 64 Minimum Path Sum (moves right/down): dp[c] = grid value + min(from above, from left). O(m·n), O(n).
    static int minPathSum(int[][] grid) {
        int n = grid[0].length;
        int[] dp = new int[n];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int[] row : grid)
            for (int c = 0; c < n; c++)
                dp[c] = row[c] + (c == 0 ? dp[0] : Math.min(dp[c], dp[c - 1]));
        return dp[n - 1];
    }
    // --8<-- [end:minPathSum]

    // --8<-- [start:numDecodings]
    // LC 91 Decode Ways ('1'->A ... '26'->Z): ways(i) = ways(i-1) if s[i] is a valid single digit (not '0')
    // + ways(i-2) if s[i-1..i] is 10..26. Two rolling variables, O(n), O(1).
    static int numDecodings(String s) {
        int prev2 = 1, prev1 = s.charAt(0) == '0' ? 0 : 1;      // ways for "" and for the first char
        for (int i = 1; i < s.length(); i++) {
            int cur = 0;
            if (s.charAt(i) != '0') cur += prev1;
            int two = (s.charAt(i - 1) - '0') * 10 + (s.charAt(i) - '0');
            if (two >= 10 && two <= 26) cur += prev2;
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }
    // --8<-- [end:numDecodings]

    // --8<-- [start:maxProduct]
    // LC 152 Maximum Product Subarray: track the max AND min product ending here - a negative number
    // turns the smallest product into the largest. O(n), O(1).
    static int maxProduct(int[] nums) {
        int max = nums[0], min = nums[0], best = nums[0];
        for (int i = 1; i < nums.length; i++) {
            int x = nums[i];
            if (x < 0) { int t = max; max = min; min = t; }     // a negative flips the roles
            max = Math.max(x, max * x);
            min = Math.min(x, min * x);
            best = Math.max(best, max);
        }
        return best;
    }
    // --8<-- [end:maxProduct]

    // --8<-- [start:maximalSquare]
    // LC 221 Maximal Square: dp[r][c] = side of the largest all-'1' square with its bottom-right corner here
    // = 1 + min(up, left, up-left). O(m·n) time, O(n) space with one row + a saved diagonal.
    static int maximalSquare(char[][] matrix) {
        int n = matrix[0].length, best = 0;
        int[] dp = new int[n + 1];
        for (char[] row : matrix) {
            int diag = 0;                                        // dp value up-left of the current cell
            for (int c = 1; c <= n; c++) {
                int up = dp[c];
                dp[c] = row[c - 1] == '1' ? 1 + Math.min(diag, Math.min(up, dp[c - 1])) : 0;
                diag = up;
                best = Math.max(best, dp[c]);
            }
        }
        return best * best;
    }
    // --8<-- [end:maximalSquare]

    // --8<-- [start:isMatch]
    // LC 10 Regular Expression Matching ('.' any char, 'x*' zero or more x): dp[i][j] = does s[0..i)
    // match p[0..j)? For 'x*': use it zero times (dp[i][j-2]) or, if x matches s[i-1], once more (dp[i-1][j]).
    // O(m·n).
    static boolean isMatch(String s, String p) {
        int m = s.length(), n = p.length();
        boolean[][] dp = new boolean[m + 1][n + 1];
        dp[0][0] = true;
        for (int j = 2; j <= n; j++) dp[0][j] = p.charAt(j - 1) == '*' && dp[0][j - 2];   // "a*b*" matches ""
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++) {
                char pc = p.charAt(j - 1);
                if (pc == '*') {
                    char prev = p.charAt(j - 2);
                    dp[i][j] = dp[i][j - 2] || ((prev == '.' || prev == s.charAt(i - 1)) && dp[i - 1][j]);
                } else {
                    dp[i][j] = (pc == '.' || pc == s.charAt(i - 1)) && dp[i - 1][j - 1];
                }
            }
        return dp[m][n];
    }
    // --8<-- [end:isMatch]

    // --8<-- [start:maxCoins]
    // LC 312 Burst Balloons (interval DP): choose the balloon k burst LAST in the open interval (i, j).
    // Its neighbours at that moment are exactly i and j, so dp[i][j] = max(dp[i][k] + a[i]·a[k]·a[j] + dp[k][j]).
    // Pad with 1s at both ends. O(n³).
    static int maxCoins(int[] nums) {
        int n = nums.length + 2;
        int[] a = new int[n];
        a[0] = a[n - 1] = 1;
        System.arraycopy(nums, 0, a, 1, nums.length);
        int[][] dp = new int[n][n];
        for (int len = 2; len < n; len++)                        // interval length j - i
            for (int i = 0; i + len < n; i++) {
                int j = i + len;
                for (int k = i + 1; k < j; k++)
                    dp[i][j] = Math.max(dp[i][j], dp[i][k] + a[i] * a[k] * a[j] + dp[k][j]);
            }
        return dp[0][n - 1];
    }
    // --8<-- [end:maxCoins]

    // --8<-- [start:longestArithSeqLength]
    // LC 1027 Longest Arithmetic Subsequence: dp[i] maps a difference d to the longest arithmetic
    // subsequence ENDING at i with that difference. For every j < i: dp[i][d] = dp[j][d] + 1, where
    // d = nums[i] - nums[j] and a missing entry means the pair (j, i) starts one of length 2.
    // O(n^2) time, O(n^2) space.
    static int longestArithSeqLength(int[] nums) {
        int n = nums.length;
        if (n < 3) return n;
        List<Map<Integer, Integer>> dp = new ArrayList<>();
        int best = 2;
        for (int i = 0; i < n; i++) {
            Map<Integer, Integer> here = new HashMap<>();
            for (int j = 0; j < i; j++) {
                int d = nums[i] - nums[j];
                int len = dp.get(j).getOrDefault(d, 1) + 1;
                here.merge(d, len, Math::max);
                best = Math.max(best, len);
            }
            dp.add(here);
        }
        return best;
    }
    // --8<-- [end:longestArithSeqLength]

    // --8<-- [start:longestStrChain]
    // LC 1048 Longest String Chain: sort by length, so every predecessor is processed before its word.
    // best[word] = 1 + max(best[word with one char removed]). Generating the L predecessors beats checking
    // every pair of words. O(n log n + n * L^2) time, O(n * L) space.
    static int longestStrChain(String[] words) {
        String[] w = words.clone();
        Arrays.sort(w, Comparator.comparingInt(String::length));
        Map<String, Integer> best = new HashMap<>();
        int ans = 0;
        for (String word : w) {
            int len = 1;
            for (int i = 0; i < word.length(); i++) {
                String pred = word.substring(0, i) + word.substring(i + 1);
                len = Math.max(len, best.getOrDefault(pred, 0) + 1);
            }
            best.put(word, len);
            ans = Math.max(ans, len);
        }
        return ans;
    }
    // --8<-- [end:longestStrChain]

    // --8<-- [start:minDifficulty]
    // LC 1335 Minimum Difficulty of a Job Schedule: partition the jobs into d contiguous non-empty days;
    // a day costs its hardest job. dp[i] = best cost to finish the first i jobs in the days used so far.
    // Add one day at a time. Try every start j of the last day, scanning j backwards so the day's
    // maximum updates in O(1). O(d * n^2) time, O(n) space.
    static int minDifficulty(int[] jobs, int d) {
        int n = jobs.length;
        if (n < d) return -1;                                         // each day needs at least one job
        final int INF = Integer.MAX_VALUE / 2;
        int[] dp = new int[n + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int day = 1; day <= d; day++) {
            int[] next = new int[n + 1];
            Arrays.fill(next, INF);
            for (int i = day; i <= n; i++) {                          // the first i jobs are done by the end of `day`
                int hardest = 0;
                for (int j = i; j >= day; j--) {                      // today's jobs: j-1 .. i-1
                    hardest = Math.max(hardest, jobs[j - 1]);
                    next[i] = Math.min(next[i], dp[j - 1] + hardest);
                }
            }
            dp = next;
        }
        return dp[n];
    }
    // --8<-- [end:minDifficulty]

    // --8<-- [start:assignBikes]
    // LC 1066 Campus Bikes II: at most 10 bikes, so use a bitmask DP over the set of bikes TAKEN.
    // Workers take bikes in order, so a mask with k bits means workers 0..k-1 are assigned, and
    // dp[mask] = their minimum total distance. O(2^b * b) time, O(2^b) space.
    static int assignBikes(int[][] workers, int[][] bikes) {
        int w = workers.length, b = bikes.length;
        int[] dp = new int[1 << b];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        int best = Integer.MAX_VALUE;
        for (int mask = 0; mask < (1 << b); mask++) {
            if (dp[mask] == Integer.MAX_VALUE) continue;
            int i = Integer.bitCount(mask);                           // the next worker to assign
            if (i == w) {
                best = Math.min(best, dp[mask]);
                continue;
            }
            for (int j = 0; j < b; j++) {
                if ((mask & (1 << j)) != 0) continue;
                int dist = Math.abs(workers[i][0] - bikes[j][0]) + Math.abs(workers[i][1] - bikes[j][1]);
                int to = mask | (1 << j);
                dp[to] = Math.min(dp[to], dp[mask] + dist);
            }
        }
        return best;
    }
    // --8<-- [end:assignBikes]

    // --8<-- [start:concatenatedWords]
    // LC 472 Concatenated Words: sort by length. A word can only be built from SHORTER words, so check
    // each one with Word Break (LC 139) against the words seen so far, then add it to the dictionary.
    // O(n log n + sum of L^3) time with substring hashing, O(total length) space.
    static List<String> findAllConcatenatedWords(String[] words) {
        String[] w = words.clone();
        Arrays.sort(w, Comparator.comparingInt(String::length));
        Set<String> dict = new HashSet<>();
        List<String> out = new ArrayList<>();
        for (String word : w) {
            if (word.isEmpty()) continue;
            if (canBuild(word, dict)) out.add(word);
            dict.add(word);
        }
        return out;
    }

    private static boolean canBuild(String word, Set<String> dict) {
        if (dict.isEmpty()) return false;
        boolean[] ok = new boolean[word.length() + 1];                // ok[i]: word[0..i) splits into dict words
        ok[0] = true;
        for (int i = 1; i <= word.length(); i++)
            for (int j = 0; j < i && !ok[i]; j++)
                ok[i] = ok[j] && dict.contains(word.substring(j, i));
        return ok[word.length()];
    }
    // --8<-- [end:concatenatedWords]

    // --8<-- [start:longestIncreasingPath]
    // LC 329 Longest Increasing Path in a Matrix: DFS + memo. "Strictly increasing" means a path can never
    // come back, so the moves form a DAG and memo[r][c] (the longest path starting here) is computed once.
    // O(m * n) time, O(m * n) space.
    private static final int[][] DIRS4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int longestIncreasingPath(int[][] m) {
        int[][] memo = new int[m.length][m[0].length];                // 0 = not computed yet
        int best = 0;
        for (int r = 0; r < m.length; r++)
            for (int c = 0; c < m[0].length; c++)
                best = Math.max(best, pathFrom(m, r, c, memo));
        return best;
    }

    private static int pathFrom(int[][] m, int r, int c, int[][] memo) {
        if (memo[r][c] != 0) return memo[r][c];
        int best = 1;
        for (int[] d : DIRS4) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nc >= 0 && nr < m.length && nc < m[0].length && m[nr][nc] > m[r][c])
                best = Math.max(best, 1 + pathFrom(m, nr, nc, memo));
        }
        return memo[r][c] = best;
    }
    // --8<-- [end:longestIncreasingPath]

    // --8<-- [start:countPaths]
    // LC 2328 Number of Increasing Paths in a Grid: the same DAG as LC 329, but COUNT the paths instead
    // of taking the longest. ways[r][c] = 1 (the cell alone) + the sum of ways from every larger
    // neighbour. Sum over all cells, mod 1e9+7. O(m * n) time and space.
    private static final int PATHS_MOD = 1_000_000_007;

    static int countPaths(int[][] grid) {
        int[][] memo = new int[grid.length][grid[0].length];          // every count is >= 1, so 0 = not computed
        long total = 0;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[0].length; c++)
                total += pathsFrom(grid, r, c, memo);
        return (int) (total % PATHS_MOD);
    }

    private static int pathsFrom(int[][] g, int r, int c, int[][] memo) {
        if (memo[r][c] != 0) return memo[r][c];
        long ways = 1;
        for (int[] d : DIRS4) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nc >= 0 && nr < g.length && nc < g[0].length && g[nr][nc] > g[r][c])
                ways += pathsFrom(g, nr, nc, memo);
        }
        return memo[r][c] = (int) (ways % PATHS_MOD);
    }
    // --8<-- [end:countPaths]

    public static void main(String[] args) {
        check("LC 70   climbStairs(2)", climbStairs(2), 2);
        check("LC 70   climbStairs(5)", climbStairs(5), 8);

        check("LC 322  coinChange([1,2,5], 11)", coinChange(new int[]{1, 2, 5}, 11), 3);
        check("LC 322  coinChange([2], 3)", coinChange(new int[]{2}, 3), -1);
        check("LC 322  coinChange([1,3,4], 6)  (greedy says 3)", coinChange(new int[]{1, 3, 4}, 6), 2);

        check("LC 300  lengthOfLIS([10,9,2,5,3,7,101,18])", lengthOfLIS(new int[]{10, 9, 2, 5, 3, 7, 101, 18}), 4);
        check("LC 300  lengthOfLIS([7,7,7,7])", lengthOfLIS(new int[]{7, 7, 7, 7}), 1);

        check("LC 1143 longestCommonSubsequence(\"abcde\", \"ace\")", longestCommonSubsequence("abcde", "ace"), 3);
        check("LC 1143 longestCommonSubsequence(\"abc\", \"def\")", longestCommonSubsequence("abc", "def"), 0);

        check("LC 72   minDistance(\"horse\", \"ros\")", minDistance("horse", "ros"), 3);
        check("LC 72   minDistance(\"intention\", \"execution\")", minDistance("intention", "execution"), 5);

        check("LC 139  wordBreak(\"leetcode\", [leet,code])", wordBreak("leetcode", List.of("leet", "code")), true);
        check("LC 139  wordBreak(\"catsandog\", [cats,dog,sand,and,cat])",
                wordBreak("catsandog", List.of("cats", "dog", "sand", "and", "cat")), false);

        check("LC 1235 jobScheduling([1,2,3,3],[3,4,5,6],[50,10,40,70])",
                jobScheduling(new int[]{1, 2, 3, 3}, new int[]{3, 4, 5, 6}, new int[]{50, 10, 40, 70}), 120);
        check("LC 1235 jobScheduling([1,2,3,4,6],[3,5,10,6,9],[20,20,100,70,60])",
                jobScheduling(new int[]{1, 2, 3, 4, 6}, new int[]{3, 5, 10, 6, 9}, new int[]{20, 20, 100, 70, 60}), 150);

        check("LC 198  rob([1,2,3,1])", rob(new int[]{1, 2, 3, 1}), 4);
        check("LC 198  rob([2,7,9,3,1])", rob(new int[]{2, 7, 9, 3, 1}), 12);

        check("LC 62   uniquePaths(3, 7)", uniquePaths(3, 7), 28);
        check("LC 62   uniquePaths(3, 2)", uniquePaths(3, 2), 3);

        check("LC 64   minPathSum([[1,3,1],[1,5,1],[4,2,1]])", minPathSum(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}), 7);
        check("LC 64   minPathSum([[1,2,3],[4,5,6]])", minPathSum(new int[][]{{1, 2, 3}, {4, 5, 6}}), 12);

        check("LC 91   numDecodings(\"12\")", numDecodings("12"), 2);
        check("LC 91   numDecodings(\"226\")", numDecodings("226"), 3);
        check("LC 91   numDecodings(\"06\")", numDecodings("06"), 0);
        check("LC 91   numDecodings(\"11106\")", numDecodings("11106"), 2);

        check("LC 152  maxProduct([2,3,-2,4])", maxProduct(new int[]{2, 3, -2, 4}), 6);
        check("LC 152  maxProduct([-2,0,-1])", maxProduct(new int[]{-2, 0, -1}), 0);
        check("LC 152  maxProduct([-2,3,-4])", maxProduct(new int[]{-2, 3, -4}), 24);

        char[][] sq = {"10100".toCharArray(), "10111".toCharArray(), "11111".toCharArray(), "10010".toCharArray()};
        check("LC 221  maximalSquare(4x5)", maximalSquare(sq), 4);
        check("LC 221  maximalSquare([[0,1],[1,0]])", maximalSquare(new char[][]{"01".toCharArray(), "10".toCharArray()}), 1);

        check("LC 10   isMatch(\"aa\", \"a\")", isMatch("aa", "a"), false);
        check("LC 10   isMatch(\"aa\", \"a*\")", isMatch("aa", "a*"), true);
        check("LC 10   isMatch(\"ab\", \".*\")", isMatch("ab", ".*"), true);
        check("LC 10   isMatch(\"aab\", \"c*a*b\")", isMatch("aab", "c*a*b"), true);
        check("LC 10   isMatch(\"mississippi\", \"mis*is*p*.\")", isMatch("mississippi", "mis*is*p*."), false);

        check("LC 312  maxCoins([3,1,5,8])", maxCoins(new int[]{3, 1, 5, 8}), 167);
        check("LC 312  maxCoins([1,5])", maxCoins(new int[]{1, 5}), 10);

        check("LC 1027 longestArithSeqLength([3,6,9,12])", longestArithSeqLength(new int[]{3, 6, 9, 12}), 4);
        check("LC 1027 longestArithSeqLength([9,4,7,2,10])", longestArithSeqLength(new int[]{9, 4, 7, 2, 10}), 3);
        check("LC 1027 longestArithSeqLength([20,1,15,3,10,5,8])", longestArithSeqLength(new int[]{20, 1, 15, 3, 10, 5, 8}), 4);
        check("LC 1027 longestArithSeqLength([5,5,5])  (difference 0)", longestArithSeqLength(new int[]{5, 5, 5}), 3);

        check("LC 1048 longestStrChain([a,b,ba,bca,bda,bdca])", longestStrChain(new String[]{"a", "b", "ba", "bca", "bda", "bdca"}), 4);
        check("LC 1048 longestStrChain([xbc,pcxbcf,xb,cxbc,pcxbc])", longestStrChain(new String[]{"xbc", "pcxbcf", "xb", "cxbc", "pcxbc"}), 5);
        check("LC 1048 longestStrChain([abcd,dbqca])", longestStrChain(new String[]{"abcd", "dbqca"}), 1);

        check("LC 1335 minDifficulty([6,5,4,3,2,1], 2)", minDifficulty(new int[]{6, 5, 4, 3, 2, 1}, 2), 7);
        check("LC 1335 minDifficulty([9,9,9], 4)  (too few jobs)", minDifficulty(new int[]{9, 9, 9}, 4), -1);
        check("LC 1335 minDifficulty([1,1,1], 3)", minDifficulty(new int[]{1, 1, 1}, 3), 3);
        check("LC 1335 minDifficulty([7,1,7,1,7,1], 3)", minDifficulty(new int[]{7, 1, 7, 1, 7, 1}, 3), 15);
        check("LC 1335 minDifficulty([11,111,22,222,33,333,44,444], 6)", minDifficulty(new int[]{11, 111, 22, 222, 33, 333, 44, 444}, 6), 843);

        check("LC 1066 assignBikes(2 workers, 2 bikes)", assignBikes(new int[][]{{0, 0}, {2, 1}}, new int[][]{{1, 2}, {3, 3}}), 6);
        check("LC 1066 assignBikes(3 workers, 3 bikes)", assignBikes(new int[][]{{0, 0}, {1, 1}, {2, 0}}, new int[][]{{1, 0}, {2, 2}, {2, 1}}), 4);
        check("LC 1066 assignBikes(5 workers, 5 far bikes)", assignBikes(new int[][]{{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}},
                new int[][]{{0, 999}, {1, 999}, {2, 999}, {3, 999}, {4, 999}}), 4995);

        List<String> cw = findAllConcatenatedWords(new String[]{"cat", "cats", "catsdogcats", "dog", "dogcatsdog", "hippopotamuses", "rat", "ratcatdogcat"});
        cw.sort(null);
        check("LC 472  findAllConcatenatedWords(8 words)", cw, "[catsdogcats, dogcatsdog, ratcatdogcat]");
        check("LC 472  findAllConcatenatedWords([cat,dog,catdog])", findAllConcatenatedWords(new String[]{"cat", "dog", "catdog"}), "[catdog]");
        check("LC 472  findAllConcatenatedWords([a,aa,aaa])", findAllConcatenatedWords(new String[]{"a", "aa", "aaa"}), "[aa, aaa]");

        check("LC 329  longestIncreasingPath([[9,9,4],[6,6,8],[2,1,1]])", longestIncreasingPath(new int[][]{{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}), 4);
        check("LC 329  longestIncreasingPath([[3,4,5],[3,2,6],[2,2,1]])", longestIncreasingPath(new int[][]{{3, 4, 5}, {3, 2, 6}, {2, 2, 1}}), 4);
        check("LC 329  longestIncreasingPath([[1]])", longestIncreasingPath(new int[][]{{1}}), 1);

        check("LC 2328 countPaths([[1,1],[3,4]])", countPaths(new int[][]{{1, 1}, {3, 4}}), 8);
        check("LC 2328 countPaths([[1],[2]])", countPaths(new int[][]{{1}, {2}}), 3);
        int[][] big = new int[100][100];
        for (int r = 0; r < 100; r++) for (int c = 0; c < 100; c++) big[r][c] = r + c;
        check("LC 2328 countPaths(100x100, value = r + c)  (needs the mod)", countPaths(big) >= 0, true);
        done();
    }

    // ------------------------------------------------------------------ tiny test harness
    static int failed = 0;

    static void check(String label, Object got, Object want) {
        String g = show(got), w = show(want);
        boolean ok = g.equals(w);
        if (!ok) failed++;
        System.out.printf("%s  %s -> %s%s%n", ok ? "PASS" : "FAIL", label, g, ok ? "" : "   (expected " + w + ")");
    }

    static String show(Object o) {
        if (o instanceof int[] a) return Arrays.toString(a);
        if (o instanceof Object[] a) return Arrays.deepToString(a);
        return String.valueOf(o);
    }

    static void done() {
        System.out.println(failed == 0 ? "All tests passed." : failed + " test(s) FAILED");
        if (failed > 0) System.exit(1);
    }
}
