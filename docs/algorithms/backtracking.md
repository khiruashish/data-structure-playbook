# :material-undo-variant: Backtracking

## Intuition

Backtracking is **DFS over a decision tree**: make a choice, recurse, then undo the choice. Pruning cuts off branches that can't lead to a valid answer.

```mermaid
flowchart TD
  R["[]"] --> A["[1]"] & B["[2]"] & C["[3]"]
  A --> AB["[1,2]"] & AC["[1,3]"]
  AB --> ABC["[1,2,3]"]
  B --> BC["[2,3]"]
```

## The universal template

```java
void backtrack(State state, List<Result> results) {
    if (isGoal(state)) { results.add(snapshot(state)); return; }
    for (Choice c : choices(state)) {
        if (!isValid(state, c)) continue;   // prune
        apply(state, c);                     // choose
        backtrack(state, results);           // explore
        undo(state, c);                      // un-choose
    }
}
```

| Problem type | Count of results | Time |
|---|---|---|
| Subsets | 2ⁿ | O(n · 2ⁿ) |
| Permutations | n! | O(n · n!) |
| Combinations C(n, k) | n! / (k!(n−k)!) | O(k · C(n, k)) |
| N-Queens | ≤ n! | O(n!) |

## Templates

=== "Subsets"

    ```java
    static List<List<Integer>> subsets(int[] a) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(a, 0, new ArrayList<>(), res);
        return res;
    }
    static void dfs(int[] a, int start, List<Integer> path, List<List<Integer>> res) {
        res.add(new ArrayList<>(path));                 // every node is an answer
        for (int i = start; i < a.length; i++) {
            path.add(a[i]);
            dfs(a, i + 1, path, res);
            path.removeLast();
        }
    }
    ```

=== "Subsets II (duplicates)"

    ```java
    // Sort first, then skip equal siblings at the same depth
    for (int i = start; i < a.length; i++) {
        if (i > start && a[i] == a[i - 1]) continue;
        path.add(a[i]); dfs(a, i + 1, path, res); path.removeLast();
    }
    ```

=== "Permutations"

    ```java
    static void permute(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> res) {
        if (path.size() == a.length) { res.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            // with duplicates (after sorting): if (i > 0 && a[i] == a[i-1] && !used[i-1]) continue;
            used[i] = true; path.add(a[i]);
            permute(a, used, path, res);
            path.removeLast(); used[i] = false;
        }
    }
    ```

=== "Combination Sum"

    ```java
    // Each candidate may be reused: recurse with i, not i + 1
    static void comb(int[] c, int start, int remain, List<Integer> path, List<List<Integer>> res) {
        if (remain == 0) { res.add(new ArrayList<>(path)); return; }
        for (int i = start; i < c.length && c[i] <= remain; i++) {   // requires sorted c
            path.add(c[i]);
            comb(c, i, remain - c[i], path, res);
            path.removeLast();
        }
    }
    ```

## N-Queens with O(1) conflict checks

```java
static List<List<String>> solveNQueens(int n) {
    List<List<String>> res = new ArrayList<>();
    int[] queens = new int[n];
    place(0, n, queens, new boolean[n], new boolean[2 * n], new boolean[2 * n], res);
    return res;
}
static void place(int r, int n, int[] q, boolean[] cols, boolean[] d1, boolean[] d2, List<List<String>> res) {
    if (r == n) {
        List<String> board = new ArrayList<>();
        for (int c : q) board.add(".".repeat(c) + "Q" + ".".repeat(n - c - 1));
        res.add(board);
        return;
    }
    for (int c = 0; c < n; c++) {
        if (cols[c] || d1[r + c] || d2[r - c + n]) continue;
        cols[c] = d1[r + c] = d2[r - c + n] = true; q[r] = c;
        place(r + 1, n, q, cols, d1, d2, res);
        cols[c] = d1[r + c] = d2[r - c + n] = false;
    }
}
```

## Word Search (grid backtracking)

```java
static boolean exist(char[][] b, String w) {
    for (int r = 0; r < b.length; r++)
        for (int c = 0; c < b[0].length; c++)
            if (dfs(b, w, 0, r, c)) return true;
    return false;
}
static boolean dfs(char[][] b, String w, int i, int r, int c) {
    if (i == w.length()) return true;
    if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(i)) return false;
    char tmp = b[r][c]; b[r][c] = '#';
    boolean ok = dfs(b, w, i + 1, r + 1, c) || dfs(b, w, i + 1, r - 1, c)
              || dfs(b, w, i + 1, r, c + 1) || dfs(b, w, i + 1, r, c - 1);
    b[r][c] = tmp;
    return ok;
}
```

!!! tip "Pruning ideas that impress interviewers"
    - Sort the candidates and `break` once the remainder goes negative.
    - Use bitmasks for the used/column/diagonal state.
    - Prune by frequency: if the board doesn't contain enough of a letter, return early.
    - Reverse the word when its last letter is rarer than its first.

## Problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 78 | Subsets | <span class="m">Medium</span> | Amazon, Meta |
| 90 | Subsets II | <span class="m">Medium</span> | Amazon |
| 46 | Permutations | <span class="m">Medium</span> | Microsoft, LinkedIn |
| 47 | Permutations II | <span class="m">Medium</span> | Microsoft |
| 77 | Combinations | <span class="m">Medium</span> | Google |
| 39 | Combination Sum | <span class="m">Medium</span> | Amazon, Airbnb |
| 40 | Combination Sum II | <span class="m">Medium</span> | Amazon |
| 17 | Letter Combinations of a Phone Number | <span class="m">Medium</span> | Amazon, Google, Uber |
| 22 | Generate Parentheses | <span class="m">Medium</span> | Amazon, Google, Microsoft |
| 79 | Word Search | <span class="m">Medium</span> | Amazon, Microsoft |
| 131 | Palindrome Partitioning | <span class="m">Medium</span> | Amazon |
| 93 | Restore IP Addresses | <span class="m">Medium</span> | Microsoft |
| 51 | N-Queens | <span class="h">Hard</span> | Amazon, Google |
| 37 | Sudoku Solver | <span class="h">Hard</span> | Microsoft, Uber |
| 212 | Word Search II | <span class="h">Hard</span> | Amazon, Google |
| 301 | Remove Invalid Parentheses | <span class="h">Hard</span> | Meta |
