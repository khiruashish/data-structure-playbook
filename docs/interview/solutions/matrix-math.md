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

## Run every solution on this page

All of these are methods in [`java/solutions/MatrixMath.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/MatrixMath.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/MatrixMath.java
```

```text
--8<-- "java/output/solutions/MatrixMath.txt"
```
