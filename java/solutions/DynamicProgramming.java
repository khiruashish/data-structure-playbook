import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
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
