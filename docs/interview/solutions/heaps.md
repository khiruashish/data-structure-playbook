# :material-pyramid: Heaps & Top-K: Solved Interview Questions

Reach for a heap when you need **the best few** of something, or **the current extreme** as data streams in. The key trick for top-k: keep a heap of size k holding the *opposite* extreme, so the item you evict is the one that can never be in the answer.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 215 | [Kth Largest Element in an Array](#lc-215) | <span class="m">Medium</span> | Min-heap of size k (or quickselect) | O(n log k) | Meta |
| 347 | [Top K Frequent Elements](#lc-347) | <span class="m">Medium</span> | Count + bucket sort | O(n) | Amazon |
| 295 | [Find Median from Data Stream](#lc-295) | <span class="h">Hard</span> | Two heaps | add O(log n), median O(1) | Amazon, Google, Adobe / Salesforce / Oracle |
| 973 | [K Closest Points to Origin](#lc-973) | <span class="m">Medium</span> | Max-heap of size k | O(n log k) | Amazon, Meta |
| 692 | [Top K Frequent Words](#lc-692) | <span class="m">Medium</span> | Count + min-heap with a tie-breaker | O(n log k) | Amazon |
| 1167 | [Minimum Cost to Connect Sticks](#lc-1167) | <span class="m">Medium</span> | Greedy + min-heap (Huffman) | O(n log n) | Amazon |
| 218 | [The Skyline Problem](#lc-218) | <span class="h">Hard</span> | Sweep line + max-heap with removal | O(n log n) | Google |
| 1086 | [High Five](#lc-1086) | <span class="e">Easy</span> | Top-K min-heap per key | O(n log 5 + s log s) | Goldman Sachs / Morgan Stanley / JPMorgan |

## 215. Kth Largest Element in an Array {#lc-215}

<span class="m">Medium</span> · **Pattern:** Min-heap of size k (or quickselect) · **Asked at:** Meta

**Problem.** Return the k-th largest element.

**Brute force.** Sort descending and index: O(n log n).

**Key insight.** A min-heap holding the k largest values seen so far has the k-th largest at its top. Anything smaller than the top can never be in the answer.

**Approach.**

1. Push each number.
2. If the size exceeds k, poll (this removes the smallest).
3. Return `peek()`.

```java
--8<-- "java/solutions/Heaps.java:findKthLargest"
```

**Complexity.** Time **O(n log k)** · Space **O(k)**

**Edge cases & follow-ups.**

- Quickselect: O(n) average, O(n²) worst case (randomise the pivot). The playbook's Sorting page has it.
- Duplicates count separately: `[3,3,3]`, k = 2 → 3.

## 347. Top K Frequent Elements {#lc-347}

<span class="m">Medium</span> · **Pattern:** Count + bucket sort · **Asked at:** Amazon

**Problem.** Return the k most frequent values.

**Brute force.** Count, then sort the entries by frequency: O(n log n). A size-k heap gives O(n log k).

**Key insight.** A frequency is at most n, so use buckets indexed by frequency. Walk them from high to low. That's linear.

**Approach.**

1. Count with a HashMap.
2. `buckets[f]` = the values with frequency f.
3. Collect from `f = n` down to 1 until you have k values.

```java
--8<-- "java/solutions/Heaps.java:topKFrequent"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Ties: any order is accepted (clarify this).
- Top K Frequent **Words** (LC 692) needs ties broken alphabetically: use a heap with a two-key comparator.

## 295. Find Median from Data Stream {#lc-295}

<span class="h">Hard</span> · **Pattern:** Two heaps · **Asked at:** Amazon, Google, Adobe / Salesforce / Oracle

**Problem.** Support `addNum` and `findMedian` over a growing stream.

**Brute force.** Keep a sorted list with insertion: O(n) per add.

**Key insight.** Split the numbers into a **max-heap of the smaller half** and a **min-heap of the larger half**, with sizes equal or the lower half one bigger. The median is then at one or both tops.

**Approach.**

1. Add to `low`, then move `low`'s max to `high`. This keeps the halves ordered.
2. If `high` is now bigger, move its min back to `low`.
3. Median = `low.peek()` (odd count) or the average of both tops.

```java
--8<-- "java/solutions/Heaps.java:medianFinder"
```

**Complexity.** Time **add O(log n), median O(1)** · Space **O(n)**

**Edge cases & follow-ups.**

- Use `(a + (double) b) / 2` to avoid integer overflow and integer division.
- If all numbers are in 0..100: use a counting array instead.
- Sliding-window median (LC 480) adds lazy deletion.

## 973. K Closest Points to Origin {#lc-973}

<span class="m">Medium</span> · **Pattern:** Max-heap of size k · **Asked at:** Amazon, Meta

**Problem.** Return the k points closest to (0, 0).

**Brute force.** Sort all points by distance: O(n log n).

**Key insight.** This is the mirror of LC 215: keep a **max**-heap of size k, so the farthest of the current candidates gets evicted. Compare squared distances; no `sqrt` is needed.

**Approach.**

1. Push each point; if the size exceeds k, poll the farthest.
2. The heap holds the answer.

```java
--8<-- "java/solutions/Heaps.java:kClosest"
```

**Complexity.** Time **O(n log k)** · Space **O(k)**

**Edge cases & follow-ups.**

- Compute `x*x + y*y` in `long` when coordinates can be large.
- Quickselect gives O(n) on average.
- Output order doesn't matter unless the interviewer says otherwise.

## 692. Top K Frequent Words {#lc-692}

<span class="m">Medium</span> · **Pattern:** Count + min-heap with a tie-breaker · **Asked at:** Amazon

**Problem.** Return the k most frequent words, sorted by frequency, with ties broken alphabetically.

**Brute force.** Count, then sort every word by (−count, word): O(n log n).

**Key insight.** Same as LC 347, but the order matters, so buckets aren't enough. Keep a size-k **min**-heap whose smallest item is the *least wanted* word: a lower count, or on a tie, the word that comes **later** alphabetically. Pop into the answer from the back.

**Approach.**

1. Count with a map.
2. Comparator: count ascending, then word **descending**.
3. Keep the heap at size k, then pop everything into the front of the output.

```java
--8<-- "java/solutions/Heaps.java:topKFrequentWords"
```

**Complexity.** Time **O(n log k)** · Space **O(n)**

**Edge cases & follow-ups.**

- Getting the tie-break direction right is the whole question. Test `[i, love]` vs `[love, i]`.
- Pop order is worst first, so insert at the front, or reverse at the end.

## 1167. Minimum Cost to Connect Sticks {#lc-1167}

<span class="m">Medium</span> · **Pattern:** Greedy + min-heap (Huffman) · **Asked at:** Amazon

**Problem.** Joining sticks of lengths x and y costs x + y. Find the minimum total cost to join them all into one.

**Brute force.** Try every joining order: exponential.

**Key insight.** Every stick's length gets paid once **per merge it takes part in**, so short sticks should be merged the most times. Always join the two shortest: this is Huffman coding.

**Approach.**

1. Put every length in a min-heap.
2. While there's more than one: poll two, add their sum to the cost, push the sum back.

```java
--8<-- "java/solutions/Heaps.java:connectSticks"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- One stick → 0.
- Same as the service companies' 'minimum cost to connect ropes', and Huffman's total encoded length.

## 218. The Skyline Problem {#lc-218}

<span class="h">Hard</span> · **Pattern:** Sweep line + max-heap with removal · **Asked at:** Google

**Problem.** Given the buildings `[left, right, height]`, output the key points where the skyline's height changes.

**Brute force.** Fill an array of heights over every x and scan it: O(n · width). It can't be done with large coordinates.

**Key insight.** Sweep the edge x-coordinates in order. A left edge adds a height to the live set, and a right edge removes one. After each event the skyline is the **max** of the live set. Emit a point when it changes. You need a max structure that also supports removal: a `TreeMap<height, count>`.

**Approach.**

1. Events: `(left, -h)` and `(right, +h)`. Sort by x, then by the second value (starts first, taller starts first, shorter ends first).
2. Start: increment the height's count. End: decrement it, removing the key at 0.
3. `cur = live.lastKey()` (0 is always present). If it differs from `prev`, emit `(x, cur)`.

```java
--8<-- "java/solutions/Heaps.java:getSkyline"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- The sort order stops false points: two buildings touching at the same height must not dip to 0 in between.
- A `PriorityQueue` with lazy deletion works too: pop the top while its right edge is ≤ x.
- Divide and conquer (merging two skylines, like merge sort) is the other O(n log n) answer.

## 1086. High Five {#lc-1086}

<span class="e">Easy</span> · **Pattern:** Top-K min-heap per key · **Asked at:** Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** For each student id, return the average of their top 5 scores (integer division), sorted by id.

**Brute force.** Group all the scores per student, sort each list, and take the top 5: O(n log n).

**Key insight.** Top-K per group: a **size-5 min-heap** per student. Its top is the smallest of the best five, so a new score either replaces it or is ignored. A `TreeMap` keeps the ids sorted.

**Approach.**

1. `computeIfAbsent(id, new min-heap)`.
2. `offer(score)`; if the size is > 5, `poll()`.
3. For each id in order, sum the heap and divide by 5.

```java
--8<-- "java/solutions/Heaps.java:highFive"
```

**Complexity.** Time **O(n log 5 + s log s)** · Space **O(s)**

**Edge cases & follow-ups.**

- The problem says integer division: `(87+...)/5` rounds down.
- Scores are 0–100, so 5 small counting arrays per student would also work.
- This is the same top-K pattern as LC 215, applied per key.

## Run every solution on this page

All of these are methods in [`java/solutions/Heaps.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Heaps.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Heaps.java
```

```text
--8<-- "java/output/solutions/Heaps.txt"
```
