# :material-magnify: Searching & Binary Search

| Algorithm | Requirement | Time | Space |
|---|---|---|---|
| Linear search | none | O(n) | O(1) |
| Binary search | sorted / monotonic predicate | O(log n) | O(1) |
| Ternary search | unimodal function | O(log n) | O(1) |
| Exponential search | sorted, unbounded size | O(log i) | O(1) |
| Interpolation search | uniformly distributed sorted data | O(log log n) avg, O(n) worst | O(1) |
| Hash lookup | hashable keys | O(1) avg | O(n) |
| BFS / DFS | graph | O(V + E) | O(V) |

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="binary,linear,lowerbound,exponential,interpolation,rotated,peak"></div>

<div class="algo-viz" data-algos="koko"></div>
<!-- dsp:viz:end -->

## Binary search: the one template to rule them all

Think of binary search as **"find the first index where a monotonic predicate becomes true"**:

```
predicate:  F F F F T T T T
                    ^ answer (lo)
```

```java
// Returns the smallest i in [lo, hi] with ok(i) == true, or hi + 1 if there is none
static int firstTrue(int lo, int hi, IntPredicate ok) {
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (ok.test(mid)) hi = mid - 1;   // mid could be the answer; look further left
        else lo = mid + 1;
    }
    return lo;
}
```

| Want | Predicate |
|---|---|
| lower_bound (first ≥ x) | `a[i] >= x` |
| upper_bound (first > x) | `a[i] > x` |
| first occurrence of x | lower_bound, then check `a[i] == x` |
| last occurrence of x | upper_bound − 1 |
| count of x | upper_bound − lower_bound |
| insert position | lower_bound |

!!! bug "The three binary-search bugs"
    1. `(lo + hi) / 2` **overflows**; use `lo + (hi - lo) / 2` or `(lo + hi) >>> 1`.
    2. An **infinite loop** when `lo = mid` is paired with `mid = (lo+hi)/2`; use the upper mid or the template above.
    3. **Off-by-one** errors from mixing `[lo, hi]` and `[lo, hi)` styles; pick one and stick to it.

## Variants

### Rotated sorted array

```java
static int searchRotated(int[] a, int target) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {
        int mid = (lo + hi) >>> 1;
        if (a[mid] == target) return mid;
        if (a[lo] <= a[mid]) {                                // left half is sorted
            if (a[lo] <= target && target < a[mid]) hi = mid - 1; else lo = mid + 1;
        } else {                                              // right half is sorted
            if (a[mid] < target && target <= a[hi]) lo = mid + 1; else hi = mid - 1;
        }
    }
    return -1;
}
```

### Peak element (binary search on the slope)

```java
static int findPeak(int[] a) {
    int lo = 0, hi = a.length - 1;
    while (lo < hi) {
        int mid = (lo + hi) >>> 1;
        if (a[mid] < a[mid + 1]) lo = mid + 1; else hi = mid;
    }
    return lo;
}
```

### 2D matrix (rows and columns sorted): staircase search, O(m + n)

```java
static boolean searchMatrix(int[][] m, int t) {
    int r = 0, c = m[0].length - 1;
    while (r < m.length && c >= 0) {
        if (m[r][c] == t) return true;
        if (m[r][c] > t) c--; else r++;
    }
    return false;
}
```

## Binary search on the answer :material-star:

When the problem asks for a **"minimum maximum"** or **"maximum minimum"** and feasibility is monotonic, binary search over the *answer space*.

```java
// Koko Eating Bananas (LC 875): the minimum speed that finishes within h hours
static int minEatingSpeed(int[] piles, int h) {
    int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
    while (lo < hi) {
        int k = (lo + hi) >>> 1;
        long hours = 0;
        for (int p : piles) hours += (p + k - 1) / k;      // ceil(p / k)
        if (hours <= h) hi = k; else lo = k + 1;
    }
    return lo;
}
```

The same template solves: Split Array Largest Sum (410), Capacity to Ship Packages (1011), Minimum Days to Make Bouquets (1482), Aggressive Cows, Book Allocation (a favourite of service-based companies), and Magnetic Force Between Balls (1552).

### Median of two sorted arrays: O(log min(m, n))

```java
static double findMedianSortedArrays(int[] A, int[] B) {
    if (A.length > B.length) return findMedianSortedArrays(B, A);
    int m = A.length, n = B.length, half = (m + n + 1) / 2;
    int lo = 0, hi = m;
    while (lo <= hi) {
        int i = (lo + hi) >>> 1, j = half - i;               // i taken from A, j from B
        int aL = i == 0 ? Integer.MIN_VALUE : A[i - 1], aR = i == m ? Integer.MAX_VALUE : A[i];
        int bL = j == 0 ? Integer.MIN_VALUE : B[j - 1], bR = j == n ? Integer.MAX_VALUE : B[j];
        if (aL <= bR && bL <= aR) {
            return ((m + n) % 2 == 1) ? Math.max(aL, bL)
                    : (Math.max(aL, bL) + (double) Math.min(aR, bR)) / 2;
        }
        if (aL > bR) hi = i - 1; else lo = i + 1;
    }
    throw new IllegalArgumentException();
}
```

<!-- dsp:pc:start -->
## :material-scale-balance: Pros, cons & when to use

<div class="pc-grid">
<div class="pc-card"><h4>Linear search <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Works on any data, sorted or not; no preprocessing.</p><p class="pc-con"><b>Cons:</b> Slow for large n.</p><p class="pc-use"><b>Use when:</b> Small or unsorted data, a single lookup, linked lists.</p></div>
<div class="pc-card"><h4>Binary search <small>O(log n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Extremely fast; the template generalises to any monotonic predicate.</p><p class="pc-con"><b>Cons:</b> Needs sorted, random-access data; off-by-one bugs are easy to make.</p><p class="pc-use"><b>Use when:</b> Sorted arrays, and &quot;search on the answer&quot; problems.</p></div>
<div class="pc-card"><h4>Lower / upper bound <small>O(log n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Finds the first/last position, counts duplicates, gives insertion points.</p><p class="pc-con"><b>Cons:</b> Same preconditions as binary search.</p><p class="pc-use"><b>Use when:</b> Ranges of equal keys, insert position, counting occurrences.</p></div>
<div class="pc-card"><h4>Exponential search <small>O(log i) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Works on unbounded or streaming sorted data; fast when the target is near the front.</p><p class="pc-con"><b>Cons:</b> Slightly more steps than plain binary search when the size is known.</p><p class="pc-use"><b>Use when:</b> Infinite or unknown-length sorted sequences.</p></div>
<div class="pc-card"><h4>Interpolation search <small>O(log log n) avg · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Beats binary search on uniformly distributed keys.</p><p class="pc-con"><b>Cons:</b> O(n) worst case on skewed data; numeric keys only.</p><p class="pc-use"><b>Use when:</b> Large, uniformly distributed numeric keys (phone books, IDs).</p></div>
<div class="pc-card"><h4>Search in rotated array <small>O(log n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Still logarithmic: one half is always sorted.</p><p class="pc-con"><b>Cons:</b> Duplicates push the worst case to O(n).</p><p class="pc-use"><b>Use when:</b> Rotated sorted arrays, circular buffers.</p></div>
<div class="pc-card"><h4>Peak finding <small>O(log n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Finds a local peak without sorting.</p><p class="pc-con"><b>Cons:</b> Returns any peak, not the global maximum.</p><p class="pc-use"><b>Use when:</b> Bitonic/mountain arrays, local optima.</p></div>
<div class="pc-card"><h4>Binary search on the answer <small>O(n log range)</small></h4><p class="pc-pro"><b>Pros:</b> Turns optimisation into a yes/no check.</p><p class="pc-con"><b>Cons:</b> Needs a monotonic feasibility check.</p><p class="pc-use"><b>Use when:</b> Koko bananas, ship capacity, split array, minimise the maximum.</p></div>
</div>
<!-- dsp:pc:end -->

<!-- dsp:java:start -->
## :material-language-java: Complete runnable Java program

Every algorithm on this page is a separate `static` method in **[`java/SearchingAlgorithms.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/SearchingAlgorithms.java)**. `main` calls each one with a sample input and prints the input and the result. It's one file with no dependencies, so it runs directly (Java 21 or newer):

```bash
java SearchingAlgorithms.java
```

??? example "SearchingAlgorithms.java: full source (click to expand)"

    ```java
    --8<-- "java/SearchingAlgorithms.java"
    ```

**Output** (captured from a real run):

```text
--8<-- "java/output/SearchingAlgorithms.txt"
```
<!-- dsp:java:end -->

## Problem ladder

| # | Problem | Level | Variant | Companies |
|---|---|---|---|---|
| 704 | Binary Search | <span class="e">Easy</span> | classic | All |
| 35 | Search Insert Position | <span class="e">Easy</span> | lower_bound | Amazon |
| 278 | First Bad Version | <span class="e">Easy</span> | first true | Meta |
| 69 | Sqrt(x) | <span class="e">Easy</span> | answer space | Amazon, Microsoft |
| 34 | First and Last Position | <span class="m">Medium</span> | lower/upper bound | Meta, LinkedIn |
| 33 | Search in Rotated Sorted Array | <span class="m">Medium</span> | rotated | Amazon, Microsoft, Meta |
| 153 | Find Minimum in Rotated Array | <span class="m">Medium</span> | rotated | Amazon |
| 162 | Find Peak Element | <span class="m">Medium</span> | slope | Google, Meta |
| 74 / 240 | Search a 2D Matrix I/II | <span class="m">Medium</span> | flatten / staircase | Amazon, Microsoft |
| 875 | Koko Eating Bananas | <span class="m">Medium</span> | on answer | Google, Amazon |
| 1011 | Capacity to Ship Packages | <span class="m">Medium</span> | on answer | Amazon |
| 981 | Time Based Key-Value Store | <span class="m">Medium</span> | floor search | Google |
| 410 | Split Array Largest Sum | <span class="h">Hard</span> | on answer | Google, Amazon |
| 4 | Median of Two Sorted Arrays | <span class="h">Hard</span> | partition | Google, Amazon, Microsoft |
| 1095 | Find in Mountain Array | <span class="h">Hard</span> | peak + 2 searches | Google |
