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

## Run every solution on this page

All of these are methods in [`java/solutions/BinarySearch.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/BinarySearch.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/BinarySearch.java
```

```text
--8<-- "java/output/solutions/BinarySearch.txt"
```
