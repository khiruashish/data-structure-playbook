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

## Run every solution on this page

All of these are methods in [`java/solutions/Stacks.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Stacks.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Stacks.java
```

```text
--8<-- "java/output/solutions/Stacks.txt"
```
