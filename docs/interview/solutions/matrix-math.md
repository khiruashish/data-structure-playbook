# :material-matrix: Matrix & Math: Solved Interview Questions

Matrix questions are about index arithmetic, so write out the boundaries for a 3×3 example before you code. The math questions reward knowing one specific trick, so learn the trick and its one-line proof.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 48 | [Rotate Image](#lc-48) | <span class="m">Medium</span> | Transpose + reverse rows | O(n²) | Microsoft, Apple |
| 54 | [Spiral Matrix](#lc-54) | <span class="m">Medium</span> | Shrinking boundaries | O(m·n) | Microsoft, Adobe / Salesforce / Oracle |
| 31 | [Next Permutation](#lc-31) | <span class="m">Medium</span> | Pivot, swap, reverse suffix | O(n) | Microsoft, Meta |
| 73 | [Set Matrix Zeroes](#lc-73) | <span class="m">Medium</span> | First row/column as markers | O(m·n) | Microsoft |
| 50 | [Pow(x, n)](#lc-50) | <span class="m">Medium</span> | Fast exponentiation (binary) | O(log n) | Meta |
| 149 | [Max Points on a Line](#lc-149) | <span class="h">Hard</span> | Anchor + slope hash (reduced fraction) | O(n² log V) | Apple |
| 166 | [Fraction to Recurring Decimal](#lc-166) | <span class="m">Medium</span> | Long division + remainder map | O(den) | Goldman Sachs / Morgan Stanley / JPMorgan |
| 191 | [Number of 1 Bits](#lc-191) | <span class="e">Easy</span> | Bit trick n & (n-1) | O(set bits) | Apple |
| 384 | [Shuffle an Array](#lc-384) | <span class="m">Medium</span> | Fisher–Yates | O(n) | Apple |
| 498 | [Diagonal Traverse](#lc-498) | <span class="m">Medium</span> | Anti-diagonals r + c = d | O(m · n) | Meta |

## 48. Rotate Image {#lc-48}

<span class="m">Medium</span> · **Pattern:** Transpose + reverse rows · **Asked at:** Microsoft, Apple

**Problem.** Rotate an n×n matrix 90° clockwise **in place**.

**Brute force.** Copy into a new matrix with `new[j][n-1-i] = old[i][j]`: O(n²) extra space.

**Key insight.** A 90° clockwise rotation equals **transpose** (swap across the main diagonal) followed by **reversing each row**. Both steps are in place.

**Approach.**

1. Transpose: swap `m[i][j]` and `m[j][i]` for `j > i`.
2. Reverse every row.

```java
--8<-- "java/solutions/MatrixMath.java:rotate"
```

**Complexity.** Time **O(n²)** · Space **O(1)**

**Edge cases & follow-ups.**

- Counter-clockwise: transpose, then reverse each **column** (or reverse the rows first, then transpose).
- Alternative: rotate four cells at a time, layer by layer.

## 54. Spiral Matrix {#lc-54}

<span class="m">Medium</span> · **Pattern:** Shrinking boundaries · **Asked at:** Microsoft, Adobe / Salesforce / Oracle

**Problem.** Return every element in spiral order.

**Brute force.** A direction vector plus a `visited` array: O(m·n) extra space.

**Key insight.** Keep four boundaries. Read the top row, then the right column, then the bottom row (reversed), then the left column (reversed), moving each boundary inwards after use. The two checks before the bottom and left passes stop a single remaining row or column from being read twice.

**Approach.**

1. Loop while `top ≤ bottom && left ≤ right`.
2. Read the 4 sides, shrinking after each, and guard the last two.

```java
--8<-- "java/solutions/MatrixMath.java:spiralOrder"
```

**Complexity.** Time **O(m·n)** · Space **O(1) extra**

**Edge cases & follow-ups.**

- Test 1×n, n×1 and non-square matrices. They catch the missing guards.
- Spiral Matrix II (LC 59): fill instead of read, with the same loop.

## 31. Next Permutation {#lc-31}

<span class="m">Medium</span> · **Pattern:** Pivot, swap, reverse suffix · **Asked at:** Microsoft, Meta

**Problem.** Rearrange the numbers into the next lexicographically greater permutation, in place. Wrap to the smallest if it's the last one.

**Brute force.** Generate all permutations and find the next one: O(n!).

**Key insight.** Scanning from the right, the longest **descending** suffix is already at its largest arrangement. The element just before it (the pivot) must grow by as little as possible: swap it with the smallest larger element in the suffix, then reverse the suffix to make it as small as possible.

**Approach.**

1. Find the rightmost `i` with `a[i] < a[i+1]`.
2. If it exists, find the rightmost `j` with `a[j] > a[i]` and swap them.
3. Reverse `a[i+1..]` (the whole array if there's no pivot).

```java
--8<-- "java/solutions/MatrixMath.java:nextPermutation"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Duplicates `[1,1,5]` → `[1,5,1]`: use `≥` and `≤` in the scans.
- Used in: Permutation Sequence (LC 60) and Next Greater Element III (LC 556).

## 73. Set Matrix Zeroes {#lc-73}

<span class="m">Medium</span> · **Pattern:** First row/column as markers · **Asked at:** Microsoft

**Problem.** If a cell is 0, set its whole row and column to 0, in place.

**Brute force.** Copy the matrix, or keep row and column sets: O(m + n) extra space.

**Key insight.** Use the matrix's **first row and first column** as the marker arrays. They have zeros of their own, so record those in two booleans first, then fill the inside, then clear the first row and column last.

**Approach.**

1. Remember whether the first row or first column contains a zero.
2. For the inner cells: a zero marks `m[r][0]` and `m[0][c]`.
3. Zero the inner cells whose row or column is marked, then handle the first row and column.

```java
--8<-- "java/solutions/MatrixMath.java:setZeroes"
```

**Complexity.** Time **O(m·n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Clearing the first row or column too early wipes out the markers, which is the classic bug.
- Writing zeros during the first scan is wrong, because new zeros would then spread further.

## 50. Pow(x, n) {#lc-50}

<span class="m">Medium</span> · **Pattern:** Fast exponentiation (binary) · **Asked at:** Meta

**Problem.** Compute xⁿ, where n can be negative.

**Brute force.** Multiply x by itself n times: O(n), which is too slow for n ≈ 2³¹.

**Key insight.** `xⁿ = (x²)^(n/2)`, times one extra x when n is odd. Walking the bits of n while squaring x takes O(log n) multiplications.

**Approach.**

1. Use `long e = n`; if it's negative, set `x = 1/x` and `e = -e`.
2. While `e > 0`: if the lowest bit is 1, multiply the result by x. Then square x and shift e right by one.

```java
--8<-- "java/solutions/MatrixMath.java:myPow"
```

**Complexity.** Time **O(log n)** · Space **O(1)**

**Edge cases & follow-ups.**

- `n = Integer.MIN_VALUE`: `-n` overflows an int, hence the long.
- The same technique gives modular exponentiation and matrix powers (Fibonacci in O(log n)).

## 149. Max Points on a Line {#lc-149}

<span class="h">Hard</span> · **Pattern:** Anchor + slope hash (reduced fraction) · **Asked at:** Apple

**Problem.** Find the largest number of points that lie on one straight line.

**Brute force.** Check every pair to define a line, then every point against it: O(n³).

**Key insight.** Fix an **anchor**: points with the same slope from the anchor are on one line. Group the later points by slope. Store the slope as a **reduced fraction** `dy/dx` with one sign convention, never a `double`, which has precision problems and both −0.0 and 0.0.

**Approach.**

1. For each anchor `i`, use a fresh map.
2. For each `j > i`: divide `dx` and `dy` by their gcd; make `dx > 0` (or `dx == 0` with `dy > 0`).
3. Count the key. The best for this anchor is the top count + 1.

```java
--8<-- "java/solutions/MatrixMath.java:maxPoints"
```

**Complexity.** Time **O(n² log V)** · Space **O(n)**

**Edge cases & follow-ups.**

- Vertical lines become `1/0` after reduction, with no division by zero.
- ≤ 2 points → n.
- If duplicate points were allowed (they're not in today's version), count them separately and add them to every line through the anchor.

## 166. Fraction to Recurring Decimal {#lc-166}

<span class="m">Medium</span> · **Pattern:** Long division + remainder map · **Asked at:** Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Return `numerator / denominator` as a string, with the repeating part in parentheses.

**Brute force.** Use a `double` and search for patterns: precision runs out long before many cycles repeat.

**Key insight.** Do long division by hand. The digits start repeating exactly when a **remainder** repeats, so record the output position where each remainder first appeared, and on a repeat insert `(` there and add `)`.

**Approach.**

1. Sign from XOR. Work in `long` with absolute values.
2. Integer part `num / den`. If the remainder is 0, you're done.
3. Loop: if `rem` was seen, wrap from its position. Otherwise record it, then `rem *= 10`, append `rem / den`, `rem %= den`.

```java
--8<-- "java/solutions/MatrixMath.java:fractionToDecimal"
```

**Complexity.** Time **O(den)** · Space **O(den)**

**Edge cases & follow-ups.**

- `Integer.MIN_VALUE / -1` overflows an int, which is why everything uses long.
- `-50/8` → `-6.25`. A zero numerator → `"0"` with no sign.
- Why it ends: there are at most `den` remainders, so one must repeat or reach 0.

## 191. Number of 1 Bits {#lc-191}

<span class="e">Easy</span> · **Pattern:** Bit trick n & (n-1) · **Asked at:** Apple

**Problem.** Count the set bits of a 32-bit integer.

**Brute force.** Check all 32 bits with `(n >>> i) & 1`: always 32 steps.

**Key insight.** `n & (n - 1)` clears the **lowest** set bit, so the loop runs once per 1 bit. This trick also tests for a power of two (`n & (n-1) == 0`).

**Approach.**

1. While `n != 0`: `n &= n - 1`, `count++`.

```java
--8<-- "java/solutions/MatrixMath.java:hammingWeight"
```

**Complexity.** Time **O(set bits)** · Space **O(1)**

**Edge cases & follow-ups.**

- Negative input: the loop still stops (at most 32 steps). `-3` has 31 ones.
- In real code use `Integer.bitCount`, which compiles to a single POPCNT instruction on most CPUs. Say so.
- Follow-up: called many times → a 256-entry byte lookup table.

## 384. Shuffle an Array {#lc-384}

<span class="m">Medium</span> · **Pattern:** Fisher–Yates · **Asked at:** Apple

**Problem.** Implement `shuffle()` (every order equally likely) and `reset()`.

**Brute force.** Draw random elements out of a list and remove each one: O(n²), because removing from a list costs O(n).

**Key insight.** **Fisher–Yates**: for i from the end, swap `a[i]` with a random index in **[0, i]**. Each order comes out with probability exactly 1/n!.

**Approach.**

1. Keep a copy of the original; `reset` returns a clone of it.
2. `shuffle`: clone, then for `i = n-1..1`: `j = rnd.nextInt(i + 1)` and swap.

```java
--8<-- "java/solutions/MatrixMath.java:shuffleArray"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- The classic bug: `j = rnd.nextInt(n)` every time. It gives nⁿ outcomes, which can't split evenly over n! orders.
- Our test runs 60,000 shuffles and checks that all 6 orders appear within 5% of uniform.
- Pass the `Random` in, so tests can be repeated with a seed.

## 498. Diagonal Traverse {#lc-498}

<span class="m">Medium</span> · **Pattern:** Anti-diagonals r + c = d · **Asked at:** Meta

**Problem.** Return the matrix elements in zigzag diagonal order.

**Brute force.** Simulate the moves with direction flips at the borders: it works, but it's full of edge cases.

**Key insight.** Every cell on an anti-diagonal has the same `r + c = d`. Visit `d` from 0 to `m+n-2`: even `d` goes **up** (row decreasing), odd `d` goes **down**. Clamp the starting row so `(r, d − r)` stays inside the matrix.

**Approach.**

1. Even d: `r` from `min(d, m-1)` down while `d - r < n`.
2. Odd d: `r` from `max(0, d-n+1)` up while `r < m` and `r ≤ d`.
3. Output `mat[r][d-r]`.

```java
--8<-- "java/solutions/MatrixMath.java:findDiagonalOrder"
```

**Complexity.** Time **O(m · n)** · Space **O(1) extra**

**Edge cases & follow-ups.**

- Single-row and single-column matrices are the classic bugs; both are tested.
- Grouping by `r + c` is the same idea as Diagonal Traverse II (LC 1424) and the N-Queens diagonal checks.
- Grouping by `r - c` gives the main diagonals instead.

## Run every solution on this page

All of these are methods in [`java/solutions/MatrixMath.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/MatrixMath.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/MatrixMath.java
```

```text
--8<-- "java/output/solutions/MatrixMath.txt"
```
