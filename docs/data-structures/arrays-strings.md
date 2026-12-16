# :material-view-array: Arrays & Strings

## Intuition

An array is a row of numbered lockers: you can jump straight to locker `i` because its address is `base + i × size`. That **contiguous memory** gives O(1) access and excellent CPU-cache behaviour, but inserting in the middle means shifting everything after it.

| Operation | Array | ArrayList | Notes |
|---|---|---|---|
| Access `a[i]` | O(1) | O(1) | address arithmetic |
| Search (unsorted) | O(n) | O(n) | |
| Search (sorted) | O(log n) | O(log n) | binary search |
| Insert / delete at end | — | O(1) amortized | |
| Insert / delete in the middle | O(n) | O(n) | shifting |

**Strings in Java** are immutable. `charAt` is O(1), `substring` is O(k) (it copies), and `+` inside a loop is O(n²), so use `StringBuilder`.

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="kadane,dutchflag,prefixsum"></div>
<!-- dsp:viz:end -->

## Core techniques

### 1. Prefix sum: O(1) range sums

```java
long[] pre = new long[n + 1];
for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
long rangeSum = pre[r + 1] - pre[l];       // sum of a[l..r]
```

### 2. Difference array: O(1) range updates

```java
int[] diff = new int[n + 1];
diff[l] += v; diff[r + 1] -= v;            // add v to a[l..r]
for (int i = 1; i < n; i++) diff[i] += diff[i - 1];   // rebuild
```

### 3. Kadane's algorithm: maximum subarray, O(n)

```java
static int maxSubArray(int[] a) {
    int best = a[0], cur = a[0];
    for (int i = 1; i < a.length; i++) {
        cur = Math.max(a[i], cur + a[i]);   // extend the run or restart it
        best = Math.max(best, cur);
    }
    return best;
}
```

### 4. Dutch National Flag: sort 0s, 1s and 2s in one pass

```java
static void sortColors(int[] a) {
    int lo = 0, mid = 0, hi = a.length - 1;
    while (mid <= hi) {
        switch (a[mid]) {
            case 0 -> swap(a, lo++, mid++);
            case 1 -> mid++;
            default -> swap(a, mid, hi--);
        }
    }
}
static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }
```

### 5. Product of Array Except Self: O(n), no division

```java
static int[] productExceptSelf(int[] a) {
    int n = a.length; int[] res = new int[n];
    res[0] = 1;
    for (int i = 1; i < n; i++) res[i] = res[i - 1] * a[i - 1];   // left products
    int right = 1;
    for (int i = n - 1; i >= 0; i--) { res[i] *= right; right *= a[i]; }
    return res;
}
```

### 6. Matrix: spiral, rotate, search

```java
// Rotate an n×n matrix 90° clockwise in place = transpose + reverse each row
static void rotate(int[][] m) {
    int n = m.length;
    for (int i = 0; i < n; i++)
        for (int j = i + 1; j < n; j++) { int t = m[i][j]; m[i][j] = m[j][i]; m[j][i] = t; }
    for (int[] row : m)
        for (int l = 0, r = n - 1; l < r; l++, r--) { int t = row[l]; row[l] = row[r]; row[r] = t; }
}
```

### 7. Boyer-Moore majority vote: O(n) time, O(1) space

```java
static int majority(int[] a) {
    int cand = 0, count = 0;
    for (int x : a) {
        if (count == 0) cand = x;
        count += (x == cand) ? 1 : -1;
    }
    return cand;
}
```

### 8. String essentials

```java
// Anagram check: O(n) with a counting array
static boolean isAnagram(String s, String t) {
    if (s.length() != t.length()) return false;
    int[] cnt = new int[26];
    for (int i = 0; i < s.length(); i++) { cnt[s.charAt(i) - 'a']++; cnt[t.charAt(i) - 'a']--; }
    for (int c : cnt) if (c != 0) return false;
    return true;
}

// Longest palindromic substring, expand around center: O(n²) time, O(1) space
static String longestPalindrome(String s) {
    int start = 0, len = 0;
    for (int c = 0; c < s.length(); c++) {
        for (int k = 0; k < 2; k++) {                 // odd and even centers
            int l = c, r = c + k;
            while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
            if (r - l - 1 > len) { len = r - l - 1; start = l + 1; }
        }
    }
    return s.substring(start, start + len);
}
```

## Edge cases checklist

- Empty array or `null` input; single element.
- All negatives (Kadane must not return 0).
- Integer overflow in sums: use `long`.
- Unicode: `charAt` returns UTF-16 units. Use `codePoints()` when emojis are possible.

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 1 | Two Sum | <span class="e">Easy</span> | hash map | Amazon, Google, all |
| 121 | Best Time to Buy and Sell Stock | <span class="e">Easy</span> | running min | Amazon, Meta |
| 217 | Contains Duplicate | <span class="e">Easy</span> | hash set | Apple |
| 242 | Valid Anagram | <span class="e">Easy</span> | counting | Microsoft |
| 53 | Maximum Subarray | <span class="m">Medium</span> | Kadane | Amazon, Microsoft |
| 238 | Product of Array Except Self | <span class="m">Medium</span> | prefix/suffix | Amazon, Meta |
| 75 | Sort Colors | <span class="m">Medium</span> | Dutch flag | Microsoft |
| 54 | Spiral Matrix | <span class="m">Medium</span> | boundaries | Microsoft, Amazon |
| 48 | Rotate Image | <span class="m">Medium</span> | transpose | Amazon, Apple |
| 49 | Group Anagrams | <span class="m">Medium</span> | sorted key | Amazon |
| 5 | Longest Palindromic Substring | <span class="m">Medium</span> | expand | Amazon, Microsoft |
| 56 | Merge Intervals | <span class="m">Medium</span> | sort | Google, Meta |
| 41 | First Missing Positive | <span class="h">Hard</span> | index as hash | Amazon, Google |
| 42 | Trapping Rain Water | <span class="h">Hard</span> | two pointers | Amazon, Google, Goldman |
| 4 | Median of Two Sorted Arrays | <span class="h">Hard</span> | binary search | Google, Amazon |

??? question "Interview follow-ups"
    - *Trapping Rain Water in 2D?* → min-heap BFS from the border (LC 407).
    - *Kadane on a circular array?* → `max(maxSub, total − minSub)` (LC 918), handling the all-negative case.
    - *Product except self with zeros?* The prefix/suffix approach handles it with no special case.
