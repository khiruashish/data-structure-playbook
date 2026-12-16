import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Every sorting algorithm from the playbook as a separate, self-contained method.
 *
 * Run it (Java 21+):   java SortingAlgorithms.java
 */
public class SortingAlgorithms {

    // ------------------------------------------------------------------
    // 1. Bubble sort — O(n²) time, O(1) space, stable, O(n) best case
    // ------------------------------------------------------------------
    static void bubbleSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (a[j] > a[j + 1]) {
                    swap(a, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) return;               // already sorted → stop early
        }
    }

    // ------------------------------------------------------------------
    // 2. Selection sort — O(n²) time, O(1) space, not stable, n − 1 swaps
    // ------------------------------------------------------------------
    static void selectionSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) if (a[j] < a[min]) min = j;
            swap(a, i, min);
        }
    }

    // ------------------------------------------------------------------
    // 3. Insertion sort — O(n²) worst, O(n) best, O(1) space, stable
    // ------------------------------------------------------------------
    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];                // shift larger values right
                j--;
            }
            a[j + 1] = key;
        }
    }

    // ------------------------------------------------------------------
    // 4. Shell sort — ~O(n^1.3) with the n/2 gap sequence, O(1) space
    // ------------------------------------------------------------------
    static void shellSort(int[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < a.length; i++) {
                int key = a[i], j = i;
                while (j >= gap && a[j - gap] > key) {
                    a[j] = a[j - gap];
                    j -= gap;
                }
                a[j] = key;
            }
        }
    }

    // ------------------------------------------------------------------
    // 5. Merge sort — O(n log n) always, O(n) space, stable
    // ------------------------------------------------------------------
    static void mergeSort(int[] a) {
        if (a.length > 1) mergeSort(a, new int[a.length], 0, a.length - 1);
    }

    private static void mergeSort(int[] a, int[] tmp, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, tmp, lo, mid);
        mergeSort(a, tmp, mid + 1, hi);
        if (a[mid] <= a[mid + 1]) return;       // halves already in order
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo + 1);
    }

    // ------------------------------------------------------------------
    // 6. Quick sort — O(n log n) average, O(n²) worst, O(log n) stack
    //    Random pivot + recurse on the smaller side.
    // ------------------------------------------------------------------
    private static final Random RNG = new Random(42);

    static void quickSort(int[] a) { quickSort(a, 0, a.length - 1); }

    private static void quickSort(int[] a, int lo, int hi) {
        while (lo < hi) {
            int p = partition(a, lo, hi);
            if (p - lo < hi - p) { quickSort(a, lo, p - 1); lo = p + 1; }
            else                 { quickSort(a, p + 1, hi); hi = p - 1; }
        }
    }

    /** Lomuto partition around a random pivot; returns the pivot's final index. */
    private static int partition(int[] a, int lo, int hi) {
        swap(a, lo + RNG.nextInt(hi - lo + 1), hi);
        int pivot = a[hi], i = lo;
        for (int j = lo; j < hi; j++) if (a[j] < pivot) swap(a, i++, j);
        swap(a, i, hi);
        return i;
    }

    // ------------------------------------------------------------------
    // 7. Heap sort — O(n log n) always, O(1) space, not stable
    // ------------------------------------------------------------------
    static void heapSort(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n);   // build max-heap: O(n)
        for (int end = n - 1; end > 0; end--) {
            swap(a, 0, end);                                         // max → final place
            siftDown(a, 0, end);
        }
    }

    private static void siftDown(int[] a, int i, int size) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, m = i;
            if (l < size && a[l] > a[m]) m = l;
            if (r < size && a[r] > a[m]) m = r;
            if (m == i) return;
            swap(a, i, m);
            i = m;
        }
    }

    // ------------------------------------------------------------------
    // 8. Counting sort — O(n + k) time, O(k) space, stable (non-negative ints)
    // ------------------------------------------------------------------
    static int[] countingSort(int[] a) {
        if (a.length == 0) return a;
        int max = Arrays.stream(a).max().getAsInt();
        int[] count = new int[max + 1];
        for (int x : a) count[x]++;
        for (int v = 1; v <= max; v++) count[v] += count[v - 1];        // prefix sums = end positions
        int[] out = new int[a.length];
        for (int i = a.length - 1; i >= 0; i--) out[--count[a[i]]] = a[i]; // right-to-left keeps it stable
        return out;
    }

    // ------------------------------------------------------------------
    // 9. Radix sort (LSD, base 10) — O(d·(n + 10)) time, O(n) space
    // ------------------------------------------------------------------
    static void radixSort(int[] a) {
        if (a.length == 0) return;
        int max = Arrays.stream(a).max().getAsInt();
        int[] out = new int[a.length];
        for (long exp = 1; max / exp > 0; exp *= 10) {
            int[] count = new int[10];
            for (int x : a) count[(int) (x / exp % 10)]++;
            for (int d = 1; d < 10; d++) count[d] += count[d - 1];
            for (int i = a.length - 1; i >= 0; i--) out[--count[(int) (a[i] / exp % 10)]] = a[i];
            System.arraycopy(out, 0, a, 0, a.length);
        }
    }

    // ------------------------------------------------------------------
    // 10. Bucket sort — O(n + k) average for uniform data, O(n²) worst
    // ------------------------------------------------------------------
    static void bucketSort(double[] a) {                // values in [0, 1)
        int n = a.length;
        List<List<Double>> buckets = new ArrayList<>();
        for (int i = 0; i < n; i++) buckets.add(new ArrayList<>());
        for (double x : a) buckets.get((int) (x * n)).add(x);
        int k = 0;
        for (List<Double> b : buckets) {
            b.sort(null);                               // small buckets → cheap
            for (double x : b) a[k++] = x;
        }
    }

    // ------------------------------------------------------------------
    // 11. Quickselect — k-th smallest (0-based) in O(n) average
    // ------------------------------------------------------------------
    static int quickSelect(int[] a, int k) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int p = partition(a, lo, hi);
            if (p == k) return a[p];
            if (p < k) lo = p + 1; else hi = p - 1;
        }
        return a[lo];
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // ------------------------------------------------------------------
    // Demo: same input through every algorithm
    // ------------------------------------------------------------------
    interface Sorter { void sort(int[] a); }

    static void demo(String name, int[] input, Sorter s) {
        int[] a = input.clone();
        s.sort(a);
        System.out.printf("%-15s %s -> %s%n", name, Arrays.toString(input), Arrays.toString(a));
    }

    public static void main(String[] args) {
        int[] input = {29, 10, 14, 37, 13, 5, 41, 22, 8, 33};

        demo("Bubble", input, SortingAlgorithms::bubbleSort);
        demo("Selection", input, SortingAlgorithms::selectionSort);
        demo("Insertion", input, SortingAlgorithms::insertionSort);
        demo("Shell", input, SortingAlgorithms::shellSort);
        demo("Merge", input, SortingAlgorithms::mergeSort);
        demo("Quick", input, SortingAlgorithms::quickSort);
        demo("Heap", input, SortingAlgorithms::heapSort);

        int[] small = {4, 2, 2, 8, 3, 3, 1, 7, 5, 2};
        System.out.printf("%-15s %s -> %s%n", "Counting", Arrays.toString(small), Arrays.toString(countingSort(small)));

        int[] radixIn = {170, 45, 75, 90, 802, 24, 2, 66};
        int[] r = radixIn.clone();
        radixSort(r);
        System.out.printf("%-15s %s -> %s%n", "Radix", Arrays.toString(radixIn), Arrays.toString(r));

        double[] fractions = {0.42, 0.32, 0.23, 0.52, 0.25, 0.47, 0.51};
        double[] f = fractions.clone();
        bucketSort(f);
        System.out.printf("%-15s %s -> %s%n", "Bucket", Arrays.toString(fractions), Arrays.toString(f));

        int k = 3;
        System.out.printf("%-15s %s, k=%d -> %d (the %d-th smallest)%n",
                "Quickselect", Arrays.toString(input), k, quickSelect(input.clone(), k), k + 1);

        // Self-check against the JDK on random arrays
        Random rnd = new Random(7);
        Sorter[] all = {SortingAlgorithms::bubbleSort, SortingAlgorithms::selectionSort, SortingAlgorithms::insertionSort,
                SortingAlgorithms::shellSort, SortingAlgorithms::mergeSort, SortingAlgorithms::quickSort,
                SortingAlgorithms::heapSort, SortingAlgorithms::radixSort, a -> System.arraycopy(countingSort(a), 0, a, 0, a.length)};
        for (int t = 0; t < 200; t++) {
            int[] arr = rnd.ints(rnd.nextInt(30), 0, 1000).toArray(), expected = arr.clone();
            Arrays.sort(expected);
            for (Sorter s : all) {
                int[] copy = arr.clone();
                s.sort(copy);
                if (!Arrays.equals(copy, expected)) throw new AssertionError("sort failed on " + Arrays.toString(arr));
            }
        }
        System.out.println("Self-check: all 9 integer sorts match Arrays.sort on 200 random arrays.");
    }
}
