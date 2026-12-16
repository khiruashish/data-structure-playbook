# :material-link-variant: Linked Lists

## Intuition

A linked list is a treasure hunt: each clue (node) tells you where the next one is. You can't jump to clue #50, but you can insert a new clue anywhere by rewriting **two pointers**.

```mermaid
flowchart LR
  H((head)) --> A["1 | •"] --> B["2 | •"] --> C["3 | •"] --> N[null]
```

| Type | Node has | Use case |
|---|---|---|
| Singly | `val, next` | Stacks, most interview problems |
| Doubly | `val, prev, next` | LRU cache, `LinkedList`, browser history |
| Circular | last → head | Round-robin scheduling, Josephus |

| Operation | Singly | Doubly |
|---|---|---|
| Access k-th | O(n) | O(n) |
| Insert at head | O(1) | O(1) |
| Insert at tail (with tail pointer) | O(1) | O(1) |
| Delete given node | O(n) (need prev) | O(1) |
| Search | O(n) | O(n) |

## Implementation

```java
public final class ListNode {
    int val; ListNode next;
    ListNode(int val) { this.val = val; }
    ListNode(int val, ListNode next) { this.val = val; this.next = next; }
}
```

!!! tip "The dummy (sentinel) node trick"
    `ListNode dummy = new ListNode(0, head);` removes every "what if the head changes?" special case. Return `dummy.next`.

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="listreverse,floydcycle"></div>
<!-- dsp:viz:end -->

## Must-know templates

=== "Reverse (iterative)"

    ```java
    static ListNode reverse(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode next = cur.next;   // 1. save
            cur.next = prev;            // 2. flip
            prev = cur;                 // 3. advance prev
            cur = next;                 // 4. advance cur
        }
        return prev;
    }
    ```

=== "Reverse (recursive)"

    ```java
    static ListNode reverse(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode newHead = reverse(head.next);
        head.next.next = head;
        head.next = null;
        return newHead;
    }
    ```

=== "Middle (fast/slow)"

    ```java
    static ListNode middle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow; // second middle for even length
    }
    ```

=== "Cycle detection (Floyd)"

    ```java
    static ListNode cycleStart(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next; fast = fast.next.next;
            if (slow == fast) {                 // they met inside the cycle
                ListNode p = head;
                while (p != slow) { p = p.next; slow = slow.next; }
                return p;                       // entry point
            }
        }
        return null;
    }
    ```

=== "Merge two sorted"

    ```java
    static ListNode merge(ListNode a, ListNode b) {
        var dummy = new ListNode(0); var tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else                { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;
        return dummy.next;
    }
    ```

=== "Remove N-th from end"

    ```java
    static ListNode removeNthFromEnd(ListNode head, int n) {
        var dummy = new ListNode(0, head);
        ListNode fast = dummy, slow = dummy;
        for (int i = 0; i <= n; i++) fast = fast.next;   // gap of n+1
        while (fast != null) { fast = fast.next; slow = slow.next; }
        slow.next = slow.next.next;
        return dummy.next;
    }
    ```

**Why Floyd works:** say the head-to-entry distance is `a`, the entry-to-meeting-point distance is `b`, and the cycle length is `c`. Fast travels twice as far as slow: `2(a+b) = a+b+kc`, so `a = kc − b`. A pointer starting from the head and one starting from the meeting point therefore reach the entry together.

### Reverse in k-groups (Hard, very common at Amazon and Microsoft)

```java
static ListNode reverseKGroup(ListNode head, int k) {
    var dummy = new ListNode(0, head);
    ListNode groupPrev = dummy;
    while (true) {
        ListNode kth = groupPrev;
        for (int i = 0; i < k && kth != null; i++) kth = kth.next;
        if (kth == null) break;
        ListNode groupNext = kth.next, prev = groupNext, cur = groupPrev.next;
        while (cur != groupNext) { ListNode nx = cur.next; cur.next = prev; prev = cur; cur = nx; }
        ListNode first = groupPrev.next;
        groupPrev.next = kth;
        groupPrev = first;
    }
    return dummy.next;
}
```

**Complexity:** O(n) time and O(1) space, since each node is touched a constant number of times.

## Edge cases

Empty list, one node, two nodes (fast/slow boundaries), a cycle at the head, `k` larger than the length, removing the head.

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 206 | Reverse Linked List | <span class="e">Easy</span> | 3 pointers | All |
| 21 | Merge Two Sorted Lists | <span class="e">Easy</span> | dummy | Amazon, Microsoft |
| 141 | Linked List Cycle | <span class="e">Easy</span> | Floyd | Amazon |
| 876 | Middle of the Linked List | <span class="e">Easy</span> | fast/slow | Service-based |
| 234 | Palindrome Linked List | <span class="e">Easy</span> | middle + reverse | Meta, Amazon |
| 19 | Remove Nth Node From End | <span class="m">Medium</span> | gap pointers | Meta |
| 142 | Linked List Cycle II | <span class="m">Medium</span> | Floyd entry | Microsoft |
| 160 | Intersection of Two Lists | <span class="e">Easy</span> | switch heads | Amazon, Microsoft |
| 2 | Add Two Numbers | <span class="m">Medium</span> | carry | Amazon, Microsoft, Adobe |
| 143 | Reorder List | <span class="m">Medium</span> | middle + reverse + merge | Meta |
| 138 | Copy List with Random Pointer | <span class="m">Medium</span> | interleave / map | Amazon, Microsoft |
| 148 | Sort List | <span class="m">Medium</span> | merge sort | Google |
| 146 | LRU Cache | <span class="m">Medium</span> | DLL + map | Everyone ([see Advanced](advanced.md)) |
| 25 | Reverse Nodes in k-Group | <span class="h">Hard</span> | group reversal | Amazon, Microsoft |
| 23 | Merge k Sorted Lists | <span class="h">Hard</span> | heap | Amazon, Google, Meta |
