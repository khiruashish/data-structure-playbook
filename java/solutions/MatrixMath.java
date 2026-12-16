import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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

    // --8<-- [start:maxPoints]
    // LC 149 Max Points on a Line: fix an anchor point and group every later point by slope. Equal
    // slope from the same anchor means the same line. Store the slope as a REDUCED fraction dy/dx with
    // one sign convention, never as a double: doubles get precision errors and both -0.0 and 0.0.
    // O(n^2 log V) time (the gcd), O(n) space.
    static int maxPoints(int[][] points) {
        int n = points.length;
        if (n <= 2) return n;
        int best = 0;
        for (int i = 0; i < n; i++) {
            Map<String, Integer> slopes = new HashMap<>();
            int most = 0;
            for (int j = i + 1; j < n; j++) {
                int dx = points[j][0] - points[i][0], dy = points[j][1] - points[i][1];
                int g = gcd(dx, dy);                                  // points are distinct, so g > 0
                dx /= g;
                dy /= g;
                if (dx < 0 || (dx == 0 && dy < 0)) { dx = -dx; dy = -dy; }  // (1,-2) and (-1,2) are one slope
                most = Math.max(most, slopes.merge(dy + "/" + dx, 1, Integer::sum));
            }
            best = Math.max(best, most + 1);                          // + the anchor itself
        }
        return best;
    }

    static int gcd(int a, int b) {
        return b == 0 ? Math.abs(a) : gcd(b, a % b);
    }
    // --8<-- [end:maxPoints]

    // --8<-- [start:fractionToDecimal]
    // LC 166 Fraction to Recurring Decimal: long division. The decimal digits repeat as soon as a
    // REMAINDER repeats, so record where each remainder first appeared and wrap from there in "(...)".
    // Work in long: -2147483648 / -1 overflows an int. O(den) time and space (at most den remainders).
    static String fractionToDecimal(int numerator, int denominator) {
        if (numerator == 0) return "0";
        StringBuilder sb = new StringBuilder();
        if ((numerator < 0) ^ (denominator < 0)) sb.append('-');
        long num = Math.abs((long) numerator), den = Math.abs((long) denominator);
        sb.append(num / den);
        long rem = num % den;
        if (rem == 0) return sb.toString();
        sb.append('.');
        Map<Long, Integer> seenAt = new HashMap<>();                  // remainder -> index of the digit it produces
        while (rem != 0) {
            Integer start = seenAt.get(rem);
            if (start != null) {
                sb.insert((int) start, '(').append(')');
                break;
            }
            seenAt.put(rem, sb.length());
            rem *= 10;
            sb.append(rem / den);
            rem %= den;
        }
        return sb.toString();
    }
    // --8<-- [end:fractionToDecimal]

    // --8<-- [start:hammingWeight]
    // LC 191 Number of 1 Bits: n & (n - 1) clears the LOWEST set bit, so the loop runs once per 1 bit,
    // not 32 times. It works for negatives too: the loop stops when n reaches 0.
    // O(number of set bits) time, O(1) space. In production: Integer.bitCount(n).
    static int hammingWeight(int n) {
        int count = 0;
        while (n != 0) {
            n &= n - 1;
            count++;
        }
        return count;
    }
    // --8<-- [end:hammingWeight]

    // --8<-- [start:shuffleArray]
    // LC 384 Shuffle an Array: Fisher-Yates. For i from the end, swap a[i] with a RANDOM index in [0, i].
    // Each of the n! orders comes out with probability exactly 1/n!. Picking from [0, n) every time is
    // the classic bug: n^n outcomes can't split evenly over n! orders.
    // O(n) per shuffle, O(n) space.
    static final class ShuffleArray {
        private final int[] original;
        private final Random rng;

        ShuffleArray(int[] nums, Random rng) {
            this.original = nums.clone();
            this.rng = rng;
        }

        int[] reset() {
            return original.clone();
        }

        int[] shuffle() {
            int[] a = original.clone();
            for (int i = a.length - 1; i > 0; i--) {
                int j = rng.nextInt(i + 1);                           // 0..i inclusive
                int t = a[i];
                a[i] = a[j];
                a[j] = t;
            }
            return a;
        }
    }
    // --8<-- [end:shuffleArray]

    // --8<-- [start:findDiagonalOrder]
    // LC 498 Diagonal Traverse: cells on one anti-diagonal share r + c = d. Visit d = 0 .. m+n-2. Even d
    // goes UP (row decreasing), odd d goes DOWN. Clamp the start row so (r, d - r) stays in the matrix.
    // O(m * n) time, O(1) extra space.
    static int[] findDiagonalOrder(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        int[] out = new int[m * n];
        int k = 0;
        for (int d = 0; d < m + n - 1; d++) {
            if (d % 2 == 0) {
                for (int r = Math.min(d, m - 1); r >= 0 && d - r < n; r--) out[k++] = mat[r][d - r];
            } else {
                for (int r = Math.max(0, d - n + 1); r < m && r <= d; r++) out[k++] = mat[r][d - r];
            }
        }
        return out;
    }
    // --8<-- [end:findDiagonalOrder]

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

        check("LC 149  maxPoints([[1,1],[2,2],[3,3]])", maxPoints(new int[][]{{1, 1}, {2, 2}, {3, 3}}), 3);
        check("LC 149  maxPoints(6 points)", maxPoints(new int[][]{{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}}), 4);
        check("LC 149  maxPoints([[0,0]])", maxPoints(new int[][]{{0, 0}}), 1);
        check("LC 149  maxPoints(vertical line x = 2)", maxPoints(new int[][]{{2, 1}, {2, 5}, {2, -3}, {0, 0}}), 3);

        check("LC 166  fractionToDecimal(1, 2)", fractionToDecimal(1, 2), "0.5");
        check("LC 166  fractionToDecimal(2, 1)", fractionToDecimal(2, 1), "2");
        check("LC 166  fractionToDecimal(4, 333)", fractionToDecimal(4, 333), "0.(012)");
        check("LC 166  fractionToDecimal(1, 6)", fractionToDecimal(1, 6), "0.1(6)");
        check("LC 166  fractionToDecimal(-50, 8)", fractionToDecimal(-50, 8), "-6.25");
        check("LC 166  fractionToDecimal(-2147483648, -1)  (int overflow)", fractionToDecimal(Integer.MIN_VALUE, -1), "2147483648");

        check("LC 191  hammingWeight(11 = 1011b)", hammingWeight(11), 3);
        check("LC 191  hammingWeight(128)", hammingWeight(128), 1);
        check("LC 191  hammingWeight(-3 = 0xFFFFFFFD)", hammingWeight(-3), 31);

        ShuffleArray sa = new ShuffleArray(new int[]{1, 2, 3}, new Random(384));
        int[] once = sa.shuffle();
        Arrays.sort(once);
        check("LC 384  shuffle() is a permutation of [1,2,3]", once, new int[]{1, 2, 3});
        check("LC 384  reset()", sa.reset(), new int[]{1, 2, 3});
        Map<String, Integer> freq = new HashMap<>();
        for (int i = 0; i < 60_000; i++) freq.merge(Arrays.toString(sa.shuffle()), 1, Integer::sum);
        boolean uniform = freq.size() == 6 && freq.values().stream().allMatch(c -> Math.abs(c - 10_000) < 500);
        check("LC 384  60,000 shuffles: all 6 orders, each within 5% of 10,000", uniform, true);

        check("LC 498  findDiagonalOrder(3x3)", findDiagonalOrder(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}), new int[]{1, 2, 4, 7, 5, 3, 6, 8, 9});
        check("LC 498  findDiagonalOrder(2x2)", findDiagonalOrder(new int[][]{{1, 2}, {3, 4}}), new int[]{1, 2, 3, 4});
        check("LC 498  findDiagonalOrder(2x3)", findDiagonalOrder(new int[][]{{1, 2, 3}, {4, 5, 6}}), new int[]{1, 2, 4, 5, 3, 6});
        check("LC 498  findDiagonalOrder(3x1)", findDiagonalOrder(new int[][]{{1}, {2}, {3}}), new int[]{1, 2, 3});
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
