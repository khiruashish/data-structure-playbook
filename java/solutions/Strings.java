import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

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

    // --8<-- [start:reverseString]
    // LC 344 Reverse String: two pointers swap from both ends toward the middle. O(n) time, O(1) space.
    static void reverseString(char[] s) {
        for (int l = 0, r = s.length - 1; l < r; l++, r--) {
            char t = s[l];
            s[l] = s[r];
            s[r] = t;
        }
    }
    // --8<-- [end:reverseString]

    // --8<-- [start:validWordAbbreviation]
    // LC 408 Valid Word Abbreviation: walk both strings. A number in abbr skips that many letters of word;
    // a letter must match. A number may not start with '0'. O(n + m) time, O(1) space.
    static boolean validWordAbbreviation(String word, String abbr) {
        int i = 0, j = 0;
        while (i < word.length() && j < abbr.length()) {
            char c = abbr.charAt(j);
            if (Character.isDigit(c)) {
                if (c == '0') return false;                           // "a01b" or a bare "0" is invalid
                int skip = 0;
                while (j < abbr.length() && Character.isDigit(abbr.charAt(j)))
                    skip = skip * 10 + (abbr.charAt(j++) - '0');
                i += skip;
            } else {
                if (word.charAt(i) != c) return false;
                i++;
                j++;
            }
        }
        return i == word.length() && j == abbr.length();              // both must end together
    }
    // --8<-- [end:validWordAbbreviation]

    // --8<-- [start:licenseKeyFormatting]
    // LC 482 License Key Formatting: build from the RIGHT, so only the first group can be short.
    // Insert a dash before every (k+1)-th character of the reversed output. O(n) time, O(n) space.
    static String licenseKeyFormatting(String s, int k) {
        StringBuilder sb = new StringBuilder();
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (c == '-') continue;
            if (sb.length() % (k + 1) == k) sb.append('-');           // a group of k is full
            sb.append(Character.toUpperCase(c));
        }
        return sb.reverse().toString();
    }
    // --8<-- [end:licenseKeyFormatting]

    // --8<-- [start:reorderLogFiles]
    // LC 937 Reorder Data in Log Files: one comparator. Letter-logs first, ordered by content then id;
    // digit-logs compare as equal, and Java's object sort is STABLE, so they keep their input order.
    // O(n log n * L) time, O(n) space.
    static String[] reorderLogFiles(String[] logs) {
        String[] out = logs.clone();
        Arrays.sort(out, (a, b) -> {
            int sa = a.indexOf(' '), sb = b.indexOf(' ');
            boolean da = Character.isDigit(a.charAt(sa + 1)), db = Character.isDigit(b.charAt(sb + 1));
            if (da || db) return da && db ? 0 : da ? 1 : -1;          // digit-logs go last, unordered
            int cmp = a.substring(sa + 1).compareTo(b.substring(sb + 1));
            return cmp != 0 ? cmp : a.substring(0, sa).compareTo(b.substring(0, sb));
        });
        return out;
    }
    // --8<-- [end:reorderLogFiles]

    // --8<-- [start:findSecretWord]
    // LC 843 Guess the Word: every reply "m matches" removes every candidate that doesn't share exactly
    // m positions with the guess. Guess the MINIMAX word: the one whose worst-case reply leaves the fewest
    // candidates. O(n^2 * L) per guess, O(n) space.
    interface Master { int guess(String word); }

    static String findSecretWord(String[] words, Master master, int allowedGuesses) {
        List<String> cand = new ArrayList<>(Arrays.asList(words));
        for (int g = 0; g < allowedGuesses && !cand.isEmpty(); g++) {
            String pick = minimaxPick(cand);
            int m = master.guess(pick);
            if (m == pick.length()) return pick;
            List<String> next = new ArrayList<>();
            for (String w : cand) if (matches(w, pick) == m) next.add(w);   // only these fit the reply
            cand = next;
        }
        return null;
    }

    private static String minimaxPick(List<String> cand) {
        String best = cand.get(0);
        int bestWorst = Integer.MAX_VALUE;
        for (String w : cand) {
            int[] groups = new int[w.length() + 1];                   // candidates left for each possible reply
            for (String o : cand) groups[matches(w, o)]++;
            int worst = Arrays.stream(groups).max().getAsInt();
            if (worst < bestWorst) { bestWorst = worst; best = w; }
        }
        return best;
    }

    static int matches(String a, String b) {
        int m = 0;
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) == b.charAt(i)) m++;
        return m;
    }
    // --8<-- [end:findSecretWord]

    /** Runs findSecretWord against a fake Master; returns "found in N guesses" or "not found". */
    static String playGuessGame(String[] words, String secret) {
        int[] calls = {0};
        String got = findSecretWord(words, w -> { calls[0]++; return matches(w, secret); }, 10);
        return secret.equals(got) ? "found in <= 10 guesses: " + (calls[0] <= 10) : "not found";
    }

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

        char[] hello = "hello".toCharArray();
        reverseString(hello);
        check("LC 344  reverseString(hello)", new String(hello), "olleh");
        char[] hannah = "Hannah".toCharArray();
        reverseString(hannah);
        check("LC 344  reverseString(Hannah)", new String(hannah), "hannaH");

        check("LC 408  validWordAbbreviation(internationalization, i12iz4n)", validWordAbbreviation("internationalization", "i12iz4n"), true);
        check("LC 408  validWordAbbreviation(apple, a2e)", validWordAbbreviation("apple", "a2e"), false);
        check("LC 408  validWordAbbreviation(substitution, s010n)  (leading zero)", validWordAbbreviation("substitution", "s010n"), false);
        check("LC 408  validWordAbbreviation(a, 2)  (skips past the end)", validWordAbbreviation("a", "2"), false);

        check("LC 482  licenseKeyFormatting(5F3Z-2e-9-w, 4)", licenseKeyFormatting("5F3Z-2e-9-w", 4), "5F3Z-2E9W");
        check("LC 482  licenseKeyFormatting(2-5g-3-J, 2)", licenseKeyFormatting("2-5g-3-J", 2), "2-5G-3J");
        check("LC 482  licenseKeyFormatting(---, 3)", licenseKeyFormatting("---", 3), "");

        check("LC 937  reorderLogFiles(5 logs)", reorderLogFiles(new String[]{
                        "dig1 8 1 5 1", "let1 art can", "dig2 3 6", "let2 own kit dig", "let3 art zero"}),
                new String[]{"let1 art can", "let3 art zero", "let2 own kit dig", "dig1 8 1 5 1", "dig2 3 6"});
        check("LC 937  reorderLogFiles(ties broken by id)", reorderLogFiles(new String[]{"b1 art", "a1 art", "d1 9"}),
                new String[]{"a1 art", "b1 art", "d1 9"});

        check("LC 843  findSecretWord(4 words, secret acckzz)",
                playGuessGame(new String[]{"acckzz", "ccbazz", "eiowzz", "abcczz"}, "acckzz"), "found in <= 10 guesses: true");
        Random rnd = new Random(843);
        Set<String> pool = new LinkedHashSet<>();
        while (pool.size() < 100) {
            StringBuilder w = new StringBuilder();
            for (int i = 0; i < 6; i++) w.append((char) ('a' + rnd.nextInt(26)));
            pool.add(w.toString());
        }
        String[] words = pool.toArray(new String[0]);
        boolean all = true;
        for (String secret : words) all &= playGuessGame(words, secret).equals("found in <= 10 guesses: true");
        check("LC 843  findSecretWord(100 random words, every one as the secret)", all, true);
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
