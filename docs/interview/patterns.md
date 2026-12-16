# :material-puzzle: The 20 Coding Patterns

Once you recognise the pattern, the solution usually follows. Use the **trigger words** to name the pattern within the first 5 minutes.

| # | Pattern | Trigger words / signals | Core technique | Complexity | Canonical problems |
|---|---|---|---|---|---|
| 1 | **Two Pointers** | sorted array, pair or triplet sum, palindrome | `l`/`r` moving inward | O(n) | 167, [15](solutions/two-pointers-window.md#lc-15), [11](solutions/two-pointers-window.md#lc-11), [42](solutions/two-pointers-window.md#lc-42) |
| 2 | **Fast & Slow Pointers** | cycle, middle, linked list, "happy number" | 1× and 2× speed | O(n) | 141, [142](solutions/linked-lists.md#lc-142), 876, 202 |
| 3 | **Sliding Window** | contiguous subarray/substring, longest/shortest with a condition | expand right, shrink left | O(n) | [3](solutions/two-pointers-window.md#lc-3), [76](solutions/two-pointers-window.md#lc-76), 424, [239](solutions/two-pointers-window.md#lc-239) |
| 4 | **Prefix Sum + Hash** | subarray sum = K, equal 0s and 1s, negatives allowed | `count[pre − k]` | O(n) | [560](solutions/arrays-hashing.md#lc-560), 525, 974 |
| 5 | **Merge Intervals** | overlapping, schedule, meeting rooms | sort by start or end | O(n log n) | [56](solutions/intervals-greedy.md#lc-56), [57](solutions/intervals-greedy.md#lc-57), 435, [253](solutions/intervals-greedy.md#lc-253) |
| 6 | **Cyclic Sort** | numbers in the range 1..n, missing/duplicate | place `a[i]` at index `a[i]−1` | O(n) | 268, 448, [41](solutions/arrays-hashing.md#lc-41), 287 |
| 7 | **In-place List Reversal** | reverse a sublist, k-group | 3 pointers + dummy | O(n) | [206](solutions/linked-lists.md#lc-206), 92, [25](solutions/linked-lists.md#lc-25) |
| 8 | **Monotonic Stack** | next greater/smaller, span, histogram | increasing or decreasing stack | O(n) | [739](solutions/stacks.md#lc-739), [84](solutions/stacks.md#lc-84), [901](solutions/stacks.md#lc-901), [42](solutions/two-pointers-window.md#lc-42) |
| 9 | **Tree BFS** | level by level, min depth, views, zigzag | queue + level size | O(n) | 102, [103](solutions/trees.md#lc-103), [199](solutions/trees.md#lc-199), 111 |
| 10 | **Tree DFS** | path sums, height, LCA, diameter | recursion returning info upward | O(n) | 112, [124](solutions/trees.md#lc-124), [236](solutions/trees.md#lc-236), 543 |
| 11 | **Two Heaps** | median, balance small/large halves | max-heap + min-heap | O(log n) per op | [295](solutions/heaps.md#lc-295), 480, 502 |
| 12 | **Subsets / Backtracking** | all combinations or permutations, "generate all" | choose → explore → unchoose | O(2ⁿ), O(n!) | 78, 46, 39, [51](solutions/backtracking.md#lc-51) |
| 13 | **Modified Binary Search** | sorted/rotated, "minimum maximum", monotonic | template + answer space | O(log n) | [33](solutions/binary-search.md#lc-33), 153, [875](solutions/binary-search.md#lc-875), [410](solutions/binary-search.md#lc-410) |
| 14 | **Top-K Elements** | k largest, smallest, frequent, closest | heap of size k / quickselect | O(n log k) | [215](solutions/heaps.md#lc-215), [347](solutions/heaps.md#lc-347), [973](solutions/heaps.md#lc-973) |
| 15 | **K-way Merge** | k sorted lists or arrays, smallest range | min-heap of heads | O(N log k) | [23](solutions/linked-lists.md#lc-23), 378, 632 |
| 16 | **Topological Sort** | prerequisites, ordering, dependencies | Kahn's in-degree BFS | O(V+E) | [207](solutions/graphs.md#lc-207), 210, [269](solutions/graphs.md#lc-269) |
| 17 | **Graph BFS/DFS + Union-Find** | islands, connected, regions, shortest steps | flood fill / BFS / DSU | O(V+E) | [200](solutions/graphs.md#lc-200), [127](solutions/graphs.md#lc-127), [547](solutions/graphs.md#lc-547), 721 |
| 18 | **Dynamic Programming** | count ways, min/max cost, "can you reach", optimal | state + transition | varies | [70](solutions/dynamic-programming.md#lc-70), [322](solutions/dynamic-programming.md#lc-322), [300](solutions/dynamic-programming.md#lc-300), [72](solutions/dynamic-programming.md#lc-72) |
| 19 | **Greedy** | earliest finish, max reach, local choice | sort + single pass | O(n log n) | [55](solutions/intervals-greedy.md#lc-55), 435, 134 |
| 20 | **Trie / Bit Manipulation** | prefix, dictionary, XOR maximum, single number | trie nodes / bit tricks | O(L), O(n) | 208, [212](solutions/backtracking.md#lc-212), 421, 136 |

## Decision flowchart

```mermaid
flowchart TD
  S[Read the problem] --> Q1{Input sorted<br/>or can be sorted?}
  Q1 -->|yes, pair/target| TP[Two pointers / binary search]
  Q1 -->|no| Q2{Contiguous<br/>subarray / substring?}
  Q2 -->|yes, no negatives| SW[Sliding window]
  Q2 -->|yes, negatives| PS[Prefix sum + hash]
  Q2 -->|no| Q3{Tree or graph?}
  Q3 -->|tree| TD[Tree DFS / BFS]
  Q3 -->|graph, shortest| BFS[BFS / Dijkstra]
  Q3 -->|graph, ordering| TOPO[Topological sort]
  Q3 -->|no| Q4{Generate ALL<br/>combinations?}
  Q4 -->|yes| BT[Backtracking]
  Q4 -->|no| Q5{Optimal count/min/max<br/>with overlapping choices?}
  Q5 -->|yes| DP[Dynamic programming]
  Q5 -->|no| Q6{K-th / top K?}
  Q6 -->|yes| HEAP[Heap / quickselect]
  Q6 -->|no| GR[Greedy or hashing]
```

## Cyclic sort template (the pattern people forget)

```java
// First Missing Positive (LC 41): O(n) time, O(1) space
static int firstMissingPositive(int[] a) {
    int n = a.length;
    for (int i = 0; i < n; i++)
        while (a[i] > 0 && a[i] <= n && a[a[i] - 1] != a[i]) {
            int j = a[i] - 1; int t = a[i]; a[i] = a[j]; a[j] = t;   // put a[i] at its home
        }
    for (int i = 0; i < n; i++) if (a[i] != i + 1) return i + 1;
    return n + 1;
}
```
