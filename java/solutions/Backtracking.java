import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Interview solutions: backtracking. Run (Java 21+):  java Backtracking.java
 */
public class Backtracking {

    // --8<-- [start:letterCombinations]
    // LC 17 Letter Combinations of a Phone Number: one recursion level per digit,
    // one branch per letter on that key. O(4^n · n) time.
    private static final String[] KEYS = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};

    static List<String> letterCombinations(String digits) {
        List<String> out = new ArrayList<>();
        if (!digits.isEmpty()) letters(digits, 0, new StringBuilder(), out);
        return out;
    }

    private static void letters(String digits, int i, StringBuilder path, List<String> out) {
        if (i == digits.length()) { out.add(path.toString()); return; }
        for (char c : KEYS[digits.charAt(i) - '0'].toCharArray()) {
            path.append(c);                                      // choose
            letters(digits, i + 1, path, out);                   // explore
            path.deleteCharAt(path.length() - 1);                // un-choose
        }
    }
    // --8<-- [end:letterCombinations]

    // --8<-- [start:generateParenthesis]
    // LC 22 Generate Parentheses: add '(' while some remain; add ')' only if it closes an open one.
    // Those two rules mean every leaf is valid - no filtering needed. Catalan(n) results.
    static List<String> generateParenthesis(int n) {
        List<String> out = new ArrayList<>();
        parens(n, 0, 0, new StringBuilder(), out);
        return out;
    }

    private static void parens(int n, int open, int close, StringBuilder sb, List<String> out) {
        if (sb.length() == 2 * n) { out.add(sb.toString()); return; }
        if (open < n) { sb.append('('); parens(n, open + 1, close, sb, out); sb.deleteCharAt(sb.length() - 1); }
        if (close < open) { sb.append(')'); parens(n, open, close + 1, sb, out); sb.deleteCharAt(sb.length() - 1); }
    }
    // --8<-- [end:generateParenthesis]

    // --8<-- [start:exist]
    // LC 79 Word Search: DFS from every cell; mark the cell as used ('#') while it is on the path
    // and restore it when backtracking. O(m·n·3^L) time, O(L) stack.
    static boolean exist(char[][] board, String word) {
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++)
                if (dfs(board, word, 0, r, c)) return true;
        return false;
    }

    private static boolean dfs(char[][] b, String w, int k, int r, int c) {
        if (k == w.length()) return true;
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(k)) return false;
        char saved = b[r][c];
        b[r][c] = '#';                                           // in use on the current path
        boolean found = dfs(b, w, k + 1, r + 1, c) || dfs(b, w, k + 1, r - 1, c)
                || dfs(b, w, k + 1, r, c + 1) || dfs(b, w, k + 1, r, c - 1);
        b[r][c] = saved;                                         // backtrack
        return found;
    }
    // --8<-- [end:exist]

    // --8<-- [start:findWords]
    // LC 212 Word Search II: put all words in a TRIE and run ONE DFS per cell that follows trie edges,
    // so all words are searched at once. Remove found words (word = null) to avoid duplicates.
    static final class Trie {
        Trie[] next = new Trie[26];
        String word;                                             // set on the node where a word ends
    }

    static List<String> findWords(char[][] board, String[] words) {
        Trie root = new Trie();
        for (String w : words) {
            Trie t = root;
            for (char ch : w.toCharArray()) {
                if (t.next[ch - 'a'] == null) t.next[ch - 'a'] = new Trie();
                t = t.next[ch - 'a'];
            }
            t.word = w;
        }
        List<String> found = new ArrayList<>();
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++) walk(board, r, c, root, found);
        return found;
    }

    private static void walk(char[][] b, int r, int c, Trie parent, List<String> found) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] == '#') return;
        Trie node = parent.next[b[r][c] - 'a'];
        if (node == null) return;                                // no word continues this way: prune
        if (node.word != null) { found.add(node.word); node.word = null; }
        char saved = b[r][c];
        b[r][c] = '#';
        walk(b, r + 1, c, node, found);
        walk(b, r - 1, c, node, found);
        walk(b, r, c + 1, node, found);
        walk(b, r, c - 1, node, found);
        b[r][c] = saved;
    }
    // --8<-- [end:findWords]

    // --8<-- [start:solveSudoku]
    // LC 37 Sudoku Solver: bitmasks of digits used per row, column and 3x3 box give O(1) checks.
    // Fill empty cells in order; try each allowed digit, undo on failure.
    static void solveSudoku(char[][] board) {
        int[] rows = new int[9], cols = new int[9], boxes = new int[9];
        List<int[]> empty = new ArrayList<>();
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == '.') { empty.add(new int[]{r, c}); continue; }
                int bit = 1 << (board[r][c] - '0');
                rows[r] |= bit; cols[c] |= bit; boxes[r / 3 * 3 + c / 3] |= bit;
            }
        fill(board, empty, 0, rows, cols, boxes);
    }

    private static boolean fill(char[][] b, List<int[]> empty, int i, int[] rows, int[] cols, int[] boxes) {
        if (i == empty.size()) return true;
        int r = empty.get(i)[0], c = empty.get(i)[1], box = r / 3 * 3 + c / 3;
        for (int d = 1; d <= 9; d++) {
            int bit = 1 << d;
            if ((rows[r] & bit) != 0 || (cols[c] & bit) != 0 || (boxes[box] & bit) != 0) continue;
            rows[r] |= bit; cols[c] |= bit; boxes[box] |= bit; b[r][c] = (char) ('0' + d);
            if (fill(b, empty, i + 1, rows, cols, boxes)) return true;
            rows[r] ^= bit; cols[c] ^= bit; boxes[box] ^= bit; b[r][c] = '.';   // undo
        }
        return false;
    }
    // --8<-- [end:solveSudoku]

    // --8<-- [start:solveNQueens]
    // LC 51 N-Queens: place one queen per row. Column and both diagonals are tracked in boolean arrays,
    // so each safety check is O(1): r+c is constant on "/" diagonals, r-c+n on "\" diagonals. O(n!).
    static List<List<String>> solveNQueens(int n) {
        List<List<String>> out = new ArrayList<>();
        place(n, 0, new int[n], new boolean[n], new boolean[2 * n], new boolean[2 * n], out);
        return out;
    }

    private static void place(int n, int r, int[] colOf, boolean[] cols, boolean[] diag, boolean[] anti, List<List<String>> out) {
        if (r == n) {
            List<String> board = new ArrayList<>();
            for (int row = 0; row < n; row++) {
                char[] line = ".".repeat(n).toCharArray();
                line[colOf[row]] = 'Q';
                board.add(new String(line));
            }
            out.add(board);
            return;
        }
        for (int c = 0; c < n; c++) {
            if (cols[c] || diag[r + c] || anti[r - c + n]) continue;
            cols[c] = diag[r + c] = anti[r - c + n] = true;
            colOf[r] = c;
            place(n, r + 1, colOf, cols, diag, anti, out);
            cols[c] = diag[r + c] = anti[r - c + n] = false;     // un-choose
        }
    }
    // --8<-- [end:solveNQueens]

    // --8<-- [start:removeInvalidParentheses]
    // LC 301 Remove Invalid Parentheses: first count the minimum removals. An unmatched ')' must go;
    // each '(' still open at the end must go. Then backtrack, removing exactly that many of each.
    // Skip a char equal to the one before it (removing either gives the same string), and only start
    // removing at or after the last removal point, so each result is built once. A set catches the rest.
    // O(2^n * n) worst case, O(n) recursion depth.
    static List<String> removeInvalidParentheses(String s) {
        int open = 0, close = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') open++;
            else if (c == ')') {
                if (open > 0) open--;
                else close++;                                         // a ')' with nothing to match
            }
        }
        Set<String> out = new TreeSet<>();
        removeParens(s, 0, open, close, out);
        return new ArrayList<>(out);
    }

    private static void removeParens(String s, int start, int open, int close, Set<String> out) {
        if (open == 0 && close == 0) {
            if (balanced(s)) out.add(s);
            return;
        }
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (i > start && c == s.charAt(i - 1)) continue;          // same removal as the previous char
            String next = s.substring(0, i) + s.substring(i + 1);
            if (c == ')' && close > 0) removeParens(next, i, open, close - 1, out);
            else if (c == '(' && open > 0) removeParens(next, i, open - 1, close, out);
        }
    }

    private static boolean balanced(String s) {
        int depth = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') depth++;
            else if (c == ')' && --depth < 0) return false;
        }
        return depth == 0;
    }
    // --8<-- [end:removeInvalidParentheses]

    // --8<-- [start:wordBreakII]
    // LC 140 Word Break II: backtracking over the end of the first word, with MEMOIZATION by start index.
    // Each suffix's sentence list is built once. Without the memo, inputs like "aaaa...ab" blow up.
    // Output can be exponential, so the time is O(n^2 + total output size); O(n * output) space.
    static List<String> wordBreakII(String s, List<String> wordDict) {
        return sentencesFrom(s, 0, new HashSet<>(wordDict), new HashMap<>());
    }

    private static List<String> sentencesFrom(String s, int start, Set<String> dict, Map<Integer, List<String>> memo) {
        if (start == s.length()) return List.of("");                  // one way to finish: no more words
        List<String> cached = memo.get(start);
        if (cached != null) return cached;
        List<String> out = new ArrayList<>();
        for (int end = start + 1; end <= s.length(); end++) {
            String word = s.substring(start, end);
            if (!dict.contains(word)) continue;
            for (String rest : sentencesFrom(s, end, dict, memo))
                out.add(rest.isEmpty() ? word : word + " " + rest);
        }
        memo.put(start, out);
        return out;
    }
    // --8<-- [end:wordBreakII]

    static List<String> sorted(List<String> xs) {
        List<String> copy = new ArrayList<>(xs);
        copy.sort(null);
        return copy;
    }

    public static void main(String[] args) {
        check("LC 17   letterCombinations(\"23\")", letterCombinations("23"), "[ad, ae, af, bd, be, bf, cd, ce, cf]");
        check("LC 17   letterCombinations(\"\")", letterCombinations(""), "[]");

        check("LC 22   generateParenthesis(3)", generateParenthesis(3), "[((())), (()()), (())(), ()(()), ()()()]");

        char[][] board = {"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()};
        check("LC 79   exist(board, \"ABCCED\")", exist(board, "ABCCED"), true);
        check("LC 79   exist(board, \"SEE\")", exist(board, "SEE"), true);
        check("LC 79   exist(board, \"ABCB\")", exist(board, "ABCB"), false);

        char[][] b2 = {"oaan".toCharArray(), "etae".toCharArray(), "ihkr".toCharArray(), "iflv".toCharArray()};
        List<String> words = findWords(b2, new String[]{"oath", "pea", "eat", "rain"});
        words.sort(null);
        check("LC 212  findWords(board, [oath,pea,eat,rain])", words, "[eat, oath]");

        String[] puzzle = {"53..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1", "7...2...6", ".6....28.", "...419..5", "....8..79"};
        char[][] s = new char[9][];
        for (int i = 0; i < 9; i++) s[i] = puzzle[i].toCharArray();
        solveSudoku(s);
        StringBuilder rowsOut = new StringBuilder();
        for (char[] row : s) rowsOut.append(new String(row)).append(' ');
        check("LC 37   solveSudoku(classic puzzle)", rowsOut.toString().trim(),
                "534678912 672195348 198342567 859761423 426853791 713924856 961537284 287419635 345286179");

        check("LC 51   solveNQueens(4)", solveNQueens(4), "[[.Q.., ...Q, Q..., ..Q.], [..Q., Q..., ...Q, .Q..]]");
        check("LC 51   solveNQueens(1)", solveNQueens(1), "[[Q]]");
        check("LC 51   solveNQueens(8).size()", solveNQueens(8).size(), 92);

        check("LC 301  removeInvalidParentheses(\"()())()\")", removeInvalidParentheses("()())()"), "[(())(), ()()()]");
        check("LC 301  removeInvalidParentheses(\"(a)())()\")", removeInvalidParentheses("(a)())()"), "[(a())(), (a)()()]");
        check("LC 301  removeInvalidParentheses(\")(\") == [\"\"]  (one empty string)", removeInvalidParentheses(")(").equals(List.of("")), true);
        check("LC 301  removeInvalidParentheses(\"x(()\")", removeInvalidParentheses("x(()"), "[x()]");

        check("LC 140  wordBreakII(catsanddog)", sorted(wordBreakII("catsanddog", List.of("cat", "cats", "and", "sand", "dog"))),
                "[cat sand dog, cats and dog]");
        check("LC 140  wordBreakII(pineapplepenapple)",
                sorted(wordBreakII("pineapplepenapple", List.of("apple", "pen", "applepen", "pine", "pineapple"))),
                "[pine apple pen apple, pine applepen apple, pineapple pen apple]");
        check("LC 140  wordBreakII(catsandog)  (no sentence)", wordBreakII("catsandog", List.of("cats", "dog", "sand", "and", "cat")), "[]");
        done();
    }

    // ------------------------------------------------------------------ tiny test harness
    static int failed = 0;

    static void check(String label, Object got, Object want) {
        String g = show(got), w = show(want);
        boolean ok = g.equals(w);
        if (!ok) failed++;
        System.out.printf("%s  %s -> %s%s%n", ok ? "PASS" : "FAIL", label, g, ok ? "" : "   (expected " + w + ")");
    }

    static String show(Object o) {
        if (o instanceof int[] a) return Arrays.toString(a);
        if (o instanceof Object[] a) return Arrays.deepToString(a);
        return String.valueOf(o);
    }

    static void done() {
        System.out.println(failed == 0 ? "All tests passed." : failed + " test(s) FAILED");
        if (failed > 0) System.exit(1);
    }
}
