# :material-lightning-bolt: One-Page Cheat Sheet

## Complexity quick reference

| Structure / algorithm | Time | Space |
|---|---|---|
| Array access / ArrayList add | O(1) / O(1)* | O(n) |
| HashMap get/put | O(1) avg, O(log n) worst | O(n) |
| TreeMap ops | O(log n) | O(n) |
| PriorityQueue offer/poll/peek | O(log n) / O(log n) / O(1) | O(n) |
| Heapify | O(n) | O(1) |
| BFS / DFS | O(V + E) | O(V) |
| Dijkstra (heap) | O((V+E) log V) | O(V) |
| Bellman-Ford | O(VE) | O(V) |
| Floyd-Warshall | O(V³) | O(V²) |
| Kruskal / Prim | O(E log E) / O(E log V) | O(V) |
| Topological sort | O(V + E) | O(V) |
| Union-Find | O(α(n)) | O(n) |
| Binary search | O(log n) | O(1) |
| Merge / Heap / Quick sort | n log n / n log n / n log n avg (n² worst) | n / 1 / log n |
| Counting / Radix sort | O(n + k) / O(d(n + b)) | O(k) / O(n + b) |
| KMP / Z | O(n + m) | O(m) / O(n + m) |
| Segment tree / Fenwick | O(log n) per op | O(n) |
| Trie insert/search | O(L) | O(N·L) |
| Subsets / permutations | O(n·2ⁿ) / O(n·n!) | O(n) |

\* amortized

## Pattern → template trigger

| If you see… | Think… |
|---|---|
| sorted array + target | two pointers / binary search |
| "longest/shortest substring with…" | sliding window |
| subarray sum with negatives | prefix sum + HashMap |
| "next greater/smaller" | monotonic stack |
| "k-th largest / top k" | heap of size k |
| "minimum maximum" / "can we do it with X?" | binary search on the answer |
| "all combinations / permutations" | backtracking |
| "number of ways" / "min cost" with choices | DP |
| shortest steps in an unweighted graph | BFS |
| dependencies / prerequisites | topological sort |
| "connected?" with dynamic edges | Union-Find |
| prefix matching over many words | Trie |
| range query + update | Fenwick / segment tree |
| intervals | sort by start (merge) or end (max non-overlapping) |
| linked list cycle or middle | fast/slow pointers |

## Java snippets

```java
Map<K, V> m = new HashMap<>();        m.merge(k, 1, Integer::sum);  m.getOrDefault(k, 0);
m.computeIfAbsent(k, _ -> new ArrayList<>()).add(v);
Deque<Integer> st = new ArrayDeque<>(); st.push(x); st.pop(); st.peek();
Queue<Integer> q = new ArrayDeque<>();  q.offer(x); q.poll(); q.peek();
PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
TreeMap<Integer,Integer> tm = new TreeMap<>(); tm.floorKey(x); tm.ceilingKey(x);
Arrays.sort(arr, (a, b) -> Integer.compare(a[1], b[1]));
Arrays.fill(dp, Integer.MAX_VALUE);   int[][] grid = new int[m][n];
String s = sb.reverse().toString();   char[] cs = s.toCharArray(); String.valueOf(cs);
list.getFirst(); list.getLast(); list.removeLast(); list.reversed();   // Java 21+
int mid = lo + (hi - lo) / 2;         long safe = (long) a * b;
```

## Edge-case checklist

- [ ] Empty input / null / a single element
- [ ] All duplicates / all identical values
- [ ] Negative numbers / zero
- [ ] Integer overflow (`Integer.MAX_VALUE`, `Math.abs(MIN_VALUE)`)
- [ ] Already sorted / reverse sorted
- [ ] Disconnected graph / self-loops / cycles
- [ ] Very deep recursion (stack overflow beyond about 10⁴ frames)
- [ ] Off-by-one errors at the boundaries
