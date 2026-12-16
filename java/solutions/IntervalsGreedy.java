import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Interview solutions: intervals, greedy & Kadane. Run (Java 21+):  java IntervalsGreedy.java
 */
public class IntervalsGreedy {

    // --8<-- [start:merge]
    // LC 56 Merge Intervals: sort by start; each interval either extends the last merged one or starts a new one.
    // O(n log n) time.
    static int[][] merge(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
        List<int[]> out = new ArrayList<>();
        for (int[] in : a) {
            if (!out.isEmpty() && in[0] <= out.getLast()[1])     // overlaps (touching counts)
                out.getLast()[1] = Math.max(out.getLast()[1], in[1]);
            else out.add(new int[]{in[0], in[1]});
        }
        return out.toArray(new int[0][]);
    }
    // --8<-- [end:merge]

    // --8<-- [start:minMeetingRooms]
    // LC 253 Meeting Rooms II: sort by start; a min-heap holds end times of rooms in use.
    // If the earliest-ending room is free by this start, reuse it. Heap size = rooms needed. O(n log n).
    static int minMeetingRooms(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] m : a) {
            if (!ends.isEmpty() && ends.peek() <= m[0]) ends.poll(); // that room is free again
            ends.offer(m[1]);
        }
        return ends.size();
    }
    // --8<-- [end:minMeetingRooms]

    // --8<-- [start:canJump]
    // LC 55 Jump Game: track the furthest index reachable so far; fail if we ever stand beyond it. O(n), O(1).
    static boolean canJump(int[] nums) {
        int reach = 0;
        for (int i = 0; i < nums.length; i++) {
            if (i > reach) return false;                         // stuck before i
            reach = Math.max(reach, i + nums[i]);
        }
        return true;
    }
    // --8<-- [end:canJump]

    // --8<-- [start:maxProfit]
    // LC 121 Best Time to Buy and Sell Stock: remember the cheapest price so far;
    // the best sale today is price - minSoFar. O(n), O(1).
    static int maxProfit(int[] prices) {
        int minPrice = Integer.MAX_VALUE, best = 0;
        for (int p : prices) {
            minPrice = Math.min(minPrice, p);
            best = Math.max(best, p - minPrice);
        }
        return best;
    }
    // --8<-- [end:maxProfit]

    // --8<-- [start:maxSubArray]
    // LC 53 Maximum Subarray (Kadane): at each index either extend the previous run or restart here.
    // O(n), O(1). Starting best at nums[0] handles all-negative arrays.
    static int maxSubArray(int[] nums) {
        int cur = nums[0], best = nums[0];
        for (int i = 1; i < nums.length; i++) {
            cur = Math.max(nums[i], cur + nums[i]);              // a negative running sum only hurts
            best = Math.max(best, cur);
        }
        return best;
    }
    // --8<-- [end:maxSubArray]

    public static void main(String[] args) {
        check("LC 56   merge([[1,3],[2,6],[8,10],[15,18]])", merge(new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}}),
                new int[][]{{1, 6}, {8, 10}, {15, 18}});
        check("LC 56   merge([[1,4],[4,5]])", merge(new int[][]{{1, 4}, {4, 5}}), new int[][]{{1, 5}});
        check("LC 56   merge([[1,4],[2,3]])", merge(new int[][]{{1, 4}, {2, 3}}), new int[][]{{1, 4}});

        check("LC 253  minMeetingRooms([[0,30],[5,10],[15,20]])", minMeetingRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}}), 2);
        check("LC 253  minMeetingRooms([[7,10],[2,4]])", minMeetingRooms(new int[][]{{7, 10}, {2, 4}}), 1);

        check("LC 55   canJump([2,3,1,1,4])", canJump(new int[]{2, 3, 1, 1, 4}), true);
        check("LC 55   canJump([3,2,1,0,4])", canJump(new int[]{3, 2, 1, 0, 4}), false);

        check("LC 121  maxProfit([7,1,5,3,6,4])", maxProfit(new int[]{7, 1, 5, 3, 6, 4}), 5);
        check("LC 121  maxProfit([7,6,4,3,1])", maxProfit(new int[]{7, 6, 4, 3, 1}), 0);

        check("LC 53   maxSubArray([-2,1,-3,4,-1,2,1,-5,4])", maxSubArray(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}), 6);
        check("LC 53   maxSubArray([-3,-1,-2])", maxSubArray(new int[]{-3, -1, -2}), -1);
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
