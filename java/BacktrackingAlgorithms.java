import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Backtracking: choose → explore → un-choose. One method per classic problem.
 *
 * Run it (Java 21+):   java BacktrackingAlgorithms.java
 */
public class BacktrackingAlgorithms {

    /** All subsets (power set) — O(2ⁿ · n). */
    static List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> out = new ArrayList<>();
        subsetsFrom(nums, 0, new ArrayList<>(), out);
        return out;
    }

    private static void subsetsFrom(int[] nums, int start, List<Integer> path, List<List<Integer>> out) {
        out.add(new ArrayList<>(path));
        for (int i = start; i < nums.length; i++) {
            path.add(nums[i]);                       // choose
            subsetsFrom(nums, i + 1, path, out);     // explore
            path.removeLast();                       // un-choose
        }
    }

    /** All permutations with a used[] array — O(n! · n). */
    static List<List<Integer>> permutations(int[] nums) {
        List<List<Integer>> out = new ArrayList<>();
        permute(nums, new boolean[nums.length], new ArrayList<>(), out);
        return out;
    }

    private static void permute(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> out) {
        if (path.size() == nums.length) { out.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < nums.length; i++) {
            if (used[i]) continue;
            used[i] = true; path.add(nums[i]);
            permute(nums, used, path, out);
            used[i] = false; path.removeLast();
        }
    }

    /** Combination Sum — each candidate reusable; sorted so we can prune. */
    static List<List<Integer>> combinationSum(int[] candidates, int target) {
        int[] c = candidates.clone();
        Arrays.sort(c);
        List<List<Integer>> out = new ArrayList<>();
        combo(c, 0, target, new ArrayList<>(), out);
        return out;
    }

    private static void combo(int[] c, int start, int remain, List<Integer> path, List<List<Integer>> out) {
        if (remain == 0) { out.add(new ArrayList<>(path)); return; }
        for (int i = start; i < c.length && c[i] <= remain; i++) {   // prune: sorted, so the rest are bigger
            path.add(c[i]);
            combo(c, i, remain - c[i], path, out);                     // i, not i+1: reuse allowed
            path.removeLast();
        }
    }

    /** N-Queens — all boards, O(1) conflict checks with column/diagonal sets. */
    static List<List<String>> nQueens(int n) {
        List<List<String>> out = new ArrayList<>();
        placeQueen(n, 0, new int[n], new boolean[n], new boolean[2 * n], new boolean[2 * n], out);
        return out;
    }

    private static void placeQueen(int n, int row, int[] colOf, boolean[] cols, boolean[] d1, boolean[] d2, List<List<String>> out) {
        if (row == n) {
            List<String> board = new ArrayList<>();
            for (int r = 0; r < n; r++) {
                char[] line = new char[n];
                Arrays.fill(line, '.');
                line[colOf[r]] = 'Q';
                board.add(new String(line));
            }
            out.add(board);
            return;
        }
        for (int c = 0; c < n; c++) {
            if (cols[c] || d1[row + c] || d2[row - c + n]) continue;
            cols[c] = d1[row + c] = d2[row - c + n] = true;
            colOf[row] = c;
            placeQueen(n, row + 1, colOf, cols, d1, d2, out);
            cols[c] = d1[row + c] = d2[row - c + n] = false;
        }
    }

    /** Sudoku solver (9×9, 0 = empty). Fills the board in place, returns true if solved. */
    static boolean solveSudoku(int[][] b) {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (b[r][c] != 0) continue;
                for (int d = 1; d <= 9; d++) {
                    if (!canPlace(b, r, c, d)) continue;
                    b[r][c] = d;
                    if (solveSudoku(b)) return true;
                    b[r][c] = 0;
                }
                return false;                          // no digit fits: backtrack
            }
        return true;
    }

    private static boolean canPlace(int[][] b, int r, int c, int d) {
        for (int i = 0; i < 9; i++) {
            if (b[r][i] == d || b[i][c] == d) return false;
            if (b[3 * (r / 3) + i / 3][3 * (c / 3) + i % 3] == d) return false;
        }
        return true;
    }

    /** Word Search — DFS on the grid, mark visited in place. O(m·n·4^L). */
    static boolean wordSearch(char[][] board, String word) {
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++)
                if (wordDfs(board, word, 0, r, c)) return true;
        return false;
    }

    private static boolean wordDfs(char[][] b, String w, int k, int r, int c) {
        if (k == w.length()) return true;
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(k)) return false;
        char saved = b[r][c];
        b[r][c] = '#';
        boolean found = wordDfs(b, w, k + 1, r + 1, c) || wordDfs(b, w, k + 1, r - 1, c)
                || wordDfs(b, w, k + 1, r, c + 1) || wordDfs(b, w, k + 1, r, c - 1);
        b[r][c] = saved;
        return found;
    }

    /** Generate all balanced parentheses — Catalan(n) results. */
    static List<String> generateParentheses(int n) {
        List<String> out = new ArrayList<>();
        parens(n, 0, 0, new StringBuilder(), out);
        return out;
    }

    private static void parens(int n, int open, int close, StringBuilder sb, List<String> out) {
        if (sb.length() == 2 * n) { out.add(sb.toString()); return; }
        if (open < n) { sb.append('('); parens(n, open + 1, close, sb, out); sb.deleteCharAt(sb.length() - 1); }
        if (close < open) { sb.append(')'); parens(n, open, close + 1, sb, out); sb.deleteCharAt(sb.length() - 1); }
    }

    public static void main(String[] args) {
        System.out.println("Subsets [1,2,3]         -> " + subsets(new int[]{1, 2, 3}));
        System.out.println("Permutations [1,2,3]    -> " + permutations(new int[]{1, 2, 3}));
        System.out.println("Combination sum [2,3,6,7] t=7 -> " + combinationSum(new int[]{2, 3, 6, 7}, 7));
        List<List<String>> q = nQueens(4);
        System.out.println("N-Queens n=4            -> " + q.size() + " solutions: " + q);
        System.out.println("N-Queens n=8            -> " + nQueens(8).size() + " solutions");
        int[][] sudoku = {
                {5, 3, 0, 0, 7, 0, 0, 0, 0}, {6, 0, 0, 1, 9, 5, 0, 0, 0}, {0, 9, 8, 0, 0, 0, 0, 6, 0},
                {8, 0, 0, 0, 6, 0, 0, 0, 3}, {4, 0, 0, 8, 0, 3, 0, 0, 1}, {7, 0, 0, 0, 2, 0, 0, 0, 6},
                {0, 6, 0, 0, 0, 0, 2, 8, 0}, {0, 0, 0, 4, 1, 9, 0, 0, 5}, {0, 0, 0, 0, 8, 0, 0, 7, 9}};
        System.out.println("Sudoku solved           -> " + solveSudoku(sudoku));
        for (int[] row : sudoku) System.out.println("    " + Arrays.toString(row));
        char[][] board = {"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()};
        System.out.println("Word search ABCCED      -> " + wordSearch(board, "ABCCED"));
        System.out.println("Word search ABCB        -> " + wordSearch(board, "ABCB"));
        System.out.println("Parentheses n=3         -> " + generateParentheses(3));
    }
}
