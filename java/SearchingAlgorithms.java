import java.util.Arrays;
import java.util.function.IntPredicate;

/**
 * Searching algorithms as separate methods, with a demo of each.
 *
 * Run it (Java 21+):   java SearchingAlgorithms.java
 */
public class SearchingAlgorithms {

    /** Linear search — O(n), works on unsorted data. Returns the index or -1. */
    static int linearSearch(int[] a, int target) {
        for (int i = 0; i < a.length; i++) if (a[i] == target) return i;
        return -1;
    }

    /** Classic binary search on a sorted array — O(log n). Returns the index or -1. */
    static int binarySearch(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;            // never (lo + hi) / 2: it can overflow
            if (a[mid] == target) return mid;
            if (a[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    /** Generic template: smallest i in [lo, hi] where ok(i) is true, or hi + 1. */
    static int firstTrue(int lo, int hi, IntPredicate ok) {
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (ok.test(mid)) hi = mid - 1; else lo = mid + 1;
        }
        return lo;
    }

    /** First index with a[i] >= target (insert position) — O(log n). */
    static int lowerBound(int[] a, int target) { return firstTrue(0, a.length - 1, i -> a[i] >= target); }

    /** First index with a[i] > target — O(log n). */
    static int upperBound(int[] a, int target) { return firstTrue(0, a.length - 1, i -> a[i] > target); }

    /** Exponential search — O(log i) where i is the target's position; good for unbounded input. */
    static int exponentialSearch(int[] a, int target) {
        if (a.length == 0) return -1;
        if (a[0] == target) return 0;
        int i = 1;
        while (i < a.length && a[i] < target) i *= 2;
        int lo = i / 2, hi = Math.min(i, a.length - 1);
        int idx = Arrays.binarySearch(a, lo, hi + 1, target);
        return idx >= 0 ? idx : -1;
    }

    /** Interpolation search — O(log log n) on uniformly distributed sorted data, O(n) worst. */
    static int interpolationSearch(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi && target >= a[lo] && target <= a[hi]) {
            if (a[hi] == a[lo]) return a[lo] == target ? lo : -1;
            int pos = lo + (int) ((long) (target - a[lo]) * (hi - lo) / (a[hi] - a[lo]));
            if (a[pos] == target) return pos;
            if (a[pos] < target) lo = pos + 1; else hi = pos - 1;
        }
        return -1;
    }

    /** Ternary search — maximum of a strictly unimodal (up then down) array, O(log n). */
    static int ternarySearchPeak(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (hi - lo > 2) {
            int m1 = lo + (hi - lo) / 3, m2 = hi - (hi - lo) / 3;
            if (a[m1] < a[m2]) lo = m1 + 1; else hi = m2 - 1;
        }
        int best = lo;
        for (int i = lo; i <= hi; i++) if (a[i] > a[best]) best = i;
        return best;
    }

    /** Search in a rotated sorted array (distinct values) — O(log n). */
    static int searchRotated(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] == target) return mid;
            if (a[lo] <= a[mid]) {                         // left half sorted
                if (a[lo] <= target && target < a[mid]) hi = mid - 1; else lo = mid + 1;
            } else {                                       // right half sorted
                if (a[mid] < target && target <= a[hi]) lo = mid + 1; else hi = mid - 1;
            }
        }
        return -1;
    }

    /** Index of any peak element (greater than its neighbours) — O(log n). */
    static int findPeak(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] < a[mid + 1]) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /** Binary search on the answer: minimum eating speed (LC 875) — O(n log max). */
    static int minEatingSpeed(int[] piles, int h) {
        int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
        while (lo < hi) {
            int k = (lo + hi) >>> 1;
            long hours = 0;
            for (int p : piles) hours += (p + k - 1) / k;
            if (hours <= h) hi = k; else lo = k + 1;
        }
        return lo;
    }

    /** Integer square root by binary search — O(log x). */
    static int sqrt(int x) {
        long lo = 0, hi = x;
        while (lo < hi) {
            long mid = (lo + hi + 1) >>> 1;          // upper mid avoids an infinite loop
            if (mid * mid <= x) lo = mid; else hi = mid - 1;
        }
        return (int) lo;
    }

    public static void main(String[] args) {
        int[] unsorted = {31, 8, 52, 17, 4, 66, 23, 9, 40};
        int[] sorted = {2, 5, 8, 12, 16, 23, 38, 45, 56, 72, 91};
        int[] dups = {1, 3, 3, 5, 5, 5, 5, 8, 9, 9, 12};
        int[] rotated = {38, 45, 56, 72, 91, 2, 5, 8, 12, 16, 23};
        int[] mountain = {1, 3, 6, 9, 12, 10, 7, 4, 2};

        System.out.println("Linear       " + Arrays.toString(unsorted) + ", find 23 -> index " + linearSearch(unsorted, 23));
        System.out.println("Binary       " + Arrays.toString(sorted) + ", find 23 -> index " + binarySearch(sorted, 23));
        System.out.println("Binary       " + Arrays.toString(sorted) + ", find 24 -> index " + binarySearch(sorted, 24));
        System.out.println("Lower bound  " + Arrays.toString(dups) + ", first 5 -> index " + lowerBound(dups, 5));
        System.out.println("Upper bound  " + Arrays.toString(dups) + ", last 5 -> index " + (upperBound(dups, 5) - 1));
        System.out.println("Count of 5   -> " + (upperBound(dups, 5) - lowerBound(dups, 5)));
        System.out.println("Exponential  " + Arrays.toString(sorted) + ", find 72 -> index " + exponentialSearch(sorted, 72));
        System.out.println("Interpolation [10, 20, ..., 120], find 90 -> index "
                + interpolationSearch(new int[]{10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120}, 90));
        System.out.println("Ternary peak " + Arrays.toString(mountain) + " -> index " + ternarySearchPeak(mountain));
        System.out.println("Rotated      " + Arrays.toString(rotated) + ", find 8 -> index " + searchRotated(rotated, 8));
        System.out.println("Peak         " + Arrays.toString(mountain) + " -> index " + findPeak(mountain));
        System.out.println("Koko         piles [3, 6, 7, 11], h = 8 -> min speed " + minEatingSpeed(new int[]{3, 6, 7, 11}, 8));
        System.out.println("Sqrt         sqrt(2147395600) -> " + sqrt(2147395600));
    }
}
