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

    // ------------------------------------------------------------------ tests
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
