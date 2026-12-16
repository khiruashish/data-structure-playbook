# :material-arrow-expand-horizontal: Two Pointers & Sliding Window

These patterns turn O(n²) "check every pair or subarray" brute force into **O(n)**, because each pointer only ever moves forward.

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="twosum,container,trap"></div>

<div class="algo-viz" data-algos="windowsum,longestunique,slidingmax"></div>
<!-- dsp:viz:end -->

## Two pointers

| Variant | Pointers | Typical problems |
|---|---|---|
| Opposite ends | `l = 0, r = n−1`, move inward | pair sum in a sorted array, container with most water, palindrome check |
| Same direction (fast/slow) | `slow` writes, `fast` reads | remove duplicates, move zeroes, linked-list cycle |
| Two sequences | `i` on A, `j` on B | merge, is-subsequence, intersection |

```java
// Two Sum II on a sorted array: O(n)
static int[] twoSumSorted(int[] a, int target) {
    int l = 0, r = a.length - 1;
    while (l < r) {
        int s = a[l] + a[r];
        if (s == target) return new int[]{l, r};
        if (s < target) l++; else r--;
    }
    return new int[0];
}

// 3Sum (LC 15): sort, then fix one element and run two pointers. O(n²)
static List<List<Integer>> threeSum(int[] a) {
    Arrays.sort(a);
    List<List<Integer>> res = new ArrayList<>();
    for (int i = 0; i < a.length - 2; i++) {
        if (i > 0 && a[i] == a[i - 1]) continue;              // skip duplicate anchors
        int l = i + 1, r = a.length - 1;
        while (l < r) {
            int s = a[i] + a[l] + a[r];
            if (s < 0) l++;
            else if (s > 0) r--;
            else {
                res.add(List.of(a[i], a[l], a[r]));
                while (l < r && a[l] == a[l + 1]) l++;
                while (l < r && a[r] == a[r - 1]) r--;
                l++; r--;
            }
        }
    }
    return res;
}

// Container With Most Water: move the shorter wall
static int maxArea(int[] h) {
    int l = 0, r = h.length - 1, best = 0;
    while (l < r) {
        best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
        if (h[l] < h[r]) l++; else r--;
    }
    return best;
}

// Trapping Rain Water: O(n) time, O(1) space
static int trap(int[] h) {
    int l = 0, r = h.length - 1, lMax = 0, rMax = 0, water = 0;
    while (l < r) {
        if (h[l] < h[r]) { lMax = Math.max(lMax, h[l]); water += lMax - h[l++]; }
        else             { rMax = Math.max(rMax, h[r]); water += rMax - h[r--]; }
    }
    return water;
}
```

## Sliding window

### Fixed size k

```java
static double maxAverage(int[] a, int k) {
    long sum = 0;
    for (int i = 0; i < k; i++) sum += a[i];
    long best = sum;
    for (int i = k; i < a.length; i++) { sum += a[i] - a[i - k]; best = Math.max(best, sum); }
    return (double) best / k;
}
```

### Variable size: the universal template

```java
int l = 0, best = 0;
for (int r = 0; r < n; r++) {
    add(a[r]);                         // 1. expand
    while (windowInvalid()) {          // 2. shrink until the window is valid again
        remove(a[l++]);
    }
    best = Math.max(best, r - l + 1);  // 3. record the answer
}
```

```java
// Longest Substring Without Repeating Characters (LC 3)
static int lengthOfLongestSubstring(String s) {
    int[] last = new int[128];                 // last index + 1 of each char
    int best = 0;
    for (int l = 0, r = 0; r < s.length(); r++) {
        l = Math.max(l, last[s.charAt(r)]);    // jump l past the previous occurrence
        last[s.charAt(r)] = r + 1;
        best = Math.max(best, r - l + 1);
    }
    return best;
}

// Minimum Window Substring (LC 76, Hard)
static String minWindow(String s, String t) {
    int[] need = new int[128];
    for (char c : t.toCharArray()) need[c]++;
    int missing = t.length(), start = 0, len = Integer.MAX_VALUE;
    for (int l = 0, r = 0; r < s.length(); r++) {
        if (need[s.charAt(r)]-- > 0) missing--;
        while (missing == 0) {                              // valid: try to shrink
            if (r - l + 1 < len) { len = r - l + 1; start = l; }
            if (++need[s.charAt(l++)] > 0) missing++;
        }
    }
    return len == Integer.MAX_VALUE ? "" : s.substring(start, start + len);
}
```

!!! tip "The 'exactly K' trick"
    `exactly(K) = atMost(K) − atMost(K − 1)`. This solves *Subarrays with K Different Integers* (992) and *Count Number of Nice Subarrays* (1248).

!!! warning "When a sliding window does NOT work"
    With **negative numbers**, the window sum isn't monotonic, so shrinking breaks. Use **prefix sum + hash map** (Subarray Sum = K) or a **monotonic deque on prefix sums** (Shortest Subarray with Sum ≥ K, LC 862).

<!-- dsp:pc:start -->
## :material-scale-balance: Pros, cons & when to use

<div class="pc-grid">
<div class="pc-card"><h4>Opposite-end two pointers <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Linear time with no extra memory.</p><p class="pc-con"><b>Cons:</b> Usually needs sorted input (sorting costs O(n log n)).</p><p class="pc-use"><b>Use when:</b> Pair sums, palindromes, container with most water, 3Sum.</p></div>
<div class="pc-card"><h4>Fast &amp; slow pointers <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> In-place compaction; cycle detection with no extra memory.</p><p class="pc-con"><b>Cons:</b> Easy to get the pointer moves wrong.</p><p class="pc-use"><b>Use when:</b> Remove duplicates, move zeros, linked-list cycles and middles.</p></div>
<div class="pc-card"><h4>Trapping rain water (two pointers) <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Avoids the two prefix-max arrays.</p><p class="pc-con"><b>Cons:</b> Harder to explain than the prefix-max version.</p><p class="pc-use"><b>Use when:</b> When O(1) space is asked for.</p></div>
<div class="pc-card"><h4>Fixed-size sliding window <small>O(n) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Every window updated in O(1) instead of O(k).</p><p class="pc-con"><b>Cons:</b> The window size must be known.</p><p class="pc-use"><b>Use when:</b> Max/avg of every k-length subarray, anagrams of length k.</p></div>
<div class="pc-card"><h4>Variable sliding window <small>O(n) · O(k)</small></h4><p class="pc-pro"><b>Pros:</b> Each element enters and leaves once, so it&#x27;s linear.</p><p class="pc-con"><b>Cons:</b> Only works when the condition is monotonic (no negative numbers for sums).</p><p class="pc-use"><b>Use when:</b> Longest/shortest substring with a constraint, min window substring.</p></div>
<div class="pc-card"><h4>Monotonic deque window <small>O(n) · O(k)</small></h4><p class="pc-pro"><b>Pros:</b> Max/min of every window in amortised O(1).</p><p class="pc-con"><b>Cons:</b> More complex; stores indices.</p><p class="pc-use"><b>Use when:</b> Sliding window maximum, shortest subarray with sum ≥ K.</p></div>
</div>
<!-- dsp:pc:end -->

<!-- dsp:java:start -->
## :material-language-java: Complete runnable Java program

Every algorithm on this page is a separate `static` method in **[`java/TwoPointersSlidingWindow.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/TwoPointersSlidingWindow.java)**. `main` calls each one with a sample input and prints the input and the result. It's one file with no dependencies, so it runs directly (Java 21 or newer):

```bash
java TwoPointersSlidingWindow.java
```

??? example "TwoPointersSlidingWindow.java: full source (click to expand)"

    ```java
    --8<-- "java/TwoPointersSlidingWindow.java"
    ```

**Output** (captured from a real run):

```text
--8<-- "java/output/TwoPointersSlidingWindow.txt"
```
<!-- dsp:java:end -->

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 125 | Valid Palindrome | <span class="e">Easy</span> | opposite ends | Meta, Microsoft |
| 283 | Move Zeroes | <span class="e">Easy</span> | read/write | Meta |
| 26 | Remove Duplicates from Sorted Array | <span class="e">Easy</span> | read/write | Service-based |
| 167 | Two Sum II | <span class="m">Medium</span> | opposite ends | Amazon |
| 15 | 3Sum | <span class="m">Medium</span> | sort + 2 ptr | Meta, Amazon, Microsoft |
| 11 | Container With Most Water | <span class="m">Medium</span> | shorter wall | Amazon, Google |
| 3 | Longest Substring Without Repeating | <span class="m">Medium</span> | window | Amazon, Microsoft, Google |
| 424 | Longest Repeating Character Replacement | <span class="m">Medium</span> | window + maxFreq | Google |
| 567 | Permutation in String | <span class="m">Medium</span> | fixed window counts | Microsoft |
| 438 | Find All Anagrams | <span class="m">Medium</span> | fixed window | Amazon |
| 209 | Minimum Size Subarray Sum | <span class="m">Medium</span> | shrink window | Meta |
| 1004 | Max Consecutive Ones III | <span class="m">Medium</span> | ≤ k zeros | Meta |
| 76 | Minimum Window Substring | <span class="h">Hard</span> | need/missing | Meta, Amazon, Google |
| 42 | Trapping Rain Water | <span class="h">Hard</span> | two maxes | Amazon, Google, Goldman |
| 239 | Sliding Window Maximum | <span class="h">Hard</span> | monotonic deque | Amazon, Google |
| 992 | Subarrays with K Different Integers | <span class="h">Hard</span> | atMost trick | Amazon |
