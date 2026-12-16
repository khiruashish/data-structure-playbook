import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Greedy algorithms, one method per problem. Each one sorts or scans once and never revisits a choice.
 *
 * Run it (Java 21+):   java GreedyAlgorithms.java
 */
public class GreedyAlgorithms {

    /** Activity selection — max non-overlapping intervals; sort by END time. O(n log n). */
    static List<int[]> activitySelection(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[1]));
        List<int[]> chosen = new ArrayList<>();
        int end = Integer.MIN_VALUE;
        for (int[] in : a) if (in[0] >= end) { chosen.add(in); end = in[1]; }
        return chosen;
    }

    /** Merge overlapping intervals; sort by START time. O(n log n). */
    static List<int[]> mergeIntervals(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
        List<int[]> out = new ArrayList<>();
        for (int[] in : a) {
            if (!out.isEmpty() && in[0] <= out.getLast()[1]) out.getLast()[1] = Math.max(out.getLast()[1], in[1]);
            else out.add(new int[]{in[0], in[1]});
        }
        return out;
    }

    /** Meeting Rooms II — minimum rooms; min-heap of end times. O(n log n). */
    static int minMeetingRooms(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] in : a) {
            if (!ends.isEmpty() && ends.peek() <= in[0]) ends.poll();   // reuse the room that freed first
            ends.offer(in[1]);
        }
        return ends.size();
    }

    /** Jump Game — can we reach the last index? Track the furthest reach. O(n). */
    static boolean canJump(int[] a) {
        int reach = 0;
        for (int i = 0; i < a.length; i++) {
            if (i > reach) return false;
            reach = Math.max(reach, i + a[i]);
        }
        return true;
    }

    /** Jump Game II — minimum jumps, implicit BFS by levels. O(n). */
    static int minJumps(int[] a) {
        int jumps = 0, curEnd = 0, far = 0;
        for (int i = 0; i < a.length - 1; i++) {
            far = Math.max(far, i + a[i]);
            if (i == curEnd) { jumps++; curEnd = far; }
        }
        return jumps;
    }

    /** Gas Station — start index of a full circuit, or -1. O(n). */
    static int canCompleteCircuit(int[] gas, int[] cost) {
        int total = 0, tank = 0, start = 0;
        for (int i = 0; i < gas.length; i++) {
            int diff = gas[i] - cost[i];
            total += diff;
            tank += diff;
            if (tank < 0) { start = i + 1; tank = 0; }               // nobody in [start..i] can be the answer
        }
        return total >= 0 ? start : -1;
    }

    /** Candy — two passes (left→right, right→left). O(n). */
    static int candy(int[] ratings) {
        int n = ratings.length;
        int[] c = new int[n];
        Arrays.fill(c, 1);
        for (int i = 1; i < n; i++) if (ratings[i] > ratings[i - 1]) c[i] = c[i - 1] + 1;
        for (int i = n - 2; i >= 0; i--) if (ratings[i] > ratings[i + 1]) c[i] = Math.max(c[i], c[i + 1] + 1);
        return Arrays.stream(c).sum();
    }

    /** Fractional knapsack — take by value/weight ratio. O(n log n). */
    static double fractionalKnapsack(int[] weight, int[] value, int capacity) {
        Integer[] idx = new Integer[weight.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (x, y) -> Double.compare((double) value[y] / weight[y], (double) value[x] / weight[x]));
        double total = 0;
        int left = capacity;
        for (int i : idx) {
            if (left == 0) break;
            int take = Math.min(left, weight[i]);
            total += (double) value[i] * take / weight[i];
            left -= take;
        }
        return total;
    }

    /** Huffman coding — total cost of merges (= total encoded bits). O(n log n). */
    static long huffmanCost(int[] freq) {
        PriorityQueue<Long> pq = new PriorityQueue<>();
        for (int f : freq) pq.offer((long) f);
        long cost = 0;
        while (pq.size() > 1) {
            long a = pq.poll(), b = pq.poll();
            cost += a + b;
            pq.offer(a + b);
        }
        return cost;
    }

    /** Minimum arrows to burst balloons — sort by end, shoot at the end. O(n log n). */
    static int minArrows(int[][] points) {
        int[][] a = points.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[1]));
        int arrows = 0;
        long pos = Long.MIN_VALUE;
        for (int[] p : a) if (p[0] > pos) { arrows++; pos = p[1]; }
        return arrows;
    }

    /** Task scheduler with cooldown n — math formula on the most frequent task. O(n). */
    static int leastInterval(char[] tasks, int n) {
        int[] cnt = new int[26];
        for (char t : tasks) cnt[t - 'A']++;
        int max = Arrays.stream(cnt).max().orElse(0);
        int maxCount = (int) Arrays.stream(cnt).filter(c -> c == max).count();
        return Math.max(tasks.length, (max - 1) * (n + 1) + maxCount);
    }

    static String show(List<int[]> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int[] x : list) sb.append(sb.length() > 1 ? ", " : "").append(x[0]).append('-').append(x[1]);
        return sb.append(']').toString();
    }

    public static void main(String[] args) {
        int[][] acts = {{1, 4}, {3, 5}, {0, 6}, {5, 7}, {3, 9}, {5, 9}, {6, 10}, {8, 11}, {8, 12}, {2, 14}, {12, 16}};
        System.out.println("Activity selection    -> " + show(activitySelection(acts)));
        System.out.println("Merge intervals       -> " + show(mergeIntervals(new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}, {9, 12}})));
        System.out.println("Meeting rooms needed  -> " + minMeetingRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}, {10, 25}}));
        System.out.println("Can jump [2,3,1,1,4]  -> " + canJump(new int[]{2, 3, 1, 1, 4}));
        System.out.println("Can jump [3,2,1,0,4]  -> " + canJump(new int[]{3, 2, 1, 0, 4}));
        System.out.println("Min jumps [2,3,1,1,4] -> " + minJumps(new int[]{2, 3, 1, 1, 4}));
        System.out.println("Gas station start     -> " + canCompleteCircuit(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}));
        System.out.println("Candy [1,0,2]         -> " + candy(new int[]{1, 0, 2}));
        System.out.println("Fractional knapsack   -> " + fractionalKnapsack(new int[]{10, 20, 30}, new int[]{60, 100, 120}, 50));
        System.out.println("Huffman cost [5,9,12,13,16,45] -> " + huffmanCost(new int[]{5, 9, 12, 13, 16, 45}));
        System.out.println("Min arrows            -> " + minArrows(new int[][]{{10, 16}, {2, 8}, {1, 6}, {7, 12}}));
        System.out.println("Task scheduler n=2    -> " + leastInterval("AAABBB".toCharArray(), 2));
    }
}
