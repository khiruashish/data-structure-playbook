# :material-link-variant: Linked Lists: Solved Interview Questions

Linked-list questions test pointer discipline. Two habits prevent most bugs: a **dummy head** node (so the first node isn't a special case), and drawing three boxes before you rewire anything. Each solution below uses this node:

```java
--8<-- "java/solutions/LinkedLists.java:listNode"
```

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 206 | [Reverse Linked List](#lc-206) | <span class="e">Easy</span> | In-place pointer reversal | O(n) | Microsoft |
| 21 | [Merge Two Sorted Lists](#lc-21) | <span class="e">Easy</span> | Dummy head + two pointers | O(m + n) | Amazon |
| 2 | [Add Two Numbers](#lc-2) | <span class="m">Medium</span> | Digit-by-digit simulation with carry | O(max(m, n)) | Amazon, Adobe / Salesforce / Oracle |
| 23 | [Merge k Sorted Lists](#lc-23) | <span class="h">Hard</span> | Min-heap (k-way merge) | O(N log k) | Amazon, Meta |
| 25 | [Reverse Nodes in k-Group](#lc-25) | <span class="h">Hard</span> | Segment reversal with reconnection | O(n) | Amazon, Microsoft |
| 138 | [Copy List with Random Pointer](#lc-138) | <span class="m">Medium</span> | Hash map old → new | O(n) | Amazon, Microsoft |
| 142 | [Linked List Cycle II](#lc-142) | <span class="m">Medium</span> | Floyd's tortoise and hare | O(n) | Microsoft |
| 160 | [Intersection of Two Linked Lists](#lc-160) | <span class="e">Easy</span> | Two pointers switching lists | O(m + n) | Microsoft |
| 237 | [Delete Node in a Linked List](#lc-237) | <span class="m">Medium</span> | Copy the next node into this one | O(1) | Microsoft |
| 430 | [Flatten a Multilevel Doubly Linked List](#lc-430) | <span class="m">Medium</span> | DFS with a stack of pending nexts | O(n) | Microsoft |

## 206. Reverse Linked List {#lc-206}

<span class="e">Easy</span> · **Pattern:** In-place pointer reversal · **Asked at:** Microsoft

**Problem.** Reverse a singly linked list.

**Brute force.** Copy the values into an array and write them back reversed: O(n) space.

**Key insight.** Walk once and flip each `next` pointer backwards. Save `next` before overwriting it, or you lose the rest of the list.

**Approach.**

1. `prev = null`, `cur = head`.
2. Loop: `next = cur.next`, `cur.next = prev`, `prev = cur`, `cur = next`.
3. Return `prev`.

```java
--8<-- "java/solutions/LinkedLists.java:reverseList"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Empty list and single node both work unchanged.
- The recursive version is O(n) stack. Know it, but prefer the iterative one.
- This is the building block for LC 92 (reverse between m and n), 25 (k-group, below) and 234 (palindrome list).

## 21. Merge Two Sorted Lists {#lc-21}

<span class="e">Easy</span> · **Pattern:** Dummy head + two pointers · **Asked at:** Amazon

**Problem.** Merge two sorted lists into one sorted list by splicing their nodes.

**Brute force.** Collect, sort, rebuild: O((m+n) log(m+n)).

**Key insight.** Compare the two heads, attach the smaller to the tail and advance it. A dummy head node means you never ask "is the result empty?"

**Approach.**

1. `tail = dummy`.
2. While both lists are non-empty, attach the smaller head (use `<=` so the merge is stable).
3. Attach whichever list remains; it's already sorted.

```java
--8<-- "java/solutions/LinkedLists.java:mergeTwoLists"
```

**Complexity.** Time **O(m + n)** · Space **O(1)**

**Edge cases & follow-ups.**

- One empty list → return the other.
- This is the merge step of merge sort on lists (LC 148), and the building block for LC 23 (below).

## 2. Add Two Numbers {#lc-2}

<span class="m">Medium</span> · **Pattern:** Digit-by-digit simulation with carry · **Asked at:** Amazon, Adobe / Salesforce / Oracle

**Problem.** Two numbers are stored as linked lists of digits in **reverse** order. Return their sum as a list.

**Brute force.** Convert to integers and add: this overflows for long lists, so it's wrong.

**Key insight.** Reverse order means the head is the ones digit, so add column by column exactly as on paper, carrying into the next node.

**Approach.**

1. Loop while **either list or the carry** remains.
2. `sum = carry + a.val + b.val`, treating missing digits as 0.
3. Append `sum % 10`; `carry = sum / 10`.

```java
--8<-- "java/solutions/LinkedLists.java:addTwoNumbers"
```

**Complexity.** Time **O(max(m, n))** · Space **O(max(m, n)) for the output**

**Edge cases & follow-ups.**

- A final carry adds an extra node: 999 + 1 = 1000.
- Different lengths.
- Follow-up LC 445 (digits in forward order): use two stacks, or reverse both lists first.

## 23. Merge k Sorted Lists {#lc-23}

<span class="h">Hard</span> · **Pattern:** Min-heap (k-way merge) · **Asked at:** Amazon, Meta

**Problem.** Merge k sorted lists into one sorted list.

**Brute force.** Merge the lists one by one: O(k·N). Or collect and sort everything: O(N log N).

**Key insight.** The next output node is always the smallest of the k current heads, and a min-heap gives that in O(log k).

**Approach.**

1. Push every non-null head into a min-heap ordered by `val`.
2. Pop the smallest, append it, and push its `next` if there is one.
3. Repeat until the heap is empty.

```java
--8<-- "java/solutions/LinkedLists.java:mergeKLists"
```

**Complexity.** Time **O(N log k)** · Space **O(k)**

**Edge cases & follow-ups.**

- Empty lists inside the array: skip the nulls.
- Alternative: divide and conquer, merging pairs (also O(N log k), O(1) extra besides recursion).
- Use `Integer.compare` in the comparator, never `a - b` (it can overflow).

## 25. Reverse Nodes in k-Group {#lc-25}

<span class="h">Hard</span> · **Pattern:** Segment reversal with reconnection · **Asked at:** Amazon, Microsoft

**Problem.** Reverse the nodes k at a time. A leftover group shorter than k stays as it is.

**Brute force.** Push each group onto a stack and rebuild it: O(k) extra space.

**Key insight.** Treat each group as an LC 206 reversal that stops at `groupNext`. Before reversing, check that k nodes remain. Afterwards, the group's old first node is its new last node and becomes the next group's `groupPrev`.

**Approach.**

1. `groupPrev = dummy`. Find `kth` (k steps ahead); stop if it doesn't exist.
2. Reverse from `groupPrev.next` up to `groupNext = kth.next`. Starting `prev` at `groupNext` links the tail automatically.
3. `groupPrev.next = kth`; `groupPrev = oldFirst`.

```java
--8<-- "java/solutions/LinkedLists.java:reverseKGroup"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- k = 1 → unchanged.
- List length a multiple of k.
- Draw the pointers before coding. Interviewers watch for this.

## 138. Copy List with Random Pointer {#lc-138}

<span class="m">Medium</span> · **Pattern:** Hash map old → new · **Asked at:** Amazon, Microsoft

**Problem.** Deep-copy a list whose nodes also have a `random` pointer to any node or to null.

**Brute force.** There's no simpler correct approach: the challenge is that `random` may point to a node that hasn't been copied yet.

**Key insight.** Two passes. First create every copy and map original → copy. Then wire `next` and `random` through the map. `map.get(null)` returning null neatly handles the ends.

**Approach.**

1. Pass 1: `copy.put(node, new Node(node.val))`.
2. Pass 2: `copy(n).next = copy(n.next)`, `copy(n).random = copy(n.random)`.

```java
--8<-- "java/solutions/LinkedLists.java:copyRandomList"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- O(1)-space follow-up: interleave the copies (A→A'→B→B'), set `A'.random = A.random.next`, then separate the two lists.
- This is the same idea as LC 133 Clone Graph (map plus a traversal).

## 142. Linked List Cycle II {#lc-142}

<span class="m">Medium</span> · **Pattern:** Floyd's tortoise and hare · **Asked at:** Microsoft

**Problem.** Return the node where the cycle begins, or null.

**Brute force.** A HashSet of visited nodes: the first repeat is the start. O(n) space.

**Key insight.** Fast (two steps) and slow (one step) pointers meet inside the cycle. The distance from the head to the cycle start equals the distance from the meeting point to the cycle start, going forward round the cycle. So two pointers moving one step at a time from the head and from the meeting point meet exactly at the start.

**Approach.**

1. Phase 1: move slow by one and fast by two until they meet, or fast reaches null (no cycle).
2. Phase 2: `p = head`; move `p` and `slow` one step each until they're equal. Return `p`.

```java
--8<-- "java/solutions/LinkedLists.java:detectCycle"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- The proof: 2(a + b) = a + b + kL ⇒ a = kL − b. Interviewers like hearing it.
- LC 141 is only phase 1. LC 287 (Find the Duplicate Number) is this same algorithm on an array.

## 160. Intersection of Two Linked Lists {#lc-160}

<span class="e">Easy</span> · **Pattern:** Two pointers switching lists · **Asked at:** Microsoft

**Problem.** Return the node where two singly linked lists merge, or null.

**Brute force.** A HashSet of list A's nodes: O(m) space. Or measure both lengths, then advance the longer list by the difference.

**Key insight.** Pointer p walks A then B, and q walks B then A. Both travel `lenA + lenB` in total, so after switching they're the same distance from the shared tail, and they meet at the intersection. Without one, they reach null together.

**Approach.**

1. When `p` reaches the end, it jumps to B's head; when `q` reaches the end, it jumps to A's head.
2. Loop until `p == q`.

```java
--8<-- "java/solutions/LinkedLists.java:getIntersectionNode"
```

**Complexity.** Time **O(m + n)** · Space **O(1)**

**Edge cases & follow-ups.**

- Compare **nodes**, not values: equal values can belong to different nodes.
- Lists of equal length meet in the first pass.
- This same trick gives LCA with parent pointers (LC 1650).

## 237. Delete Node in a Linked List {#lc-237}

<span class="m">Medium</span> · **Pattern:** Copy the next node into this one · **Asked at:** Microsoft

**Problem.** Delete a node from a singly linked list when you're given **only that node**, not the head. It is never the tail.

**Brute force.** Without the head you can't find the previous node, so the usual unlink is impossible.

**Key insight.** You can't remove *this* node, but you can make it **become** its successor: copy the next node's value in, then unlink the next node.

**Approach.**

1. `node.val = node.next.val`.
2. `node.next = node.next.next`.

```java
--8<-- "java/solutions/LinkedLists.java:deleteNode"
```

**Complexity.** Time **O(1)** · Space **O(1)**

**Edge cases & follow-ups.**

- It fails on the tail node. The problem rules that out; say so.
- Talk about the trade-off: anything holding a reference to the *next* node now points at a node that was dropped from the list.
- This is a common warm-up question; the follow-up discussion is what's being tested.

## 430. Flatten a Multilevel Doubly Linked List {#lc-430}

<span class="m">Medium</span> · **Pattern:** DFS with a stack of pending nexts · **Asked at:** Microsoft

**Problem.** Nodes can have a `child` list. Flatten so that each child list comes right after its parent, before the parent's old `next`.

**Brute force.** Collect the nodes in DFS order into an array, then relink them: O(n) extra space.

**Key insight.** It's a preorder walk. At a node with a child, splice the child list in as `next` and push the old `next` on a stack. When a list ends, pop the saved node and attach it. Keep `prev` correct and clear `child`.

**Approach.**

1. Walk `cur` along `next`.
2. If `cur.child`: push `cur.next` (if any), then link `cur ↔ child` and set `child = null`.
3. Else if `cur.next == null` and the stack isn't empty: pop and link `cur ↔ popped`.

```java
--8<-- "java/solutions/LinkedLists.java:flattenMultilevel"
```

**Complexity.** Time **O(n)** · Space **O(depth)**

**Edge cases & follow-ups.**

- Our test checks the list **both ways** (forward | backward), which catches a missing `prev` link.
- A child on the tail node: nothing is pushed, and the child simply continues the list.
- Recursive version: `flattenTail(node)` returns the last node of the flattened part.

## Run every solution on this page

All of these are methods in [`java/solutions/LinkedLists.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/LinkedLists.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/LinkedLists.java
```

```text
--8<-- "java/output/solutions/LinkedLists.txt"
```
