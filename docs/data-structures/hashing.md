# :material-pound: Hashing

## Intuition

A hash function turns a key into a **bucket number**. If keys spread evenly, each bucket holds about one item, so lookup is O(1) on average.

```mermaid
flowchart LR
  K1["'apple'"] -->|hash % 8 = 3| B3[bucket 3]
  K2["'mango'"] -->|hash % 8 = 6| B6[bucket 6]
  K3["'grape'"] -->|hash % 8 = 3| B3
  B3 --> L["apple → grape (chain)"]
```

| Operation | Average | Worst (Java 8+) |
|---|---|---|
| put / get / remove | O(1) | O(log n) (treeified bucket) |
| Iteration | O(capacity + n) | |

## Collision resolution

| Strategy | How | Used by |
|---|---|---|
| Separate chaining | each bucket holds a list or tree | `java.util.HashMap` |
| Linear probing | try `i+1, i+2, …` | `IdentityHashMap`, `ThreadLocalMap` |
| Quadratic probing | try `i+1², i+2², …` | textbooks |
| Double hashing | step = `h2(key)` | textbooks |
| Cuckoo / Robin Hood | relocate items to keep probes short | high-performance maps |

## Java `HashMap` internals (frequent senior question)

1. `hash = key.hashCode() ^ (h >>> 16)` mixes the high bits into the low bits.
2. `index = hash & (capacity − 1)`, which is why capacity is always a power of two.
3. A **load factor of 0.75** means the table resizes (doubles) once `size > 0.75 × capacity`.
4. A bucket becomes a **red-black tree** once it holds ≥ 8 nodes and capacity ≥ 64, and goes back to a list at ≤ 6.
5. On resize, each node either stays at `i` or moves to `i + oldCap`, decided by a single bit.

!!! danger "The equals/hashCode contract"
    If `a.equals(b)` then `a.hashCode() == b.hashCode()`. Mutable keys whose hash changes after insertion become **unreachable**. Records give you a correct contract for free.

## Implement a hash map from scratch

```java
public class MyHashMap<K, V> {
    private record Node<K, V>(K key, V[] box, Node<K, V> next) {}   // box lets us update the value
    private Node<K, V>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashMap() { table = (Node<K, V>[]) new Node[16]; }

    private int idx(Object k, int cap) { int h = (k == null) ? 0 : k.hashCode(); return (h ^ (h >>> 16)) & (cap - 1); }

    public V get(K key) {
        for (var n = table[idx(key, table.length)]; n != null; n = n.next())
            if (Objects.equals(n.key(), key)) return n.box()[0];
        return null;
    }

    @SuppressWarnings("unchecked")
    public void put(K key, V val) {
        int i = idx(key, table.length);
        for (var n = table[i]; n != null; n = n.next())
            if (Objects.equals(n.key(), key)) { n.box()[0] = val; return; }
        V[] box = (V[]) new Object[]{val};
        table[i] = new Node<>(key, box, table[i]);
        if (++size > table.length * 3 / 4) resize();
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        var old = table;
        table = (Node<K, V>[]) new Node[old.length * 2];
        for (var head : old)
            for (var n = head; n != null; n = n.next()) {
                int i = idx(n.key(), table.length);
                table[i] = new Node<>(n.key(), n.box(), table[i]);
            }
    }
}
```

## Pattern: prefix sum + hash map

"Count the subarrays whose sum is K" works in O(n) once you rewrite it as: for each prefix `P`, count the earlier prefixes equal to `P − K`.

```java
static int subarraySum(int[] a, int k) {
    Map<Integer, Integer> seen = new HashMap<>(Map.of(0, 1));
    int sum = 0, count = 0;
    for (int x : a) {
        sum += x;
        count += seen.getOrDefault(sum - k, 0);
        seen.merge(sum, 1, Integer::sum);
    }
    return count;
}
```

## Pattern: longest consecutive sequence in O(n)

```java
static int longestConsecutive(int[] nums) {
    Set<Integer> set = new HashSet<>();
    for (int x : nums) set.add(x);
    int best = 0;
    for (int x : set) {
        if (set.contains(x - 1)) continue;          // only start counting at a sequence head
        int len = 1;
        while (set.contains(x + len)) len++;
        best = Math.max(best, len);
    }
    return best;
}
```

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 1 | Two Sum | <span class="e">Easy</span> | complement lookup | All |
| 383 | Ransom Note | <span class="e">Easy</span> | counting | Microsoft |
| 205 | Isomorphic Strings | <span class="e">Easy</span> | two maps | LinkedIn |
| 49 | Group Anagrams | <span class="m">Medium</span> | canonical key | Amazon, Uber |
| 560 | Subarray Sum Equals K | <span class="m">Medium</span> | prefix + map | Meta, Google |
| 128 | Longest Consecutive Sequence | <span class="m">Medium</span> | set + heads | Google, Amazon |
| 347 | Top K Frequent Elements | <span class="m">Medium</span> | map + bucket | Amazon, Meta |
| 380 | Insert Delete GetRandom O(1) | <span class="m">Medium</span> | map + array | Meta, Amazon |
| 525 | Contiguous Array | <span class="m">Medium</span> | 0 → −1 prefix | Meta |
| 706 | Design HashMap | <span class="e">Easy</span> | chaining | Microsoft, Amazon |
| 149 | Max Points on a Line | <span class="h">Hard</span> | slope as gcd pair | Google, Apple |
| 30 | Substring with Concatenation of All Words | <span class="h">Hard</span> | window + map | Amazon |
