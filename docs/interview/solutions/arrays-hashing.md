# :material-pound: Arrays & Hashing: Solved Interview Questions

A hash map turns "have I seen X before?" from an O(n) scan into an O(1) lookup. That single trade of O(n) memory for speed is the key to most of the problems below. The other recurring tool is the **prefix**: a running sum or product that answers range questions in O(1).

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 1 | [Two Sum](#lc-1) | <span class="e">Easy</span> | Hash map (complement lookup) | O(n) | Amazon, Google, Microsoft, Apple |
| 49 | [Group Anagrams](#lc-49) | <span class="m">Medium</span> | Hash map with a canonical key | O(n·k) | Amazon, Uber / Lyft, Goldman Sachs / Morgan Stanley / JPMorgan |
| 238 | [Product of Array Except Self](#lc-238) | <span class="m">Medium</span> | Prefix & suffix products | O(n) | Amazon, Apple |
| 560 | [Subarray Sum Equals K](#lc-560) | <span class="m">Medium</span> | Prefix sum + hash map | O(n) | Amazon, Meta |
| 128 | [Longest Consecutive Sequence](#lc-128) | <span class="m">Medium</span> | Hash set, start of run | O(n) | Google |
| 41 | [First Missing Positive](#lc-41) | <span class="h">Hard</span> | Cyclic sort (index as hash) | O(n) | Amazon, Microsoft |

## 1. Two Sum {#lc-1}

<span class="e">Easy</span> · **Pattern:** Hash map (complement lookup) · **Asked at:** Amazon, Google, Microsoft, Apple

**Problem.** Return the indices of the two numbers that add up to `target`. Exactly one answer exists and you can't use the same element twice.

**Brute force.** Check every pair: O(n²) time, O(1) space.

**Key insight.** For each `x`, the partner we need is `target - x`. If a hash map remembers every value seen so far with its index, checking for the partner is O(1).

**Approach.**

1. Walk the array once.
2. Look up `target - nums[i]` in the map; if it's there, return both indices.
3. Otherwise store `nums[i] -> i` and continue. Storing **after** the check stops an element pairing with itself.

```java
--8<-- "java/solutions/ArraysHashing.java:twoSum"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Duplicates such as `[3,3]`, target 6, work because the first 3 is already stored when the second arrives.
- Sorted input? Use two pointers for O(1) space (LC 167).
- Follow-ups: return all pairs; 3Sum (below); a data stream (keep counts).

## 49. Group Anagrams {#lc-49}

<span class="m">Medium</span> · **Pattern:** Hash map with a canonical key · **Asked at:** Amazon, Uber / Lyft, Goldman Sachs / Morgan Stanley / JPMorgan

**Problem.** Group the strings that are anagrams of each other.

**Brute force.** Compare every pair with a sort or count check: O(n²·k).

**Key insight.** Anagrams share a **signature**. Use either the sorted string (O(k log k)) or the 26-letter count array (O(k)) as a map key, and every group falls out in one pass.

**Approach.**

1. For each word, build a count of its 26 letters.
2. Turn the counts into a key string.
3. Append the word to `map[key]` and return the map's values.

```java
--8<-- "java/solutions/ArraysHashing.java:groupAnagrams"
```

**Complexity.** Time **O(n·k)** · Space **O(n·k)**

**Edge cases & follow-ups.**

- Empty strings group together.
- Unicode input: the 26-slot array no longer works, so use a sorted `char[]` key.
- Interviewers often ask why `Arrays.toString(count)` is safe as a key: its separators prevent ambiguous keys such as 1,11 vs 11,1.

## 238. Product of Array Except Self {#lc-238}

<span class="m">Medium</span> · **Pattern:** Prefix & suffix products · **Asked at:** Amazon, Apple

**Problem.** Return `out[i]` = the product of every element except `nums[i]`, in O(n) and **without division**.

**Brute force.** For each i multiply all the others: O(n²). With division you can divide the total by `nums[i]`, but that breaks on zeros, and it isn't allowed here.

**Key insight.** `out[i]` = (product of everything left of i) × (product of everything right of i). Both are running products, so two passes are enough.

**Approach.**

1. Pass 1 (left to right): `out[i]` = product of `nums[0..i-1]`.
2. Pass 2 (right to left): keep a running `right` product; multiply it into `out[i]`, then fold `nums[i]` into `right`.

```java
--8<-- "java/solutions/ArraysHashing.java:productExceptSelf"
```

**Complexity.** Time **O(n)** · Space **O(1) extra (the output array doesn't count)**

**Edge cases & follow-ups.**

- One zero: every position except the zero's own gets 0.
- Two or more zeros: everything is 0. The algorithm handles both cases without special code.
- Overflow: LeetCode guarantees it fits in an int. Mention `long` if it might not.

## 560. Subarray Sum Equals K {#lc-560}

<span class="m">Medium</span> · **Pattern:** Prefix sum + hash map · **Asked at:** Amazon, Meta

**Problem.** Count the contiguous subarrays whose sum is `k`. Values can be negative.

**Brute force.** Try every start and end with a running sum: O(n²).

**Key insight.** `sum(i..j) = prefix[j] - prefix[i-1]`. So a subarray ending at j sums to k exactly when an earlier prefix equals `prefix[j] - k`. Count how many times each prefix has occurred.

**Approach.**

1. Seed the map with `{0: 1}` for the empty prefix, so subarrays that start at index 0 count.
2. Add each number to `sum`.
3. Add `count[sum - k]` to the answer, **then** record `sum`.

```java
--8<-- "java/solutions/ArraysHashing.java:subarraySum"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- **Why not a sliding window?** With negative numbers, growing the window can lower the sum, so the shrink rule breaks.
- Related: LC 525 (equal 0s and 1s: map 0 to -1), LC 974 (divisible by K: key `((sum % k) + k) % k`), LC 523.

## 128. Longest Consecutive Sequence {#lc-128}

<span class="m">Medium</span> · **Pattern:** Hash set, start of run · **Asked at:** Google

**Problem.** Return the length of the longest run of consecutive integers (in any order) in O(n).

**Brute force.** Sort, then scan: O(n log n). That's fine to mention first, but the question asks for O(n).

**Key insight.** Only start counting at a number `x` whose `x - 1` is **absent**: that `x` is the start of a run. Each number is then touched at most twice overall.

**Approach.**

1. Put every number in a `HashSet`.
2. For each `x` where `x - 1` isn't in the set, count up `x+1, x+2, …` while present.
3. Track the longest run.

```java
--8<-- "java/solutions/ArraysHashing.java:longestConsecutive"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Duplicates are ignored by the set.
- Iterate over the **set**, not the array: with many duplicates, iterating the array can repeat the same run-start work.

## 41. First Missing Positive {#lc-41}

<span class="h">Hard</span> · **Pattern:** Cyclic sort (index as hash) · **Asked at:** Amazon, Microsoft

**Problem.** Find the smallest missing positive integer in O(n) time and **O(1) extra space**.

**Brute force.** Use a hash set and check 1, 2, 3, …: O(n) time but O(n) space. Sorting costs O(n log n).

**Key insight.** The answer is in `1..n+1`. Use the array itself as the hash table: swap each value `v` in `1..n` to index `v-1`. Then the first index `i` with `nums[i] != i+1` gives the answer.

**Approach.**

1. For each i, while `nums[i]` is in `1..n` and not already home (`nums[nums[i]-1] != nums[i]`), swap it home.
2. Scan for the first `nums[i] != i + 1` and return `i + 1`.
3. If every slot is correct, return `n + 1`.

```java
--8<-- "java/solutions/ArraysHashing.java:firstMissingPositive"
```

**Complexity.** Time **O(n): each swap puts one value home for good** · Space **O(1)**

**Edge cases & follow-ups.**

- The duplicate check `nums[v-1] != v` prevents an infinite swap loop.
- Negatives, zeros and values above n are simply left where they are.
- The same cyclic-sort idea solves LC 268, 448, 442 and 287.

## Run every solution on this page

All of these are methods in [`java/solutions/ArraysHashing.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/ArraysHashing.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/ArraysHashing.java
```

```text
--8<-- "java/output/solutions/ArraysHashing.txt"
```
