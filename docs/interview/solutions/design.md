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

## Run every solution on this page

All of these are methods in [`java/solutions/Design.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Design.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Design.java
```

```text
--8<-- "java/output/solutions/Design.txt"
```
