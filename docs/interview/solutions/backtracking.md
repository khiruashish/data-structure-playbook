# :material-source-branch: Backtracking: Solved Interview Questions

Every solution here follows the same three steps: **choose → explore → un-choose**. What changes is what a choice is, when a path is complete, and how early you can **prune**. The pruning is what separates an accepted answer from a timeout.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 17 | [Letter Combinations of a Phone Number](#lc-17) | <span class="m">Medium</span> | Backtracking (product of choices) | O(4ⁿ · n) | Amazon, Uber / Lyft |
| 22 | [Generate Parentheses](#lc-22) | <span class="m">Medium</span> | Backtracking with validity constraints | O(4ⁿ / √n) | Amazon, Apple |
| 79 | [Word Search](#lc-79) | <span class="m">Medium</span> | Grid DFS backtracking | O(m·n·3ᴸ) | Amazon, Microsoft |
| 212 | [Word Search II](#lc-212) | <span class="h">Hard</span> | Trie + grid DFS | O(m·n·4·3ᴸ⁻¹) worst case | Amazon, Microsoft |
| 37 | [Sudoku Solver](#lc-37) | <span class="h">Hard</span> | Backtracking with bitmasks | Exponential in theory; milliseconds on real puzzles | Google, Microsoft, Uber / Lyft |
| 51 | [N-Queens](#lc-51) | <span class="h">Hard</span> | Backtracking with O(1) conflict checks | O(n!) | Microsoft |
| 301 | [Remove Invalid Parentheses](#lc-301) | <span class="h">Hard</span> | Count the removals, then backtrack | O(2ⁿ · n) worst | Meta |
| 140 | [Word Break II](#lc-140) | <span class="h">Hard</span> | Backtracking + memo by start index | O(n² + output size) | Google |

## 17. Letter Combinations of a Phone Number {#lc-17}

<span class="m">Medium</span> · **Pattern:** Backtracking (product of choices) · **Asked at:** Amazon, Uber / Lyft

**Problem.** Return every letter combination a digit string could represent on a phone keypad.

**Brute force.** Nested loops: impossible when the number of digits varies.

**Key insight.** Each recursion level fixes one digit's letter, and the branching factor is 3 or 4. Recursion depth = the number of digits.

**Approach.**

1. `letters(i)`: if `i == n`, record the path.
2. For each letter on key `digits[i]`: append it, recurse with `i+1`, then remove it.

```java
--8<-- "java/solutions/Backtracking.java:letterCombinations"
```

**Complexity.** Time **O(4ⁿ · n)** · Space **O(n) recursion**

**Edge cases & follow-ups.**

- Empty input → an empty list, not `[""]`.
- An iterative BFS version builds the combinations level by level.

## 22. Generate Parentheses {#lc-22}

<span class="m">Medium</span> · **Pattern:** Backtracking with validity constraints · **Asked at:** Amazon, Apple

**Problem.** Generate every balanced string of n pairs of parentheses.

**Brute force.** Generate all 2²ⁿ strings and filter the valid ones: O(2²ⁿ · n).

**Key insight.** Only make moves that keep the string valid: add `(` while `open < n`, and add `)` only while `close < open`. Then every complete string is valid, so nothing needs filtering.

**Approach.**

1. Recurse with counts `(open, close)`.
2. When the length reaches `2n`, record the string.

```java
--8<-- "java/solutions/Backtracking.java:generateParenthesis"
```

**Complexity.** Time **O(4ⁿ / √n) (the n-th Catalan number of results)** · Space **O(n)**

**Edge cases & follow-ups.**

- This is the textbook example of pruning by construction, so mention it as such.
- Related: Remove Invalid Parentheses (LC 301: BFS by deletions).

## 79. Word Search {#lc-79}

<span class="m">Medium</span> · **Pattern:** Grid DFS backtracking · **Asked at:** Amazon, Microsoft

**Problem.** Can the word be traced through adjacent cells, using each cell at most once?

**Brute force.** This is already the core approach; the improvements are pruning.

**Key insight.** Run a DFS from every cell. Mark the current cell as used **while it's on the path**, and restore it when you return. That's the backtracking.

**Approach.**

1. Fail on out-of-bounds or a mismatching char.
2. Save the cell, set it to `#`, and try the 4 directions for the next char.
3. Restore the cell and return.

```java
--8<-- "java/solutions/Backtracking.java:exist"
```

**Complexity.** Time **O(m·n·3ᴸ)** · Space **O(L)**

**Edge cases & follow-ups.**

- Pruning: if the board lacks enough of some letter, return false early. Start from the rarer end of the word.
- Many words → LC 212 (below).

## 212. Word Search II {#lc-212}

<span class="h">Hard</span> · **Pattern:** Trie + grid DFS · **Asked at:** Amazon, Microsoft

**Problem.** Find all of the given words on the board.

**Brute force.** Run LC 79 once per word: O(words · m·n·3ᴸ).

**Key insight.** Put the words in a **trie** and do one DFS per cell, following trie edges. Every word is searched at the same time, and a missing child prunes the path immediately.

**Approach.**

1. Build the trie, storing the whole word at its end node.
2. DFS: step into the child for the current char, and record and clear `node.word` when it's set.
3. Mark and restore the cells as in LC 79.

```java
--8<-- "java/solutions/Backtracking.java:findWords"
```

**Complexity.** Time **O(m·n·4·3ᴸ⁻¹) worst case** · Space **O(total letters in the words)**

**Edge cases & follow-ups.**

- Clearing `word` after a find prevents duplicates.
- Optimisation: prune trie leaves once their words are found, which shrinks the search as you go.

## 37. Sudoku Solver {#lc-37}

<span class="h">Hard</span> · **Pattern:** Backtracking with bitmasks · **Asked at:** Google, Microsoft, Uber / Lyft

**Problem.** Fill the 9×9 board so every row, column and box contains 1–9.

**Brute force.** Scan the row, column and box for every candidate digit: correct but slow.

**Key insight.** Keep a **bitmask** of used digits per row, column and box, so checking a digit is O(1). Fill the empty cells in order, and undo the masks when a branch fails.

**Approach.**

1. Record the existing digits in `rows`, `cols` and `boxes`, and list the empty cells.
2. `fill(i)`: try each digit allowed by all three masks; set it, recurse, then unset it on failure.

```java
--8<-- "java/solutions/Backtracking.java:solveSudoku"
```

**Complexity.** Time **Exponential in theory; milliseconds on real puzzles** · Space **O(81)**

**Edge cases & follow-ups.**

- Big speed-up: fill the cell with the fewest options first (MRV). Count options with `Integer.bitCount`.
- The box index is `r / 3 * 3 + c / 3`.

## 51. N-Queens {#lc-51}

<span class="h">Hard</span> · **Pattern:** Backtracking with O(1) conflict checks · **Asked at:** Microsoft

**Problem.** Return every way to place n queens on an n×n board so that none attack each other.

**Brute force.** Try every placement of n queens on n² squares: astronomically many.

**Key insight.** Place **one queen per row**, so rows can never conflict. Track the used columns and both diagonal directions in boolean arrays: on a '/' diagonal `r + c` is constant, and on a '\\' diagonal `r - c` is constant (offset by n). Each check is then O(1).

**Approach.**

1. `place(r)`: if `r == n`, record the board.
2. For each column c that's free in `cols`, `diag[r+c]` and `anti[r-c+n]`: mark all three, recurse, unmark.

```java
--8<-- "java/solutions/Backtracking.java:solveNQueens"
```

**Complexity.** Time **O(n!)** · Space **O(n)**

**Edge cases & follow-ups.**

- n = 2 and n = 3 have no solutions; n = 8 has 92.
- N-Queens II (LC 52) only counts the solutions: return an integer instead of boards. Bitmasks make it even faster.

## 301. Remove Invalid Parentheses {#lc-301}

<span class="h">Hard</span> · **Pattern:** Count the removals, then backtrack · **Asked at:** Meta

**Problem.** Remove the **minimum** number of parentheses to make the string valid, and return every distinct result.

**Brute force.** Try every subset of removals: O(2ⁿ · n). The BFS-by-removal-count answer works but generates many duplicates.

**Key insight.** Work out first exactly **how many** `(` and `)` must go: an unmatched `)` must go, and each `(` still open at the end must go. Then backtrack, removing exactly those. Skip a character equal to the one before it, and only remove at or after the last removal point, so the same string isn't built twice.

**Approach.**

1. One scan for the `open`/`close` removal counts.
2. `dfs(s, start, open, close)`: when both are 0 and `s` is balanced, add it.
3. For `i ≥ start`: skip a char equal to its predecessor; recurse after removing a `)` (if `close > 0`) or a `(` (if `open > 0`).

```java
--8<-- "java/solutions/Backtracking.java:removeInvalidParentheses"
```

**Complexity.** Time **O(2ⁿ · n) worst** · Space **O(n) depth + output**

**Edge cases & follow-ups.**

- `")("` → `[""]`: the empty string is a valid answer.
- Letters are kept as they are.
- The BFS answer: remove one char at a time, level by level; the first level with any valid string is the answer. Easier to explain, slower to run.

## 140. Word Break II {#lc-140}

<span class="h">Hard</span> · **Pattern:** Backtracking + memo by start index · **Asked at:** Google

**Problem.** Return every way to split `s` into a sentence of dictionary words.

**Brute force.** Plain backtracking with no memo: exponential, and it repeats the same suffix work again and again (`"aaaa…ab"`).

**Key insight.** Every way to break the suffix starting at `i` is the same no matter how you got to `i`, so **memoize sentencesFrom(i)**. Each suffix's list is built once, and the remaining cost is producing the output itself.

**Approach.**

1. `sentencesFrom(i)`: at the end of the string, return `[""]`.
2. For each `end`, if `s[i..end)` is a word, join it with each sentence in `sentencesFrom(end)`.
3. Cache the result by `i`.

```java
--8<-- "java/solutions/Backtracking.java:wordBreakII"
```

**Complexity.** Time **O(n² + output size)** · Space **O(n · output)**

**Edge cases & follow-ups.**

- No valid break → `[]`. Check the LC 139 boolean DP first to fail fast.
- Outputs can be exponential (`"aaaa"` with `a`, `aa`, …), so you can't beat the output size.
- A trie of the dictionary avoids building substrings that can't be words.

## Run every solution on this page

All of these are methods in [`java/solutions/Backtracking.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Backtracking.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Backtracking.java
```

```text
--8<-- "java/output/solutions/Backtracking.txt"
```
