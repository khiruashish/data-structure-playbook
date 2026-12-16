# :material-arrow-expand-horizontal: Two Pointers & Sliding Window

These patterns turn O(n²) "check every pair or subarray" brute force into **O(n)**, because each pointer only ever moves forward.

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
