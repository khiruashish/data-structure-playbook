# :material-arrow-expand-horizontal: Two Pointers & Sliding Window: Solved Interview Questions

Two pointers drop a dimension: an O(n²) pair search becomes O(n) when sorted order (or a monotonic rule) tells you which pointer to move. A sliding window does the same for **contiguous** ranges: grow the right edge, and shrink the left edge only when a constraint breaks.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 15 | [3Sum](#lc-15) | <span class="m">Medium</span> | Sort + two pointers | O(n²) | Amazon, Meta |
| 42 | [Trapping Rain Water](#lc-42) | <span class="h">Hard</span> | Two pointers (or prefix maxima) | O(n) | Amazon, Apple, Flipkart / Walmart / PhonePe / Swiggy (India), Goldman Sachs / Morgan Stanley / JPMorgan |
| 3 | [Longest Substring Without Repeating Characters](#lc-3) | <span class="m">Medium</span> | Variable sliding window | O(n) | Amazon, Goldman Sachs / Morgan Stanley / JPMorgan |
| 76 | [Minimum Window Substring](#lc-76) | <span class="h">Hard</span> | Variable sliding window with counts | O(|s| + |t|) | Amazon, Meta |
| 11 | [Container With Most Water](#lc-11) | <span class="m">Medium</span> | Two pointers (move the shorter wall) | O(n) | Amazon |
| 680 | [Valid Palindrome II](#lc-680) | <span class="e">Easy</span> | Two pointers with one skip | O(n) | Meta |
| 239 | [Sliding Window Maximum](#lc-239) | <span class="h">Hard</span> | Monotonic deque | O(n) | Flipkart / Walmart / PhonePe / Swiggy (India) |

## 15. 3Sum {#lc-15}

<span class="m">Medium</span> · **Pattern:** Sort + two pointers · **Asked at:** Amazon, Meta

**Problem.** Find all unique triplets that sum to 0.

**Brute force.** Three nested loops plus a set to remove duplicates: O(n³).

**Key insight.** Sort the array. Fix `a[i]`, then the remaining pair search is LC 167 (two pointers on a sorted array). Sorting also makes duplicates adjacent, so they're easy to skip.

**Approach.**

1. Sort.
2. For each `i` (skip it if it equals `a[i-1]`): set `l = i+1`, `r = n-1`.
3. Sum too small, move `l` right. Too big, move `r` left. On a match, record it, skip equal neighbours on both sides, then move both.

```java
--8<-- "java/solutions/TwoPointersWindow.java:threeSum"
```

**Complexity.** Time **O(n²)** · Space **O(1) extra (the sort aside)**

**Edge cases & follow-ups.**

- Early exit: once `a[i] > 0` no triplet can sum to 0.
- All zeros `[0,0,0,0]` must give exactly one triplet.
- Follow-ups: 3Sum Closest (LC 16), 4Sum (LC 18: add one more loop).

## 42. Trapping Rain Water {#lc-42}

<span class="h">Hard</span> · **Pattern:** Two pointers (or prefix maxima) · **Asked at:** Amazon, Apple, Flipkart / Walmart / PhonePe / Swiggy (India), Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Given bar heights, how much rain water is trapped?

**Brute force.** For each bar scan left and right for the maxima: O(n²). Precomputing `leftMax[]` and `rightMax[]` makes it O(n) time and O(n) space.

**Key insight.** Water above bar i = `min(maxLeft, maxRight) - h[i]`. If `h[l] < h[r]`, the right side is guaranteed to be at least `h[r]`, so the water at `l` depends **only** on `leftMax`. Settle that side and move it inward.

**Approach.**

1. Keep `l`, `r`, `leftMax` and `rightMax`.
2. If `h[l] < h[r]`: update `leftMax`, add `leftMax - h[l]`, move `l` right.
3. Otherwise do the mirror image on the right side.

```java
--8<-- "java/solutions/TwoPointersWindow.java:trap"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Fewer than 3 bars: 0.
- Alternative: a monotonic stack that fills water layer by layer (also O(n)). Say both, then code one.
- 2D version: LC 407, a min-heap BFS from the border.

## 3. Longest Substring Without Repeating Characters {#lc-3}

<span class="m">Medium</span> · **Pattern:** Variable sliding window · **Asked at:** Amazon, Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Return the length of the longest substring with no repeated character.

**Brute force.** Check every substring for uniqueness: O(n³), or O(n²) with a set.

**Key insight.** Keep a window `[left, i]` with no repeats. When `s[i]` repeats inside the window, the window has to start just after the previous `s[i]`. Remembering the last index of each char lets `left` **jump** there directly.

**Approach.**

1. Map each char to the last index where it was seen.
2. If the previous index is ≥ `left`, set `left = prev + 1`. The `≥ left` check matters: try `"abba"`.
3. Update the char's last index and the best length.

```java
--8<-- "java/solutions/TwoPointersWindow.java:lengthOfLongestSubstring"
```

**Complexity.** Time **O(n)** · Space **O(min(n, alphabet))**

**Edge cases & follow-ups.**

- Empty string: 0.
- `"abba"` catches the bug where `left` moves backwards.
- For ASCII, an `int[128]` is faster than a map.

## 76. Minimum Window Substring {#lc-76}

<span class="h">Hard</span> · **Pattern:** Variable sliding window with counts · **Asked at:** Amazon, Meta

**Problem.** Return the smallest substring of `s` containing every char of `t`, duplicates included.

**Brute force.** Check every substring: O(n²·|t|).

**Key insight.** Grow the right edge until the window is **valid**, then shrink the left edge as long as it stays valid. Record each valid window. A single `missing` counter avoids comparing two maps every step.

**Approach.**

1. `need[c]` = count of c in t; `missing = |t|`.
2. Move r: if `need[s[r]] > 0`, decrement `missing`. Decrement `need[s[r]]` either way (it can go negative for extra chars).
3. While `missing == 0`: record the window, then remove `s[l]`. If `need` goes back above 0, `missing++`. Move `l` right.

```java
--8<-- "java/solutions/TwoPointersWindow.java:minWindow"
```

**Complexity.** Time **O(|s| + |t|)** · Space **O(alphabet)**

**Edge cases & follow-ups.**

- `t` longer than `s`: "".
- Duplicates in `t` ("aa") are why we keep counts rather than a set.
- The same grow-then-shrink template solves LC 438, 567 and 424.

## 11. Container With Most Water {#lc-11}

<span class="m">Medium</span> · **Pattern:** Two pointers (move the shorter wall) · **Asked at:** Amazon

**Problem.** Pick two lines that, with the x-axis, hold the most water.

**Brute force.** Try every pair: O(n²).

**Key insight.** Start with the widest pair. The area is capped by the **shorter** wall, so moving the taller wall inward can only lose width without gaining height. The only move that might help is moving the shorter wall.

**Approach.**

1. `l = 0`, `r = n - 1`.
2. Record `min(h[l], h[r]) * (r - l)`.
3. Move whichever pointer has the shorter wall.

```java
--8<-- "java/solutions/TwoPointersWindow.java:maxArea"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Equal heights: move either one, because neither can be part of a better pair with the other side.
- Don't confuse this with Trapping Rain Water (LC 42), which sums water over every bar.

## 680. Valid Palindrome II {#lc-680}

<span class="e">Easy</span> · **Pattern:** Two pointers with one skip · **Asked at:** Meta

**Problem.** Can the string become a palindrome by deleting **at most one** character?

**Brute force.** Try deleting each character and test the result: O(n²).

**Key insight.** Move two pointers inward while the characters match. At the first mismatch, the deletion must be one of those two characters, so check whether skipping the left one **or** the right one leaves a palindrome.

**Approach.**

1. Scan inward while the chars match.
2. At the first mismatch, return `isPal(l+1, r) || isPal(l, r-1)`.
3. No mismatch at all → true.

```java
--8<-- "java/solutions/TwoPointersWindow.java:validPalindrome"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Both options must be tried: in some strings only one of the two deletions works.
- With k deletions allowed it becomes a DP problem (LC 1216: longest palindromic subsequence ≥ n − k).

## 239. Sliding Window Maximum {#lc-239}

<span class="h">Hard</span> · **Pattern:** Monotonic deque · **Asked at:** Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Return the maximum of every window of size k.

**Brute force.** Scan each window: O(n·k). A max-heap with lazy deletion: O(n log n).

**Key insight.** Keep a deque of indices whose values are **decreasing**. A new value makes every smaller value behind it useless, because the new one is both larger and stays in the window longer. The front of the deque is always the window's maximum.

**Approach.**

1. Drop the front if it has slid out of the window (`index <= i - k`).
2. Pop from the back while the back's value is ≤ `nums[i]`, then push i.
3. Once `i >= k - 1`, record `nums[front]`.

```java
--8<-- "java/solutions/TwoPointersWindow.java:maxSlidingWindow"
```

**Complexity.** Time **O(n): each index enters and leaves once** · Space **O(k)**

**Edge cases & follow-ups.**

- Store **indices**, not values, so you can tell when the front has expired.
- The same idea solves Shortest Subarray with Sum ≥ K (LC 862) and Constrained Subsequence Sum (LC 1425).

## Run every solution on this page

All of these are methods in [`java/solutions/TwoPointersWindow.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/TwoPointersWindow.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/TwoPointersWindow.java
```

```text
--8<-- "java/output/solutions/TwoPointersWindow.txt"
```
