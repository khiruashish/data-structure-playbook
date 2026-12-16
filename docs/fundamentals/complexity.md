# :material-chart-line: Big-O, Time & Space Complexity

## Intuition

Complexity answers one question: **how does cost grow as input grows?** Constant factors and hardware don't matter here, only the shape of the curve.

| Notation | Meaning | Analogy |
|---|---|---|
| **O(f(n))** | Upper bound: grows **no faster** than f | "At most this many hours" |
| **Ω(f(n))** | Lower bound: grows **at least** as fast as f | "At least this many hours" |
| **Θ(f(n))** | Tight bound: both O and Ω | "Exactly this order" |
| **o(f(n))** | Strictly slower than f | — |

!!! note "Formal definition"
    `f(n) = O(g(n))` iff there exist constants `c > 0` and `n₀` such that `0 ≤ f(n) ≤ c·g(n)` for all `n ≥ n₀`.

In interviews, "Big-O" usually means the **tight worst-case bound**, so say "worst case Θ(n log n)" when you can.

## Growth chart

| Big-O | Name | n = 10 | n = 10³ | n = 10⁶ | Example |
|---|---|---|---|---|---|
| O(1) | Constant | 1 | 1 | 1 | Array index, HashMap get (avg) |
| O(log n) | Logarithmic | 3 | 10 | 20 | Binary search, balanced BST |
| O(√n) | Square root | 3 | 31 | 1 000 | Primality by trial division |
| O(n) | Linear | 10 | 10³ | 10⁶ | Linear scan |
| O(n log n) | Linearithmic | 33 | 10⁴ | 2·10⁷ | Merge sort, heap sort |
| O(n²) | Quadratic | 100 | 10⁶ | 10¹² ❌ | Nested loops, bubble sort |
| O(n³) | Cubic | 10³ | 10⁹ | ❌ | Floyd-Warshall, naive matmul |
| O(2ⁿ) | Exponential | 1 024 | ❌ | ❌ | Subsets |
| O(n!) | Factorial | 3.6·10⁶ | ❌ | ❌ | Permutations |

### Constraint → target complexity (≈10⁸ simple ops/second)

| Constraint on n | Acceptable complexity | Typical technique |
|---|---|---|
| n ≤ 10 | O(n!), O(n·2ⁿ) | Permutations, backtracking |
| n ≤ 20 | O(2ⁿ) | Bitmask DP, subsets |
| n ≤ 500 | O(n³) | Floyd-Warshall, interval DP |
| n ≤ 5 000 | O(n²) | 2D DP |
| n ≤ 10⁶ | O(n log n) | Sorting, heap, segment tree |
| n ≤ 10⁸ | O(n) | Two pointers, hashing |
| n > 10⁸ | O(log n) / O(1) | Binary search, math |

!!! tip "Senior-engineer move"
    Read the constraints **before** designing. `n ≤ 10⁵` almost always rules out O(n²) and points to O(n log n) or O(n).

## Rules for computing Big-O

1. **Drop constants**: `O(3n + 5) → O(n)`.
2. **Drop lower-order terms**: `O(n² + n) → O(n²)`.
3. **Sequential steps add**: `O(a) + O(b)`.
4. **Nested steps multiply**: `O(a · b)`.
5. **Different inputs get different variables**: two arrays of sizes `m` and `n` give `O(m + n)`, not `O(n)`.
6. **Logarithm base doesn't matter**: `log₂n = log₁₀n / log₁₀2`.

```java
// O(n) + O(n·m) = O(n·m)
for (int i = 0; i < n; i++) work();              // O(n)
for (int i = 0; i < n; i++)
    for (int j = 0; j < m; j++) work();          // O(n·m)

// O(log n): the variable is halved each iteration
for (int i = n; i > 0; i /= 2) work();

// O(n log n): the outer loop runs log n times, the inner loop n times
for (int i = 1; i < n; i *= 2)
    for (int j = 0; j < n; j++) work();

// O(n) — NOT O(n log n): n + n/2 + n/4 + ... = 2n
for (int i = n; i > 0; i /= 2)
    for (int j = 0; j < i; j++) work();

// O(√n)
for (int i = 1; (long) i * i <= n; i++) work();

// Harmonic series: n/1 + n/2 + ... + n/n = O(n log n)  (sieve-style loops)
for (int i = 1; i <= n; i++)
    for (int j = i; j <= n; j += i) work();
```

## Recurrences & the Master Theorem

For `T(n) = a·T(n/b) + O(nᵈ)` with `a ≥ 1, b > 1`:

| Case | Condition | Result | Example |
|---|---|---|---|
| 1 | d > log_b a | O(nᵈ) | `T(n)=T(n/2)+n` → O(n) |
| 2 | d = log_b a | O(nᵈ log n) | Merge sort `2T(n/2)+n` → O(n log n) |
| 3 | d < log_b a | O(n^(log_b a)) | `8T(n/2)+n²` → O(n³) |

Common recurrences you should recognise on sight:

| Recurrence | Solution | Algorithm |
|---|---|---|
| T(n) = T(n/2) + O(1) | O(log n) | Binary search |
| T(n) = 2T(n/2) + O(1) | O(n) | Tree traversal |
| T(n) = 2T(n/2) + O(n) | O(n log n) | Merge sort |
| T(n) = T(n−1) + O(1) | O(n) | Linear recursion |
| T(n) = T(n−1) + O(n) | O(n²) | Quick sort worst case |
| T(n) = 2T(n−1) + O(1) | O(2ⁿ) | Naive Fibonacci (more precisely O(φⁿ)), Tower of Hanoi |

!!! tip "Recursion-tree rule of thumb"
    Time ≈ **(number of calls) × (work per call)**. Number of calls ≈ **branchesᵈᵉᵖᵗʰ**.

## Space complexity

- **Auxiliary space**: the extra memory your algorithm uses. This is what interviewers usually mean.
- **Total space**: input plus auxiliary.
- **Recursion uses stack space**: depth `d` means O(d) space, even if you allocate nothing else.

| Algorithm | Time | Aux. space | Why |
|---|---|---|---|
| Iterative binary search | O(log n) | O(1) | Only indices |
| Recursive binary search | O(log n) | O(log n) | Call stack |
| Merge sort | O(n log n) | O(n) | Temp array |
| Quick sort | O(n log n) avg | O(log n) avg / O(n) worst | Recursion depth |
| DFS on a tree | O(n) | O(h) | h = height; O(n) when skewed |
| BFS on a tree | O(n) | O(w) | w = max width (up to n/2) |

## Amortized analysis

**Amortized** cost is the average cost per operation over a worst-case **sequence** of operations. It is not an average over random inputs.

**`ArrayList.add`**: capacity grows by about 1.5× when full (`newCap = old + (old >> 1)`). A resize copies `n` elements, but resizes happen only after geometrically spaced adds, so the total copying across `n` adds is O(n). That makes each add **O(1) amortized**.

| Operation | Worst single | Amortized |
|---|---|---|
| `ArrayList.add` | O(n) | O(1) |
| `HashMap.put` (with resize) | O(n) | O(1) |
| Two-stack queue `poll` | O(n) | O(1) |
| Union-Find (path compression + rank) | O(log n) | O(α(n)) ≈ O(1) |

## Best / average / worst case

| Algorithm | Best | Average | Worst | Trigger for the worst case |
|---|---|---|---|---|
| Quick sort | n log n | n log n | n² | Sorted input with a naive pivot |
| Insertion sort | n | n² | n² | Reverse-sorted input |
| HashMap get | 1 | 1 | log n (Java 8+) | All keys collide; the bucket treeifies |
| BST search | log n | log n | n | Skewed tree |

## Interview questions on complexity

1. What is the complexity of `String s = ""; for (...) s += c;` in Java? → **O(n²)**: strings are immutable, so each `+=` copies. Use `StringBuilder`.
2. Why is HashMap lookup O(1) average but not worst? What did Java 8 change? → Buckets treeify into red-black trees once they hold 8 entries (and the table has ≥ 64 slots), which makes the worst case O(log n).
3. Is `T(n)=2T(n/2)+n log n` covered by the Master theorem? → Not by the basic form; the extended version gives **O(n log² n)**.
4. Space complexity of recursive Fibonacci with memoization? → **O(n)** for the memo plus the stack.
5. Why does building a heap take O(n) and not O(n log n)? → Most nodes sit near the bottom and sift down only a short distance: Σ h·n/2^(h+1) = O(n).
6. What is the amortized cost of `ArrayDeque.addLast`? → O(1).
7. Given `n ≤ 2·10⁵`, which complexities are acceptable? → O(n log n) or better.
