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

## Run every solution on this page

All of these are methods in [`java/solutions/DynamicProgramming.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/DynamicProgramming.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/DynamicProgramming.java
```

```text
--8<-- "java/output/solutions/DynamicProgramming.txt"
```
