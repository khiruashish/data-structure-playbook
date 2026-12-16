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

    // --8<-- [start:setZeroes]
    // LC 73 Set Matrix Zeroes in O(1) space: use the first row and first column as the marker arrays.
    // Their own zeros are remembered in two booleans first, and they are cleared last. O(m·n).
    static void setZeroes(int[][] m) {
        int rows = m.length, cols = m[0].length;
        boolean firstRowZero = false, firstColZero = false;
        for (int c = 0; c < cols; c++) if (m[0][c] == 0) firstRowZero = true;
        for (int r = 0; r < rows; r++) if (m[r][0] == 0) firstColZero = true;
        for (int r = 1; r < rows; r++)
            for (int c = 1; c < cols; c++)
                if (m[r][c] == 0) { m[r][0] = 0; m[0][c] = 0; }  // mark row r and column c
        for (int r = 1; r < rows; r++)
            for (int c = 1; c < cols; c++)
                if (m[r][0] == 0 || m[0][c] == 0) m[r][c] = 0;
        if (firstRowZero) Arrays.fill(m[0], 0);
        if (firstColZero) for (int r = 0; r < rows; r++) m[r][0] = 0;
    }
    // --8<-- [end:setZeroes]

    // --8<-- [start:myPow]
    // LC 50 Pow(x, n): fast exponentiation - square x and halve n; multiply into the result when the
    // current bit of n is 1. Use a long for n: -Integer.MIN_VALUE overflows an int. O(log n).
    static double myPow(double x, int n) {
        long e = n;
        if (e < 0) { x = 1 / x; e = -e; }
        double result = 1;
        while (e > 0) {
            if ((e & 1) == 1) result *= x;
            x *= x;
            e >>= 1;
        }
        return result;
    }
    // --8<-- [end:myPow]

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

        int[][] z1 = {{1, 1, 1}, {1, 0, 1}, {1, 1, 1}};
        setZeroes(z1);
        check("LC 73   setZeroes([[1,1,1],[1,0,1],[1,1,1]])", z1, new int[][]{{1, 0, 1}, {0, 0, 0}, {1, 0, 1}});
        int[][] z2 = {{0, 1, 2, 0}, {3, 4, 5, 2}, {1, 3, 1, 5}};
        setZeroes(z2);
        check("LC 73   setZeroes([[0,1,2,0],[3,4,5,2],[1,3,1,5]])", z2, new int[][]{{0, 0, 0, 0}, {0, 4, 5, 0}, {0, 3, 1, 0}});

        check("LC 50   myPow(2.0, 10)", String.format("%.5f", myPow(2.0, 10)), "1024.00000");
        check("LC 50   myPow(2.1, 3)", String.format("%.5f", myPow(2.1, 3)), "9.26100");
        check("LC 50   myPow(2.0, -2)", String.format("%.5f", myPow(2.0, -2)), "0.25000");
        check("LC 50   myPow(1.0, Integer.MIN_VALUE)", String.format("%.5f", myPow(1.0, Integer.MIN_VALUE)), "1.00000");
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
