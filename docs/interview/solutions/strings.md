# :material-format-text: Strings: Solved Interview Questions

String questions are mostly array questions on `char`s, plus a lot of edge cases: empty input, whitespace, signs, overflow and Unicode. Ask about these before you code. Interviewers grade the clarifying questions as much as the loop.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 5 | [Longest Palindromic Substring](#lc-5) | <span class="m">Medium</span> | Expand around centre | O(n²) | Amazon, Microsoft |
| 8 | [String to Integer (atoi)](#lc-8) | <span class="m">Medium</span> | Careful parsing | O(n) | Microsoft, Adobe / Salesforce / Oracle |
| 68 | [Text Justification](#lc-68) | <span class="h">Hard</span> | Greedy line packing + simulation | O(total characters) | Google, Microsoft |
| 443 | [String Compression](#lc-443) | <span class="m">Medium</span> | Read/write pointers (in place) | O(n) | Microsoft, Goldman Sachs / Morgan Stanley / JPMorgan |
| 13 | [Roman to Integer](#lc-13) | <span class="e">Easy</span> | Single scan with look-ahead | O(n) | Microsoft |
| 151 | [Reverse Words in a String](#lc-151) | <span class="m">Medium</span> | Scan from the right | O(n) | Microsoft |
| 344 | [Reverse String](#lc-344) | <span class="e">Easy</span> | Two pointers | O(n) | Microsoft |
| 408 | [Valid Word Abbreviation](#lc-408) | <span class="e">Easy</span> | Two pointers with number parsing | O(n + m) | Meta |
| 482 | [License Key Formatting](#lc-482) | <span class="e">Easy</span> | Build from the right | O(n) | Google |
| 937 | [Reorder Data in Log Files](#lc-937) | <span class="m">Medium</span> | Custom comparator + stable sort | O(n log n · L) | Amazon |
| 843 | [Guess the Word](#lc-843) | <span class="h">Hard</span> | Candidate elimination + minimax | O(n² · L) per guess | Google |

## 5. Longest Palindromic Substring {#lc-5}

<span class="m">Medium</span> · **Pattern:** Expand around centre · **Asked at:** Amazon, Microsoft

**Problem.** Return the longest palindromic substring.

**Brute force.** Check every substring: O(n³). DP table `isPal[i][j]`: O(n²) time **and** O(n²) space.

**Key insight.** Every palindrome mirrors around a centre. There are 2n−1 centres (each char, and each gap between two chars). Expand outwards while the ends match.

**Approach.**

1. For each index c, expand around `(c, c)` (odd length) and `(c, c+1)` (even length).
2. Keep the longest span. Its start is `c - (len-1)/2`.

```java
--8<-- "java/solutions/Strings.java:longestPalindrome"
```

**Complexity.** Time **O(n²)** · Space **O(1)**

**Edge cases & follow-ups.**

- Forgetting even-length centres ("cbbd" → "bb") is the most common bug.
- O(n) exists (Manacher). Name it, and implement it only if asked.
- Related: LC 647 (count them, same expansion), LC 516 (subsequence, use DP).

## 8. String to Integer (atoi) {#lc-8}

<span class="m">Medium</span> · **Pattern:** Careful parsing · **Asked at:** Microsoft, Adobe / Salesforce / Oracle

**Problem.** Implement `atoi`: skip leading spaces, read an optional sign, read digits, stop at the first non-digit, and clamp to the 32-bit range.

**Brute force.** There's no algorithmic trick. The test is whether you handle every edge case.

**Key insight.** Detect overflow **before** it happens: `result > (MAX - d) / 10` means `result*10 + d` would exceed `Integer.MAX_VALUE`. That one check covers both signs, because `MIN = -(MAX+1)` and we clamp.

**Approach.**

1. Skip spaces.
2. Read one optional `+` or `-`.
3. For each digit, check for overflow (return MAX or MIN), else `result = result*10 + d`.
4. Return `sign * result`.

```java
--8<-- "java/solutions/Strings.java:myAtoi"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- `"words 987"` → 0 (letters before digits).
- `"+-12"` → 0 (only one sign is allowed).
- `"-91283472332"` → `Integer.MIN_VALUE`.
- Clarify early whether to throw or clamp. This one clamps.

## 68. Text Justification {#lc-68}

<span class="h">Hard</span> · **Pattern:** Greedy line packing + simulation · **Asked at:** Google, Microsoft

**Problem.** Fully justify words into lines of exactly `maxWidth` characters. Spread the extra spaces as evenly as possible, giving the leftover ones to the leftmost gaps. The last line is left-justified.

**Brute force.** This is pure simulation; the difficulty is getting the details right.

**Key insight.** Pack words greedily: a line fits while `letters + gaps ≤ maxWidth`. Then `spaces = maxWidth - letters`; each gap gets `spaces / gaps`, and the first `spaces % gaps` gaps get one more.

**Approach.**

1. Find how many words fit on the line (letters plus one space between each).
2. Last line, or a single word: join with single spaces and pad on the right.
3. Otherwise distribute the spaces as above.

```java
--8<-- "java/solutions/Strings.java:fullJustify"
```

**Complexity.** Time **O(total characters)** · Space **O(maxWidth) per line**

**Edge cases & follow-ups.**

- A one-word line must be left-justified; otherwise you divide by zero gaps.
- Google likes this one for its precision. Write the helper loop carefully and test the example in your head.

## 443. String Compression {#lc-443}

<span class="m">Medium</span> · **Pattern:** Read/write pointers (in place) · **Asked at:** Microsoft, Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Compress runs in a `char[]` in place: `aabbccc` → `a2b2c3`. Write a count only when the run length is above 1, and write multi-digit counts digit by digit. Return the new length.

**Brute force.** Build a new string and copy it back. That uses O(n) extra space, but the problem asks for in place.

**Key insight.** The compressed form is never longer than the input, so a `write` pointer can never overtake `read`. Overwriting in place is therefore safe.

**Approach.**

1. `read` scans to the end of the current run.
2. Write the char, then the run length's digits if the length is above 1.
3. Return `write`.

```java
--8<-- "java/solutions/Strings.java:compress"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Run length 12 → writes '1','2'.
- A single char → just the char.
- The service-company version returns a string (`aaabb → a3b2`). Use a `StringBuilder` and the same scan.

## 13. Roman to Integer {#lc-13}

<span class="e">Easy</span> · **Pattern:** Single scan with look-ahead · **Asked at:** Microsoft

**Problem.** Convert a Roman numeral to an integer.

**Brute force.** A table of all the special pairs (IV, IX, XL, …): it works, but it's clumsy.

**Key insight.** A symbol that's smaller than the one after it is **subtracted** (the I in IV); otherwise it's added. One comparison with the next character handles all six special cases.

**Approach.**

1. For each char: if it's smaller than the next char, subtract its value; otherwise add it.

```java
--8<-- "java/solutions/Strings.java:romanToInt"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Use a `switch` expression for the values; it's faster and clearer than a map.
- The reverse direction, Integer to Roman (LC 12), is greedy over the 13 values from 1000 down to 1, including the special pairs.

## 151. Reverse Words in a String {#lc-151}

<span class="m">Medium</span> · **Pattern:** Scan from the right · **Asked at:** Microsoft

**Problem.** Reverse the word order. Collapse multiple spaces and trim the ends.

**Brute force.** `split("\\s+")`, reverse, `join`. That's fine and readable, so say it first, but the interviewer will probably ask for it without the library.

**Key insight.** Walk from the right end: skip spaces, find the start of each word, copy it once. Extra spaces are skipped automatically.

**Approach.**

1. `i` starts at the end. Skip spaces, then mark `end`.
2. Move `i` left to the word's start and append `s[i+1..end]`, with a separating space if needed.
3. Repeat until `i < 0`.

```java
--8<-- "java/solutions/Strings.java:reverseWords"
```

**Complexity.** Time **O(n)** · Space **O(n) for the output**

**Edge cases & follow-ups.**

- Only spaces → "".
- In-place follow-up on a `char[]`: reverse the whole array, reverse each word, then compress the spaces. This is the same trick as LC 189.

## 344. Reverse String {#lc-344}

<span class="e">Easy</span> · **Pattern:** Two pointers · **Asked at:** Microsoft

**Problem.** Reverse a `char[]` in place.

**Brute force.** Copy it reversed into a new array: O(n) extra space, which the problem forbids.

**Key insight.** Swap the two ends and move both pointers inward. This two-pointer swap is the building block for reversing words, rotating arrays and checking palindromes.

**Approach.**

1. `l = 0`, `r = n - 1`.
2. Swap `s[l]` and `s[r]`, then `l++`, `r--`, while `l < r`.

```java
--8<-- "java/solutions/Strings.java:reverseString"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- An odd length leaves the middle char where it is.
- Recursion also works but uses O(n) stack. Mention it only to reject it.
- With Unicode surrogate pairs (emoji), reversing chars breaks them. Reverse code points instead.

## 408. Valid Word Abbreviation {#lc-408}

<span class="e">Easy</span> · **Pattern:** Two pointers with number parsing · **Asked at:** Meta

**Problem.** Does `abbr` (letters plus numbers that skip letters) match `word`? A number may not have a leading zero.

**Brute force.** Expand the abbreviation into a pattern and compare: fine, but it allocates and still needs the zero rule.

**Key insight.** Walk both strings at once. A number means *skip that many letters of the word*; a letter must match exactly. The only traps are leading zeros and skipping past the end.

**Approach.**

1. If `abbr[j]` is a digit: a `'0'` here is invalid. Otherwise read the whole number and add it to `i`.
2. If it's a letter: compare it with `word[i]` and advance both.
3. Valid only if **both** pointers end exactly at their string's end.

```java
--8<-- "java/solutions/Strings.java:validWordAbbreviation"
```

**Complexity.** Time **O(n + m)** · Space **O(1)**

**Edge cases & follow-ups.**

- `"s010n"` → false (leading zero). `"a"` with `"2"` → false (skips past the end).
- Multi-digit numbers like `12` must be read whole.
- Interviewers like this one because the edge cases are the whole problem. List them before you code.

## 482. License Key Formatting {#lc-482}

<span class="e">Easy</span> · **Pattern:** Build from the right · **Asked at:** Google

**Problem.** Remove the dashes, uppercase everything, and regroup into blocks of k. Only the first block may be shorter.

**Brute force.** Strip, uppercase, then work out the first block's length as `len % k` and handle the zero case: it works, but it's fiddly.

**Key insight.** Only the **first** block can be short, so build from the **right**: every block there is full. Add a dash whenever the output length hits a multiple of `k + 1` minus one, then reverse.

**Approach.**

1. Scan from the end and skip dashes.
2. Before adding a char, if `sb.length() % (k + 1) == k`, add `'-'`.
3. Add the uppercase char. Reverse at the end.

```java
--8<-- "java/solutions/Strings.java:licenseKeyFormatting"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- All dashes → `""`. No leading dash ever appears, because a dash is only added before a char.
- Lowercase letters and digits are both allowed; uppercasing a digit leaves it unchanged.

## 937. Reorder Data in Log Files {#lc-937}

<span class="m">Medium</span> · **Pattern:** Custom comparator + stable sort · **Asked at:** Amazon

**Problem.** Letter-logs come first, sorted by content and then by identifier. Digit-logs follow in their original order.

**Brute force.** Split into two lists, sort the letter-logs, then concatenate. That's perfectly fine; say it.

**Key insight.** It can be one comparator. Make digit-logs compare as **equal** to each other: Java's `Arrays.sort` on objects is a **stable** merge sort (TimSort), so equal elements keep their input order for free.

**Approach.**

1. Find the first space. The char after it tells you letter-log or digit-log.
2. A digit-log vs anything: digit-logs go last; two digit-logs are equal (0).
3. Two letter-logs: compare their contents, then their identifiers.

```java
--8<-- "java/solutions/Strings.java:reorderLogFiles"
```

**Complexity.** Time **O(n log n · L)** · Space **O(n)**

**Edge cases & follow-ups.**

- Knowing that object sorts are stable while primitive sorts aren't (dual-pivot quicksort) is a real senior-level signal.
- Identical contents: the identifier breaks the tie.
- Amazon asks this one a lot.

## 843. Guess the Word {#lc-843}

<span class="h">Hard</span> · **Pattern:** Candidate elimination + minimax · **Asked at:** Google

**Problem.** Find a secret 6-letter word from a list in at most 10 guesses. Each guess tells you how many positions match exactly.

**Brute force.** Guess the words in order: up to n guesses, far more than 10.

**Key insight.** A reply `m` is information. The secret must share **exactly** `m` positions with your guess, so every other candidate can be dropped. Choose each guess to shrink the list as much as possible in the **worst case** (minimax): the word whose biggest reply-group is smallest.

**Approach.**

1. Start with all the words as candidates.
2. For each candidate `w`, group the others by `matches(w, other)`. Pick the `w` with the smallest largest group.
3. Guess it. On a full match, stop; otherwise keep only the candidates with exactly that many matches.

```java
--8<-- "java/solutions/Strings.java:findSecretWord"
```

**Complexity.** Time **O(n² · L) per guess** · Space **O(n)**

**Edge cases & follow-ups.**

- Our test plays every one of 100 random words as the secret, and all are found within 10 guesses.
- Simpler heuristics (random pick, "fewest zero matches") usually pass too. Explain why minimax is the safest of them.
- It's the same idea as Mastermind and Wordle solvers.

## Run every solution on this page

All of these are methods in [`java/solutions/Strings.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Strings.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Strings.java
```

```text
--8<-- "java/output/solutions/Strings.txt"
```
