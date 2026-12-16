import java.util.ArrayList;
import java.util.Arrays;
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
