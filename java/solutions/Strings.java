import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Interview solutions: strings. Run (Java 21+):  java Strings.java
 */
public class Strings {

    // --8<-- [start:longestPalindrome]
    // LC 5 Longest Palindromic Substring: expand around all 2n-1 centres (odd and even).
    // O(n²) time, O(1) space. (Manacher does O(n) but is rarely expected.)
    static String longestPalindrome(String s) {
        int start = 0, end = 0;                                  // best is s[start..end]
        for (int c = 0; c < s.length(); c++) {
            int odd = expand(s, c, c), even = expand(s, c, c + 1);
            int len = Math.max(odd, even);
            if (len > end - start + 1) {
                start = c - (len - 1) / 2;
                end = c + len / 2;
            }
        }
        return s.substring(start, end + 1);
    }

    private static int expand(String s, int l, int r) {
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
        return r - l - 1;                                        // length of the palindrome found
    }
    // --8<-- [end:longestPalindrome]

    // --8<-- [start:myAtoi]
    // LC 8 String to Integer (atoi): skip spaces, read one sign, read digits, clamp on overflow.
    // The overflow check happens BEFORE multiplying, so no long is needed. O(n) time.
    static int myAtoi(String s) {
        int i = 0, n = s.length(), sign = 1, result = 0;
        while (i < n && s.charAt(i) == ' ') i++;
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) sign = s.charAt(i++) == '-' ? -1 : 1;
        while (i < n && Character.isDigit(s.charAt(i))) {
            int d = s.charAt(i++) - '0';
            if (result > (Integer.MAX_VALUE - d) / 10)           // result*10 + d would overflow
                return sign == 1 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
            result = result * 10 + d;
        }
        return sign * result;
    }
    // --8<-- [end:myAtoi]

    // --8<-- [start:fullJustify]
    // LC 68 Text Justification: greedily pack words per line, then spread the spaces,
    // giving the extra ones to the leftmost gaps. Last line and single-word lines are left-justified.
    static List<String> fullJustify(String[] words, int maxWidth) {
        List<String> lines = new ArrayList<>();
        int i = 0;
        while (i < words.length) {
            int j = i, lettersLen = 0;
            while (j < words.length && lettersLen + words[j].length() + (j - i) <= maxWidth)
                lettersLen += words[j++].length();               // words[i..j-1] fit on this line
            int gaps = j - i - 1;
            StringBuilder line = new StringBuilder(words[i]);
            if (j == words.length || gaps == 0) {                // left-justify
                for (int k = i + 1; k < j; k++) line.append(' ').append(words[k]);
                line.append(" ".repeat(maxWidth - line.length()));
            } else {                                             // fully justify
                int spaces = maxWidth - lettersLen, each = spaces / gaps, extra = spaces % gaps;
                for (int k = i + 1; k < j; k++)
                    line.append(" ".repeat(each + (k - i <= extra ? 1 : 0))).append(words[k]);
            }
            lines.add(line.toString());
            i = j;
        }
        return lines;
    }
    // --8<-- [end:fullJustify]

    // --8<-- [start:compress]
    // LC 443 String Compression: read pointer scans each run, write pointer writes char + count in place.
    // O(n) time, O(1) space. Returns the new length.
    static int compress(char[] chars) {
        int write = 0, read = 0;
        while (read < chars.length) {
            char c = chars[read];
            int runStart = read;
            while (read < chars.length && chars[read] == c) read++;
            chars[write++] = c;
            int runLen = read - runStart;
            if (runLen > 1) for (char d : Integer.toString(runLen).toCharArray()) chars[write++] = d;
        }
        return write;
    }
    // --8<-- [end:compress]

    // --8<-- [start:romanToInt]
    // LC 13 Roman to Integer: add each value, but SUBTRACT it when a larger value follows (IV, IX, XL, CM).
    // O(n) time, O(1) space.
    static int romanToInt(String s) {
        int total = 0;
        for (int i = 0; i < s.length(); i++) {
            int v = value(s.charAt(i));
            if (i + 1 < s.length() && v < value(s.charAt(i + 1))) total -= v;
            else total += v;
        }
        return total;
    }

    private static int value(char c) {
        return switch (c) {
            case 'I' -> 1; case 'V' -> 5; case 'X' -> 10; case 'L' -> 50;
            case 'C' -> 100; case 'D' -> 500; case 'M' -> 1000;
            default -> throw new IllegalArgumentException("not a Roman digit: " + c);
        };
    }
    // --8<-- [end:romanToInt]

    // --8<-- [start:reverseWords]
    // LC 151 Reverse Words in a String: scan from the right, copying each word once;
    // multiple and leading/trailing spaces disappear naturally. O(n) time.
    static String reverseWords(String s) {
        StringBuilder sb = new StringBuilder();
        int i = s.length() - 1;
        while (i >= 0) {
            while (i >= 0 && s.charAt(i) == ' ') i--;            // skip spaces
            if (i < 0) break;
            int end = i;
            while (i >= 0 && s.charAt(i) != ' ') i--;            // find the word's start
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(s, i + 1, end + 1);
        }
        return sb.toString();
    }
    // --8<-- [end:reverseWords]

    public static void main(String[] args) {
        check("LC 5    longestPalindrome(\"babad\")", longestPalindrome("babad"), "bab");
        check("LC 5    longestPalindrome(\"cbbd\")", longestPalindrome("cbbd"), "bb");
        check("LC 5    longestPalindrome(\"forgeeksskeegfor\")", longestPalindrome("forgeeksskeegfor"), "geeksskeeg");

        check("LC 8    myAtoi(\"   -42\")", myAtoi("   -42"), -42);
        check("LC 8    myAtoi(\"4193 with words\")", myAtoi("4193 with words"), 4193);
        check("LC 8    myAtoi(\"-91283472332\")", myAtoi("-91283472332"), Integer.MIN_VALUE);
        check("LC 8    myAtoi(\"2147483648\")", myAtoi("2147483648"), Integer.MAX_VALUE);
        check("LC 8    myAtoi(\"words 987\")", myAtoi("words 987"), 0);

        check("LC 68   fullJustify([This,is,an,example,of,text,justification.], 16)",
                fullJustify(new String[]{"This", "is", "an", "example", "of", "text", "justification."}, 16),
                "[This    is    an, example  of text, justification.  ]");

        char[] c1 = "aabbccc".toCharArray();
        int n1 = compress(c1);
        check("LC 443  compress(\"aabbccc\")", n1 + " " + new String(c1, 0, n1), "6 a2b2c3");
        char[] c2 = "abbbbbbbbbbbb".toCharArray();
        int n2 = compress(c2);
        check("LC 443  compress(\"abbbbbbbbbbbb\")", n2 + " " + new String(c2, 0, n2), "4 ab12");

        check("LC 13   romanToInt(\"III\")", romanToInt("III"), 3);
        check("LC 13   romanToInt(\"LVIII\")", romanToInt("LVIII"), 58);
        check("LC 13   romanToInt(\"MCMXCIV\")", romanToInt("MCMXCIV"), 1994);

        check("LC 151  reverseWords(\"the sky is blue\")", reverseWords("the sky is blue"), "blue is sky the");
        check("LC 151  reverseWords(\"  hello world  \")", reverseWords("  hello world  "), "world hello");
        check("LC 151  reverseWords(\"a good   example\")", reverseWords("a good   example"), "example good a");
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
