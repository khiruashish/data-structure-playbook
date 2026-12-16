# :material-layers-triple: Stacks & Monotonic Stack: Solved Interview Questions

Use a stack when the most recent unfinished thing is the one that matters: brackets, function calls, undo. A **monotonic stack** keeps elements in increasing or decreasing order, and each pop answers "what is the next greater/smaller element?" for the popped item. Every element is pushed and popped once, so these problems are O(n).

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 20 | [Valid Parentheses](#lc-20) | <span class="e">Easy</span> | Stack | O(n) | Amazon, Apple |
| 155 | [Min Stack](#lc-155) | <span class="m">Medium</span> | Stack of (value, running min) | O(1) per operation | Amazon |
| 739 | [Daily Temperatures](#lc-739) | <span class="m">Medium</span> | Monotonic decreasing stack | O(n) | Amazon |
| 84 | [Largest Rectangle in Histogram](#lc-84) | <span class="h">Hard</span> | Monotonic increasing stack | O(n) | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 1249 | [Minimum Remove to Make Valid Parentheses](#lc-1249) | <span class="m">Medium</span> | Stack of indices | O(n) | Meta |
| 227 | [Basic Calculator II](#lc-227) | <span class="m">Medium</span> | Stack with operator precedence | O(n) | Meta |
| 71 | [Simplify Path](#lc-71) | <span class="m">Medium</span> | Stack of directory names | O(n) | Meta |
| 901 | [Online Stock Span](#lc-901) | <span class="m">Medium</span> | Monotonic stack with counts | amortised O(1) per call | Adobe / Salesforce / Oracle |
| 853 | [Car Fleet](#lc-853) | <span class="m">Medium</span> | Sort by position + monotonic stack of times | O(n log n) | Google |
| 1762 | [Buildings With an Ocean View](#lc-1762) | <span class="m">Medium</span> | Right-to-left max / monotonic stack | O(n) | Meta |
| 339 | [Nested List Weight Sum](#lc-339) | <span class="m">Medium</span> | DFS with depth | O(N), N = all elements | Meta |
| 341 | [Flatten Nested List Iterator](#lc-341) | <span class="m">Medium</span> | Stack of iterators (lazy) | amortized O(1) per call | Apple |

## 20. Valid Parentheses {#lc-20}

<span class="e">Easy</span> · **Pattern:** Stack · **Asked at:** Amazon, Apple

**Problem.** Is a string of `()[]{}` balanced?

**Brute force.** Repeatedly delete `()`, `[]` and `{}` until nothing changes: O(n²).

**Key insight.** The most recently opened bracket must close first, which is exactly LIFO. Pushing the **expected closer** turns the check into one equality test.

**Approach.**

1. For an opener, push its matching closer.
2. For a closer, the stack must be non-empty and its top must equal the closer.
3. At the end the stack must be empty.

```java
--8<-- "java/solutions/Stacks.java:isValid"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Odd length → false immediately.
- `"(("` → false (leftover openers).
- `"]"` → false (pop from an empty stack).
- Use `ArrayDeque`, not the legacy synchronized `Stack` class.

## 155. Min Stack {#lc-155}

<span class="m">Medium</span> · **Pattern:** Stack of (value, running min) · **Asked at:** Amazon

**Problem.** Design a stack with `push`, `pop`, `top` and `getMin`, all O(1).

**Brute force.** Scan for the minimum in `getMin`: O(n).

**Key insight.** The minimum only changes on push and pop. If each entry stores the minimum **at the time it was pushed**, the top always knows the current minimum.

**Approach.**

1. `push(x)`: store `{x, min(x, top.min)}`.
2. `pop`, `top`, `getMin` read the top entry.

```java
--8<-- "java/solutions/Stacks.java:minStack"
```

**Complexity.** Time **O(1) per operation** · Space **O(n)**

**Edge cases & follow-ups.**

- Space-saving variant: a second stack that only pushes when `x ≤ current min`. The `≤` matters for duplicate minimums.
- Follow-up: max-stack with `popMax` (LC 716) needs a TreeMap plus a doubly linked list.

## 739. Daily Temperatures {#lc-739}

<span class="m">Medium</span> · **Pattern:** Monotonic decreasing stack · **Asked at:** Amazon

**Problem.** For each day, how many days until a warmer temperature (0 if never)?

**Brute force.** For each day, scan forward: O(n²).

**Key insight.** Keep the indices of days **still waiting** for a warmer day. Their temperatures are decreasing from bottom to top; otherwise one of them would already have been answered. A warmer day pops and answers every colder waiting day.

**Approach.**

1. For each i: while the stack's top is colder than `t[i]`, pop j and set `answer[j] = i - j`.
2. Push i.

```java
--8<-- "java/solutions/Stacks.java:dailyTemperatures"
```

**Complexity.** Time **O(n): each index is pushed and popped once** · Space **O(n)**

**Edge cases & follow-ups.**

- Days left on the stack at the end keep 0.
- This template solves Next Greater Element (LC 496, 503 circular: loop twice with `i % n`) and Online Stock Span (LC 901).

## 84. Largest Rectangle in Histogram {#lc-84}

<span class="h">Hard</span> · **Pattern:** Monotonic increasing stack · **Asked at:** Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Find the area of the largest rectangle in a histogram.

**Brute force.** For each bar, expand left and right while bars are at least as tall: O(n²).

**Key insight.** A bar's rectangle extends until the first **lower** bar on each side. In an increasing stack, the element below a bar is its first lower bar on the left. The bar that pops it is the first lower bar on its right. So each pop knows its full width.

**Approach.**

1. Iterate i from 0 to n, using height 0 at i = n as a sentinel that flushes the stack.
2. While the current height < the top's height: pop the top. Its width is `i - newTop - 1`, or `i` if the stack is now empty.
3. Push i.

```java
--8<-- "java/solutions/Stacks.java:largestRectangleArea"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- All equal heights, and strictly increasing heights: the sentinel handles both.
- Builds into LC 85 (Maximal Rectangle): run this on each row's running heights.

## 1249. Minimum Remove to Make Valid Parentheses {#lc-1249}

<span class="m">Medium</span> · **Pattern:** Stack of indices · **Asked at:** Meta

**Problem.** Remove as few parentheses as possible so that the string is valid. Return any valid result.

**Brute force.** Try removing every subset of parentheses: exponential.

**Key insight.** Each `)` either matches an earlier unmatched `(` or must go. After the scan, any `(` still unmatched must go too. Remove exactly those characters.

**Approach.**

1. Push the index of each `(`.
2. On `)`: pop a `(` if there is one; otherwise mark this `)` for removal.
3. Mark every index left on the stack, then build the string without the marked characters.

```java
--8<-- "java/solutions/Stacks.java:minRemoveToMakeValid"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- This keeps letters, so it's not just a counting problem.
- Without a stack: count unmatched `)` going left to right, then unmatched `(` going right to left.
- Meta asks this very often, so practise writing it in under 10 minutes.

## 227. Basic Calculator II {#lc-227}

<span class="m">Medium</span> · **Pattern:** Stack with operator precedence · **Asked at:** Meta

**Problem.** Evaluate a string with non-negative integers and `+ - * /` (no parentheses). Division truncates toward zero.

**Brute force.** Build an expression tree, or convert to postfix: correct, but far more code than the interview allows.

**Key insight.** `*` and `/` bind tighter, so apply them **immediately** to the previous number on the stack. Push `+n` and `-n` as signed numbers. The answer is the sum of the stack.

**Approach.**

1. Read the digits into `num`. On an operator or at the end of the string, apply the **previous** operator `op` to `num`.
2. `+` pushes num, `-` pushes -num, `*` and `/` combine with `pop()`.
3. Then set `op` to the current char and reset `num`.

```java
--8<-- "java/solutions/Stacks.java:calculate"
```

**Complexity.** Time **O(n)** · Space **O(n), or O(1) by keeping only the last term**

**Edge cases & follow-ups.**

- Spaces anywhere.
- Java's `/` truncates toward zero, which is what's required.
- With parentheses (LC 224, 772): recurse on each `(`, or keep a stack of (result, sign).

## 71. Simplify Path {#lc-71}

<span class="m">Medium</span> · **Pattern:** Stack of directory names · **Asked at:** Meta

**Problem.** Turn a Unix path into its canonical form.

**Brute force.** Repeated string replacements: fragile and wrong for names like `...`.

**Key insight.** Split on `/` and process each part: empty parts and `.` mean nothing, `..` goes up one level (pops), and anything else is a directory name (pushes).

**Approach.**

1. `split("/")`.
2. Skip `""` and `"."`. On `".."` pop if the stack isn't empty. Otherwise push.
3. Join with `/` and add the leading `/`.

```java
--8<-- "java/solutions/Stacks.java:simplifyPath"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- `/../` stays `/` (you can't go above the root).
- `...` is a valid directory name.
- Using a `Deque` as a queue at the end avoids reversing the stack.

## 901. Online Stock Span {#lc-901}

<span class="m">Medium</span> · **Pattern:** Monotonic stack with counts · **Asked at:** Adobe / Salesforce / Oracle

**Problem.** For each new price, return how many consecutive days (including today) had a price ≤ today's.

**Brute force.** Scan backwards each day: O(n) per call, O(n²) in total.

**Key insight.** Keep `{price, span}` pairs with prices decreasing down the stack. When a price ≥ the top arrives, the top's whole span is covered too, so **absorb** it: pop it and add its span.

**Approach.**

1. `span = 1`.
2. While the top's price ≤ the new price: `span += pop().span`.
3. Push `{price, span}`.

```java
--8<-- "java/solutions/Stacks.java:stockSpanner"
```

**Complexity.** Time **amortised O(1) per call** · Space **O(n)**

**Edge cases & follow-ups.**

- This is LC 739 (Daily Temperatures) looking backwards, built online.
- Storing spans is what makes it O(1) amortised: you never re-walk popped days.

## 853. Car Fleet {#lc-853}

<span class="m">Medium</span> · **Pattern:** Sort by position + monotonic stack of times · **Asked at:** Google

**Problem.** Cars drive toward a target and can't pass each other; a car that catches up joins the car ahead as one fleet. How many fleets arrive?

**Brute force.** Simulate time steps: slow, and it breaks on fractional meeting times.

**Key insight.** Sort the cars by position, **closest to the target first**. Work out each car's solo arrival time. A car that would arrive **no later** than the fleet in front catches it and merges. Only a car that arrives strictly later starts a new fleet.

**Approach.**

1. Sort the indices by position, descending.
2. `t = (target - pos) / speed` as a double.
3. If `t > aheadTime`, count a new fleet and set `aheadTime = t`. Otherwise the car merges.

```java
--8<-- "java/solutions/Stacks.java:carFleet"
```

**Complexity.** Time **O(n log n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Equal arrival times merge: catching up exactly at the target still counts as one fleet.
- Use doubles, or compare `(target-p1)*s2` with `(target-p2)*s1` in longs to avoid rounding.
- As a monotonic stack of times, only the top is ever compared, so a single variable does the job.

## 1762. Buildings With an Ocean View {#lc-1762}

<span class="m">Medium</span> · **Pattern:** Right-to-left max / monotonic stack · **Asked at:** Meta

**Problem.** The ocean is on the right. Return the indices of the buildings that are taller than every building to their right.

**Brute force.** For each building, scan everything to its right: O(n²).

**Key insight.** Scan from the **right**, tracking the tallest height seen so far. A building has a view exactly when it's taller than that maximum. Pushing these indices onto a stack during the scan leaves them in ascending order with no extra sort.

**Approach.**

1. `tallest = 0`. For `i` from `n-1` down to 0:
2. if `h[i] > tallest`, push `i` and set `tallest = h[i]`.
3. Read the stack top-first; that order is already ascending.

```java
--8<-- "java/solutions/Stacks.java:findBuildings"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Equal heights block the view: `[2,2,2,2]` → `[3]`.
- If you must scan left to right (streaming input), keep a monotonic **decreasing** stack and pop every building that the new one blocks.
- Meta asks this a lot.

## 339. Nested List Weight Sum {#lc-339}

<span class="m">Medium</span> · **Pattern:** DFS with depth · **Asked at:** Meta

**Problem.** Sum every integer in a nested list, each multiplied by its depth (the top level is depth 1).

**Brute force.** Flatten with each value's depth into a list, then sum it: correct, but it uses extra memory for no reason.

**Key insight.** This is a tree walk. Lists are internal nodes and integers are leaves. Pass the depth down the recursion and add `value * depth` at each leaf.

**Approach.**

1. `depthSum(list, 1)`.
2. For each element: an integer adds `value * depth`; a list adds `depthSum(sublist, depth + 1)`.

```java
--8<-- "java/solutions/Stacks.java:depthSum"
```

**Complexity.** Time **O(N), N = all elements** · Space **O(D) recursion**

**Edge cases & follow-ups.**

- Empty inner lists add 0.
- LC 364 (weights inverted, so the deepest level counts 1): BFS keeping a running `levelSum` and adding it once per level. No need to know the max depth first.
- BFS by level works here too: `sum += level * levelSum`.

## 341. Flatten Nested List Iterator {#lc-341}

<span class="m">Medium</span> · **Pattern:** Stack of iterators (lazy) · **Asked at:** Apple

**Problem.** Write an iterator that returns every integer in a nested list, in order.

**Brute force.** Flatten everything in the constructor: O(N) memory up front, and it doesn't work on a huge or streaming input.

**Key insight.** Be **lazy**: keep a stack of iterators, one per list level you're inside. `hasNext()` does the work. It pops used-up levels and descends into sublists until an integer is ready, or the stack is empty.

**Approach.**

1. Push the top-level iterator.
2. `hasNext`: while nothing is ready, pop if the top iterator is used up; otherwise take its next element. An integer becomes `ready`; a list gets its iterator pushed.
3. `next` calls `hasNext()`, then returns and clears `ready`.

```java
--8<-- "java/solutions/Stacks.java:nestedIterator"
```

**Complexity.** Time **amortized O(1) per call** · Space **O(D)**

**Edge cases & follow-ups.**

- `[[],[[]],3]` must yield just `3`. Empty lists are why the work belongs in `hasNext`, not `next`.
- Calling `hasNext()` twice must not skip anything, so cache the value in `ready`.
- Interviewers check that `next()` works even when `hasNext()` wasn't called first.

## Run every solution on this page

All of these are methods in [`java/solutions/Stacks.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Stacks.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Stacks.java
```

```text
--8<-- "java/output/solutions/Stacks.txt"
```
