# :material-rocket: Advanced Data Structures & Design

These come up in **senior (SDE-2 and above)** and "design a data structure" rounds.

## LRU Cache: O(1) get/put (asked at nearly every company)

**Idea:** a HashMap gives O(1) lookup and a doubly linked list gives O(1) recency updates. The head is the most recent entry and the tail the least recent.

=== "From scratch (what interviewers want)"

    ```java
    class LRUCache {
        private static final class Node { int key, val; Node prev, next; Node(int k, int v) { key = k; val = v; } }
        private final int cap;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);   // sentinels

        LRUCache(int capacity) { cap = capacity; head.next = tail; tail.prev = head; }

        public int get(int key) {
            Node n = map.get(key);
            if (n == null) return -1;
            remove(n); addFront(n);
            return n.val;
        }
        public void put(int key, int value) {
            Node n = map.get(key);
            if (n != null) { n.val = value; remove(n); addFront(n); return; }
            if (map.size() == cap) { Node lru = tail.prev; remove(lru); map.remove(lru.key); }
            n = new Node(key, value); map.put(key, n); addFront(n);
        }
        private void remove(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
        private void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; }
    }
    ```

=== "LinkedHashMap (production)"

    ```java
    class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int cap;
        LRUCache(int cap) { super(16, 0.75f, true); this.cap = cap; }   // accessOrder = true
        @Override protected boolean removeEldestEntry(Map.Entry<K, V> e) { return size() > cap; }
    }
    ```

**Follow-ups:** make it thread-safe (a lock or `ConcurrentHashMap` plus `ConcurrentLinkedDeque`; Caffeine in production), add a TTL, or distribute it with consistent hashing.

## LFU Cache: O(1)

Keep `key → node`, `freq → LinkedHashSet<key>`, and a `minFreq` value. On access, move the key from bucket `f` to `f+1`. When `f` was `minFreq` and its bucket empties, increment `minFreq`. On insert, set `minFreq = 1`.

```java
class LFUCache {
    private final int cap; private int minFreq;
    private final Map<Integer, int[]> kv = new HashMap<>();                 // key -> {value, freq}
    private final Map<Integer, LinkedHashSet<Integer>> buckets = new HashMap<>();

    LFUCache(int capacity) { cap = capacity; }

    public int get(int key) {
        int[] e = kv.get(key);
        if (e == null) return -1;
        touch(key, e);
        return e[0];
    }
    public void put(int key, int value) {
        if (cap == 0) return;
        int[] e = kv.get(key);
        if (e != null) { e[0] = value; touch(key, e); return; }
        if (kv.size() == cap) {
            var set = buckets.get(minFreq);
            int evict = set.iterator().next();       // least recently used within the min frequency
            set.remove(evict); kv.remove(evict);
        }
        kv.put(key, new int[]{value, 1});
        buckets.computeIfAbsent(1, _ -> new LinkedHashSet<>()).add(key);
        minFreq = 1;
    }
    private void touch(int key, int[] e) {
        var set = buckets.get(e[1]);
        set.remove(key);
        if (set.isEmpty() && e[1] == minFreq) minFreq++;
        e[1]++;
        buckets.computeIfAbsent(e[1], _ -> new LinkedHashSet<>()).add(key);
    }
}
```

## Skip list: probabilistic balanced "BST" made of linked lists

Multiple levels of sorted linked lists, where each node is promoted to the next level with probability ½. Search, insert and delete are **expected O(log n)**. It is used in Redis sorted sets and in Java's `ConcurrentSkipListMap`, where it allows lock-free concurrency.

## Bloom filter: probabilistic set membership

A bit array of size `m` with `k` hash functions. `add` sets k bits, and `mightContain` checks all k. It gives **false positives but never false negatives**, in O(k) time with a tiny amount of memory. The false-positive rate is about `(1 − e^(−kn/m))^k`. It is used in Cassandra and HBase SSTables and in Chrome's old safe-browsing checks.

```java
class BloomFilter {
    private final BitSet bits; private final int m, k;
    BloomFilter(int m, int k) { this.m = m; this.k = k; bits = new BitSet(m); }
    private int h(Object o, int i) { int h1 = o.hashCode(), h2 = (h1 >>> 16) | 1; return Math.floorMod(h1 + i * h2, m); }
    void add(Object o) { for (int i = 0; i < k; i++) bits.set(h(o, i)); }
    boolean mightContain(Object o) { for (int i = 0; i < k; i++) if (!bits.get(h(o, i))) return false; return true; }
}
```

## Other structures worth knowing

| Structure | One-liner | Complexity | Where it's used |
|---|---|---|---|
| Consistent hashing ring | `TreeMap<hash, node>` with virtual nodes; `ceilingEntry` routes a key | O(log n) | DynamoDB, Cassandra, CDNs |
| Monotonic queue | deque keeping candidates in order | O(1) amortized | sliding-window extremes |
| Deque-based 0-1 BFS | push weight-0 edges to the front | O(V+E) | grids with free moves |
| Suffix array + LCP | sorted suffixes | O(n log n) | substring search, longest repeated substring |
| Rope | tree of string fragments | O(log n) edit | text editors |
| Interval tree | BST keyed by start, augmented with max end | O(log n + k) | calendar overlap queries |
| Circular buffer | fixed array with head/tail mod n | O(1) | logging, rate limiters |
| Count-Min sketch | d × w counters | O(d) | heavy hitters at scale |
| HyperLogLog | register maxima of leading zeros | O(1) | distinct count (Redis PFCOUNT) |

## Design-a-structure problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 146 | LRU Cache | <span class="m">Medium</span> | Amazon, Microsoft, Google, Meta, everyone |
| 460 | LFU Cache | <span class="h">Hard</span> | Amazon, Google |
| 380 | Insert Delete GetRandom O(1) | <span class="m">Medium</span> | Meta, Amazon |
| 355 | Design Twitter | <span class="m">Medium</span> | Amazon, X |
| 362 | Design Hit Counter | <span class="m">Medium</span> | Dropbox, Google |
| 981 | Time Based Key-Value Store | <span class="m">Medium</span> | Google, Netflix |
| 1206 | Design Skiplist | <span class="h">Hard</span> | Google |
| 432 | All O(1) Data Structure | <span class="h">Hard</span> | Amazon, LinkedIn |
| 1032 | Stream of Characters | <span class="h">Hard</span> | Google (reverse trie) |
