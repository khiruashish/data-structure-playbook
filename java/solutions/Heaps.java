import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Interview solutions: heaps & top-K. Run (Java 21+):  java Heaps.java
 */
public class Heaps {

    // --8<-- [start:findKthLargest]
    // LC 215 Kth Largest Element: keep a MIN-heap of the k largest seen so far; its top is the answer.
    // O(n log k) time, O(k) space. (Quickselect gives O(n) average; mention it as the follow-up.)
    static int findKthLargest(int[] nums, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>();
        for (int x : nums) {
            heap.offer(x);
            if (heap.size() > k) heap.poll();                    // drop the smallest: it can't be top-k
        }
        return heap.peek();
    }
    // --8<-- [end:findKthLargest]

    // --8<-- [start:topKFrequent]
    // LC 347 Top K Frequent Elements: count, then BUCKET by frequency (a frequency is at most n).
    // Walk buckets from high to low. O(n) time, O(n) space; beats the O(n log k) heap answer.
    @SuppressWarnings("unchecked")
    static int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        List<Integer>[] buckets = new List[nums.length + 1];
        freq.forEach((value, f) -> {
            if (buckets[f] == null) buckets[f] = new ArrayList<>();
            buckets[f].add(value);
        });
        int[] out = new int[k];
        int idx = 0;
        for (int f = nums.length; f > 0 && idx < k; f--)
            if (buckets[f] != null) for (int v : buckets[f]) if (idx < k) out[idx++] = v;
        return out;
    }
    // --8<-- [end:topKFrequent]

    // --8<-- [start:medianFinder]
    // LC 295 Find Median from Data Stream: two heaps. `low` (max-heap) holds the smaller half,
    // `high` (min-heap) the larger half; low may have one extra. addNum O(log n), findMedian O(1).
    static final class MedianFinder {
        private final PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder());
        private final PriorityQueue<Integer> high = new PriorityQueue<>();

        void addNum(int x) {
            low.offer(x);
            high.offer(low.poll());                              // move low's largest up: keeps the halves ordered
            if (high.size() > low.size()) low.offer(high.poll()); // rebalance sizes
        }

        double findMedian() {
            return low.size() > high.size() ? low.peek() : (low.peek() + (double) high.peek()) / 2;
        }
    }
    // --8<-- [end:medianFinder]

    // --8<-- [start:kClosest]
    // LC 973 K Closest Points to Origin: MAX-heap of size k by squared distance (no sqrt needed).
    // O(n log k) time, O(k) space.
    static int[][] kClosest(int[][] points, int k) {
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Long.compare(dist(b), dist(a)));
        for (int[] p : points) {
            heap.offer(p);
            if (heap.size() > k) heap.poll();                    // drop the farthest
        }
        return heap.toArray(new int[0][]);
    }

    private static long dist(int[] p) {
        return (long) p[0] * p[0] + (long) p[1] * p[1];
    }
    // --8<-- [end:kClosest]

    public static void main(String[] args) {
        check("LC 215  findKthLargest([3,2,1,5,6,4], 2)", findKthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2), 5);
        check("LC 215  findKthLargest([3,2,3,1,2,4,5,5,6], 4)", findKthLargest(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4), 4);

        int[] top = topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2);
        Arrays.sort(top);
        check("LC 347  topKFrequent([1,1,1,2,2,3], 2)", top, new int[]{1, 2});

        MedianFinder mf = new MedianFinder();
        StringBuilder sb = new StringBuilder();
        for (int x : new int[]{5, 15, 1, 3}) { mf.addNum(x); sb.append(mf.findMedian()).append(' '); }
        check("LC 295  add 5,15,1,3 -> median after each", sb.toString().trim(), "5.0 10.0 5.0 4.0");

        int[][] close = kClosest(new int[][]{{3, 3}, {5, -1}, {-2, 4}}, 2);
        Arrays.sort(close, (a, b) -> Long.compare(dist(a), dist(b)));
        check("LC 973  kClosest([[3,3],[5,-1],[-2,4]], 2)", close, new int[][]{{3, 3}, {-2, 4}});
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
