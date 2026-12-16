# :material-alphabetical-variant: Tries (Prefix Trees)

## Intuition

A trie stores strings character by character along paths from the root, so words that share a prefix share nodes. It is the data structure behind **autocomplete**, spell-check, IP routing (longest prefix match) and T9.

```mermaid
flowchart TD
  R((root)) --> C((c)) --> A((a)) --> T(("t ✔"))
  A --> R2(("r ✔"))
  R2 --> D(("d ✔"))
  R --> D2((d)) --> O((o)) --> G(("g ✔"))
```
Words: cat, car, card, dog

| Operation | Time | Space |
|---|---|---|
| insert(word) | O(L) | O(L) new nodes at worst |
| search / startsWith | O(L) | O(1) |
| Total space | — | O(N · L · Σ) worst (Σ = alphabet size) |

## Implementation

```java
class Trie {
    private static final class Node {
        final Node[] next = new Node[26];   // use Map<Character, Node> for large alphabets
        boolean end;
        int prefixCount;                     // how many words pass through this node
    }
    private final Node root = new Node();

    public void insert(String w) {
        Node n = root;
        for (char c : w.toCharArray()) {
            int i = c - 'a';
            if (n.next[i] == null) n.next[i] = new Node();
            n = n.next[i];
            n.prefixCount++;
        }
        n.end = true;
    }
    private Node walk(String s) {
        Node n = root;
        for (char c : s.toCharArray()) {
            n = n.next[c - 'a'];
            if (n == null) return null;
        }
        return n;
    }
    public boolean search(String w)      { Node n = walk(w); return n != null && n.end; }
    public boolean startsWith(String p)  { return walk(p) != null; }
    public int countPrefix(String p)     { Node n = walk(p); return n == null ? 0 : n.prefixCount; }
}
```

## Advanced: Word Search II (trie + backtracking)

??? example "Word Search II — full solution (click to expand)"
    ```java
    class Solution {
        static final class Node { Node[] k = new Node[26]; String word; }

        public List<String> findWords(char[][] board, String[] words) {
            Node root = new Node();
            for (String w : words) {
                Node n = root;
                for (char c : w.toCharArray()) {
                    if (n.k[c - 'a'] == null) n.k[c - 'a'] = new Node();
                    n = n.k[c - 'a'];
                }
                n.word = w;
            }
            List<String> res = new ArrayList<>();
            for (int r = 0; r < board.length; r++)
                for (int c = 0; c < board[0].length; c++) dfs(board, r, c, root, res);
            return res;
        }

        private void dfs(char[][] b, int r, int c, Node parent, List<String> res) {
            if (r < 0 || c < 0 || r >= b.length || c >= b[0].length) return;
            char ch = b[r][c];
            if (ch == '#' || parent.k[ch - 'a'] == null) return;
            Node n = parent.k[ch - 'a'];
            if (n.word != null) { res.add(n.word); n.word = null; }   // dedupe
            b[r][c] = '#';                                             // mark visited
            dfs(b, r + 1, c, n, res); dfs(b, r - 1, c, n, res);
            dfs(b, r, c + 1, n, res); dfs(b, r, c - 1, n, res);
            b[r][c] = ch;                                              // backtrack
        }
    }
    ```
    **Complexity:** O(M · N · 4 · 3^(L−1)) worst case. Pruning finished words from the trie speeds it up a lot in practice.

## Bitwise trie: maximum XOR pair, O(32 · n)

```java
static int findMaximumXOR(int[] nums) {
    int[][] t = new int[nums.length * 32 + 1][2];
    int cnt = 1, best = 0;
    for (int x : nums) {
        int n = 0;
        for (int b = 31; b >= 0; b--) {
            int bit = (x >>> b) & 1;
            if (t[n][bit] == 0) t[n][bit] = cnt++;
            n = t[n][bit];
        }
        int m = 0, cur = 0;
        for (int b = 31; b >= 0; b--) {
            int bit = (x >>> b) & 1;
            if (t[m][bit ^ 1] != 0) { cur |= 1 << b; m = t[m][bit ^ 1]; }   // greedily choose the opposite bit
            else m = t[m][bit];
        }
        best = Math.max(best, cur);
    }
    return best;
}
```

## Problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 208 | Implement Trie | <span class="m">Medium</span> | Amazon, Google, Microsoft |
| 14 | Longest Common Prefix | <span class="e">Easy</span> | Service-based, Amazon |
| 211 | Add and Search Words (wildcard) | <span class="m">Medium</span> | Meta, Amazon |
| 648 | Replace Words | <span class="m">Medium</span> | Uber |
| 1268 | Search Suggestions System | <span class="m">Medium</span> | Amazon |
| 421 | Maximum XOR of Two Numbers | <span class="m">Medium</span> | Google |
| 212 | Word Search II | <span class="h">Hard</span> | Amazon, Google, Microsoft |
| 336 | Palindrome Pairs | <span class="h">Hard</span> | Google, Airbnb |
| 642 | Design Search Autocomplete | <span class="h">Hard</span> | Amazon, Google |
