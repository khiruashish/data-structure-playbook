import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interview solutions: arrays & hashing. Run (Java 21+):  java ArraysHashing.java
 * Each solution is one method; main runs test cases and exits with 1 if any fails.
 */
public class ArraysHashing {

    // --8<-- [start:twoSum]
    // LC 1 Two Sum: one pass, remember each value's index; O(n) time, O(n) space.
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();          // value -> index
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);              // have we seen the complement?
            if (j != null) return new int[]{j, i};
            seen.put(nums[i], i);                                // store AFTER the check: no self-pairing
        }
        return new int[0];                                       // problem guarantees one answer
    }
    // --8<-- [end:twoSum]

    // --8<-- [start:groupAnagrams]
    // LC 49 Group Anagrams: anagrams share the same letter-count signature; O(n·k) time.
    static List<List<String>> groupAnagrams(String[] words) {
        Map<String, List<String>> groups = new HashMap<>();
        for (String w : words) {
            int[] count = new int[26];
            for (char c : w.toCharArray()) count[c - 'a']++;
            String key = Arrays.toString(count);                 // e.g. "[1, 0, 0, ..., 1]"
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(w);
        }
        return new ArrayList<>(groups.values());
    }
    // --8<-- [end:groupAnagrams]

    // --8<-- [start:productExceptSelf]
    // LC 238 Product of Array Except Self: prefix products left-to-right, then suffix right-to-left.
    // O(n) time, O(1) extra space (the output array doesn't count), no division.
    static int[] productExceptSelf(int[] nums) {
        int n = nums.length;
        int[] out = new int[n];
        out[0] = 1;
        for (int i = 1; i < n; i++) out[i] = out[i - 1] * nums[i - 1];   // product of everything left of i
        int right = 1;
        for (int i = n - 1; i >= 0; i--) {
            out[i] *= right;                                             // times everything right of i
            right *= nums[i];
        }
        return out;
    }
    // --8<-- [end:productExceptSelf]

    // --8<-- [start:subarraySum]
    // LC 560 Subarray Sum Equals K: sum(i..j) = pre[j] - pre[i-1], so count earlier prefixes equal to pre - k.
    // O(n) time, O(n) space. Works with negative numbers (a sliding window would not).
    static int subarraySum(int[] nums, int k) {
        Map<Integer, Integer> prefixCount = new HashMap<>();
        prefixCount.put(0, 1);                                   // the empty prefix
        int sum = 0, count = 0;
        for (int x : nums) {
            sum += x;
            count += prefixCount.getOrDefault(sum - k, 0);
            prefixCount.merge(sum, 1, Integer::sum);
        }
        return count;
    }
    // --8<-- [end:subarraySum]

    // --8<-- [start:longestConsecutive]
    // LC 128 Longest Consecutive Sequence: only start counting at a run's first number (x-1 absent).
    // Each number is visited at most twice, so O(n) time, O(n) space.
    static int longestConsecutive(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int x : nums) set.add(x);
        int best = 0;
        for (int x : set) {
            if (set.contains(x - 1)) continue;                   // not the start of a run
            int len = 1;
            while (set.contains(x + len)) len++;
            best = Math.max(best, len);
        }
        return best;
    }
    // --8<-- [end:longestConsecutive]

    // --8<-- [start:firstMissingPositive]
    // LC 41 First Missing Positive: cyclic sort - put value v at index v-1, then find the first mismatch.
    // O(n) time (each swap fixes one value), O(1) space.
    static int firstMissingPositive(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            while (nums[i] > 0 && nums[i] <= n && nums[nums[i] - 1] != nums[i]) {
                int v = nums[i];
                nums[i] = nums[v - 1];
                nums[v - 1] = v;                                 // v is now at its home index
            }
        }
        for (int i = 0; i < n; i++) if (nums[i] != i + 1) return i + 1;
        return n + 1;
    }
    // --8<-- [end:firstMissingPositive]

    // --8<-- [start:sortColors]
    // LC 75 Sort Colors (Dutch national flag): three regions [0..lo) = 0, [lo..mid) = 1, (hi..n-1] = 2.
    // One pass, O(n) time, O(1) space.
    static void sortColors(int[] a) {
        int lo = 0, mid = 0, hi = a.length - 1;
        while (mid <= hi) {
            if (a[mid] == 0) swap(a, lo++, mid++);
            else if (a[mid] == 1) mid++;
            else swap(a, mid, hi--);                             // don't advance mid: the swapped-in value is unchecked
        }
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }
    // --8<-- [end:sortColors]

    // --8<-- [start:rotateArray]
    // LC 189 Rotate Array right by k: reverse all, then reverse the first k and the rest. O(n), O(1).
    static void rotate(int[] a, int k) {
        k %= a.length;                                           // k can exceed n
        reverse(a, 0, a.length - 1);
        reverse(a, 0, k - 1);
        reverse(a, k, a.length - 1);
    }

    private static void reverse(int[] a, int l, int r) {
        while (l < r) swap(a, l++, r--);
    }
    // --8<-- [end:rotateArray]

    // --8<-- [start:checkSubarraySum]
    // LC 523 Continuous Subarray Sum: a subarray sum is a multiple of k iff two prefix sums have the
    // same remainder mod k. Store the FIRST index of each remainder; need length >= 2. O(n).
    static boolean checkSubarraySum(int[] nums, int k) {
        Map<Integer, Integer> firstIndex = new HashMap<>();
        firstIndex.put(0, -1);                                   // empty prefix, "before index 0"
        int sum = 0;
        for (int i = 0; i < nums.length; i++) {
            sum = (sum + nums[i]) % k;
            Integer j = firstIndex.putIfAbsent(sum, i);          // keep the earliest index only
            if (j != null && i - j >= 2) return true;
        }
        return false;
    }
    // --8<-- [end:checkSubarraySum]

    // --8<-- [start:numMatrix]
    // LC 304 Range Sum Query 2D: pre[r][c] = sum of the rectangle (0,0)..(r-1,c-1).
    // Any rectangle = inclusion-exclusion of four prefix values. Build O(m·n), query O(1).
    static final class NumMatrix {
        private final int[][] pre;

        NumMatrix(int[][] m) {
            pre = new int[m.length + 1][m[0].length + 1];
            for (int r = 0; r < m.length; r++)
                for (int c = 0; c < m[0].length; c++)
                    pre[r + 1][c + 1] = m[r][c] + pre[r][c + 1] + pre[r + 1][c] - pre[r][c];
        }

        int sumRegion(int r1, int c1, int r2, int c2) {
            return pre[r2 + 1][c2 + 1] - pre[r1][c2 + 1] - pre[r2 + 1][c1] + pre[r1][c1];
        }
    }
    // --8<-- [end:numMatrix]

    // ------------------------------------------------------------------ tests
    // --8<-- [start:mostCommonWord]
    // LC 819 Most Common Word: lowercase, split on anything that isn't a letter, count the words that
    // aren't banned and track the leader as you go. O(n + b) time, O(n + b) space.
    static String mostCommonWord(String paragraph, String[] banned) {
        Set<String> ban = new HashSet<>(Arrays.asList(banned));
        Map<String, Integer> count = new HashMap<>();
        String best = "";
        for (String w : paragraph.toLowerCase().split("[^a-z]+")) {
            if (w.isEmpty() || ban.contains(w)) continue;          // split can yield "" at the start
            int c = count.merge(w, 1, Integer::sum);
            if (c > count.getOrDefault(best, 0)) best = w;
        }
        return best;
    }
    // --8<-- [end:mostCommonWord]

    // --8<-- [start:numUniqueEmails]
    // LC 929 Unique Email Addresses: normalize each address to its canonical form, put it in a set.
    // Local name: drop everything from the first '+', then remove dots. The domain stays as is.
    // O(total length) time and space.
    static int numUniqueEmails(String[] emails) {
        Set<String> seen = new HashSet<>();
        for (String e : emails) {
            int at = e.indexOf('@');
            String local = e.substring(0, at);
            int plus = local.indexOf('+');
            if (plus >= 0) local = local.substring(0, plus);
            seen.add(local.replace(".", "") + e.substring(at));     // dots only matter before the '@'
        }
        return seen.size();
    }
    // --8<-- [end:numUniqueEmails]

    public static void main(String[] args) {
        check("LC 1    twoSum([2,7,11,15], 9)", twoSum(new int[]{2, 7, 11, 15}, 9), new int[]{0, 1});
        check("LC 1    twoSum([3,2,4], 6)", twoSum(new int[]{3, 2, 4}, 6), new int[]{1, 2});
        check("LC 1    twoSum([3,3], 6)", twoSum(new int[]{3, 3}, 6), new int[]{0, 1});

        check("LC 49   groupAnagrams([eat,tea,tan,ate,nat,bat])",
                sortedGroups(groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"})),
                "[[ate, eat, tea], [bat], [nat, tan]]");

        check("LC 238  productExceptSelf([1,2,3,4])", productExceptSelf(new int[]{1, 2, 3, 4}), new int[]{24, 12, 8, 6});
        check("LC 238  productExceptSelf([-1,1,0,-3,3])", productExceptSelf(new int[]{-1, 1, 0, -3, 3}), new int[]{0, 0, 9, 0, 0});

        check("LC 560  subarraySum([1,1,1], 2)", subarraySum(new int[]{1, 1, 1}, 2), 2);
        check("LC 560  subarraySum([1,-1,0], 0)", subarraySum(new int[]{1, -1, 0}, 0), 3);

        check("LC 128  longestConsecutive([100,4,200,1,3,2])", longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}), 4);
        check("LC 128  longestConsecutive([0,3,7,2,5,8,4,6,0,1])", longestConsecutive(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1}), 9);

        check("LC 41   firstMissingPositive([1,2,0])", firstMissingPositive(new int[]{1, 2, 0}), 3);
        check("LC 41   firstMissingPositive([3,4,-1,1])", firstMissingPositive(new int[]{3, 4, -1, 1}), 2);
        check("LC 41   firstMissingPositive([7,8,9,11,12])", firstMissingPositive(new int[]{7, 8, 9, 11, 12}), 1);

        int[] colors = {2, 0, 2, 1, 1, 0};
        sortColors(colors);
        check("LC 75   sortColors([2,0,2,1,1,0])", colors, new int[]{0, 0, 1, 1, 2, 2});

        int[] r1 = {1, 2, 3, 4, 5, 6, 7};
        rotate(r1, 3);
        check("LC 189  rotate([1..7], 3)", r1, new int[]{5, 6, 7, 1, 2, 3, 4});
        int[] r2 = {-1, -100, 3, 99};
        rotate(r2, 6);
        check("LC 189  rotate([-1,-100,3,99], 6)  (k > n)", r2, new int[]{3, 99, -1, -100});

        check("LC 523  checkSubarraySum([23,2,4,6,7], 6)", checkSubarraySum(new int[]{23, 2, 4, 6, 7}, 6), true);
        check("LC 523  checkSubarraySum([23,2,6,4,7], 13)", checkSubarraySum(new int[]{23, 2, 6, 4, 7}, 13), false);
        check("LC 523  checkSubarraySum([5,0,0,0], 3)", checkSubarraySum(new int[]{5, 0, 0, 0}, 3), true);
        check("LC 523  checkSubarraySum([0], 1)  (length 1)", checkSubarraySum(new int[]{0}, 1), false);

        NumMatrix nm = new NumMatrix(new int[][]{{3, 0, 1, 4, 2}, {5, 6, 3, 2, 1}, {1, 2, 0, 1, 5}, {4, 1, 0, 1, 7}, {1, 0, 3, 0, 5}});
        check("LC 304  sumRegion (2,1)-(4,3), (1,1)-(2,2), (1,2)-(2,4)",
                nm.sumRegion(2, 1, 4, 3) + " " + nm.sumRegion(1, 1, 2, 2) + " " + nm.sumRegion(1, 2, 2, 4), "8 11 12");

        check("LC 819  mostCommonWord(\"Bob hit a ball, the hit BALL flew far after it was hit.\", [hit])",
                mostCommonWord("Bob hit a ball, the hit BALL flew far after it was hit.", new String[]{"hit"}), "ball");
        check("LC 819  mostCommonWord(\"a.\", [])", mostCommonWord("a.", new String[]{}), "a");
        check("LC 819  mostCommonWord(\"a, a, a, a, b,b,b,c, c\", [a])", mostCommonWord("a, a, a, a, b,b,b,c, c", new String[]{"a"}), "b");

        check("LC 929  numUniqueEmails(3 addresses, 2 real inboxes)", numUniqueEmails(new String[]{
                "test.email+alex@leetcode.com", "test.e.mail+bob.cathy@leetcode.com", "testemail+david@lee.tcode.com"}), 2);
        check("LC 929  numUniqueEmails([a@leetcode.com, b@leetcode.com, c@leetcode.com])",
                numUniqueEmails(new String[]{"a@leetcode.com", "b@leetcode.com", "c@leetcode.com"}), 3);
        done();
    }

    static String sortedGroups(List<List<String>> groups) {
        List<List<String>> g = new ArrayList<>();
        for (List<String> x : groups) { List<String> c = new ArrayList<>(x); c.sort(null); g.add(c); }
        g.sort((a, b) -> a.toString().compareTo(b.toString()));
        return g.toString();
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
