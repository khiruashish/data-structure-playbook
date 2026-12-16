import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Two-pointer and sliding-window algorithms, one method each.
 *
 * Run it (Java 21+):   java TwoPointersSlidingWindow.java
 */
public class TwoPointersSlidingWindow {

    /** Two Sum on a sorted array (LC 167) — O(n) time, O(1) space. Returns indices or []. */
    static int[] twoSumSorted(int[] a, int target) {
        int l = 0, r = a.length - 1;
        while (l < r) {
            int s = a[l] + a[r];
            if (s == target) return new int[]{l, r};
            if (s < target) l++; else r--;
        }
        return new int[0];
    }

    /** 3Sum (LC 15) — all unique triplets summing to 0. O(n²). */
    static List<List<Integer>> threeSum(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < a.length - 2; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            int l = i + 1, r = a.length - 1;
            while (l < r) {
                int s = a[i] + a[l] + a[r];
                if (s < 0) l++;
                else if (s > 0) r--;
                else {
                    res.add(List.of(a[i], a[l], a[r]));
                    while (l < r && a[l] == a[l + 1]) l++;
                    while (l < r && a[r] == a[r - 1]) r--;
                    l++; r--;
                }
            }
        }
        return res;
    }

    /** Container With Most Water (LC 11) — O(n). */
    static int maxArea(int[] h) {
        int l = 0, r = h.length - 1, best = 0;
        while (l < r) {
            best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
            if (h[l] < h[r]) l++; else r--;
        }
        return best;
    }

    /** Trapping Rain Water (LC 42) — O(n) time, O(1) space. */
    static int trap(int[] h) {
        int l = 0, r = h.length - 1, lMax = 0, rMax = 0, water = 0;
        while (l < r) {
            if (h[l] < h[r]) { lMax = Math.max(lMax, h[l]); water += lMax - h[l++]; }
            else             { rMax = Math.max(rMax, h[r]); water += rMax - h[r--]; }
        }
        return water;
    }

    /** Remove duplicates from a sorted array in place (LC 26). Returns the new length. */
    static int removeDuplicates(int[] a) {
        if (a.length == 0) return 0;
        int write = 1;
        for (int read = 1; read < a.length; read++) if (a[read] != a[write - 1]) a[write++] = a[read];
        return write;
    }

    /** Fixed window: maximum sum of any k consecutive elements — O(n). */
    static long maxSumOfK(int[] a, int k) {
        long sum = 0;
        for (int i = 0; i < k; i++) sum += a[i];
        long best = sum;
        for (int i = k; i < a.length; i++) {
            sum += a[i] - a[i - k];
            best = Math.max(best, sum);
        }
        return best;
    }

    /** Longest substring without repeating characters (LC 3) — O(n). */
    static int lengthOfLongestSubstring(String s) {
        int[] last = new int[128];                 // last index + 1 of each char
        int best = 0;
        for (int l = 0, r = 0; r < s.length(); r++) {
            l = Math.max(l, last[s.charAt(r)]);
            last[s.charAt(r)] = r + 1;
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    /** Minimum Window Substring (LC 76) — O(|s| + |t|). */
    static String minWindow(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int missing = t.length(), start = 0, len = Integer.MAX_VALUE;
        for (int l = 0, r = 0; r < s.length(); r++) {
            if (need[s.charAt(r)]-- > 0) missing--;
            while (missing == 0) {
                if (r - l + 1 < len) { len = r - l + 1; start = l; }
                if (++need[s.charAt(l++)] > 0) missing++;
            }
        }
        return len == Integer.MAX_VALUE ? "" : s.substring(start, start + len);
    }

    /** Sliding Window Maximum (LC 239) with a monotonic deque — O(n). */
    static int[] maxSlidingWindow(int[] a, int k) {
        Deque<Integer> dq = new ArrayDeque<>();
        int[] res = new int[a.length - k + 1];
        for (int i = 0; i < a.length; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();
            while (!dq.isEmpty() && a[dq.peekLast()] < a[i]) dq.pollLast();
            dq.offerLast(i);
            if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
        }
        return res;
    }

    /** Subarrays with exactly K distinct integers (LC 992) = atMost(K) − atMost(K − 1). */
    static int subarraysWithKDistinct(int[] a, int k) { return atMostK(a, k) - atMostK(a, k - 1); }

    private static int atMostK(int[] a, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        int res = 0;
        for (int l = 0, r = 0; r < a.length; r++) {
            if (count.merge(a[r], 1, Integer::sum) == 1) k--;
            while (k < 0) if (count.merge(a[l++], -1, Integer::sum) == 0) k++;
            res += r - l + 1;
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println("Two Sum sorted  [1, 3, 4, 6, 8, 10, 13, 15], target 19 -> "
                + Arrays.toString(twoSumSorted(new int[]{1, 3, 4, 6, 8, 10, 13, 15}, 19)));
        System.out.println("3Sum            [-1, 0, 1, 2, -1, -4] -> " + threeSum(new int[]{-1, 0, 1, 2, -1, -4}));
        System.out.println("Max area        [1, 8, 6, 2, 5, 4, 8, 3, 7] -> " + maxArea(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}));
        System.out.println("Trap water      [0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1] -> " + trap(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}));
        int[] d = {1, 1, 2, 3, 3, 3, 4};
        int len = removeDuplicates(d);
        System.out.println("Remove dups     [1, 1, 2, 3, 3, 3, 4] -> " + Arrays.toString(Arrays.copyOf(d, len)));
        System.out.println("Max sum of k=3  [2, 1, 5, 1, 3, 2, 9, 1, 4, 2] -> " + maxSumOfK(new int[]{2, 1, 5, 1, 3, 2, 9, 1, 4, 2}, 3));
        System.out.println("Longest unique  \"abcabcbbxyz\" -> " + lengthOfLongestSubstring("abcabcbbxyz"));
        System.out.println("Min window      s=\"ADOBECODEBANC\", t=\"ABC\" -> \"" + minWindow("ADOBECODEBANC", "ABC") + "\"");
        System.out.println("Window max k=3  [1, 3, -1, -3, 5, 3, 6, 7] -> " + Arrays.toString(maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3)));
        System.out.println("Exactly K=2     [1, 2, 1, 2, 3] -> " + subarraysWithKDistinct(new int[]{1, 2, 1, 2, 3}, 2) + " subarrays");
    }
}
