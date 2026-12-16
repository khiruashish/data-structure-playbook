# :material-language-java: Modern Java (25 LTS) for DSA

Java 25 (LTS, September 2025) is the baseline for this playbook. Every snippet also compiles on **Java 21** unless it is marked :material-star: 25.

## Features that make DSA code cleaner

### Compact source files & instance `main` :material-star: 25

```java
// Main.java — run with:  java Main.java
void main() {
    int[] a = {5, 2, 9, 1};
    java.util.Arrays.sort(a);
    IO.println(java.util.Arrays.toString(a)); // java.lang.IO, new in 25
}
```

### Records: immutable tuples for pairs, edges and states

```java
record Edge(int to, int weight) {}
record State(int node, long dist) implements Comparable<State> {
    public int compareTo(State o) { return Long.compare(dist, o.dist); }
}
var pq = new PriorityQueue<State>();
pq.add(new State(0, 0));
```

Records come with `equals`/`hashCode`, so they work as **HashMap keys** with no boilerplate: `record Point(int r, int c) {}`.

### Sealed interfaces + pattern matching for `switch` (21)

Algebraic data types are a natural fit for expression trees and for AST or command problems:

```java
sealed interface Expr permits Num, Add, Mul {}
record Num(int v) implements Expr {}
record Add(Expr l, Expr r) implements Expr {}
record Mul(Expr l, Expr r) implements Expr {}

static int eval(Expr e) {
    return switch (e) {                     // exhaustive: no default needed
        case Num(var v)        -> v;        // record pattern
        case Add(var l, var r) -> eval(l) + eval(r);
        case Mul(var l, var r) -> eval(l) * eval(r);
    };
}
```

### Sequenced collections (21)

```java
List<Integer> list = new ArrayList<>(List.of(1, 2, 3));
list.getFirst(); list.getLast();           // instead of get(0), get(size-1)
list.reversed();                            // reversed view, O(1)
Deque<Integer> dq = new ArrayDeque<>();
dq.addFirst(1); dq.addLast(2);
LinkedHashMap<String,Integer> lru = new LinkedHashMap<>();
lru.firstEntry(); lru.pollLastEntry(); lru.putFirst("k", 1);
```

### Unnamed variables `_` (22)

```java
for (int _ : new int[3]) count++;
map.forEach((_, v) -> total += v);
```

### Stream Gatherers (24) :material-star: 25

```java
// sliding windows of size 3, a common interview helper
List<List<Integer>> windows = Stream.of(1,2,3,4,5)
        .gather(Gatherers.windowSliding(3))
        .toList();   // [[1,2,3],[2,3,4],[3,4,5]]
```

!!! warning "Streams in interviews"
    Streams are expressive, but loops are **faster and easier to reason about** for hot paths. In interviews, use loops for the core algorithm and streams only for setup or output formatting.

## Collections cheat sheet (with complexities)

| Need | Use | Key ops | Complexity |
|---|---|---|---|
| Dynamic array | `ArrayList<E>` | get/set, add (end), remove(i) | O(1), O(1)*, O(n) |
| Stack / Queue / Deque | `ArrayDeque<E>` | push/pop/offer/poll/peek | O(1)* |
| Hash set / map | `HashSet`, `HashMap` | add/contains/get/put | O(1) avg |
| Insertion order / LRU | `LinkedHashMap` (accessOrder=true) | get/put | O(1) |
| Sorted map / set | `TreeMap`, `TreeSet` (red-black) | put/get/floor/ceiling/higher/lower | O(log n) |
| Min / max heap | `PriorityQueue<E>` | offer/poll, peek | O(log n), O(1) |
| Remove arbitrary from heap | `PriorityQueue.remove(o)` | — | O(n) ⚠️ (use a TreeMap or lazy deletion) |
| Bit set | `BitSet` | set/get/cardinality | O(1), O(n/64) |
| Thread-safe map | `ConcurrentHashMap` | get/put/compute | O(1) avg |
| Immutable | `List.of`, `Map.of`, `Set.of` | — | Nulls not allowed |

\* amortized

!!! danger "Avoid in new code"
    `Stack` (synchronized, extends Vector), `Vector`, `Hashtable`, and `LinkedList` as a list (O(n) get, poor cache locality). Use `ArrayDeque`, `ArrayList` and `HashMap`.

## JDK internals interviewers ask about

| Class | Internals |
|---|---|
| `HashMap` | Array of buckets, default capacity 16, load factor 0.75. Hash is `h ^ (h >>> 16)`, index is `hash & (n-1)`. A bucket **treeifies** into a red-black tree once it holds 8 entries and the table has ≥ 64 slots, and untreeifies at 6. Resize doubles the table and splits each bucket into lo/hi lists. |
| `ArrayList` | `Object[]`, grows ×1.5. `remove(i)` shifts with `System.arraycopy`. |
| `Arrays.sort(int[])` | **Dual-Pivot Quicksort**, O(n log n) expected. Not stable (stability is meaningless for primitives anyway). |
| `Arrays.sort(Object[])`, `Collections.sort` | **TimSort**: stable, O(n log n) worst, O(n) on already-sorted runs. |
| `PriorityQueue` | Binary min-heap in an array; `new PriorityQueue<>(Collection)` heapifies in O(n). |
| `TreeMap` | Red-black tree; height ≤ 2·log₂(n+1). |
| `String` | Immutable; compact strings (Latin-1 byte[] when possible); `hashCode` cached. |
| `ConcurrentHashMap` | CAS plus a lock per bin (no segments since Java 8); `computeIfAbsent` is atomic. |

## Idioms you will type in every interview

```java
// frequency map
Map<Character, Integer> freq = new HashMap<>();
for (char c : s.toCharArray()) freq.merge(c, 1, Integer::sum);

// adjacency list
Map<Integer, List<Integer>> g = new HashMap<>();
g.computeIfAbsent(u, _ -> new ArrayList<>()).add(v);

// max-heap
var maxHeap = new PriorityQueue<Integer>(Comparator.reverseOrder());

// sort intervals by start, then end descending
Arrays.sort(iv, Comparator.<int[]>comparingInt(a -> a[0]).thenComparingInt(a -> -a[1]));

// avoid overflow
int mid = lo + (hi - lo) / 2;              // or (lo + hi) >>> 1
long prod = (long) a * b;
int cmp = Integer.compare(a, b);           // never "a - b" in comparators

// 4-directional grid moves
int[][] DIRS = {{1,0},{-1,0},{0,1},{0,-1}};

// fast input for competitive-style tests
var br = new BufferedReader(new InputStreamReader(System.in));
```

!!! bug "Classic Java pitfalls"
    - `Integer == Integer` compares references; values are cached only in -128..127. Use `.equals` or unbox.
    - `list.remove(1)` on a `List<Integer>` removes **index** 1. Use `list.remove(Integer.valueOf(1))` to remove the value.
    - `Arrays.asList(int[])` gives `List<int[]>`. Use `IntStream.of(arr).boxed().toList()`.
    - `Math.abs(Integer.MIN_VALUE)` is still negative.
    - Modifying a collection while iterating over it throws `ConcurrentModificationException`; use `Iterator.remove` or `removeIf`.
