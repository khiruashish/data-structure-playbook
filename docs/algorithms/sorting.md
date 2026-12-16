# :material-sort: Sorting Algorithms

## The master table

| Algorithm | Best | Average | Worst | Space | Stable | In-place | Notes |
|---|---|---|---|---|---|---|---|
| Bubble | n | n² | n² | 1 | ✅ | ✅ | stop early when a pass makes no swaps |
| Selection | n² | n² | n² | 1 | ❌ | ✅ | fewest swaps (n − 1) |
| Insertion | n | n² | n² | 1 | ✅ | ✅ | best for small or nearly sorted input |
| Shell | n log n | ~n^1.3 | n² | 1 | ❌ | ✅ | gap sequence matters |
| Merge | n log n | n log n | n log n | n | ✅ | ❌ | linked lists, external sort |
| Quick | n log n | n log n | n² | log n | ❌ | ✅ | fastest in practice |
| Heap | n log n | n log n | n log n | 1 | ❌ | ✅ | guaranteed worst case, poor cache use |
| Counting | n + k | n + k | n + k | k | ✅ | ❌ | small integer range k |
| Radix (LSD) | d(n + b) | d(n + b) | d(n + b) | n + b | ✅ | ❌ | fixed-width keys |
| Bucket | n + k | n + k | n² | n | ✅ | ❌ | uniformly distributed input |
| TimSort | n | n log n | n log n | n | ✅ | ❌ | `Arrays.sort(Object[])`, Python |
| Dual-Pivot Quick | n log n | n log n | n² (rare) | log n | ❌ | ✅ | `Arrays.sort(int[])` |

!!! info "Lower bound"
    Any **comparison-based** sort needs Ω(n log n) comparisons in the worst case. A decision tree with n! leaves has height log₂(n!) ≈ n log n. Counting, radix and bucket sort beat this bound because they don't compare elements.

## Elementary sorts

=== "Bubble"

    ```java
    static void bubble(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++)
                if (a[j] > a[j + 1]) { swap(a, j, j + 1); swapped = true; }
            if (!swapped) return;               // already sorted: O(n) best case
        }
    }
    ```

=== "Selection"

    ```java
    static void selection(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) if (a[j] < a[min]) min = j;
            swap(a, i, min);
        }
    }
    ```

=== "Insertion"

    ```java
    static void insertion(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }
    ```

## Divide & conquer sorts

=== "Merge sort"

    ```java
    static void mergeSort(int[] a, int[] tmp, int lo, int hi) {   // [lo, hi]
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, tmp, lo, mid);
        mergeSort(a, tmp, mid + 1, hi);
        if (a[mid] <= a[mid + 1]) return;                       // halves already in order
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];  // <= keeps it stable
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo + 1);
    }
    ```

=== "Quick sort (Lomuto, random pivot)"

    ```java
    static final Random RNG = new Random();
    static void quickSort(int[] a, int lo, int hi) {
        while (lo < hi) {                // recurse on the smaller side, loop on the larger: O(log n) stack
            int p = partition(a, lo, hi);
            if (p - lo < hi - p) { quickSort(a, lo, p - 1); lo = p + 1; }
            else                 { quickSort(a, p + 1, hi); hi = p - 1; }
        }
    }
    static int partition(int[] a, int lo, int hi) {
        swap(a, lo + RNG.nextInt(hi - lo + 1), hi);         // random pivot avoids sorted-input O(n²)
        int pivot = a[hi], i = lo;
        for (int j = lo; j < hi; j++) if (a[j] < pivot) swap(a, i++, j);
        swap(a, i, hi);
        return i;
    }
    ```

=== "Heap sort"

    ```java
    static void heapSort(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) sift(a, i, n);   // build a max-heap in O(n)
        for (int end = n - 1; end > 0; end--) {
            swap(a, 0, end);                                   // move the max to the end
            sift(a, 0, end);
        }
    }
    static void sift(int[] a, int i, int n) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, m = i;
            if (l < n && a[l] > a[m]) m = l;
            if (r < n && a[r] > a[m]) m = r;
            if (m == i) return;
            swap(a, i, m); i = m;
        }
    }
    ```

!!! tip "3-way partition (Dijkstra)"
    With many duplicates, split into `< pivot | == pivot | > pivot` (Dutch flag). This brings the all-equal case down from O(n²) to O(n).

## Non-comparison sorts

=== "Counting sort"

    ```java
    static int[] countingSort(int[] a, int maxVal) {    // values in [0, maxVal]
        int[] cnt = new int[maxVal + 1];
        for (int x : a) cnt[x]++;
        for (int i = 1; i <= maxVal; i++) cnt[i] += cnt[i - 1];  // prefix sums give positions
        int[] out = new int[a.length];
        for (int i = a.length - 1; i >= 0; i--) out[--cnt[a[i]]] = a[i];   // right-to-left keeps it stable
        return out;
    }
    ```

=== "Radix sort (LSD, base 10)"

    ```java
    static void radixSort(int[] a) {                     // non-negative ints
        int max = Arrays.stream(a).max().orElse(0);
        int[] out = new int[a.length];
        for (int exp = 1; max / exp > 0; exp *= 10) {
            int[] cnt = new int[10];
            for (int x : a) cnt[(x / exp) % 10]++;
            for (int i = 1; i < 10; i++) cnt[i] += cnt[i - 1];
            for (int i = a.length - 1; i >= 0; i--) out[--cnt[(a[i] / exp) % 10]] = a[i];
            System.arraycopy(out, 0, a, 0, a.length);
        }
    }
    ```

=== "Bucket sort"

    ```java
    static void bucketSort(float[] a) {                  // values in [0, 1)
        int n = a.length;
        List<List<Float>> buckets = new ArrayList<>();
        for (int i = 0; i < n; i++) buckets.add(new ArrayList<>());
        for (float x : a) buckets.get((int) (x * n)).add(x);
        int k = 0;
        for (var b : buckets) { Collections.sort(b); for (float x : b) a[k++] = x; }
    }
    ```

## Quickselect: k-th smallest in O(n) average

```java
static int quickSelect(int[] a, int k) {                 // k is 0-indexed
    int lo = 0, hi = a.length - 1;
    while (lo < hi) {
        int p = partition(a, lo, hi);
        if (p == k) return a[p];
        if (p < k) lo = p + 1; else hi = p - 1;
    }
    return a[lo];
}
```

## Sorting in Java: what to say in an interview

- `Arrays.sort(int[])` uses **Dual-Pivot Quicksort** (with insertion sort for tiny ranges and a heap-sort fallback in newer JDKs). It is **not stable**.
- `Arrays.sort(T[])` and `List.sort` use **TimSort**, which is **stable** and adaptive: O(n) on presorted runs.
- `Arrays.parallelSort` does a parallel merge using the ForkJoin pool.
- A comparator must be consistent. Never write `(a, b) -> a - b` (it overflows); use `Integer.compare`.

## Which sort when?

| Situation | Choice |
|---|---|
| General purpose, primitives | Quick sort (built in) |
| Need stability / objects | Merge sort, TimSort |
| Nearly sorted / tiny n | Insertion sort |
| Guaranteed O(n log n), O(1) space | Heap sort |
| Linked list | Merge sort |
| Small integer range | Counting sort |
| Data larger than RAM | External merge sort (k-way merge with a heap) |

## Problem ladder

| # | Problem | Level | Idea | Companies |
|---|---|---|---|---|
| 88 | Merge Sorted Array | <span class="e">Easy</span> | fill from the back | Meta, Microsoft |
| 912 | Sort an Array | <span class="m">Medium</span> | implement merge/heap | All |
| 75 | Sort Colors | <span class="m">Medium</span> | 3-way partition | Microsoft |
| 215 | Kth Largest Element | <span class="m">Medium</span> | quickselect | Meta, Amazon |
| 179 | Largest Number | <span class="m">Medium</span> | custom comparator | Amazon, Microsoft |
| 148 | Sort List | <span class="m">Medium</span> | merge sort on a list | Google, Meta |
| 164 | Maximum Gap | <span class="m">Medium</span> | bucket / pigeonhole | Amazon |
| 274 | H-Index | <span class="m">Medium</span> | counting | Google |
| 315 | Count of Smaller After Self | <span class="h">Hard</span> | merge sort + index | Google |
| 493 | Reverse Pairs | <span class="h">Hard</span> | merge sort counting | Google |
| — | Count inversions | <span class="m">Medium</span> | merge sort | Service-based, Amazon |
