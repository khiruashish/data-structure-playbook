# :material-magnify: Binary Search: Solved Interview Questions

Binary search works on any **monotonic yes/no question**, not just sorted arrays. Ask yourself: "if X works, does every bigger X also work?" If so, binary search for the boundary. The answer space can be indices, speeds, capacities or sums.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 33 | [Search in Rotated Sorted Array](#lc-33) | <span class="m">Medium</span> | Modified binary search | O(log n) | Adobe / Salesforce / Oracle |
| 875 | [Koko Eating Bananas](#lc-875) | <span class="m">Medium</span> | Binary search on the answer | O(n log max) | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 410 | [Split Array Largest Sum](#lc-410) | <span class="h">Hard</span> | Binary search on the answer + greedy check | O(n log sum) | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 162 | [Find Peak Element](#lc-162) | <span class="m">Medium</span> | Binary search on the slope | O(log n) | Google |
| 240 | [Search a 2D Matrix II](#lc-240) | <span class="m">Medium</span> | Staircase search from a corner | O(m + n) | Microsoft |
| 4 | [Median of Two Sorted Arrays](#lc-4) | <span class="h">Hard</span> | Binary search on the partition | O(log(min(m, n))) | Google |
| 315 | [Count of Smaller Numbers After Self](#lc-315) | <span class="h">Hard</span> | Merge sort counting (or Fenwick tree) | O(n log n) | Google |
| 1268 | [Search Suggestions System](#lc-1268) | <span class="m">Medium</span> | Sort + lower bound (or trie) | O(n log n · L + m log n · L) | Amazon |

## 33. Search in Rotated Sorted Array {#lc-33}

<span class="m">Medium</span> · **Pattern:** Modified binary search · **Asked at:** Adobe / Salesforce / Oracle

**Problem.** Search for a target in a sorted array that has been rotated at an unknown pivot. Values are distinct. Do it in O(log n).

**Brute force.** Linear scan: O(n). Or find the pivot with one binary search, then search the right half with another: O(log n), but two passes.

**Key insight.** At any `mid`, at least one half (`[lo, mid]` or `[mid, hi]`) is sorted, and comparing `a[lo]` with `a[mid]` tells you which. Check whether the target is inside the sorted half's range; if not, it must be in the other half.

**Approach.**

1. If `a[mid] == target`, return mid.
2. If `a[lo] ≤ a[mid]` the left half is sorted: go left if `a[lo] ≤ target < a[mid]`, else go right.
3. Otherwise the right half is sorted: go right if `a[mid] < target ≤ a[hi]`, else go left.

```java
--8<-- "java/solutions/BinarySearch.java:searchRotated"
```

**Complexity.** Time **O(log n)** · Space **O(1)**

**Edge cases & follow-ups.**

- `≤` in `a[lo] ≤ a[mid]` handles the two-element case `[3,1]`.
- With duplicates (LC 81), `a[lo] == a[mid] == a[hi]` gives no information: shrink both ends, worst case O(n).
- Related: LC 153 (find the minimum).

## 875. Koko Eating Bananas {#lc-875}

<span class="m">Medium</span> · **Pattern:** Binary search on the answer · **Asked at:** Google, Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Koko eats at most k bananas per hour, from one pile per hour. Find the minimum k that finishes all piles within h hours.

**Brute force.** Try k = 1, 2, 3, … : O(max · n).

**Key insight.** Hours needed only **decrease** as k grows (monotonic). So binary search k in `[1, max pile]` for the first k with `hours(k) ≤ h`.

**Approach.**

1. `lo = 1`, `hi = max(piles)`.
2. `hours(k) = Σ ceil(p / k)`, computed as `(p + k - 1) / k`.
3. If it's feasible, `hi = k`; otherwise `lo = k + 1`. Return `lo`.

```java
--8<-- "java/solutions/BinarySearch.java:minEatingSpeed"
```

**Complexity.** Time **O(n log max)** · Space **O(1)**

**Edge cases & follow-ups.**

- Sum the hours in a `long`: many piles of 10⁹ can overflow an int.
- The same template solves LC 1011 (ship capacity), 410 (below), 1482, and aggressive cows / book allocation (service companies).

## 410. Split Array Largest Sum {#lc-410}

<span class="h">Hard</span> · **Pattern:** Binary search on the answer + greedy check · **Asked at:** Google, Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Split the array into k non-empty contiguous parts so that the largest part's sum is as small as possible.

**Brute force.** Try every split: exponential. DP `dp[i][k]` runs in O(k·n²).

**Key insight.** Flip the question: "can we split it so that no part exceeds `cap`?" Greedy answers that in O(n): fill each part until the next number won't fit. Feasibility is monotonic in `cap`, so binary search `cap` in `[max, sum]`.

**Approach.**

1. `lo = max(nums)` (a part must hold the biggest element) and `hi = sum`.
2. Count the greedy pieces needed for `mid`.
3. If `pieces ≤ k`, `hi = mid`; otherwise `lo = mid + 1`.

```java
--8<-- "java/solutions/BinarySearch.java:splitArray"
```

**Complexity.** Time **O(n log sum)** · Space **O(1)**

**Edge cases & follow-ups.**

- Why is `pieces ≤ k` (not `== k`) enough? Any part can be split further without raising the maximum.
- This is the same problem as **Book Allocation** and **Painter's Partition**, which service-based companies favour.

## 162. Find Peak Element {#lc-162}

<span class="m">Medium</span> · **Pattern:** Binary search on the slope · **Asked at:** Google

**Problem.** Return the index of any element that's larger than both neighbours. The array's ends count as -∞.

**Brute force.** A linear scan for the first `a[i] > a[i+1]`: O(n).

**Key insight.** If `a[mid] < a[mid+1]`, you're on an upward slope. Since the array drops to -∞ at the right end, a peak must exist to the right. Otherwise one exists at mid or to its left.

**Approach.**

1. `lo = 0`, `hi = n - 1`.
2. If `a[mid] < a[mid + 1]`, set `lo = mid + 1`; otherwise `hi = mid`.
3. Return `lo`.

```java
--8<-- "java/solutions/BinarySearch.java:findPeakElement"
```

**Complexity.** Time **O(log n)** · Space **O(1)**

**Edge cases & follow-ups.**

- This shows binary search doesn't need sorted data, only a rule that tells you which half to keep.
- 2-D version (LC 1901): binary search the columns, using each column's maximum.

## 240. Search a 2D Matrix II {#lc-240}

<span class="m">Medium</span> · **Pattern:** Staircase search from a corner · **Asked at:** Microsoft

**Problem.** Search a matrix whose rows and columns are both sorted.

**Brute force.** Binary search each row: O(m log n).

**Key insight.** Start at the **top-right** corner. If it's too big, the whole column below is too big, so move left. If it's too small, the whole row to the left is too small, so move down. Each step eliminates a row or a column.

**Approach.**

1. `r = 0`, `c = n - 1`.
2. Equal → true. Bigger → `c--`. Smaller → `r++`.

```java
--8<-- "java/solutions/BinarySearch.java:searchMatrix"
```

**Complexity.** Time **O(m + n)** · Space **O(1)**

**Edge cases & follow-ups.**

- The bottom-left corner works too. The top-left and bottom-right corners don't, because both moves from them go the same direction.
- LC 74 (each row starts after the previous one ends) is a single binary search over m·n cells.

## 4. Median of Two Sorted Arrays {#lc-4}

<span class="h">Hard</span> · **Pattern:** Binary search on the partition · **Asked at:** Google

**Problem.** Find the median of two sorted arrays in O(log(m + n)).

**Brute force.** Merge them, then take the middle: O(m + n). That's a good first answer.

**Key insight.** Split both arrays so that the left parts together hold half the elements. Choosing `i` elements from the shorter array fixes `j = half - i` from the other. The split is correct when `aLeft ≤ bRight` and `bLeft ≤ aRight`. Binary search on `i`.

**Approach.**

1. Make `a` the shorter array; `half = (m + n + 1) / 2`.
2. For each `i`, compare the four boundary values (use ±∞ past the ends).
3. If it's valid, the median is `max(lefts)` (odd total) or the average of `max(lefts)` and `min(rights)` (even total). If `aLeft > bRight`, move left; otherwise move right.

```java
--8<-- "java/solutions/BinarySearch.java:findMedianSortedArrays"
```

**Complexity.** Time **O(log(min(m, n)))** · Space **O(1)**

**Edge cases & follow-ups.**

- Searching the **shorter** array keeps j in range.
- Empty arrays are handled by the ±∞ sentinels.
- A frequent Google 'hard'. Practise drawing the partition picture.

## 315. Count of Smaller Numbers After Self {#lc-315}

<span class="h">Hard</span> · **Pattern:** Merge sort counting (or Fenwick tree) · **Asked at:** Google

**Problem.** For each element, count how many elements to its right are smaller.

**Brute force.** For each i, scan everything to its right: O(n²).

**Key insight.** Merge sort compares left-half elements with right-half ones, which is exactly "to the right". When a left element is placed during the merge, every right-half element placed before it is **smaller** and was to its right. Sort **indices** so the counts land on the original positions.

**Approach.**

1. Sort an index array with merge sort, comparing by `nums[idx]`.
2. In the merge, when the left element is placed (ties go left first), add `j - (mid + 1)`: the number of right-half elements already placed.
3. Copy the merged indices back.

```java
--8<-- "java/solutions/BinarySearch.java:countSmaller"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Placing the left element first on ties keeps equal values from counting as smaller: `[-1,-1]` → `[0,0]`.
- Alternative: compress the values to ranks, then scan right to left with a Fenwick tree: `count = query(rank-1)`, then `add(rank)`.
- The same merge-sort trick counts inversions (the total over all elements).

## 1268. Search Suggestions System {#lc-1268}

<span class="m">Medium</span> · **Pattern:** Sort + lower bound (or trie) · **Asked at:** Amazon

**Problem.** After each typed character, suggest up to 3 products (in alphabetical order) that start with the prefix so far.

**Brute force.** Filter all the products for every prefix: O(m · n · L).

**Key insight.** Once the products are **sorted**, all the words with a given prefix form a contiguous block that starts at `lowerBound(prefix)`. The prefix only grows, so each binary search can start where the last one ended.

**Approach.**

1. Sort the products.
2. For each new char: `from = lowerBound(products, prefix, from)`.
3. Take up to 3 words from `from` onward that still start with the prefix.

```java
--8<-- "java/solutions/BinarySearch.java:suggestedProducts"
```

**Complexity.** Time **O(n log n · L + m log n · L)** · Space **O(1) extra**

**Edge cases & follow-ups.**

- No matches → empty lists for the rest of the word (the test with `tatiana`).
- The trie answer (store the top 3 at every node) is the follow-up when products change, and leads into LC 642.
- Mention that sorting compares strings, so each comparison costs O(L).

## Run every solution on this page

All of these are methods in [`java/solutions/BinarySearch.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/BinarySearch.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/BinarySearch.java
```

```text
--8<-- "java/output/solutions/BinarySearch.txt"
```
