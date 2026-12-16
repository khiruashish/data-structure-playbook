import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Interview solutions: matrix & math. Run (Java 21+):  java MatrixMath.java
 */
public class MatrixMath {

    // --8<-- [start:rotate]
    // LC 48 Rotate Image (90° clockwise, in place): transpose, then reverse each row. O(n²), O(1).
    static void rotate(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {                    // transpose: swap across the diagonal
                int t = m[i][j]; m[i][j] = m[j][i]; m[j][i] = t;
            }
        for (int[] row : m)
            for (int l = 0, r = n - 1; l < r; l++, r--) {        // mirror left-right
                int t = row[l]; row[l] = row[r]; row[r] = t;
            }
    }
    // --8<-- [end:rotate]

    // --8<-- [start:spiralOrder]
    // LC 54 Spiral Matrix: shrink four boundaries (top, bottom, left, right) after each side.
    // The two inner checks stop a single remaining row/column from being read twice. O(m·n).
    static List<Integer> spiralOrder(int[][] m) {
        List<Integer> out = new ArrayList<>();
        int top = 0, bottom = m.length - 1, left = 0, right = m[0].length - 1;
        while (top <= bottom && left <= right) {
            for (int c = left; c <= right; c++) out.add(m[top][c]);
            top++;
            for (int r = top; r <= bottom; r++) out.add(m[r][right]);
            right--;
            if (top <= bottom) { for (int c = right; c >= left; c--) out.add(m[bottom][c]); bottom--; }
            if (left <= right) { for (int r = bottom; r >= top; r--) out.add(m[r][left]); left++; }
        }
        return out;
    }
    // --8<-- [end:spiralOrder]

    // --8<-- [start:nextPermutation]
    // LC 31 Next Permutation: 1) from the right, find the first i with a[i] < a[i+1] (the "pivot");
    // 2) swap it with the smallest larger number to its right; 3) reverse the suffix (it was descending).
    // If no pivot exists the array is the last permutation: reverse it all. O(n), O(1).
    static void nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i >= 0) {
            int j = a.length - 1;
            while (a[j] <= a[i]) j--;                            // rightmost element larger than the pivot
            swap(a, i, j);
        }
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) swap(a, l, r);
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }
    // --8<-- [end:nextPermutation]

    public static void main(String[] args) {
        int[][] m = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        rotate(m);
        check("LC 48   rotate([[1,2,3],[4,5,6],[7,8,9]])", m, new int[][]{{7, 4, 1}, {8, 5, 2}, {9, 6, 3}});

        check("LC 54   spiralOrder([[1,2,3],[4,5,6],[7,8,9]])", spiralOrder(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}),
                "[1, 2, 3, 6, 9, 8, 7, 4, 5]");
        check("LC 54   spiralOrder([[1,2,3,4],[5,6,7,8],[9,10,11,12]])",
                spiralOrder(new int[][]{{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}}), "[1, 2, 3, 4, 8, 12, 11, 10, 9, 5, 6, 7]");
        check("LC 54   spiralOrder([[1],[2],[3]])", spiralOrder(new int[][]{{1}, {2}, {3}}), "[1, 2, 3]");

        for (int[][] t : new int[][][]{{{1, 2, 3}, {1, 3, 2}}, {{3, 2, 1}, {1, 2, 3}}, {{1, 1, 5}, {1, 5, 1}}, {{1, 3, 2}, {2, 1, 3}}}) {
            int[] a = t[0].clone();
            nextPermutation(a);
            check("LC 31   nextPermutation(" + Arrays.toString(t[0]) + ")", a, t[1]);
        }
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
