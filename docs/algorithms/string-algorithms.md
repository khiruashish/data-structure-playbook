# :material-format-text: String Algorithms

| Algorithm | Problem | Preprocess | Search | Space |
|---|---|---|---|---|
| Naive | pattern matching | — | O(n·m) | O(1) |
| **KMP** | pattern matching | O(m) | O(n) | O(m) |
| **Z-algorithm** | pattern matching, prefix matches | — | O(n + m) | O(n + m) |
| **Rabin-Karp** | matching, many patterns, duplicate substrings | O(m) | O(n + m) average | O(1) |
| **Manacher** | all palindromic substrings | — | O(n) | O(n) |
| Suffix array + LCP | repeated substrings, distinct count | O(n log n) | O(m log n) | O(n) |
| Aho-Corasick | many patterns at once | O(Σ|p|) | O(n + matches) | O(Σ|p|·σ) |

## KMP (Knuth-Morris-Pratt)

`lps[i]` is the length of the longest proper prefix of `p[0..i]` that is also a suffix of it. On a mismatch, KMP falls back to `lps[j−1]` instead of restarting the match.

```java
static int[] buildLps(String p) {
    int[] lps = new int[p.length()];
    for (int i = 1, len = 0; i < p.length(); ) {
        if (p.charAt(i) == p.charAt(len)) lps[i++] = ++len;
        else if (len > 0) len = lps[len - 1];
        else lps[i++] = 0;
    }
    return lps;
}

static List<Integer> kmpSearch(String text, String p) {
    int[] lps = buildLps(p);
    List<Integer> hits = new ArrayList<>();
    for (int i = 0, j = 0; i < text.length(); ) {
        if (text.charAt(i) == p.charAt(j)) {
            i++; j++;
            if (j == p.length()) { hits.add(i - j); j = lps[j - 1]; }
        } else if (j > 0) j = lps[j - 1];
        else i++;
    }
    return hits;
}
```

**Bonus:** the shortest palindrome you can make by adding characters in front (LC 214) is `lps` of `s + "#" + reverse(s)`.

## Z-algorithm

`z[i]` is the length of the longest substring starting at `i` that matches a prefix of `s`. To search, build Z for `p + "$" + text`.

```java
static int[] zFunction(String s) {
    int n = s.length(); int[] z = new int[n];
    for (int i = 1, l = 0, r = 0; i < n; i++) {
        if (i < r) z[i] = Math.min(r - i, z[i - l]);
        while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
        if (i + z[i] > r) { l = i; r = i + z[i]; }
    }
    return z;
}
```

## Rabin-Karp (rolling hash)

```java
static int rabinKarp(String text, String p) {
    final long MOD = 1_000_000_007L, B = 131;
    int n = text.length(), m = p.length();
    if (m > n) return -1;
    long hp = 0, ht = 0, pow = 1;
    for (int i = 0; i < m; i++) {
        hp = (hp * B + p.charAt(i)) % MOD;
        ht = (ht * B + text.charAt(i)) % MOD;
        if (i > 0) pow = pow * B % MOD;
    }
    for (int i = 0; ; i++) {
        if (hp == ht && text.regionMatches(i, p, 0, m)) return i;   // verify to rule out a collision
        if (i + m >= n) return -1;
        ht = (ht - text.charAt(i) * pow % MOD + MOD) % MOD;          // drop the left char
        ht = (ht * B + text.charAt(i + m)) % MOD;                    // add the right char
    }
}
```

Used in: Longest Duplicate Substring (LC 1044, binary search + rolling hash), Repeated DNA Sequences (187).

## Manacher: longest palindrome in O(n)

```java
static String manacher(String s) {
    StringBuilder sb = new StringBuilder("^");
    for (char c : s.toCharArray()) sb.append('#').append(c);
    sb.append("#$");
    char[] t = sb.toString().toCharArray();
    int[] p = new int[t.length];
    int center = 0, right = 0, best = 0, bestC = 0;
    for (int i = 1; i < t.length - 1; i++) {
        if (i < right) p[i] = Math.min(right - i, p[2 * center - i]);   // mirror
        while (t[i + p[i] + 1] == t[i - p[i] - 1]) p[i]++;               // expand
        if (i + p[i] > right) { center = i; right = i + p[i]; }
        if (p[i] > best) { best = p[i]; bestC = i; }
    }
    int start = (bestC - best) / 2;
    return s.substring(start, start + best);
}
```

## Problem ladder

| # | Problem | Level | Algorithm | Companies |
|---|---|---|---|---|
| 28 | Find the Index of First Occurrence | <span class="e">Easy</span> | KMP | Microsoft, Meta |
| 459 | Repeated Substring Pattern | <span class="e">Easy</span> | KMP / `(s+s)` trick | Amazon, Google |
| 686 | Repeated String Match | <span class="m">Medium</span> | Rabin-Karp | Google |
| 187 | Repeated DNA Sequences | <span class="m">Medium</span> | rolling hash / set | LinkedIn |
| 647 | Palindromic Substrings | <span class="m">Medium</span> | expand / Manacher | Meta |
| 5 | Longest Palindromic Substring | <span class="m">Medium</span> | Manacher | Amazon, Microsoft |
| 214 | Shortest Palindrome | <span class="h">Hard</span> | KMP | Google |
| 1044 | Longest Duplicate Substring | <span class="h">Hard</span> | binary search + hash | Google |
| 1392 | Longest Happy Prefix | <span class="h">Hard</span> | lps / Z | Google |
| 2223 | Sum of Scores of Built Strings | <span class="h">Hard</span> | Z-function | Google |
