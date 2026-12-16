import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interview solutions: two pointers & sliding window. Run (Java 21+):  java TwoPointersWindow.java
 */
public class TwoPointersWindow {

    // --8<-- [start:threeSum]
    // LC 15 3Sum: sort, fix nums[i], then two-pointer the rest; skip duplicates at every level.
    // O(n²) time, O(1) extra space (ignoring the output and the sort).
    static List<List<Integer>> threeSum(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < a.length - 2; i++) {
            if (a[i] > 0) break;                                 // smallest is positive: no more zeros possible
            if (i > 0 && a[i] == a[i - 1]) continue;             // same first number -> same triplets
            int l = i + 1, r = a.length - 1;
            while (l < r) {
                int sum = a[i] + a[l] + a[r];
                if (sum < 0) l++;
                else if (sum > 0) r--;
                else {
                    out.add(List.of(a[i], a[l], a[r]));
                    while (l < r && a[l] == a[l + 1]) l++;       // skip duplicate seconds
                    while (l < r && a[r] == a[r - 1]) r--;       // skip duplicate thirds
                    l++; r--;
                }
            }
        }
        return out;
    }
    // --8<-- [end:threeSum]

    // --8<-- [start:trap]
    // LC 42 Trapping Rain Water: water at i = min(maxLeft, maxRight) - h[i].
    // Move the side with the LOWER max: its water level is already decided. O(n) time, O(1) space.
    static int trap(int[] h) {
        int l = 0, r = h.length - 1, leftMax = 0, rightMax = 0, water = 0;
        while (l < r) {
            if (h[l] < h[r]) {
                leftMax = Math.max(leftMax, h[l]);
                water += leftMax - h[l];
                l++;
            } else {
                rightMax = Math.max(rightMax, h[r]);
                water += rightMax - h[r];
                r--;
            }
        }
        return water;
    }
    // --8<-- [end:trap]

    // --8<-- [start:lengthOfLongestSubstring]
    // LC 3 Longest Substring Without Repeating Characters: window [left, i]; on a repeat,
    // jump left past the previous occurrence. O(n) time, O(alphabet) space.
    static int lengthOfLongestSubstring(String s) {
        Map<Character, Integer> last = new HashMap<>();          // char -> last index seen
        int best = 0, left = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            Integer prev = last.get(c);
            if (prev != null && prev >= left) left = prev + 1;   // repeat inside the window: shrink
            last.put(c, i);
            best = Math.max(best, i - left + 1);
        }
        return best;
    }
    // --8<-- [end:lengthOfLongestSubstring]

    // --8<-- [start:minWindow]
    // LC 76 Minimum Window Substring: expand right until every needed char is covered,
    // then shrink left while still valid, recording the best. O(|s| + |t|) time.
    static String minWindow(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int missing = t.length(), bestStart = 0, bestLen = Integer.MAX_VALUE;
        for (int l = 0, r = 0; r < s.length(); r++) {
            if (need[s.charAt(r)]-- > 0) missing--;              // this char was still needed
            while (missing == 0) {                               // window is valid: try to shrink
                if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestStart = l; }
                if (++need[s.charAt(l++)] > 0) missing++;        // we just dropped a needed char
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
    }
    // --8<-- [end:minWindow]

    // --8<-- [start:maxArea]
    // LC 11 Container With Most Water: start with the widest container and move the SHORTER wall inward.
    // Moving the taller wall can never help: the width shrinks and the height is still capped by the shorter one.
    static int maxArea(int[] h) {
        int l = 0, r = h.length - 1, best = 0;
        while (l < r) {
            best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
            if (h[l] < h[r]) l++; else r--;
        }
        return best;
    }
    // --8<-- [end:maxArea]

    // --8<-- [start:validPalindrome]
    // LC 680 Valid Palindrome II: two pointers; at the first mismatch, try skipping either side once.
    // O(n) time, O(1) space.
    static boolean validPalindrome(String s) {
        for (int l = 0, r = s.length() - 1; l < r; l++, r--)
            if (s.charAt(l) != s.charAt(r))
                return isPal(s, l + 1, r) || isPal(s, l, r - 1);  // the one allowed deletion
        return true;
    }

    private static boolean isPal(String s, int l, int r) {
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
        return true;
    }
    // --8<-- [end:validPalindrome]

    // --8<-- [start:maxSlidingWindow]
    // LC 239 Sliding Window Maximum: a deque of indices with DECREASING values. The front is the max;
    // drop it once it leaves the window. A new value evicts every smaller value from the back. O(n).
    static int[] maxSlidingWindow(int[] nums, int k) {
        int[] out = new int[nums.length - k + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();     // out of the window
            while (!dq.isEmpty() && nums[dq.peekLast()] <= nums[i]) dq.pollLast(); // can never be a max again
            dq.offerLast(i);
            if (i >= k - 1) out[i - k + 1] = nums[dq.peekFirst()];
        }
        return out;
    }
    // --8<-- [end:maxSlidingWindow]

    public static void main(String[] args) {
        check("LC 15   threeSum([-1,0,1,2,-1,-4])", threeSum(new int[]{-1, 0, 1, 2, -1, -4}), "[[-1, -1, 2], [-1, 0, 1]]");
        check("LC 15   threeSum([0,0,0,0])", threeSum(new int[]{0, 0, 0, 0}), "[[0, 0, 0]]");
        check("LC 15   threeSum([0,1,1])", threeSum(new int[]{0, 1, 1}), "[]");

        check("LC 42   trap([0,1,0,2,1,0,1,3,2,1,2,1])", trap(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}), 6);
        check("LC 42   trap([4,2,0,3,2,5])", trap(new int[]{4, 2, 0, 3, 2, 5}), 9);

        check("LC 3    lengthOfLongestSubstring(\"abcabcbb\")", lengthOfLongestSubstring("abcabcbb"), 3);
        check("LC 3    lengthOfLongestSubstring(\"bbbbb\")", lengthOfLongestSubstring("bbbbb"), 1);
        check("LC 3    lengthOfLongestSubstring(\"abba\")", lengthOfLongestSubstring("abba"), 2);

        check("LC 76   minWindow(\"ADOBECODEBANC\", \"ABC\")", minWindow("ADOBECODEBANC", "ABC"), "BANC");
        check("LC 76   minWindow(\"a\", \"aa\")", minWindow("a", "aa"), "");

        check("LC 11   maxArea([1,8,6,2,5,4,8,3,7])", maxArea(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}), 49);
        check("LC 11   maxArea([1,1])", maxArea(new int[]{1, 1}), 1);

        check("LC 680  validPalindrome(\"aba\")", validPalindrome("aba"), true);
        check("LC 680  validPalindrome(\"abca\")", validPalindrome("abca"), true);
        check("LC 680  validPalindrome(\"abc\")", validPalindrome("abc"), false);
        check("LC 680  validPalindrome(\"ebcbbececabbacecbbcbe\")", validPalindrome("ebcbbececabbacecbbcbe"), true);

        check("LC 239  maxSlidingWindow([1,3,-1,-3,5,3,6,7], 3)", maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3),
                new int[]{3, 3, 5, 5, 6, 7});
        check("LC 239  maxSlidingWindow([9,8,7,6], 2)", maxSlidingWindow(new int[]{9, 8, 7, 6}, 2), new int[]{9, 8, 7});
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
