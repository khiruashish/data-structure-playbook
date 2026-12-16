# :material-cube-outline: Design: Solved Interview Questions

"Design a data structure" questions are about **combining** two structures so each covers the other's weak operation. State the required complexity of each operation first; the combination usually follows from that.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 146 | [LRU Cache](#lc-146) | <span class="m">Medium</span> | HashMap + doubly linked list | O(1) per operation | Amazon, Microsoft, Apple |
| 380 | [Insert Delete GetRandom O(1)](#lc-380) | <span class="m">Medium</span> | ArrayList + HashMap (swap-remove) | O(1) average | Microsoft, Apple |
| 460 | [LFU Cache](#lc-460) | <span class="h">Hard</span> | Three hash maps + frequency buckets | O(1) per operation | Microsoft |
| 981 | [Time Based Key-Value Store](#lc-981) | <span class="m">Medium</span> | HashMap of TreeMaps (floor lookup) | O(log n) per operation | Google |
| 232 | [Implement Queue using Stacks](#lc-232) | <span class="e">Easy</span> | Two stacks (amortised transfer) | amortised O(1) | Microsoft |
| 528 | [Random Pick with Weight](#lc-528) | <span class="m">Medium</span> | Prefix sums + binary search | build O(n), pick O(log n) | Meta |
| 359 | [Logger Rate Limiter](#lc-359) | <span class="e">Easy</span> | Hash map of next allowed time | O(1) | Google |
| 362 | [Design Hit Counter](#lc-362) | <span class="m">Medium</span> | Ring buffer of 300 buckets | O(1) hit, O(300) getHits | Google |
| 642 | [Design Search Autocomplete System](#lc-642) | <span class="h">Hard</span> | Trie with per-node counts | insert O(L); query O(k log k) | Google |
| 1146 | [Snapshot Array](#lc-1146) | <span class="m">Medium</span> | Per-index history + binary search | O(log k) set/get, O(1) snap | Google |
| 2034 | [Stock Price Fluctuation](#lc-2034) | <span class="m">Medium</span> | Hash map + sorted multiset | O(log n) update, O(log n) max/min | Google |

## 146. LRU Cache {#lc-146}

<span class="m">Medium</span> · **Pattern:** HashMap + doubly linked list · **Asked at:** Amazon, Microsoft, Apple

**Problem.** Build a fixed-capacity cache where `get` and `put` are O(1) and the least recently used key is evicted when it's full.

**Brute force.** A list ordered by use: O(n) to find and move an entry.

**Key insight.** A **HashMap** finds a node in O(1). A **doubly linked list** ordered by recency moves or removes a node in O(1). Most recent sits next to the head and the LRU entry next to the tail. Each node stores its key so eviction can delete it from the map.

**Approach.**

1. `get`: look up the node, move it to the front, return its value (-1 if missing).
2. `put`: if the key exists, update it and move it to the front. Otherwise, if the cache is full, remove `tail.prev` from both the list and the map, then insert at the front.
3. Sentinel head and tail nodes remove every null check.

```java
--8<-- "java/solutions/Design.java:lruCache"
```

**Complexity.** Time **O(1) per operation** · Space **O(capacity)**

**Edge cases & follow-ups.**

- Mention `LinkedHashMap(cap, 0.75f, true)` with `removeEldestEntry`. That's the production answer, but interviewers usually want the hand-built version.
- LFU Cache (LC 460): frequency buckets of linked lists plus a `minFreq` counter.
- Thread safety: lock striping, or `ConcurrentHashMap` plus an approximate LRU.

## 380. Insert Delete GetRandom O(1) {#lc-380}

<span class="m">Medium</span> · **Pattern:** ArrayList + HashMap (swap-remove) · **Asked at:** Microsoft, Apple

**Problem.** Support `insert`, `remove` and `getRandom` (uniformly random), all in O(1) on average.

**Brute force.** A HashSet has no O(1) random access. An ArrayList has O(n) removal from the middle.

**Key insight.** Use an ArrayList for O(1) random indexing plus a map from value to index. To delete from the middle in O(1), **move the last element into the hole** and drop the last slot, updating that element's index in the map.

**Approach.**

1. `insert`: return false if the value exists; otherwise append it and record its index.
2. `remove`: look up the index i, pop the last element, and put it at i if i is still in range.
3. `getRandom`: `list.get(random.nextInt(size))`.

```java
--8<-- "java/solutions/Design.java:randomizedSet"
```

**Complexity.** Time **O(1) average** · Space **O(n)**

**Edge cases & follow-ups.**

- Removing the last element itself: don't write it back (the `i < size` check).
- With duplicates allowed (LC 381): map each value to a **set** of indices.

## 460. LFU Cache {#lc-460}

<span class="h">Hard</span> · **Pattern:** Three hash maps + frequency buckets · **Asked at:** Microsoft

**Problem.** Build a fixed-capacity cache that evicts the **least frequently used** key, breaking ties by least recently used. `get` and `put` should be O(1).

**Brute force.** A heap ordered by (frequency, time): O(log n) per operation.

**Key insight.** Group the keys into **buckets by frequency**. Each bucket is a `LinkedHashSet`, which preserves insertion order, so its first key is the least recently used. A `minFreq` counter points at the bucket to evict from. A new key always resets `minFreq` to 1.

**Approach.**

1. Maps: key→value, key→freq, freq→LinkedHashSet of keys.
2. `touch(key)`: move it from bucket f to f + 1; if bucket f is now empty and was `minFreq`, increase `minFreq`.
3. `put` of a new key when full: evict the first key in the `minFreq` bucket, then insert with frequency 1.

```java
--8<-- "java/solutions/Design.java:lfuCache"
```

**Complexity.** Time **O(1) per operation** · Space **O(capacity)**

**Edge cases & follow-ups.**

- Capacity 0 must ignore every put.
- Updating an existing key's value also counts as a use.
- Compare it with LRU (LC 146): LFU = LRU inside each frequency bucket.

## 981. Time Based Key-Value Store {#lc-981}

<span class="m">Medium</span> · **Pattern:** HashMap of TreeMaps (floor lookup) · **Asked at:** Google

**Problem.** `set(key, value, t)`; `get(key, t)` returns the value with the largest timestamp ≤ t.

**Brute force.** Store a list per key and scan it backwards on each get: O(n) per get.

**Key insight.** Each key keeps its versions sorted by timestamp, so `get` is a **floor** lookup. A `TreeMap` gives `floorEntry` in O(log n). On LeetCode timestamps only increase, so a list plus binary search works too.

**Approach.**

1. `set`: `store[key].put(t, value)`.
2. `get`: `floorEntry(t)` → its value, or "" if there isn't one.

```java
--8<-- "java/solutions/Design.java:timeMap"
```

**Complexity.** Time **O(log n) per operation** · Space **O(n)**

**Edge cases & follow-ups.**

- A get before the first set → "".
- This is the basis of MVCC-style versioned storage; Snapshot Array (LC 1146) is a close cousin.

## 232. Implement Queue using Stacks {#lc-232}

<span class="e">Easy</span> · **Pattern:** Two stacks (amortised transfer) · **Asked at:** Microsoft

**Problem.** Build a FIFO queue using only stack operations.

**Brute force.** Move everything to the other stack and back on every push: O(n) per push.

**Key insight.** Push onto `in`. Pop from `out`, refilling it from `in` **only when it's empty**. Transferring reverses the order once, which is exactly FIFO. Each element is moved at most once.

**Approach.**

1. `push`: `in.push(x)`.
2. `peek` and `pop`: if `out` is empty, move everything from `in` to `out`; then use `out`'s top.

```java
--8<-- "java/solutions/Design.java:myQueue"
```

**Complexity.** Time **amortised O(1)** · Space **O(n)**

**Edge cases & follow-ups.**

- Refilling while `out` still has elements breaks the order.
- The reverse question (LC 225, a stack from queues) rotates the queue after each push.

## 528. Random Pick with Weight {#lc-528}

<span class="m">Medium</span> · **Pattern:** Prefix sums + binary search · **Asked at:** Meta

**Problem.** Pick index i with probability `w[i] / sum(w)`.

**Brute force.** Expand each index into `w[i]` slots and pick a random slot: O(sum) memory.

**Key insight.** Prefix sums turn the weights into **ranges on a number line**: index i owns `(prefix[i-1], prefix[i]]`. Draw a random integer in `[1, total]` and binary-search the first prefix ≥ it.

**Approach.**

1. Build `prefix`.
2. `target = random(1..total)`.
3. Return the first i with `prefix[i] >= target`.

```java
--8<-- "java/solutions/Design.java:randomPick"
```

**Complexity.** Time **build O(n), pick O(log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Use 1-based targets, or the first index can be over-picked.
- If the weights change, use a Fenwick tree. If there are many picks and no updates, the alias method gives O(1) per pick.

## 359. Logger Rate Limiter {#lc-359}

<span class="e">Easy</span> · **Pattern:** Hash map of next allowed time · **Asked at:** Google

**Problem.** Print each message at most once every 10 seconds. Timestamps arrive in order.

**Brute force.** Keep a log of every print and scan it for each call: O(n) per call.

**Key insight.** You only need **one number per message**: the earliest time it may print again. Check it and update it in O(1).

**Approach.**

1. If `timestamp < nextAllowed[message]`, return false.
2. Otherwise set `nextAllowed[message] = timestamp + 10` and return true.

```java
--8<-- "java/solutions/Design.java:logger"
```

**Complexity.** Time **O(1)** · Space **O(distinct messages)**

**Edge cases & follow-ups.**

- Memory grows without limit. The follow-up: keep a queue of (time, message) and evict anything older than 10 s, or use two maps swapped every 10 s.
- Concurrent callers: a `ConcurrentHashMap` with `compute` makes the check-and-set atomic.
- This is a small version of a real rate limiter; mention token buckets if asked about scaling.

## 362. Design Hit Counter {#lc-362}

<span class="m">Medium</span> · **Pattern:** Ring buffer of 300 buckets · **Asked at:** Google

**Problem.** Record hits and return how many happened in the past 5 minutes (300 s).

**Brute force.** A queue of timestamps, dropping old ones when asked: O(1) amortized, but the memory grows with the number of hits.

**Key insight.** Use **one bucket per second** of the window, in a ring of 300. Each bucket also stores which second it holds, so a bucket from an old second is reset when reused instead of being shifted. The memory stays at 300 buckets no matter how many hits arrive.

**Approach.**

1. `hit(t)`: in bucket `t % 300`, reset it if it holds a different second, then increment.
2. `getHits(t)`: add up the buckets whose second is within `t - 300 < second ≤ t`.

```java
--8<-- "java/solutions/Design.java:hitCounter"
```

**Complexity.** Time **O(1) hit, O(300) getHits** · Space **O(300)**

**Edge cases & follow-ups.**

- "What if there are millions of hits per second?" is the follow-up, and fixed buckets are the answer.
- Concurrency: a lock per bucket, or `AtomicIntegerArray`.
- The queue solution is still worth mentioning first: it's simpler and exact.

## 642. Design Search Autocomplete System {#lc-642}

<span class="h">Hard</span> · **Pattern:** Trie with per-node counts · **Asked at:** Google

**Problem.** As the user types, return the 3 hottest past sentences that start with the prefix (ties in ASCII order). `#` saves the sentence.

**Brute force.** For each keystroke, scan all the sentences for the prefix and sort them: O(n · L) per keystroke.

**Key insight.** A **trie**. Every node stores the counts of the sentences that pass through it, so a query reads its candidates straight from the node. Keep a cursor at the current prefix node, so each keystroke is a single step down.

**Approach.**

1. Insert: walk the sentence's characters, adding `times` to `counts[sentence]` at each node.
2. `input(c)`: on `#`, insert the typed text with 1 and reset. Otherwise advance the cursor (null once nothing matches).
3. Sort the node's entries by (count desc, string asc) and take 3.

```java
--8<-- "java/solutions/Design.java:autocomplete"
```

**Complexity.** Time **insert O(L); query O(k log k)** · Space **O(Σ L²) worst**

**Edge cases & follow-ups.**

- Once the cursor is null, every later keystroke returns `[]` until `#`.
- Memory follow-up: store only a **top-3 list** per node, updated on insert.
- At scale, this becomes a prefix service with precomputed top-k per prefix and sharding by prefix.

## 1146. Snapshot Array {#lc-1146}

<span class="m">Medium</span> · **Pattern:** Per-index history + binary search · **Asked at:** Google

**Problem.** Support `set(i, v)`, `snap()` (returns a snap id), and `get(i, snapId)`.

**Brute force.** Copy the whole array on each `snap`: O(n) per snapshot, which is too much memory with many snaps.

**Key insight.** Store **changes only**. Each index keeps a sorted map `snapId → value`, written when it's set. `get(i, s)` is the latest entry at or before `s`: `floorEntry`, a binary search.

**Approach.**

1. Each index starts with `{0: 0}`.
2. `set` writes `history[i][currentSnap] = v` (overwriting within the same snap).
3. `snap` returns `snapId++`. `get` returns `floorEntry(s).value`.

```java
--8<-- "java/solutions/Design.java:snapshotArray"
```

**Complexity.** Time **O(log k) set/get, O(1) snap** · Space **O(n + sets)**

**Edge cases & follow-ups.**

- Several sets before a snap: only the last is kept.
- An `ArrayList` of `[snap, val]` pairs per index plus a manual binary search uses less memory than a TreeMap.
- This is how MVCC databases and persistent data structures work: keep versions, read the newest one at or before the snapshot.

## 2034. Stock Price Fluctuation {#lc-2034}

<span class="m">Medium</span> · **Pattern:** Hash map + sorted multiset · **Asked at:** Google

**Problem.** Updates can **correct** old timestamps. Support `current()` (the latest timestamp's price), `maximum()` and `minimum()`.

**Brute force.** Scan every price for max and min: O(n) per call.

**Key insight.** Corrections mean max and min must support **removal**. Keep `timestamp → price` plus a `TreeMap price → count` (a multiset). A correction decrements the old price's count and increments the new one.

**Approach.**

1. `update`: `old = priceAt.put(t, p)`. If there was an old price, decrement it (removing at 0). Increment `p`. Track the latest timestamp.
2. `current` → `priceAt[latest]`. `maximum`/`minimum` → `lastKey`/`firstKey`.

```java
--8<-- "java/solutions/Design.java:stockPrice"
```

**Complexity.** Time **O(log n) update, O(log n) max/min** · Space **O(n)**

**Edge cases & follow-ups.**

- Correcting the timestamp that held the max must change the max; that's tested (10 → 3).
- Other answer: two heaps with lazy deletion. Pop the top while it's stale (its price ≠ `priceAt[its timestamp]`).
- The same "multiset via counted TreeMap" trick solves the skyline (LC 218).

## Run every solution on this page

All of these are methods in [`java/solutions/Design.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Design.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Design.java
```

```text
--8<-- "java/output/solutions/Design.txt"
```
