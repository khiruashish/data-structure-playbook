# :material-cube-outline: Data Structures

A data structure is a **contract**: a set of operations and the cost of each. Choosing one means choosing which operations you need to be cheap.

## Master complexity table

| Structure | Access | Search | Insert | Delete | Space | Java |
|---|---|---|---|---|---|---|
| Array | O(1) | O(n) | O(n) | O(n) | O(n) | `int[]`, `ArrayList` |
| Linked list | O(n) | O(n) | O(1)* | O(1)* | O(n) | `LinkedList` / custom |
| Stack / Queue | O(n) | O(n) | O(1) | O(1) | O(n) | `ArrayDeque` |
| Hash table | — | O(1) avg | O(1) avg | O(1) avg | O(n) | `HashMap` |
| BST (unbalanced) | O(log n) avg / O(n) | ↔ | ↔ | ↔ | O(n) | custom |
| Balanced BST | O(log n) | O(log n) | O(log n) | O(log n) | O(n) | `TreeMap` |
| Binary heap | O(1) top | O(n) | O(log n) | O(log n) | O(n) | `PriorityQueue` |
| Trie | — | O(L) | O(L) | O(L) | O(Σ·N·L) | custom |
| Union-Find | — | O(α(n)) | O(α(n)) | — | O(n) | custom |
| Segment tree | — | O(log n) query | O(log n) update | — | O(4n) | custom |
| Fenwick tree | — | O(log n) prefix | O(log n) | — | O(n) | custom |
| Graph (adjacency list) | — | O(V+E) traversal | O(1) edge | O(deg) | O(V+E) | `List<List<Integer>>` |

\* given a reference to the node

## Which structure should I use?

```mermaid
flowchart TD
  Q{What do you need fast?} -->|Lookup by key| H[HashMap]
  Q -->|Ordered keys, floor/ceiling| T[TreeMap]
  Q -->|Repeated min/max| P[PriorityQueue]
  Q -->|LIFO / matching brackets| S[ArrayDeque as stack]
  Q -->|FIFO / BFS| QU[ArrayDeque as queue]
  Q -->|Prefix search on strings| TR[Trie]
  Q -->|Dynamic connectivity| U[Union-Find]
  Q -->|Range query + point update| F[Fenwick / Segment tree]
  Q -->|Relationships between entities| G[Graph]
```

<div class="dsp-grid">
  <a class="dsp-card" href="arrays-strings/"><span class="dsp-tag easy">Basic</span><span class="dsp-icon">▦</span><strong>Arrays & Strings</strong><span class="dsp-desc">Prefix sums, Kadane, matrix, StringBuilder.</span></a>
  <a class="dsp-card" href="linked-list/"><span class="dsp-tag easy">Basic</span><span class="dsp-icon">🔗</span><strong>Linked Lists</strong><span class="dsp-desc">Reversal, fast/slow pointers, merge, cycles.</span></a>
  <a class="dsp-card" href="stacks-queues/"><span class="dsp-tag easy">Basic</span><span class="dsp-icon">🥞</span><strong>Stacks & Queues</strong><span class="dsp-desc">Monotonic stack, deque, min-stack.</span></a>
  <a class="dsp-card" href="hashing/"><span class="dsp-tag easy">Basic</span><span class="dsp-icon">#️⃣</span><strong>Hashing</strong><span class="dsp-desc">HashMap internals, prefix-sum + map.</span></a>
  <a class="dsp-card" href="trees/"><span class="dsp-tag medium">Core</span><span class="dsp-icon">🌳</span><strong>Binary Trees</strong><span class="dsp-desc">Traversals, views, LCA, diameter.</span></a>
  <a class="dsp-card" href="bst/"><span class="dsp-tag medium">Core</span><span class="dsp-icon">🌲</span><strong>BST & Balanced</strong><span class="dsp-desc">Validation, AVL, red-black, TreeMap.</span></a>
  <a class="dsp-card" href="heaps/"><span class="dsp-tag medium">Core</span><span class="dsp-icon">⛰️</span><strong>Heaps</strong><span class="dsp-desc">Top-K, two heaps, k-way merge.</span></a>
  <a class="dsp-card" href="tries/"><span class="dsp-tag medium">Core</span><span class="dsp-icon">🔤</span><strong>Tries</strong><span class="dsp-desc">Autocomplete, word search, XOR trie.</span></a>
  <a class="dsp-card" href="graphs/"><span class="dsp-tag medium">Core</span><span class="dsp-icon">🕸️</span><strong>Graphs</strong><span class="dsp-desc">Representations, BFS, DFS, topo sort.</span></a>
  <a class="dsp-card" href="union-find/"><span class="dsp-tag hard">Advanced</span><span class="dsp-icon">🤝</span><strong>Union-Find</strong><span class="dsp-desc">Path compression, union by rank.</span></a>
  <a class="dsp-card" href="segment-fenwick/"><span class="dsp-tag hard">Advanced</span><span class="dsp-icon">📊</span><strong>Segment / Fenwick</strong><span class="dsp-desc">Range queries, lazy propagation.</span></a>
  <a class="dsp-card" href="advanced/"><span class="dsp-tag hard">Advanced</span><span class="dsp-icon">🚀</span><strong>Advanced</strong><span class="dsp-desc">LRU/LFU, skip list, Bloom filter, sparse table.</span></a>
</div>
