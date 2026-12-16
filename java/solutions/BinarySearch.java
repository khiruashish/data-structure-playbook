import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Interview solutions: binary search. Run (Java 21+):  java BinarySearch.java
 */
public class BinarySearch {

    // --8<-- [start:searchRotated]
    // LC 33 Search in Rotated Sorted Array: one half of [lo, hi] is always sorted;
    // check whether the target lies inside that sorted half, else go to the other half. O(log n).
    static int search(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) return mid;
            if (a[lo] <= a[mid]) {                                       // left half is sorted
                if (a[lo] <= target && target < a[mid]) hi = mid - 1;
                else lo = mid + 1;
            } else {                                                     // right half is sorted
                if (a[mid] < target && target <= a[hi]) lo = mid + 1;
                else hi = mid - 1;
            }
        }
        return -1;
    }
    // --8<-- [end:searchRotated]

    // --8<-- [start:minEatingSpeed]
    // LC 875 Koko Eating Bananas: binary search on the ANSWER (speed k).
    // "Can finish within h hours at speed k" is monotonic in k, so find the first k that works.
    // O(n log maxPile) time.
    static int minEatingSpeed(int[] piles, int h) {
        int lo = 1, hi = Arrays.stream(piles).max().orElse(1);
        while (lo < hi) {
            int k = lo + (hi - lo) / 2;
            long hours = 0;
            for (int p : piles) hours += (p + k - 1) / k;                // ceil(p / k)
            if (hours <= h) hi = k;                                      // k works: try slower
            else lo = k + 1;                                             // too slow
        }
        return lo;
    }
    // --8<-- [end:minEatingSpeed]

    // --8<-- [start:splitArray]
    // LC 410 Split Array Largest Sum: binary search on the largest allowed subarray sum.
    // Greedy check: how many pieces do we need if no piece may exceed `cap`? O(n log sum).
    static int splitArray(int[] nums, int k) {
        long lo = Arrays.stream(nums).max().orElse(0), hi = Arrays.stream(nums).asLongStream().sum();
        while (lo < hi) {
            long cap = lo + (hi - lo) / 2;
            int pieces = 1;
            long cur = 0;
            for (int x : nums) {
                if (cur + x > cap) { pieces++; cur = 0; }               // start a new piece
                cur += x;
            }
            if (pieces <= k) hi = cap;                                   // feasible: try a smaller cap
            else lo = cap + 1;
        }
        return (int) lo;
    }
    // --8<-- [end:splitArray]

    // --8<-- [start:findPeakElement]
    // LC 162 Find Peak Element: if a[mid] < a[mid+1], the slope goes up, so a peak exists to the right
    // (the array "falls off" to -inf at the end). Otherwise a peak is at mid or to its left. O(log n).
    static int findPeakElement(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < a[mid + 1]) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
    // --8<-- [end:findPeakElement]

    // --8<-- [start:searchMatrix]
    // LC 240 Search a 2D Matrix II (rows and columns sorted): start at the TOP-RIGHT corner.
    // Too big -> the whole column is too big, go left; too small -> the whole row is too small, go down. O(m + n).
    static boolean searchMatrix(int[][] m, int target) {
        int r = 0, c = m[0].length - 1;
        while (r < m.length && c >= 0) {
            if (m[r][c] == target) return true;
            if (m[r][c] > target) c--;
            else r++;
        }
        return false;
    }
    // --8<-- [end:searchMatrix]

    // --8<-- [start:findMedianSortedArrays]
    // LC 4 Median of Two Sorted Arrays: binary-search how many elements of the SHORTER array go in the
    // left half. A cut is correct when every left element <= every right element. O(log(min(m, n))).
    static double findMedianSortedArrays(int[] a, int[] b) {
        if (a.length > b.length) return findMedianSortedArrays(b, a);
        int m = a.length, n = b.length, half = (m + n + 1) / 2;
        int lo = 0, hi = m;
        while (lo <= hi) {
            int i = (lo + hi) / 2, j = half - i;                // i from a, j from b on the left side
            int aLeft = i == 0 ? Integer.MIN_VALUE : a[i - 1], aRight = i == m ? Integer.MAX_VALUE : a[i];
            int bLeft = j == 0 ? Integer.MIN_VALUE : b[j - 1], bRight = j == n ? Integer.MAX_VALUE : b[j];
            if (aLeft <= bRight && bLeft <= aRight) {            // valid cut
                if ((m + n) % 2 == 1) return Math.max(aLeft, bLeft);
                return (Math.max(aLeft, bLeft) + (double) Math.min(aRight, bRight)) / 2;
            }
            if (aLeft > bRight) hi = i - 1;                      // took too many from a
            else lo = i + 1;                                     // took too few from a
        }
        throw new IllegalArgumentException("inputs not sorted");
    }
    // --8<-- [end:findMedianSortedArrays]

    // --8<-- [start:countSmaller]
    // LC 315 Count of Smaller Numbers After Self: merge sort on INDICES. While merging, when a left-half
    // element is placed, every right-half element already placed is smaller and was to its right in the
    // original array, so add that count. Ties place the left element first, so equal values don't count.
    // O(n log n) time, O(n) space. (A Fenwick tree over value ranks is the other standard answer.)
    static List<Integer> countSmaller(int[] nums) {
        int n = nums.length;
        int[] idx = new int[n], tmp = new int[n], counts = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        sortAndCount(nums, idx, tmp, counts, 0, n - 1);
        List<Integer> out = new ArrayList<>();
        for (int c : counts) out.add(c);
        return out;
    }

    private static void sortAndCount(int[] a, int[] idx, int[] tmp, int[] counts, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        sortAndCount(a, idx, tmp, counts, lo, mid);
        sortAndCount(a, idx, tmp, counts, mid + 1, hi);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid || j <= hi) {
            if (j > hi || (i <= mid && a[idx[i]] <= a[idx[j]])) {
                counts[idx[i]] += j - (mid + 1);                      // right-half elements placed so far are smaller
                tmp[k++] = idx[i++];
            } else {
                tmp[k++] = idx[j++];
            }
        }
        System.arraycopy(tmp, lo, idx, lo, hi - lo + 1);
    }
    // --8<-- [end:countSmaller]

    // --8<-- [start:suggestedProducts]
    // LC 1268 Search Suggestions System: sort the products once. Words sharing a prefix are then
    // contiguous, starting at lowerBound(prefix). The prefix only grows, so each search can start from the
    // previous position. O(n log n * L) sort + O(m log n * L) searches, O(1) extra space besides the output.
    static List<List<String>> suggestedProducts(String[] products, String searchWord) {
        String[] p = products.clone();
        Arrays.sort(p);
        List<List<String>> out = new ArrayList<>();
        StringBuilder prefix = new StringBuilder();
        int from = 0;
        for (char c : searchWord.toCharArray()) {
            prefix.append(c);
            String pre = prefix.toString();
            from = lowerBound(p, pre, from);
            List<String> row = new ArrayList<>();
            for (int i = from; i < Math.min(from + 3, p.length) && p[i].startsWith(pre); i++) row.add(p[i]);
            out.add(row);
        }
        return out;
    }

    /** First index in a[lo..] whose value is >= key. */
    private static int lowerBound(String[] a, String key, int lo) {
        int hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid].compareTo(key) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
    // --8<-- [end:suggestedProducts]

    public static void main(String[] args) {
        check("LC 33   search([4,5,6,7,0,1,2], 0)", search(new int[]{4, 5, 6, 7, 0, 1, 2}, 0), 4);
        check("LC 33   search([4,5,6,7,0,1,2], 3)", search(new int[]{4, 5, 6, 7, 0, 1, 2}, 3), -1);
        check("LC 33   search([1], 1)", search(new int[]{1}, 1), 0);
        check("LC 33   search([3,1], 1)", search(new int[]{3, 1}, 1), 1);

        check("LC 875  minEatingSpeed([3,6,7,11], 8)", minEatingSpeed(new int[]{3, 6, 7, 11}, 8), 4);
        check("LC 875  minEatingSpeed([30,11,23,4,20], 5)", minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 5), 30);
        check("LC 875  minEatingSpeed([30,11,23,4,20], 6)", minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 6), 23);

        check("LC 410  splitArray([7,2,5,10,8], 2)", splitArray(new int[]{7, 2, 5, 10, 8}, 2), 18);
        check("LC 410  splitArray([1,2,3,4,5], 2)", splitArray(new int[]{1, 2, 3, 4, 5}, 2), 9);

        check("LC 162  findPeakElement([1,2,3,1])", findPeakElement(new int[]{1, 2, 3, 1}), 2);
        check("LC 162  findPeakElement([1,2,1,3,5,6,4])", findPeakElement(new int[]{1, 2, 1, 3, 5, 6, 4}), 5);

        int[][] sm = {{1, 4, 7, 11, 15}, {2, 5, 8, 12, 19}, {3, 6, 9, 16, 22}, {10, 13, 14, 17, 24}, {18, 21, 23, 26, 30}};
        check("LC 240  searchMatrix(5x5, 5)", searchMatrix(sm, 5), true);
        check("LC 240  searchMatrix(5x5, 20)", searchMatrix(sm, 20), false);

        check("LC 4    findMedianSortedArrays([1,3], [2])", findMedianSortedArrays(new int[]{1, 3}, new int[]{2}), 2.0);
        check("LC 4    findMedianSortedArrays([1,2], [3,4])", findMedianSortedArrays(new int[]{1, 2}, new int[]{3, 4}), 2.5);
        check("LC 4    findMedianSortedArrays([], [1])", findMedianSortedArrays(new int[]{}, new int[]{1}), 1.0);
        check("LC 4    findMedianSortedArrays([0,0], [0,0])", findMedianSortedArrays(new int[]{0, 0}, new int[]{0, 0}), 0.0);
        check("LC 4    findMedianSortedArrays([1,5,9], [2,3,4,6,7,8])",
                findMedianSortedArrays(new int[]{1, 5, 9}, new int[]{2, 3, 4, 6, 7, 8}), 5.0);

        check("LC 315  countSmaller([5,2,6,1])", countSmaller(new int[]{5, 2, 6, 1}), "[2, 1, 1, 0]");
        check("LC 315  countSmaller([-1,-1])  (equal is not smaller)", countSmaller(new int[]{-1, -1}), "[0, 0]");
        check("LC 315  countSmaller([2,0,1])", countSmaller(new int[]{2, 0, 1}), "[2, 0, 0]");
        check("LC 315  countSmaller([])", countSmaller(new int[]{}), "[]");

        check("LC 1268 suggestedProducts([mobile,mouse,moneypot,monitor,mousepad], mouse)",
                suggestedProducts(new String[]{"mobile", "mouse", "moneypot", "monitor", "mousepad"}, "mouse"),
                "[[mobile, moneypot, monitor], [mobile, moneypot, monitor], [mouse, mousepad], [mouse, mousepad], [mouse, mousepad]]");
        check("LC 1268 suggestedProducts([havana], tatiana)", suggestedProducts(new String[]{"havana"}, "tatiana"),
                "[[], [], [], [], [], [], []]");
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
