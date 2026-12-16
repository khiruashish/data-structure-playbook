# :material-table: Dynamic Programming: Solved Interview Questions

Say the **state** out loud first ("dp[i] = fewest coins to make amount i"). Then give the **transition**, the **base case** and the **order**. If you can't state dp[i] in one sentence, you aren't ready to code it. Start with memoised recursion if that's more natural, then convert to a table.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 70 | [Climbing Stairs](#lc-70) | <span class="e">Easy</span> | 1-D DP (Fibonacci) | O(n) | Amazon, Microsoft |
| 322 | [Coin Change](#lc-322) | <span class="m">Medium</span> | Unbounded knapsack (min) | O(amount · coins) | Amazon |
| 300 | [Longest Increasing Subsequence](#lc-300) | <span class="m">Medium</span> | DP + binary search (patience sorting) | O(n log n) | Amazon, Microsoft |
| 1143 | [Longest Common Subsequence](#lc-1143) | <span class="m">Medium</span> | 2-D DP on two strings | O(m·n) | Amazon |
| 72 | [Edit Distance](#lc-72) | <span class="m">Medium</span> | 2-D DP on two strings | O(m·n) | Google, Microsoft |
| 139 | [Word Break](#lc-139) | <span class="m">Medium</span> | 1-D DP over prefixes | O(n · maxLen · maxLen) | Amazon, Google |
| 1235 | [Maximum Profit in Job Scheduling](#lc-1235) | <span class="h">Hard</span> | DP + binary search (weighted interval scheduling) | O(n log n) | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 198 | [House Robber](#lc-198) | <span class="m">Medium</span> | 1-D DP: take or skip | O(n) | Microsoft |
| 62 | [Unique Paths](#lc-62) | <span class="m">Medium</span> | Grid DP | O(m·n) | Google |
| 64 | [Minimum Path Sum](#lc-64) | <span class="m">Medium</span> | Grid DP | O(m·n) | Goldman Sachs / Morgan Stanley / JPMorgan |
| 91 | [Decode Ways](#lc-91) | <span class="m">Medium</span> | 1-D DP (Fibonacci-like) | O(n) | Google |
| 152 | [Maximum Product Subarray](#lc-152) | <span class="m">Medium</span> | DP tracking both max and min | O(n) | Adobe / Salesforce / Oracle |
| 221 | [Maximal Square](#lc-221) | <span class="m">Medium</span> | 2-D DP on the bottom-right corner | O(m·n) | Amazon |
| 10 | [Regular Expression Matching](#lc-10) | <span class="h">Hard</span> | 2-D DP on string × pattern | O(m·n) | Google |
| 312 | [Burst Balloons](#lc-312) | <span class="h">Hard</span> | Interval DP (choose the last one) | O(n³) | Google |

## 70. Climbing Stairs {#lc-70}

<span class="e">Easy</span> · **Pattern:** 1-D DP (Fibonacci) · **Asked at:** Amazon, Microsoft

**Problem.** In how many ways can you climb n stairs taking 1 or 2 steps at a time?

**Brute force.** Plain recursion `f(n-1) + f(n-2)`: O(2ⁿ), because the same subproblems are recomputed.

**Key insight.** The last move was either 1 step or 2, so `ways(n) = ways(n-1) + ways(n-2)`. Only the previous two values are needed.

**Approach.**

1. `prev = 1` (n = 0), `cur = 1` (n = 1).
2. Roll forward n−1 times.

```java
--8<-- "java/solutions/DynamicProgramming.java:climbStairs"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Steps from a set S: `ways(n) = Σ ways(n - s)`.
- Huge n with a modulus: matrix exponentiation in O(log n).

## 322. Coin Change {#lc-322}

<span class="m">Medium</span> · **Pattern:** Unbounded knapsack (min) · **Asked at:** Amazon

**Problem.** Find the fewest coins that make `amount`, or -1.

**Brute force.** Greedy (largest coin first) is **wrong**: coins [1,3,4], amount 6 → greedy uses 4+1+1, the optimum is 3+3.

**Key insight.** `dp[a]` = the fewest coins for amount a = `1 + min(dp[a - c])` over the coins c ≤ a. Fill it from 0 upwards.

**Approach.**

1. `dp[0] = 0`; everything else starts at an "infinite" `amount + 1`.
2. For each a, try every coin.
3. Return -1 if `dp[amount]` is still infinite.

```java
--8<-- "java/solutions/DynamicProgramming.java:coinChange"
```

**Complexity.** Time **O(amount · coins)** · Space **O(amount)**

**Edge cases & follow-ups.**

- Use `amount + 1`, not `Integer.MAX_VALUE`, as infinity: `MAX + 1` overflows.
- Coin Change II (LC 518, count the combinations): loop over the coins in the **outer** loop so orderings aren't counted twice.

## 300. Longest Increasing Subsequence {#lc-300}

<span class="m">Medium</span> · **Pattern:** DP + binary search (patience sorting) · **Asked at:** Amazon, Microsoft

**Problem.** Return the length of the longest strictly increasing subsequence.

**Brute force.** `dp[i] = 1 + max(dp[j])` over `j < i` with `a[j] < a[i]`: O(n²). Show this first.

**Key insight.** `tails[k]` = the smallest tail of any increasing subsequence of length k+1. `tails` is sorted, so each number either extends it or replaces the first tail ≥ it (found by binary search).

**Approach.**

1. For each x: find the first `tails[i] ≥ x`.
2. Set `tails[i] = x`; if `i == len`, increase `len`.

```java
--8<-- "java/solutions/DynamicProgramming.java:lengthOfLIS"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- `tails` is **not** an actual subsequence. Say so if asked.
- Non-decreasing variant: search for the first `> x` instead.
- Applications: Russian Doll Envelopes (LC 354), Longest String Chain (LC 1048).

## 1143. Longest Common Subsequence {#lc-1143}

<span class="m">Medium</span> · **Pattern:** 2-D DP on two strings · **Asked at:** Amazon

**Problem.** Return the length of the longest subsequence common to both strings.

**Brute force.** Enumerate the subsequences of one string: O(2ᵐ · n).

**Key insight.** `dp[i][j]` = LCS of the prefixes `a[0..i)` and `b[0..j)`. If the last chars match they extend the diagonal; otherwise drop the last char of one string or the other.

**Approach.**

1. Make the table `(m+1)×(n+1)`; row 0 and column 0 are 0.
2. If `a[i-1] == b[j-1]`: `dp[i-1][j-1] + 1`; otherwise `max(up, left)`.

```java
--8<-- "java/solutions/DynamicProgramming.java:longestCommonSubsequence"
```

**Complexity.** Time **O(m·n)** · Space **O(m·n), or O(min(m, n)) with two rows**

**Edge cases & follow-ups.**

- Recover the string by walking back from `dp[m][n]`.
- This is the base of diff tools. Related: LC 583 (deletions = m + n − 2·LCS), LC 1092.

## 72. Edit Distance {#lc-72}

<span class="m">Medium</span> · **Pattern:** 2-D DP on two strings · **Asked at:** Google, Microsoft

**Problem.** Find the minimum number of inserts, deletes and replaces that turn a into b.

**Brute force.** Recursion that tries all 3 operations: O(3^(m+n)).

**Key insight.** `dp[i][j]` = the edits to turn `a[0..i)` into `b[0..j)`. Equal last chars cost nothing (diagonal). Otherwise it's 1 + the minimum of replace (diagonal), delete (up) and insert (left).

**Approach.**

1. Base cases: `dp[i][0] = i` (delete everything), `dp[0][j] = j` (insert everything).
2. Fill row by row.

```java
--8<-- "java/solutions/DynamicProgramming.java:minDistance"
```

**Complexity.** Time **O(m·n)** · Space **O(m·n), or O(n) with a rolling row**

**Edge cases & follow-ups.**

- Explain what each neighbour means. Interviewers ask "which cell is insert?"
- One Edit Distance (LC 161): a linear two-pointer check, no DP.

## 139. Word Break {#lc-139}

<span class="m">Medium</span> · **Pattern:** 1-D DP over prefixes · **Asked at:** Amazon, Google

**Problem.** Can `s` be segmented into dictionary words?

**Brute force.** Plain recursion over every split: exponential (`"aaaa…ab"`).

**Key insight.** `dp[i]` = whether `s[0..i)` can be segmented. It's true if some `dp[j]` is true and `s[j..i)` is a word. Limit j to the longest word length.

**Approach.**

1. `dp[0] = true`.
2. For each i, try the j within `maxLen`, stopping at the first success.

```java
--8<-- "java/solutions/DynamicProgramming.java:wordBreak"
```

**Complexity.** Time **O(n · maxLen · maxLen) (substring + hash)** · Space **O(n)**

**Edge cases & follow-ups.**

- Use a set for the dictionary; a list makes every lookup O(words).
- Word Break II (LC 140, return every sentence): memoised DFS. The output itself can be exponential.

## 1235. Maximum Profit in Job Scheduling {#lc-1235}

<span class="h">Hard</span> · **Pattern:** DP + binary search (weighted interval scheduling) · **Asked at:** Google, Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Choose non-overlapping jobs (start, end, profit) to maximise the total profit.

**Brute force.** Try every subset: O(2ⁿ). Greedy by end time ignores the profits, so it's wrong.

**Key insight.** Sort the jobs by end time. `dp[i]` = the best profit using the first i jobs = max(**skip** job i → `dp[i-1]`, **take** it → `profit + dp[the last job ending ≤ its start]`). That last compatible job is found by binary search.

**Approach.**

1. Sort the job indices by end time.
2. For job i, binary-search the number of earlier jobs whose `end ≤ start`.
3. `dp[i] = max(dp[i-1], dp[found] + profit)`.

```java
--8<-- "java/solutions/DynamicProgramming.java:jobScheduling"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- A job may start exactly when another ends (hence `≤`).
- This is the classic weighted interval scheduling problem. Related: LC 1751 (at most k events: add a dimension).

## 198. House Robber {#lc-198}

<span class="m">Medium</span> · **Pattern:** 1-D DP: take or skip · **Asked at:** Microsoft

**Problem.** Rob houses for the maximum total without robbing two adjacent houses.

**Brute force.** Try every subset of non-adjacent houses: O(2ⁿ).

**Key insight.** At each house there are two choices: **skip** it (keep the best so far) or **rob** it (its value + the best up to two houses back). `dp[i] = max(dp[i-1], dp[i-2] + x)`, and only two values need keeping.

**Approach.**

1. `twoBack = oneBack = 0`.
2. For each x: `cur = max(oneBack, twoBack + x)`, then shift.

```java
--8<-- "java/solutions/DynamicProgramming.java:rob"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- House Robber II (LC 213, houses in a circle): run this twice, once without the first house and once without the last.
- House Robber III (LC 337, a tree): return a (rob, skip) pair from each subtree.

## 62. Unique Paths {#lc-62}

<span class="m">Medium</span> · **Pattern:** Grid DP · **Asked at:** Google

**Problem.** Count the paths from the top-left to the bottom-right of an m×n grid, moving only right or down.

**Brute force.** Recursion that tries both moves: O(2^(m+n)).

**Key insight.** Every cell is reached from the cell above or the cell to the left, so `paths = above + left`. A single row array is enough: before updating, `dp[c]` still holds 'above', and `dp[c-1]` already holds 'left'.

**Approach.**

1. `dp = [1, 1, …, 1]` (the first row).
2. For each later row: `dp[c] += dp[c-1]` for c from 1.

```java
--8<-- "java/solutions/DynamicProgramming.java:uniquePaths"
```

**Complexity.** Time **O(m·n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Math shortcut: C(m+n−2, m−1). Compute it with a running product to avoid overflow.
- With obstacles (LC 63): set `dp[c] = 0` on blocked cells.

## 64. Minimum Path Sum {#lc-64}

<span class="m">Medium</span> · **Pattern:** Grid DP · **Asked at:** Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Find the minimum path sum from the top-left to the bottom-right, moving right or down.

**Brute force.** Recursion over all paths: exponential.

**Key insight.** `best(r, c) = grid[r][c] + min(best from above, best from the left)`. The first row and first column each have only one way in.

**Approach.**

1. Start the row array at ∞, except `dp[0] = 0`.
2. For each cell: `dp[c] = grid + (c == 0 ? dp[0] : min(dp[c], dp[c-1]))`.

```java
--8<-- "java/solutions/DynamicProgramming.java:minPathSum"
```

**Complexity.** Time **O(m·n)** · Space **O(n)**

**Edge cases & follow-ups.**

- You can modify the grid in place for O(1) extra space, if that's allowed.
- If moves in all 4 directions were allowed, this would be Dijkstra, not DP.

## 91. Decode Ways {#lc-91}

<span class="m">Medium</span> · **Pattern:** 1-D DP (Fibonacci-like) · **Asked at:** Google

**Problem.** With 'A' = 1 … 'Z' = 26, count the ways to decode a digit string.

**Brute force.** Recursion that tries 1-digit and 2-digit splits: exponential without memoisation.

**Key insight.** The last step used either one digit (valid if it isn't '0') or two digits (valid if they're between 10 and 26). So `ways(i) = ways(i-1)·[valid single] + ways(i-2)·[valid pair]`.

**Approach.**

1. `prev2 = 1` (empty string), `prev1 = s[0] == '0' ? 0 : 1`.
2. For each i: add `prev1` if `s[i] != '0'`, add `prev2` if `s[i-1..i]` is in 10..26.
3. Shift the two variables.

```java
--8<-- "java/solutions/DynamicProgramming.java:numDecodings"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Zeros are the whole difficulty: "06" → 0, "10" → 1, "100" → 0.
- Decode Ways II (LC 639) adds '*' wildcards: the same recurrence with counts.

## 152. Maximum Product Subarray {#lc-152}

<span class="m">Medium</span> · **Pattern:** DP tracking both max and min · **Asked at:** Adobe / Salesforce / Oracle

**Problem.** Return the largest product of a contiguous subarray.

**Brute force.** All subarrays: O(n²).

**Key insight.** A negative number turns the **smallest** product into the largest. So track both the max and the min product ending here; when x is negative, swap them before extending.

**Approach.**

1. `max = min = best = nums[0]`.
2. For each x: if x < 0, swap max and min. Then `max = max(x, max·x)`, `min = min(x, min·x)`.
3. `best = max(best, max)`.

```java
--8<-- "java/solutions/DynamicProgramming.java:maxProduct"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Zeros reset everything, which the `max(x, …)` handles.
- Kadane's sum version (LC 53) only needs the max; this question checks whether you notice that the min matters too.

## 221. Maximal Square {#lc-221}

<span class="m">Medium</span> · **Pattern:** 2-D DP on the bottom-right corner · **Asked at:** Amazon

**Problem.** Find the area of the largest square containing only '1's.

**Brute force.** For every cell, grow a square while it stays all ones: O((m·n)²).

**Key insight.** `side(r, c)` = the largest all-ones square with its bottom-right corner at (r, c) = `1 + min(up, left, up-left)`. The smallest of the three neighbouring squares limits this one.

**Approach.**

1. One row plus a saved `diag` value is enough.
2. If the cell is '1': `dp[c] = 1 + min(diag, up, left)`; otherwise 0.
3. Track the largest side and return side².

```java
--8<-- "java/solutions/DynamicProgramming.java:maximalSquare"
```

**Complexity.** Time **O(m·n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Return the **area**, not the side.
- Maximal Rectangle (LC 85) needs the histogram stack (LC 84) on each row instead.

## 10. Regular Expression Matching {#lc-10}

<span class="h">Hard</span> · **Pattern:** 2-D DP on string × pattern · **Asked at:** Google

**Problem.** Match a string against a pattern with `.` (any char) and `x*` (zero or more of x), covering the whole string.

**Brute force.** Recursion that tries 0, 1, 2, … repeats for each star: exponential without memoisation.

**Key insight.** `dp[i][j]` = whether `s[0..i)` matches `p[0..j)`. A star either matches **zero** copies (drop `x*`: `dp[i][j-2]`) or, if x matches `s[i-1]`, **one more** copy (`dp[i-1][j]`, which keeps the star available).

**Approach.**

1. `dp[0][0] = true`. Row 0: `x*` can match the empty string, so `dp[0][j] = dp[0][j-2]` when `p[j-1] == '*'`.
2. Plain char or `.`: `dp[i][j] = match && dp[i-1][j-1]`.
3. Star: `dp[i][j-2] || (prevMatches && dp[i-1][j])`.

```java
--8<-- "java/solutions/DynamicProgramming.java:isMatch"
```

**Complexity.** Time **O(m·n)** · Space **O(m·n)**

**Edge cases & follow-ups.**

- "aab" vs "c*a*b" → true, because c* matches zero copies.
- Wildcard Matching (LC 44) is similar, but '*' there matches any sequence by itself.
- Explain the two star cases slowly. That's where interviewers probe.

## 312. Burst Balloons {#lc-312}

<span class="h">Hard</span> · **Pattern:** Interval DP (choose the last one) · **Asked at:** Google

**Problem.** Bursting balloon i earns `left · i · right` from its current neighbours. Find the maximum total.

**Brute force.** Try every bursting order: O(n!).

**Key insight.** Thinking about which balloon to burst **first** fails, because the neighbours keep changing. Instead pick the balloon k burst **last** inside the open interval (i, j). At that moment its neighbours are exactly i and j, and the two sides become independent subproblems.

**Approach.**

1. Pad the array with 1 at both ends.
2. For increasing interval length: `dp[i][j] = max over k of dp[i][k] + a[i]·a[k]·a[j] + dp[k][j]`.
3. Return `dp[0][n-1]`.

```java
--8<-- "java/solutions/DynamicProgramming.java:maxCoins"
```

**Complexity.** Time **O(n³)** · Space **O(n²)**

**Edge cases & follow-ups.**

- The 'last one' reframing is the whole insight; say it explicitly.
- The same interval-DP template solves Matrix Chain Multiplication and Minimum Cost to Cut a Stick (LC 1547).

## Run every solution on this page

All of these are methods in [`java/solutions/DynamicProgramming.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/DynamicProgramming.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/DynamicProgramming.java
```

```text
--8<-- "java/output/solutions/DynamicProgramming.txt"
```
