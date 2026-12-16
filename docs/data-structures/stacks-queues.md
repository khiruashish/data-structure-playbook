# :material-layers: Stacks & Queues

## Intuition

- **Stack (LIFO)**: a pile of plates. Use it for undo, recursion, matching brackets, and "nearest greater/smaller" problems.
- **Queue (FIFO)**: a ticket line. Use it for BFS, scheduling, and buffering.
- **Deque**: both ends at once. Use it for sliding-window max/min and 0-1 BFS.

| Operation | `ArrayDeque` | Meaning |
|---|---|---|
| `push(x)` / `pop()` / `peek()` | O(1) | Stack (head) |
| `offer(x)` / `poll()` / `peek()` | O(1) | Queue |
| `offerFirst/Last`, `pollFirst/Last` | O(1) | Deque |

```java
Deque<Integer> stack = new ArrayDeque<>();   // NOT java.util.Stack
Deque<Integer> queue = new ArrayDeque<>();   // ArrayDeque rejects null elements
```

## Templates

### Valid parentheses

```java
static boolean isValid(String s) {
    Deque<Character> st = new ArrayDeque<>();
    for (char c : s.toCharArray()) {
        switch (c) {
            case '(' -> st.push(')');
            case '[' -> st.push(']');
            case '{' -> st.push('}');
            default -> { if (st.isEmpty() || st.pop() != c) return false; }
        }
    }
    return st.isEmpty();
}
```

### Monotonic stack: next greater element, O(n)

Keep the stack **decreasing**. When a bigger element arrives, it is the "next greater" for everything it pops.

```java
static int[] nextGreater(int[] a) {
    int n = a.length; int[] res = new int[n];
    Arrays.fill(res, -1);
    Deque<Integer> st = new ArrayDeque<>();   // indices
    for (int i = 0; i < n; i++) {
        while (!st.isEmpty() && a[st.peek()] < a[i]) res[st.pop()] = a[i];
        st.push(i);
    }
    return res;
}
```

### Largest rectangle in a histogram (Hard)

```java
static int largestRectangle(int[] h) {
    Deque<Integer> st = new ArrayDeque<>();
    int best = 0, n = h.length;
    for (int i = 0; i <= n; i++) {
        int cur = (i == n) ? 0 : h[i];
        while (!st.isEmpty() && h[st.peek()] > cur) {
            int height = h[st.pop()];
            int left = st.isEmpty() ? -1 : st.peek();
            best = Math.max(best, height * (i - left - 1));
        }
        st.push(i);
    }
    return best;
}
```

### Min stack: O(1) getMin

```java
class MinStack {
    private final Deque<int[]> st = new ArrayDeque<>();   // {value, minSoFar}
    void push(int x) { st.push(new int[]{x, st.isEmpty() ? x : Math.min(x, st.peek()[1])}); }
    void pop()       { st.pop(); }
    int top()        { return st.peek()[0]; }
    int getMin()     { return st.peek()[1]; }
}
```

### Monotonic deque: sliding window maximum, O(n)

```java
static int[] maxSlidingWindow(int[] a, int k) {
    Deque<Integer> dq = new ArrayDeque<>();   // indices; values decreasing
    int[] res = new int[a.length - k + 1];
    for (int i = 0; i < a.length; i++) {
        if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();       // out of window
        while (!dq.isEmpty() && a[dq.peekLast()] < a[i]) dq.pollLast();    // useless elements
        dq.offerLast(i);
        if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
    }
    return res;
}
```

### Queue using two stacks: amortized O(1)

```java
class MyQueue {
    private final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
    void push(int x) { in.push(x); }
    int pop()  { peek(); return out.pop(); }
    int peek() { if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop()); return out.peek(); }
    boolean empty() { return in.isEmpty() && out.isEmpty(); }
}
```

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 20 | Valid Parentheses | <span class="e">Easy</span> | stack | All |
| 232 | Implement Queue using Stacks | <span class="e">Easy</span> | two stacks | Microsoft |
| 155 | Min Stack | <span class="m">Medium</span> | pair stack | Amazon, Google |
| 150 | Evaluate Reverse Polish Notation | <span class="m">Medium</span> | stack | LinkedIn |
| 739 | Daily Temperatures | <span class="m">Medium</span> | monotonic | Amazon, Google |
| 496/503 | Next Greater Element I/II | <span class="e">Easy</span>/<span class="m">Medium</span> | monotonic (circular: 2n loop) | Amazon |
| 394 | Decode String | <span class="m">Medium</span> | two stacks | Google, Amazon |
| 901 | Online Stock Span | <span class="m">Medium</span> | monotonic | Adobe |
| 71 | Simplify Path | <span class="m">Medium</span> | stack | Meta |
| 84 | Largest Rectangle in Histogram | <span class="h">Hard</span> | monotonic | Google, Amazon |
| 85 | Maximal Rectangle | <span class="h">Hard</span> | histogram per row | Google |
| 239 | Sliding Window Maximum | <span class="h">Hard</span> | monotonic deque | Amazon, Google |
| 224 | Basic Calculator | <span class="h">Hard</span> | sign stack | Google, Meta |
