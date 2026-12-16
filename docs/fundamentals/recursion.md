# :material-sync: Recursion & the Call Stack

## Intuition

Recursion means solving a problem by **trusting** that the same function already solves a smaller version of it. Every recursive function has:

1. **Base case**: the smallest input, answered directly.
2. **Recursive case**: shrink the input and combine the results.
3. **Progress**: each call moves closer to the base case.

```mermaid
flowchart TD
  F5["fib(5)"] --> F4["fib(4)"] & F3a["fib(3)"]
  F4 --> F3b["fib(3)"] & F2a["fib(2)"]
  F3a --> F2b["fib(2)"] & F1a["fib(1)"]
  F3b --> F2c["fib(2)"] & F1b["fib(1)"]
```

The repeated `fib(3)` and `fib(2)` nodes are **overlapping subproblems**, and that repetition is where dynamic programming comes from.

## Templates

=== "Plain recursion O(2ⁿ)"

    ```java
    static long fib(int n) {
        if (n <= 1) return n;                 // base case
        return fib(n - 1) + fib(n - 2);       // recursive case
    }
    ```

=== "Memoized O(n)"

    ```java
    static long fib(int n, long[] memo) {
        if (n <= 1) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fib(n - 1, memo) + fib(n - 2, memo);
    }
    ```

=== "Iterative O(n) time, O(1) space"

    ```java
    static long fib(int n) {
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }
        return a;
    }
    ```

## Types of recursion

| Type | Example | Space |
|---|---|---|
| Linear | factorial, sum of a list | O(n) |
| Binary / tree | fibonacci, tree traversal | O(depth) |
| Tail | `gcd(a, b) = gcd(b, a % b)` | O(n); **Java does NOT optimize tail calls** |
| Mutual | `isEven` ↔ `isOdd` | O(n) |
| Divide & conquer | merge sort, quick sort | O(log n) |
| Backtracking | permutations, N-Queens | O(depth) + path |

!!! warning "StackOverflowError"
    The default thread stack (around 512 KB–1 MB) handles roughly **10⁴–10⁵ frames**. For deep recursion (a skewed tree, DFS over 10⁶ nodes), convert to an explicit `ArrayDeque` stack, or run the work in `new Thread(null, task, "big", 1L << 28)`.

## Classic recursion problems

```java
// Power in O(log n): fast exponentiation
static long pow(long x, long n, long mod) {
    if (n == 0) return 1 % mod;
    long half = pow(x, n / 2, mod);
    long res = half * half % mod;
    return (n % 2 == 1) ? res * (x % mod) % mod : res;
}

// Tower of Hanoi: 2ⁿ − 1 moves
static void hanoi(int n, char from, char to, char via) {
    if (n == 0) return;
    hanoi(n - 1, from, via, to);
    IO.println("Move disk " + n + " " + from + "→" + to);
    hanoi(n - 1, via, to, from);
}

// Reverse a string recursively (to explain the call stack; StringBuilder is better in practice)
static String reverse(String s) {
    return s.isEmpty() ? s : reverse(s.substring(1)) + s.charAt(0);
}
```

## Problem ladder

| # | Problem | Level | Idea |
|---|---|---|---|
| 509 | Fibonacci Number | <span class="e">Easy</span> | memo / iterative |
| 50 | Pow(x, n) | <span class="m">Medium</span> | fast exponentiation; handle n = MIN_VALUE |
| 206 | Reverse Linked List (recursive) | <span class="e">Easy</span> | trust the recursion |
| 21 | Merge Two Sorted Lists | <span class="e">Easy</span> | pick the smaller head |
| 779 | K-th Symbol in Grammar | <span class="m">Medium</span> | parent relation |
| 894 | All Possible Full Binary Trees | <span class="m">Medium</span> | recursion + memo |
| 241 | Different Ways to Add Parentheses | <span class="m">Medium</span> | divide & conquer |
| 10 | Regular Expression Matching | <span class="h">Hard</span> | recursion → DP |

**Interview follow-ups:** Convert it to iteration. What is the maximum recursion depth? Can you memoize it? What is the space used by the call stack?
