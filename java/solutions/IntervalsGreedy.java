import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeMap;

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

    // --8<-- [start:insertInterval]
    // LC 57 Insert Interval (input sorted, non-overlapping): copy intervals ending before the new one,
    // absorb every interval that overlaps it, then copy the rest. One pass, O(n), no sort needed.
    static int[][] insert(int[][] intervals, int[] add) {
        List<int[]> out = new ArrayList<>();
        int i = 0, n = intervals.length, start = add[0], end = add[1];
        while (i < n && intervals[i][1] < start) out.add(intervals[i++]);          // entirely before
        while (i < n && intervals[i][0] <= end) {                                  // overlapping: merge
            start = Math.min(start, intervals[i][0]);
            end = Math.max(end, intervals[i][1]);
            i++;
        }
        out.add(new int[]{start, end});
        while (i < n) out.add(intervals[i++]);                                     // entirely after
        return out.toArray(new int[0][]);
    }
    // --8<-- [end:insertInterval]

    // --8<-- [start:partitionLabels]
    // LC 763 Partition Labels: record each letter's LAST index. Extend the current part's end to the last
    // index of every letter inside it; when i reaches that end, the part is closed. O(n), O(1).
    static List<Integer> partitionLabels(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
        List<Integer> sizes = new ArrayList<>();
        for (int i = 0, start = 0, end = 0; i < s.length(); i++) {
            end = Math.max(end, last[s.charAt(i) - 'a']);
            if (i == end) { sizes.add(end - start + 1); start = i + 1; }
        }
        return sizes;
    }
    // --8<-- [end:partitionLabels]

    // --8<-- [start:isNStraightHand]
    // LC 846 Hand of Straights: the SMALLEST remaining card must start a group (nothing smaller can
    // precede it). Greedily take card, card+1, ..., card+size-1 using a sorted count map. O(n log n).
    static boolean isNStraightHand(int[] hand, int groupSize) {
        if (hand.length % groupSize != 0) return false;
        TreeMap<Integer, Integer> count = new TreeMap<>();
        for (int c : hand) count.merge(c, 1, Integer::sum);
        while (!count.isEmpty()) {
            int first = count.firstKey();
            for (int c = first; c < first + groupSize; c++) {
                Integer have = count.get(c);
                if (have == null) return false;                  // a gap: no straight possible
                if (have == 1) count.remove(c); else count.put(c, have - 1);
            }
        }
        return true;
    }
    // --8<-- [end:isNStraightHand]

    // --8<-- [start:myCalendarTwo]
    // LC 731 My Calendar II: a "difference map" sweep. +1 at each start, -1 at each end. Walking the
    // keys in order gives the number of bookings active at each point. Add the new booking tentatively;
    // if anything reaches 3, undo it and reject. O(n) per booking, O(n) space.
    static final class MyCalendarTwo {
        private final TreeMap<Integer, Integer> delta = new TreeMap<>();

        boolean book(int start, int end) {
            delta.merge(start, 1, Integer::sum);
            delta.merge(end, -1, Integer::sum);
            int active = 0;
            for (int d : delta.values()) {
                active += d;
                if (active >= 3) {                                    // triple booking: roll back
                    delta.merge(start, -1, Integer::sum);
                    delta.merge(end, 1, Integer::sum);
                    return false;
                }
            }
            return true;
        }
    }
    // --8<-- [end:myCalendarTwo]

    // --8<-- [start:breakPalindrome]
    // LC 1328 Break a Palindrome: greedy for the smallest result. Change the first non-'a' in the FIRST
    // half to 'a' (the middle of an odd length can't help: the string would still be a palindrome).
    // If the first half is all 'a's, change the last character to 'b'. O(n) time, O(n) space.
    static String breakPalindrome(String palindrome) {
        if (palindrome.length() == 1) return "";                      // any single char is a palindrome
        char[] c = palindrome.toCharArray();
        for (int i = 0; i < c.length / 2; i++) {
            if (c[i] != 'a') {
                c[i] = 'a';
                return new String(c);
            }
        }
        c[c.length - 1] = 'b';
        return new String(c);
    }
    // --8<-- [end:breakPalindrome]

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

        check("LC 57   insert([[1,3],[6,9]], [2,5])", insert(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5}), new int[][]{{1, 5}, {6, 9}});
        check("LC 57   insert([[1,2],[3,5],[6,7],[8,10],[12,16]], [4,8])",
                insert(new int[][]{{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, new int[]{4, 8}), new int[][]{{1, 2}, {3, 10}, {12, 16}});
        check("LC 57   insert([], [5,7])", insert(new int[][]{}, new int[]{5, 7}), new int[][]{{5, 7}});

        check("LC 763  partitionLabels(\"ababcbacadefegdehijhklij\")", partitionLabels("ababcbacadefegdehijhklij"), "[9, 7, 8]");
        check("LC 763  partitionLabels(\"eccbbbbdec\")", partitionLabels("eccbbbbdec"), "[10]");

        check("LC 846  isNStraightHand([1,2,3,6,2,3,4,7,8], 3)", isNStraightHand(new int[]{1, 2, 3, 6, 2, 3, 4, 7, 8}, 3), true);
        check("LC 846  isNStraightHand([1,2,3,4,5], 4)", isNStraightHand(new int[]{1, 2, 3, 4, 5}, 4), false);

        MyCalendarTwo cal = new MyCalendarTwo();
        StringBuilder booked = new StringBuilder();
        for (int[] b : new int[][]{{10, 20}, {50, 60}, {10, 40}, {5, 15}, {5, 10}, {25, 55}}) booked.append(cal.book(b[0], b[1])).append(' ');
        check("LC 731  book [10,20],[50,60],[10,40],[5,15],[5,10],[25,55]", booked.toString().trim(), "true true true false true true");

        check("LC 1328 breakPalindrome(abccba)", breakPalindrome("abccba"), "aaccba");
        check("LC 1328 breakPalindrome(a)", breakPalindrome("a"), "");
        check("LC 1328 breakPalindrome(aa)", breakPalindrome("aa"), "ab");
        check("LC 1328 breakPalindrome(aba)  (middle can't help)", breakPalindrome("aba"), "abb");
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
