# :material-office-building: Service-Based Companies

Covers **TCS (NQT / Digital / Prime), Infosys (InfyTQ / SP / DSE), Wipro (Elite / Turbo), Accenture, Cognizant (GenC / Next), Capgemini, HCLTech, Tech Mahindra, LTIMindtree, Deloitte, IBM**.

## Typical process

| Stage | Content |
|---|---|
| Aptitude | quantitative, logical reasoning, verbal (often adaptive) |
| Coding round | 1–3 problems, Easy–Medium, on HackerRank, HackerEarth or the company's own platform |
| Technical interview | OOP, DBMS/SQL, OS basics, a project discussion, 1–2 DSA questions on a whiteboard or IDE |
| HR | relocation, shifts, bond, motivation |
| Higher tiers (TCS Digital/Prime, Infosys SP/DSE, Wipro Turbo, Cognizant GenC Next) | **Medium DSA**: DP, graphs, greedy, plus advanced coding |

!!! tip "What wins here"
    Correctness on **all test cases** (edge cases), fast I/O, a strong command of **arrays, strings, patterns and recursion**, plus OOP and SQL fundamentals. Optimal complexity matters most in the higher-tier rounds.

## Level 1: Fundamentals (asked everywhere)

| # | Question | Concept |
|---|---|---|
| 1 | Reverse a number / string | loops, StringBuilder |
| 2 | Check palindrome (number and string) | two pointers |
| 3 | Fibonacci series up to N, N-th Fibonacci | iteration / DP |
| 4 | Factorial (and of large N using BigInteger) | recursion, BigInteger |
| 5 | Prime check; print primes in a range (Sieve of Eratosthenes) | O(√n), sieve |
| 6 | Armstrong, perfect, strong and automorphic numbers | digit math |
| 7 | GCD / LCM (Euclid) | `gcd(a, b) = gcd(b, a % b)` |
| 8 | Swap two numbers without a temp variable | arithmetic / XOR |
| 9 | Sum of digits, count digits, reverse digits | `% 10`, `/ 10` |
| 10 | Decimal ↔ binary / octal / hex conversion | base conversion |
| 11 | Leap year, largest of three, even/odd | conditionals |
| 12 | Star, number and pyramid **pattern printing** (Floyd's triangle, Pascal's triangle, diamond) | nested loops |

## Level 2: Arrays & strings

| # | Question | Optimal |
|---|---|---|
| 13 | Largest / second largest element | O(n) single pass |
| 14 | Reverse an array, rotate by k (left / right) | reversal algorithm, O(n) |
| 15 | Remove duplicates from a sorted array | two pointers |
| 16 | Find the missing number in 1..n | sum or XOR |
| 17 | Find all duplicates / the frequency of each element | HashMap / counting |
| 18 | Move all zeros to the end | two pointers |
| 19 | Pair with a given sum | HashSet, O(n) |
| 20 | [Maximum subarray sum](solutions/intervals-greedy.md#lc-53) | Kadane |
| 21 | Leaders in an array | right-to-left max |
| 22 | [Sort 0s, 1s, 2s](solutions/arrays-hashing.md#lc-75) | Dutch flag |
| 23 | Merge two sorted arrays | two pointers |
| 24 | Matrix addition, multiplication, transpose, spiral print | nested loops |
| 25 | Count vowels, consonants, digits, spaces | char checks |
| 26 | Anagram check, pangram check | counting array |
| 27 | First non-repeating character | LinkedHashMap / count array |
| 28 | Remove duplicate characters from a string | LinkedHashSet |
| 29 | [Reverse the words in a sentence](solutions/strings.md#lc-151) | split + reverse |
| 30 | Longest common prefix | vertical scan |
| 31 | [String compression (`aaabb → a3b2`)](solutions/strings.md#lc-443) | run-length |
| 32 | Toggle case, capitalize each word | `Character` APIs |
| 33 | Check string rotation (`s2` in `s1 + s1`) | contains |
| 34 | [Longest substring without repeating characters](solutions/two-pointers-window.md#lc-3) | sliding window |

## Level 3: Core DSA (Digital / Prime / SP tiers)

| # | Question | Pattern |
|---|---|---|
| 35 | Binary search and its variants (first/last occurrence) | binary search |
| 36 | Implement bubble, selection, insertion, merge and quick sort | sorting |
| 37 | Reverse a linked list, find its middle, detect a loop | linked list |
| 38 | Implement a stack/queue with arrays; balanced parentheses | stack |
| 39 | Next greater element | monotonic stack |
| 40 | Tree traversals, height, level order | trees |
| 41 | BFS / DFS of a graph, count connected components | graphs |
| 42 | 0/1 knapsack, LCS, coin change | DP |
| 43 | Minimum platforms needed at a railway station | sort + two pointers |
| 44 | Activity selection / job sequencing with deadlines | greedy |
| 45 | Book allocation / aggressive cows | binary search on answer |
| 46 | Count inversions | merge sort |
| 47 | [Longest palindromic substring](solutions/strings.md#lc-5) | expand around center |
| 48 | [Stock buy/sell for maximum profit](solutions/intervals-greedy.md#lc-121) | greedy |
| 49 | [Trapping rainwater](solutions/two-pointers-window.md#lc-42) | two pointers |
| 50 | [N-Queens / rat in a maze](solutions/backtracking.md#lc-51) | backtracking |

## Frequently reported company-specific themes

| Company | Themes |
|---|---|
| **TCS NQT / Digital** | number theory, string manipulation, array rotation, "chocolate distribution", "toggle bits", DP in the Digital and Prime tiers |
| **Infosys (SP / DSE / HackWithInfy)** | Medium–Hard DP and graphs, greedy, bit manipulation, often heavier than other service companies |
| **Wipro (NLTH / Elite / Turbo)** | arrays, strings, matrices, pattern printing, basic recursion |
| **Accenture** | function-completion style problems (fix or complete a given function), arrays, strings, simple math |
| **Cognizant (GenC / Next)** | arrays, strings, basic DP, SQL queries, debugging snippets |
| **Capgemini** | pseudo-code output prediction, game-based aptitude, simple coding |
| **HCLTech / Tech Mahindra** | basic programs, OOP concepts, SQL joins |
| **Deloitte / IBM** | arrays, strings, SQL, scenario-based technical questions |

## Technical interview theory (Java focus)

??? question "OOP and Java questions you will be asked"
    1. The four pillars of OOP, with real examples.
    2. Overloading vs overriding; can you override a static or private method? (No: static methods are hidden, private methods aren't inherited.)
    3. Abstract class vs interface (Java 8+ default/static methods, Java 9 private methods, sealed interfaces in Java 17+).
    4. `==` vs `.equals()`, and the `hashCode` contract.
    5. `String` vs `StringBuilder` vs `StringBuffer`.
    6. Why is `String` immutable? (string pool, security, caching the hash, thread safety)
    7. `final`, `finally`, `finalize` (`finalize` is deprecated for removal).
    8. Checked vs unchecked exceptions; try-with-resources.
    9. `ArrayList` vs `LinkedList`, `HashMap` vs `TreeMap` vs `LinkedHashMap`, `HashMap` vs `ConcurrentHashMap`.
    10. How does `HashMap` work internally? (see [Hashing](../data-structures/hashing.md))
    11. JVM memory: heap, stack, metaspace; garbage collectors (G1 is the default, ZGC is generational since Java 21).
    12. Threads: `Runnable` vs `Callable`, `synchronized`, `volatile`, deadlock, **virtual threads (Java 21)**.
    13. What's new in Java 17/21/25: records, sealed classes, pattern matching, text blocks, virtual threads.

??? question "DBMS / SQL"
    - Normalization (1NF to BCNF), ACID, indexing (B+ trees), joins.
    - Find the 2nd/Nth highest salary, delete duplicate rows, employees earning more than their manager.
    - `GROUP BY` + `HAVING`, `WHERE` vs `HAVING`, `DELETE` vs `TRUNCATE` vs `DROP`.

??? question "OS & networks"
    - Process vs thread, deadlock conditions (Coffman), paging vs segmentation, scheduling algorithms.
    - The OSI vs TCP/IP models, TCP vs UDP, what happens when you type a URL.

## Sample solved: Minimum Platforms (a service-company classic)

```java
// arrival/departure times as HHMM integers. O(n log n)
static int minPlatforms(int[] arr, int[] dep) {
    Arrays.sort(arr); Arrays.sort(dep);
    int i = 0, j = 0, cur = 0, best = 0;
    while (i < arr.length) {
        if (arr[i] <= dep[j]) { cur++; i++; best = Math.max(best, cur); }
        else { cur--; j++; }
    }
    return best;
}
```
