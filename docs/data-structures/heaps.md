# :material-triangle-outline: Heaps & Priority Queues

## Intuition

A heap is a **complete binary tree** in which every parent is ≤ its children (min-heap). The root is always the minimum. Because the tree is complete, it fits in an array:

`parent(i) = (i−1)/2`, `left(i) = 2i+1`, `right(i) = 2i+2`

```mermaid
flowchart TD
  A((1)) --> B((3)) & C((2))
  B --> D((7)) & E((4))
  C --> F((5))
```
Array: `[1, 3, 2, 7, 4, 5]`

| Operation | Complexity |
|---|---|
| peek (min) | O(1) |
| offer / poll | O(log n) |
| heapify an array | **O(n)** |
| search / remove arbitrary | O(n) |

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="heapops"></div>
<!-- dsp:viz:end -->

## Implementation from scratch

```java
public class MinHeap {
    private int[] a = new int[16];
    private int size;

    public void offer(int x) {
        if (size == a.length) a = Arrays.copyOf(a, size * 2);
        a[size] = x;
        siftUp(size++);
    }
    public int poll() {
        int top = a[0];
        a[0] = a[--size];
        siftDown(0);
        return top;
    }
    public int peek() { return a[0]; }

    private void siftUp(int i) {
        while (i > 0 && a[(i - 1) / 2] > a[i]) { swap(i, (i - 1) / 2); i = (i - 1) / 2; }
    }
    private void siftDown(int i) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, m = i;
            if (l < size && a[l] < a[m]) m = l;
            if (r < size && a[r] < a[m]) m = r;
            if (m == i) return;
            swap(i, m); i = m;
        }
    }
    private void swap(int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }
}
```

**Why heapify is O(n):** sift down every node from `n/2 − 1` to 0. A node at height h costs O(h), and there are about n/2^(h+1) such nodes. Σ h·n/2^(h+1) = O(n).

## Patterns

### 1. Top-K: keep a min-heap of size K, O(n log k)

```java
static int[] topKFrequent(int[] nums, int k) {
    Map<Integer, Integer> freq = new HashMap<>();
    for (int x : nums) freq.merge(x, 1, Integer::sum);
    var pq = new PriorityQueue<Map.Entry<Integer, Integer>>(Map.Entry.comparingByValue());
    for (var e : freq.entrySet()) {
        pq.offer(e);
        if (pq.size() > k) pq.poll();     // drop the smallest
    }
    return pq.stream().mapToInt(Map.Entry::getKey).toArray();
}
```

!!! tip "Top-K alternatives"
    **Quickselect** finds the k-th element in O(n) average time. **Bucket sort** by frequency gives an O(n) Top-K Frequent.

### 2. Two heaps: running median

```java
class MedianFinder {
    private final PriorityQueue<Integer> lo = new PriorityQueue<>(Comparator.reverseOrder()); // max-heap
    private final PriorityQueue<Integer> hi = new PriorityQueue<>();                          // min-heap

    public void addNum(int x) {
        lo.offer(x);
        hi.offer(lo.poll());                    // balance values
        if (hi.size() > lo.size()) lo.offer(hi.poll());   // balance sizes
    }
    public double findMedian() {
        return lo.size() > hi.size() ? lo.peek() : (lo.peek() + (long) hi.peek()) / 2.0;
    }
}
```

### 3. K-way merge: merge k sorted lists, O(N log k)

```java
static ListNode mergeKLists(ListNode[] lists) {
    var pq = new PriorityQueue<ListNode>(Comparator.comparingInt(n -> n.val));
    for (var l : lists) if (l != null) pq.offer(l);
    var dummy = new ListNode(0); var tail = dummy;
    while (!pq.isEmpty()) {
        var n = pq.poll();
        tail = tail.next = n;
        if (n.next != null) pq.offer(n.next);
    }
    return dummy.next;
}
```

### 4. Scheduling / greedy with a heap

Meeting Rooms II: sort by start time, and keep a min-heap of end times. Its size at the end is the number of rooms needed.

```java
static int minMeetingRooms(int[][] iv) {
    Arrays.sort(iv, Comparator.comparingInt(a -> a[0]));
    var ends = new PriorityQueue<Integer>();
    for (int[] m : iv) {
        if (!ends.isEmpty() && ends.peek() <= m[0]) ends.poll();
        ends.offer(m[1]);
    }
    return ends.size();
}
```

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 1046 | Last Stone Weight | <span class="e">Easy</span> | max-heap | Amazon |
| 703 | Kth Largest in a Stream | <span class="e">Easy</span> | size-k min-heap | Amazon |
| 215 | Kth Largest Element | <span class="m">Medium</span> | heap / quickselect | Meta, Amazon, Google |
| 347 | Top K Frequent Elements | <span class="m">Medium</span> | heap / bucket | Amazon, Meta |
| 973 | K Closest Points to Origin | <span class="m">Medium</span> | max-heap of size k | Meta, Amazon |
| 621 | Task Scheduler | <span class="m">Medium</span> | greedy + heap | Meta, Amazon |
| 253 | Meeting Rooms II | <span class="m">Medium</span> | end-time heap | Google, Meta, Amazon |
| 767 | Reorganize String | <span class="m">Medium</span> | max-heap | Amazon, Google |
| 378 | Kth Smallest in Sorted Matrix | <span class="m">Medium</span> | heap / binary search | Google |
| 23 | Merge k Sorted Lists | <span class="h">Hard</span> | k-way merge | Amazon, Google, Meta |
| 295 | Find Median from Data Stream | <span class="h">Hard</span> | two heaps | Amazon, Google, Microsoft |
| 480 | Sliding Window Median | <span class="h">Hard</span> | two heaps + lazy delete | Google |
| 502 | IPO | <span class="h">Hard</span> | two heaps greedy | Amazon |
