import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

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

    // --8<-- [start:topKFrequentWords]
    // LC 692 Top K Frequent Words: count, then a min-heap of size k whose "smallest" is the LEAST wanted
    // word: lower count, or alphabetically LATER on ties. Pop into the answer backwards. O(n log k).
    static List<String> topKFrequentWords(String[] words, int k) {
        Map<String, Integer> freq = new HashMap<>();
        for (String w : words) freq.merge(w, 1, Integer::sum);
        PriorityQueue<String> heap = new PriorityQueue<>((a, b) -> {
            int byCount = Integer.compare(freq.get(a), freq.get(b));
            return byCount != 0 ? byCount : b.compareTo(a);      // tie: the later word is "smaller" (evicted first)
        });
        for (String w : freq.keySet()) {
            heap.offer(w);
            if (heap.size() > k) heap.poll();
        }
        LinkedList<String> out = new LinkedList<>();
        while (!heap.isEmpty()) out.addFirst(heap.poll());
        return out;
    }
    // --8<-- [end:topKFrequentWords]

    // --8<-- [start:connectSticks]
    // LC 1167 Minimum Cost to Connect Sticks: always join the two SHORTEST sticks (Huffman coding):
    // short sticks then get re-counted in the most merges. O(n log n).
    static int connectSticks(int[] sticks) {
        PriorityQueue<Integer> heap = new PriorityQueue<>();
        for (int s : sticks) heap.offer(s);
        int cost = 0;
        while (heap.size() > 1) {
            int joined = heap.poll() + heap.poll();
            cost += joined;
            heap.offer(joined);
        }
        return cost;
    }
    // --8<-- [end:connectSticks]

    // --8<-- [start:getSkyline]
    // LC 218 The Skyline Problem: sweep the x-coordinates. At a building's left edge add its height to the
    // live set; at its right edge remove it. After each event, the skyline height is the max of the live
    // set; emit a key point whenever it changes. A TreeMap<height, count> is a max-heap that also removes
    // an arbitrary height in O(log n). O(n log n) time, O(n) space.
    static List<List<Integer>> getSkyline(int[][] buildings) {
        List<int[]> events = new ArrayList<>();
        for (int[] b : buildings) {
            events.add(new int[]{b[0], -b[2]});                       // start: negative, so starts sort first
            events.add(new int[]{b[1], b[2]});                        // end
        }
        // Same x: starts before ends; taller starts first; shorter ends first. No fake key points.
        events.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
        TreeMap<Integer, Integer> live = new TreeMap<>(Map.of(0, 1));  // ground level is always live
        List<List<Integer>> out = new ArrayList<>();
        int prev = 0;
        for (int[] e : events) {
            if (e[1] < 0) live.merge(-e[1], 1, Integer::sum);
            else live.merge(e[1], -1, (a, b) -> a + b == 0 ? null : a + b);  // null removes the key
            int cur = live.lastKey();
            if (cur != prev) {
                out.add(List.of(e[0], cur));
                prev = cur;
            }
        }
        return out;
    }
    // --8<-- [end:getSkyline]

    // --8<-- [start:highFive]
    // LC 1086 High Five: keep a size-5 MIN-heap per student (the top-K pattern), so its top is the
    // smallest of the best five. A TreeMap keeps the student ids sorted for the output.
    // O(n log 5) = O(n) heap work + O(s log s) for the ids, O(s) space.
    static int[][] highFive(int[][] items) {
        TreeMap<Integer, PriorityQueue<Integer>> best = new TreeMap<>();
        for (int[] it : items) {
            PriorityQueue<Integer> h = best.computeIfAbsent(it[0], k -> new PriorityQueue<>());
            h.offer(it[1]);
            if (h.size() > 5) h.poll();                               // drop the lowest of six
        }
        int[][] out = new int[best.size()][];
        int i = 0;
        for (Map.Entry<Integer, PriorityQueue<Integer>> e : best.entrySet()) {
            int sum = 0;
            for (int s : e.getValue()) sum += s;
            out[i++] = new int[]{e.getKey(), sum / 5};                // integer division, as the problem asks
        }
        return out;
    }
    // --8<-- [end:highFive]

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

        check("LC 692  topKFrequentWords([i,love,leetcode,i,love,coding], 2)",
                topKFrequentWords(new String[]{"i", "love", "leetcode", "i", "love", "coding"}, 2), "[i, love]");
        check("LC 692  topKFrequentWords([the,day,is,sunny,the,the,the,sunny,is,is], 4)",
                topKFrequentWords(new String[]{"the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"}, 4), "[the, is, sunny, day]");

        check("LC 1167 connectSticks([2,4,3])", connectSticks(new int[]{2, 4, 3}), 14);
        check("LC 1167 connectSticks([1,8,3,5])", connectSticks(new int[]{1, 8, 3, 5}), 30);
        check("LC 1167 connectSticks([5])", connectSticks(new int[]{5}), 0);

        check("LC 218  getSkyline(5 buildings)",
                getSkyline(new int[][]{{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}}),
                "[[2, 10], [3, 15], [7, 12], [12, 0], [15, 10], [20, 8], [24, 0]]");
        check("LC 218  getSkyline([[0,2,3],[2,5,3]])  (touching, same height)", getSkyline(new int[][]{{0, 2, 3}, {2, 5, 3}}), "[[0, 3], [5, 0]]");
        check("LC 218  getSkyline([[1,5,3],[1,5,5]])  (same start)", getSkyline(new int[][]{{1, 5, 3}, {1, 5, 5}}), "[[1, 5], [5, 0]]");

        check("LC 1086 highFive(2 students, 11 scores)", highFive(new int[][]{{1, 91}, {1, 92}, {2, 93}, {2, 97}, {1, 60}, {2, 77},
                {1, 65}, {1, 87}, {1, 100}, {2, 100}, {2, 76}}), new int[][]{{1, 87}, {2, 88}});
        check("LC 1086 highFive(one student, all 100)", highFive(new int[][]{{1, 100}, {1, 100}, {1, 100}, {1, 100}, {1, 100}}),
                new int[][]{{1, 100}});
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
