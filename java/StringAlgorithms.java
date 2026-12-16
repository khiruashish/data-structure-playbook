import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * String matching and palindrome algorithms, one method each.
 *
 * Run it (Java 21+):   java StringAlgorithms.java
 */
public class StringAlgorithms {

    /** Naive matching — O(n·m) worst case. Returns every start index. */
    static List<Integer> naiveSearch(String text, String pat) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i + pat.length() <= text.length(); i++) {
            int j = 0;
            while (j < pat.length() && text.charAt(i + j) == pat.charAt(j)) j++;
            if (j == pat.length()) out.add(i);
        }
        return out;
    }

    /** KMP failure function: lps[i] = length of the longest proper prefix of p[0..i] that is also a suffix. */
    static int[] lps(String p) {
        int[] lps = new int[p.length()];
        for (int i = 1, len = 0; i < p.length(); ) {
            if (p.charAt(i) == p.charAt(len)) lps[i++] = ++len;
            else if (len > 0) len = lps[len - 1];
            else lps[i++] = 0;
        }
        return lps;
    }

    /** KMP search — O(n + m), the text pointer never moves back. */
    static List<Integer> kmpSearch(String text, String pat) {
        List<Integer> out = new ArrayList<>();
        int[] lps = lps(pat);
        for (int i = 0, j = 0; i < text.length(); ) {
            if (text.charAt(i) == pat.charAt(j)) {
                i++; j++;
                if (j == pat.length()) { out.add(i - j); j = lps[j - 1]; }
            } else if (j > 0) j = lps[j - 1];
            else i++;
        }
        return out;
    }

    /** Z-function: z[i] = length of the longest common prefix of s and s[i..]. O(n). */
    static int[] zFunction(String s) {
        int n = s.length();
        int[] z = new int[n];
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        return z;
    }

    /** Pattern search with Z on "pat$text" — O(n + m). */
    static List<Integer> zSearch(String text, String pat) {
        String s = pat + '\u0000' + text;
        int[] z = zFunction(s);
        List<Integer> out = new ArrayList<>();
        for (int i = pat.length() + 1; i < s.length(); i++) if (z[i] >= pat.length()) out.add(i - pat.length() - 1);
        return out;
    }

    /** Rabin-Karp rolling hash — O(n + m) expected; verifies on hash hit to rule out collisions. */
    static List<Integer> rabinKarp(String text, String pat) {
        final long MOD = 1_000_000_007L, BASE = 131;
        int n = text.length(), m = pat.length();
        List<Integer> out = new ArrayList<>();
        if (m > n) return out;
        long hp = 0, ht = 0, pow = 1;
        for (int i = 0; i < m; i++) {
            hp = (hp * BASE + pat.charAt(i)) % MOD;
            ht = (ht * BASE + text.charAt(i)) % MOD;
            if (i > 0) pow = pow * BASE % MOD;
        }
        for (int i = 0; ; i++) {
            if (hp == ht && text.regionMatches(i, pat, 0, m)) out.add(i);
            if (i + m >= n) break;
            ht = (ht - text.charAt(i) * pow % MOD + MOD) % MOD;     // drop the left char
            ht = (ht * BASE + text.charAt(i + m)) % MOD;             // add the right char
        }
        return out;
    }

    /** Longest palindromic substring by expanding around each of the 2n-1 centres — O(n²), O(1) space. */
    static String longestPalindromeExpand(String s) {
        int best = 0, start = 0;
        for (int c = 0; c < 2 * s.length() - 1; c++) {
            int l = c / 2, r = l + c % 2;
            while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
            if (r - l - 1 > best) { best = r - l - 1; start = l + 1; }
        }
        return s.substring(start, start + best);
    }

    /** Manacher — longest palindromic substring in O(n). */
    static String manacher(String s) {
        StringBuilder sb = new StringBuilder("^");
        for (char ch : s.toCharArray()) sb.append('#').append(ch);
        sb.append("#$");
        char[] t = sb.toString().toCharArray();
        int[] p = new int[t.length];
        int centre = 0, right = 0;
        for (int i = 1; i < t.length - 1; i++) {
            if (i < right) p[i] = Math.min(right - i, p[2 * centre - i]);   // mirror
            while (t[i + p[i] + 1] == t[i - p[i] - 1]) p[i]++;
            if (i + p[i] > right) { centre = i; right = i + p[i]; }
        }
        int bestLen = 0, bestCentre = 0;
        for (int i = 1; i < t.length - 1; i++) if (p[i] > bestLen) { bestLen = p[i]; bestCentre = i; }
        int begin = (bestCentre - bestLen) / 2;
        return s.substring(begin, begin + bestLen);
    }

    /** Valid anagram with a counting array — O(n). */
    static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] cnt = new int[26];
        for (int i = 0; i < a.length(); i++) { cnt[a.charAt(i) - 'a']++; cnt[b.charAt(i) - 'a']--; }
        for (int c : cnt) if (c != 0) return false;
        return true;
    }

    public static void main(String[] args) {
        String text = "ABABDABACDABABCABAB", pat = "ABABCABAB";
        System.out.println("Text                  : " + text + "   Pattern: " + pat);
        System.out.println("Naive search          -> " + naiveSearch(text, pat));
        System.out.println("KMP lps(" + pat + ")  -> " + Arrays.toString(lps(pat)));
        System.out.println("KMP search            -> " + kmpSearch(text, pat));
        System.out.println("Z-function(aabxaab)   -> " + Arrays.toString(zFunction("aabxaab")));
        System.out.println("Z search              -> " + zSearch(text, pat));
        System.out.println("Rabin-Karp            -> " + rabinKarp(text, pat));
        System.out.println("All 'AB' (overlapping)-> KMP " + kmpSearch(text, "AB") + "  RK " + rabinKarp(text, "AB"));
        System.out.println("Longest palindrome (expand)   babad      -> " + longestPalindromeExpand("babad"));
        System.out.println("Longest palindrome (Manacher) forgeeksskeegfor -> " + manacher("forgeeksskeegfor"));
        System.out.println("Anagram listen/silent -> " + isAnagram("listen", "silent"));
    }
}
