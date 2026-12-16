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
