import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Interview solutions: linked lists. Run (Java 21+):  java LinkedLists.java
 */
public class LinkedLists {

    // --8<-- [start:listNode]
    static final class ListNode {
        int val;
        ListNode next;
        ListNode(int val) { this.val = val; }
    }
    // --8<-- [end:listNode]

    // --8<-- [start:reverseList]
    // LC 206 Reverse Linked List: walk once, flipping each next pointer. O(n) time, O(1) space.
    static ListNode reverseList(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode next = cur.next;                            // 1. save the rest
            cur.next = prev;                                     // 2. flip the pointer
            prev = cur;                                          // 3. advance both
            cur = next;
        }
        return prev;
    }
    // --8<-- [end:reverseList]

    // --8<-- [start:mergeTwoLists]
    // LC 21 Merge Two Sorted Lists: a dummy head removes the "which list starts?" special case. O(m + n).
    static ListNode mergeTwoLists(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }  // <= keeps the merge stable
            else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;                           // append whatever is left
        return dummy.next;
    }
    // --8<-- [end:mergeTwoLists]

    // --8<-- [start:addTwoNumbers]
    // LC 2 Add Two Numbers: digits are stored in reverse, so add like on paper from the head,
    // carrying into the next node. Keep looping while either list OR the carry remains. O(max(m, n)).
    static ListNode addTwoNumbers(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        int carry = 0;
        while (a != null || b != null || carry != 0) {
            int sum = carry + (a != null ? a.val : 0) + (b != null ? b.val : 0);
            carry = sum / 10;
            tail = tail.next = new ListNode(sum % 10);
            if (a != null) a = a.next;
            if (b != null) b = b.next;
        }
        return dummy.next;
    }
    // --8<-- [end:addTwoNumbers]

    // --8<-- [start:mergeKLists]
    // LC 23 Merge k Sorted Lists: a min-heap holds the current head of each list.
    // Pop the smallest, append it, push its successor. O(N log k) time, O(k) space.
    static ListNode mergeKLists(ListNode[] lists) {
        PriorityQueue<ListNode> heap = new PriorityQueue<>((x, y) -> Integer.compare(x.val, y.val));
        for (ListNode head : lists) if (head != null) heap.offer(head);
        ListNode dummy = new ListNode(0), tail = dummy;
        while (!heap.isEmpty()) {
            ListNode smallest = heap.poll();
            tail = tail.next = smallest;
            if (smallest.next != null) heap.offer(smallest.next);
        }
        return dummy.next;
    }
    // --8<-- [end:mergeKLists]

    // --8<-- [start:reverseKGroup]
    // LC 25 Reverse Nodes in k-Group: check that k nodes remain, reverse exactly those k,
    // reconnect, then move to the next group. Leftover (< k) nodes stay as they are. O(n) time, O(1) space.
    static ListNode reverseKGroup(ListNode head, int k) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode groupPrev = dummy;
        while (true) {
            ListNode kth = groupPrev;
            for (int i = 0; i < k && kth != null; i++) kth = kth.next;
            if (kth == null) break;                              // fewer than k nodes left
            ListNode groupNext = kth.next, prev = groupNext, cur = groupPrev.next;
            while (cur != groupNext) {                           // standard reversal, but stop at groupNext
                ListNode next = cur.next;
                cur.next = prev;
                prev = cur;
                cur = next;
            }
            ListNode oldFirst = groupPrev.next;                  // becomes the group's last node
            groupPrev.next = kth;                                // kth is the new first node
            groupPrev = oldFirst;
        }
        return dummy.next;
    }
    // --8<-- [end:reverseKGroup]

    // --8<-- [start:copyRandomList]
    static final class Node {
        int val;
        Node next, random;
        Node(int val) { this.val = val; }
    }

    // LC 138 Copy List with Random Pointer: map every original node to its copy, then wire
    // next/random through the map. O(n) time, O(n) space. (The interleaving trick gets O(1) space.)
    static Node copyRandomList(Node head) {
        Map<Node, Node> copy = new HashMap<>();
        for (Node cur = head; cur != null; cur = cur.next) copy.put(cur, new Node(cur.val));
        for (Node cur = head; cur != null; cur = cur.next) {
            copy.get(cur).next = copy.get(cur.next);             // get(null) returns null: handles the tail
            copy.get(cur).random = copy.get(cur.random);
        }
        return copy.get(head);
    }
    // --8<-- [end:copyRandomList]

    // --8<-- [start:detectCycle]
    // LC 142 Linked List Cycle II: Floyd. Fast (2x) and slow (1x) meet inside the cycle; then a pointer
    // from the head and one from the meeting point, both at 1x, meet at the cycle's start. O(n), O(1).
    static ListNode detectCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {                                  // inside the cycle
                ListNode p = head;
                while (p != slow) { p = p.next; slow = slow.next; }
                return p;                                        // distance head->start == meet->start (mod cycle)
            }
        }
        return null;
    }
    // --8<-- [end:detectCycle]

    // --8<-- [start:getIntersectionNode]
    // LC 160 Intersection of Two Linked Lists: walk A then B, and B then A. Both pointers travel
    // lenA + lenB, so they line up at the shared node (or both reach null together). O(m + n), O(1).
    static ListNode getIntersectionNode(ListNode a, ListNode b) {
        ListNode p = a, q = b;
        while (p != q) {
            p = p == null ? b : p.next;
            q = q == null ? a : q.next;
        }
        return p;
    }
    // --8<-- [end:getIntersectionNode]

    // ------------------------------------------------------------------ helpers & tests
    static ListNode list(int... vals) {
        ListNode dummy = new ListNode(0), t = dummy;
        for (int v : vals) t = t.next = new ListNode(v);
        return dummy.next;
    }

    static String str(ListNode n) {
        StringBuilder sb = new StringBuilder("[");
        for (; n != null; n = n.next) sb.append(n.val).append(n.next != null ? ", " : "");
        return sb.append(']').toString();
    }

    public static void main(String[] args) {
        check("LC 206  reverseList([1,2,3,4,5])", str(reverseList(list(1, 2, 3, 4, 5))), "[5, 4, 3, 2, 1]");
        check("LC 206  reverseList([])", str(reverseList(null)), "[]");

        check("LC 21   mergeTwoLists([1,2,4], [1,3,4])", str(mergeTwoLists(list(1, 2, 4), list(1, 3, 4))), "[1, 1, 2, 3, 4, 4]");

        check("LC 2    addTwoNumbers([2,4,3], [5,6,4])", str(addTwoNumbers(list(2, 4, 3), list(5, 6, 4))), "[7, 0, 8]");
        check("LC 2    addTwoNumbers([9,9,9,9], [9,9])", str(addTwoNumbers(list(9, 9, 9, 9), list(9, 9))), "[8, 9, 0, 0, 1]");

        check("LC 23   mergeKLists([1,4,5], [1,3,4], [2,6])",
                str(mergeKLists(new ListNode[]{list(1, 4, 5), list(1, 3, 4), list(2, 6)})), "[1, 1, 2, 3, 4, 4, 5, 6]");

        check("LC 25   reverseKGroup([1,2,3,4,5], 2)", str(reverseKGroup(list(1, 2, 3, 4, 5), 2)), "[2, 1, 4, 3, 5]");
        check("LC 25   reverseKGroup([1,2,3,4,5], 3)", str(reverseKGroup(list(1, 2, 3, 4, 5), 3)), "[3, 2, 1, 4, 5]");

        // 7 -> 13 -> 11 -> 10 -> 1, randoms: null, 7, 1, 11, 7
        Node[] n = new Node[5];
        int[] vals = {7, 13, 11, 10, 1};
        for (int i = 0; i < 5; i++) n[i] = new Node(vals[i]);
        for (int i = 0; i < 4; i++) n[i].next = n[i + 1];
        n[1].random = n[0]; n[2].random = n[4]; n[3].random = n[2]; n[4].random = n[0];
        Node c = copyRandomList(n[0]);
        StringBuilder sb = new StringBuilder();
        boolean deep = true;
        for (Node o = n[0], x = c; o != null; o = o.next, x = x.next) {
            deep &= x != o && (x.random == null || x.random != o.random);
            sb.append('[').append(x.val).append(',').append(x.random == null ? "null" : x.random.val).append(']');
        }
        check("LC 138  copyRandomList([[7,null],[13,7],[11,1],[10,11],[1,7]])", sb + (deep ? " (deep copy)" : " (SHARED NODES)"),
                "[7,null][13,7][11,1][10,11][1,7] (deep copy)");

        ListNode cyc = list(3, 2, 0, -4);
        cyc.next.next.next.next = cyc.next;                      // tail -> node at index 1
        ListNode start = detectCycle(cyc);
        check("LC 142  detectCycle([3,2,0,-4], tail->index 1)", start == cyc.next ? "node at index 1 (val 2)" : String.valueOf(start),
                "node at index 1 (val 2)");
        check("LC 142  detectCycle([1,2]) no cycle", detectCycle(list(1, 2)), "null");

        ListNode shared = list(8, 4, 5);
        ListNode la = list(4, 1), lb = list(5, 6, 1);
        la.next.next = shared;
        lb.next.next.next = shared;
        ListNode meet = getIntersectionNode(la, lb);
        check("LC 160  getIntersectionNode([4,1,8,4,5], [5,6,1,8,4,5])", meet == shared ? "shared node 8" : String.valueOf(meet), "shared node 8");
        check("LC 160  getIntersectionNode([2,6,4], [1,5]) none", getIntersectionNode(list(2, 6, 4), list(1, 5)), "null");
        done();
    }

    // ------------------------------------------------------------------ tiny test harness
    static int failed = 0;

    static void check(String label, Object got, Object want) {
        String g = show(got), w = show(want);
        boolean ok = g.equals(w);
        if (!ok) failed++;
        System.out.printf("%s  %s -> %s%s%n", ok ? "PASS" : "FAIL", label, g, ok ? "" : "   (expected " + w + ")");
    }

    static String show(Object o) {
        if (o instanceof int[] a) return Arrays.toString(a);
        if (o instanceof Object[] a) return Arrays.deepToString(a);
        return String.valueOf(o);
    }

    static void done() {
        System.out.println(failed == 0 ? "All tests passed." : failed + " test(s) FAILED");
        if (failed > 0) System.exit(1);
    }
}
