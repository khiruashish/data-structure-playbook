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

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="kmp,naivematch,zfunc,rabinkarp,palindrome"></div>
<!-- dsp:viz:end -->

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

<!-- dsp:pc:start -->
## :material-scale-balance: Pros, cons & when to use

<div class="pc-grid">
<div class="pc-card"><h4>Naive matching <small>O(n·m) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Trivial to write; fine for short patterns.</p><p class="pc-con"><b>Cons:</b> Quadratic worst case (aaaa…ab).</p><p class="pc-use"><b>Use when:</b> Small inputs, or as `String.indexOf` does in practice.</p></div>
<div class="pc-card"><h4>KMP <small>O(n + m) · O(m)</small></h4><p class="pc-pro"><b>Pros:</b> Guaranteed linear; the text pointer never moves back; works on streams.</p><p class="pc-con"><b>Cons:</b> The LPS table is tricky to write correctly.</p><p class="pc-use"><b>Use when:</b> Worst-case guarantees, streaming text, repeated-pattern questions.</p></div>
<div class="pc-card"><h4>Z-algorithm <small>O(n + m) · O(n + m)</small></h4><p class="pc-pro"><b>Pros:</b> Simple linear array; good for many prefix questions.</p><p class="pc-con"><b>Cons:</b> Needs the concatenation pattern$text.</p><p class="pc-use"><b>Use when:</b> Pattern search, string periods, prefix-function questions.</p></div>
<div class="pc-card"><h4>Rabin-Karp <small>O(n + m) avg · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Rolling hash compares whole windows in O(1); multi-pattern search.</p><p class="pc-con"><b>Cons:</b> Hash collisions (verify on a hit); O(n·m) worst case.</p><p class="pc-use"><b>Use when:</b> Many patterns at once, plagiarism detection, longest duplicate substring.</p></div>
<div class="pc-card"><h4>Expand around centre <small>O(n²) · O(1)</small></h4><p class="pc-pro"><b>Pros:</b> Short and easy to get right.</p><p class="pc-con"><b>Cons:</b> Quadratic.</p><p class="pc-use"><b>Use when:</b> Longest palindromic substring in interviews, counting palindromes.</p></div>
<div class="pc-card"><h4>Manacher <small>O(n) · O(n)</small></h4><p class="pc-pro"><b>Pros:</b> Linear longest palindrome.</p><p class="pc-con"><b>Cons:</b> Hard to derive and to remember.</p><p class="pc-use"><b>Use when:</b> When O(n) is explicitly required for palindromes.</p></div>
</div>
<!-- dsp:pc:end -->

<!-- dsp:java:start -->
## :material-language-java: Complete runnable Java program

Every algorithm on this page is a separate `static` method in **[`java/StringAlgorithms.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/StringAlgorithms.java)**. `main` calls each one with a sample input and prints the input and the result. It's one file with no dependencies, so it runs directly (Java 21 or newer):

```bash
java StringAlgorithms.java
```

??? example "StringAlgorithms.java: full source (click to expand)"

    ```java
    --8<-- "java/StringAlgorithms.java"
    ```

**Output** (captured from a real run):

```text
--8<-- "java/output/StringAlgorithms.txt"
```
<!-- dsp:java:end -->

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
