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

## Run every solution on this page

All of these are methods in [`java/solutions/Design.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Design.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Design.java
```

```text
--8<-- "java/output/solutions/Design.txt"
```
