# :material-calendar-range: Intervals & Greedy: Solved Interview Questions

Interval problems almost always start with a **sort**: by start time to merge or count overlaps, by end time to pick the most non-overlapping intervals. Greedy choices only work when you can argue that the local choice is never worse. Say that argument out loud in the interview.

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 56 | [Merge Intervals](#lc-56) | <span class="m">Medium</span> | Sort by start + sweep | O(n log n) | Amazon, Google, Apple |
| 253 | [Meeting Rooms II](#lc-253) | <span class="m">Medium</span> | Sort + min-heap of end times | O(n log n) | Google |
| 55 | [Jump Game](#lc-55) | <span class="m">Medium</span> | Greedy furthest reach | O(n) | Amazon |
| 121 | [Best Time to Buy and Sell Stock](#lc-121) | <span class="e">Easy</span> | Running minimum | O(n) | Amazon |
| 53 | [Maximum Subarray](#lc-53) | <span class="m">Medium</span> | Kadane's algorithm | O(n) | Microsoft |
| 57 | [Insert Interval](#lc-57) | <span class="m">Medium</span> | Linear three-phase scan | O(n) | Google |
| 763 | [Partition Labels](#lc-763) | <span class="m">Medium</span> | Greedy with last occurrence | O(n) | Amazon |
| 846 | [Hand of Straights](#lc-846) | <span class="m">Medium</span> | Greedy smallest-first + sorted counts | O(n log n) | Google |
| 731 | [My Calendar II](#lc-731) | <span class="m">Medium</span> | Difference map sweep | O(n) per booking | Uber / Lyft |
| 1328 | [Break a Palindrome](#lc-1328) | <span class="m">Medium</span> | Greedy: first non-'a' | O(n) | Microsoft |

## 56. Merge Intervals {#lc-56}

<span class="m">Medium</span> · **Pattern:** Sort by start + sweep · **Asked at:** Amazon, Google, Apple

**Problem.** Merge all overlapping intervals.

**Brute force.** Compare every pair repeatedly until nothing changes: O(n²) or worse.

**Key insight.** After sorting by start, an interval can only overlap the **last merged** interval. If it starts before that one ends, extend the end; otherwise start a new interval.

**Approach.**

1. Sort by start (`Integer.compare`, never `a - b`).
2. If `start ≤ last.end`, set `last.end = max(last.end, end)`.
3. Otherwise append.

```java
--8<-- "java/solutions/IntervalsGreedy.java:merge"
```

**Complexity.** Time **O(n log n)** · Space **O(n) for the output**

**Edge cases & follow-ups.**

- `[1,4],[4,5]` touch, so they merge (clarify that touching counts).
- `[1,4],[2,3]`: the `max` keeps the end at 4.
- Related: Insert Interval (LC 57) needs no sort; it's linear.

## 253. Meeting Rooms II {#lc-253}

<span class="m">Medium</span> · **Pattern:** Sort + min-heap of end times · **Asked at:** Google

**Problem.** Return the minimum number of rooms needed for all the meetings.

**Brute force.** For each time point, count the overlapping meetings: O(n²).

**Key insight.** Process meetings by start time. A min-heap of **end times** tells you whether the room that frees up earliest is free yet. If it is, reuse it. The heap's size is the number of rooms in use.

**Approach.**

1. Sort by start.
2. If `heap.peek() ≤ start`, poll (that room is free).
3. Push this meeting's end. Return the heap size.

```java
--8<-- "java/solutions/IntervalsGreedy.java:minMeetingRooms"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Alternative: sort the starts and ends separately and sweep with two pointers (also O(n log n)). This is the service companies' **Minimum Platforms**.
- An end equal to a start can reuse the room, hence `≤`.

## 55. Jump Game {#lc-55}

<span class="m">Medium</span> · **Pattern:** Greedy furthest reach · **Asked at:** Amazon

**Problem.** `nums[i]` is the maximum jump from i. Can you reach the last index?

**Brute force.** DP or DFS over all jumps: O(n²).

**Key insight.** You don't need the path, only how far you can reach. Track the furthest reachable index; if the current index is ever beyond it, you're stuck.

**Approach.**

1. `reach = 0`.
2. For each i: if `i > reach`, return false; otherwise `reach = max(reach, i + nums[i])`.

```java
--8<-- "java/solutions/IntervalsGreedy.java:canJump"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- A 0 that you can jump over is fine; only a 0 you can't get past blocks you.
- Jump Game II (LC 45, fewest jumps): BFS by levels with `curEnd` and `farthest`, also O(n). The playbook's Greedy page has it.

## 121. Best Time to Buy and Sell Stock {#lc-121}

<span class="e">Easy</span> · **Pattern:** Running minimum · **Asked at:** Amazon

**Problem.** Make one buy then one sell. Return the maximum profit, or 0.

**Brute force.** Try every buy/sell pair: O(n²).

**Key insight.** The best sale on day i is `price[i] - cheapest price before i`. Keep that minimum as you scan.

**Approach.**

1. `minPrice = ∞`, `best = 0`.
2. For each price: update `minPrice`, then `best = max(best, price - minPrice)`.

```java
--8<-- "java/solutions/IntervalsGreedy.java:maxProfit"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Falling prices → 0.
- The stock series: II (unlimited trades: sum the positive differences), III/IV (k trades: state DP), with cooldown (LC 309: state machine).

## 53. Maximum Subarray {#lc-53}

<span class="m">Medium</span> · **Pattern:** Kadane's algorithm · **Asked at:** Microsoft

**Problem.** Return the largest sum of a contiguous subarray.

**Brute force.** All subarrays with running sums: O(n²).

**Key insight.** At each index, the best subarray ending here either **extends** the previous one or **restarts** here. Restart when the previous sum is negative.

**Approach.**

1. `cur = best = nums[0]`.
2. `cur = max(nums[i], cur + nums[i])`; `best = max(best, cur)`.

```java
--8<-- "java/solutions/IntervalsGreedy.java:maxSubArray"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- All negative: the answer is the largest element. Starting at 0 would wrongly return 0.
- Return the indices too: record where `cur` restarted.
- Related: Maximum Product Subarray (LC 152) tracks both the max and the min, because the sign flips.

## 57. Insert Interval {#lc-57}

<span class="m">Medium</span> · **Pattern:** Linear three-phase scan · **Asked at:** Google

**Problem.** Insert a new interval into a sorted, non-overlapping list, merging where needed.

**Brute force.** Append it, then run Merge Intervals (LC 56): O(n log n).

**Key insight.** The input is already sorted, so a single pass is enough. First copy the intervals that end before the new one starts. Then absorb every interval that overlaps it. Then copy the rest.

**Approach.**

1. While `end < newStart`, copy.
2. While `start ≤ newEnd`, widen the new interval with min/max.
3. Add the merged interval, then copy the rest.

```java
--8<-- "java/solutions/IntervalsGreedy.java:insertInterval"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Empty list, insertion at the front, insertion at the back.
- Touching intervals (`[1,2]` + `[2,3]`) merge, because of the `≤`.

## 763. Partition Labels {#lc-763}

<span class="m">Medium</span> · **Pattern:** Greedy with last occurrence · **Asked at:** Amazon

**Problem.** Split the string into as many parts as possible so that each letter appears in at most one part.

**Brute force.** For each cut position, check whether any letter crosses it: O(n²).

**Key insight.** A part that contains letter c must extend at least to c's **last** occurrence. Grow the current part's end to cover each letter you see; when the index reaches the end, no letter crosses that point, so cut.

**Approach.**

1. Record `last[c]` for every letter.
2. Scan: `end = max(end, last[s[i]])`.
3. When `i == end`, record the size and start a new part.

```java
--8<-- "java/solutions/IntervalsGreedy.java:partitionLabels"
```

**Complexity.** Time **O(n)** · Space **O(1) (26 letters)**

**Edge cases & follow-ups.**

- This is the same 'extend the reach' idea as Jump Game and merging intervals.
- A string where every letter is distinct gives all parts of size 1.

## 846. Hand of Straights {#lc-846}

<span class="m">Medium</span> · **Pattern:** Greedy smallest-first + sorted counts · **Asked at:** Google

**Problem.** Can the cards be split into groups of `groupSize` consecutive values?

**Brute force.** Backtracking over group choices: exponential.

**Key insight.** The **smallest** remaining card can't be in the middle or at the end of a group, because nothing smaller is left. So it must start a group. Take `card, card+1, …` and repeat.

**Approach.**

1. If `n % groupSize != 0`, return false.
2. Put the counts in a `TreeMap`.
3. Repeatedly take `firstKey()` and use one of each value up to `first + groupSize - 1`; fail on any gap.

```java
--8<-- "java/solutions/IntervalsGreedy.java:isNStraightHand"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Same problem as LC 1296 (Divide Array in Sets of K Consecutive Numbers).
- Faster variant: sort the distinct keys and track 'open groups' with counts, O(n log n) but lower constants.

## 731. My Calendar II {#lc-731}

<span class="m">Medium</span> · **Pattern:** Difference map sweep · **Asked at:** Uber / Lyft

**Problem.** Accept a booking unless it would create a **triple** booking.

**Brute force.** Check the new booking against every pair of existing bookings: O(n²) per call.

**Key insight.** Record +1 at each start and −1 at each end in a sorted map. A running sum over the keys is the number of bookings active at each point. Add the new booking tentatively; if the sum ever reaches 3, undo it and reject.

**Approach.**

1. `delta[start]++`, `delta[end]--`.
2. Walk the values in key order, adding them up. If a sum is ≥ 3, roll back and return false.
3. Otherwise return true.

```java
--8<-- "java/solutions/IntervalsGreedy.java:myCalendarTwo"
```

**Complexity.** Time **O(n) per booking** · Space **O(n)**

**Edge cases & follow-ups.**

- Half-open intervals `[start, end)`: a booking that ends at 10 and one that starts at 10 don't overlap, and the map handles that naturally.
- Other answer: keep a list of bookings and a list of double-booked overlaps; reject if the new booking hits any overlap.
- LC 732 (max k-booking) is the same sweep, returning the max sum. A segment tree makes each call O(log n).

## 1328. Break a Palindrome {#lc-1328}

<span class="m">Medium</span> · **Pattern:** Greedy: first non-'a' · **Asked at:** Microsoft

**Problem.** Change exactly one character so the string is **not** a palindrome and is the smallest possible. Return "" if that's impossible.

**Brute force.** Try every position with every letter and keep the smallest non-palindrome: O(26 · n²).

**Key insight.** To make it as small as possible, make the **earliest** character you can smaller, which means changing it to `'a'`. Only look at the first half: the middle character of an odd length can't break the palindrome. If the first half is all `'a'`s, change the **last** character to `'b'`.

**Approach.**

1. Length 1 → `""`.
2. For `i < n/2`: the first `c[i] != 'a'` becomes `'a'`. Return.
3. Otherwise set `c[n-1] = 'b'`.

```java
--8<-- "java/solutions/IntervalsGreedy.java:breakPalindrome"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- `"aba"` → `"abb"`, not `"aaa"` (which is still a palindrome).
- `"aa"` → `"ab"`.
- Say *why* the first half is enough: the second half mirrors it.

## Run every solution on this page

All of these are methods in [`java/solutions/IntervalsGreedy.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/IntervalsGreedy.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/IntervalsGreedy.java
```

```text
--8<-- "java/output/solutions/IntervalsGreedy.txt"
```
