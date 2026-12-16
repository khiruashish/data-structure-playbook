import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Interview solutions: stacks & monotonic stacks. Run (Java 21+):  java Stacks.java
 */
public class Stacks {

    // --8<-- [start:isValid]
    // LC 20 Valid Parentheses: push the EXPECTED closer; every closer must match the top. O(n) time.
    static boolean isValid(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '(' -> stack.push(')');
                case '[' -> stack.push(']');
                case '{' -> stack.push('}');
                default -> { if (stack.isEmpty() || stack.pop() != c) return false; }
            }
        }
        return stack.isEmpty();                                  // leftover openers are unmatched
    }
    // --8<-- [end:isValid]

    // --8<-- [start:minStack]
    // LC 155 Min Stack: each entry stores {value, min of the stack up to here}. All operations O(1).
    static final class MinStack {
        private final Deque<int[]> stack = new ArrayDeque<>();

        void push(int x) {
            int min = stack.isEmpty() ? x : Math.min(x, stack.peek()[1]);
            stack.push(new int[]{x, min});
        }
        void pop()   { stack.pop(); }
        int top()    { return stack.peek()[0]; }
        int getMin() { return stack.peek()[1]; }
    }
    // --8<-- [end:minStack]

    // --8<-- [start:dailyTemperatures]
    // LC 739 Daily Temperatures: monotonic DECREASING stack of indices still waiting for a warmer day.
    // A warmer day pops (and answers) every colder index below it. O(n) time: each index pushed/popped once.
    static int[] dailyTemperatures(int[] t) {
        int[] answer = new int[t.length];
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int i = 0; i < t.length; i++) {
            while (!waiting.isEmpty() && t[i] > t[waiting.peek()]) {
                int j = waiting.pop();
                answer[j] = i - j;
            }
            waiting.push(i);
        }
        return answer;                                           // never-answered days stay 0
    }
    // --8<-- [end:dailyTemperatures]

    // --8<-- [start:largestRectangleArea]
    // LC 84 Largest Rectangle in Histogram: monotonic INCREASING stack. When bar i is lower than the top,
    // the top bar can't extend right any more: its width is bounded by i and the new stack top. O(n).
    static int largestRectangleArea(int[] h) {
        Deque<Integer> stack = new ArrayDeque<>();
        int best = 0;
        for (int i = 0; i <= h.length; i++) {
            int cur = i == h.length ? 0 : h[i];                  // sentinel 0 flushes the stack at the end
            while (!stack.isEmpty() && cur < h[stack.peek()]) {
                int height = h[stack.pop()];
                int left = stack.isEmpty() ? -1 : stack.peek();  // first lower bar on the left
                best = Math.max(best, height * (i - left - 1));
            }
            stack.push(i);
        }
        return best;
    }
    // --8<-- [end:largestRectangleArea]

    public static void main(String[] args) {
        check("LC 20   isValid(\"()[]{}\")", isValid("()[]{}"), true);
        check("LC 20   isValid(\"([)]\")", isValid("([)]"), false);
        check("LC 20   isValid(\"{[]}\")", isValid("{[]}"), true);
        check("LC 20   isValid(\"((\")", isValid("(("), false);

        MinStack ms = new MinStack();
        ms.push(-2); ms.push(0); ms.push(-3);
        int m1 = ms.getMin(); ms.pop();
        check("LC 155  push -2,0,-3; getMin; pop; top; getMin", m1 + "," + ms.top() + "," + ms.getMin(), "-3,0,-2");

        check("LC 739  dailyTemperatures([73,74,75,71,69,72,76,73])",
                dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}), new int[]{1, 1, 4, 2, 1, 1, 0, 0});

        check("LC 84   largestRectangleArea([2,1,5,6,2,3])", largestRectangleArea(new int[]{2, 1, 5, 6, 2, 3}), 10);
        check("LC 84   largestRectangleArea([2,4])", largestRectangleArea(new int[]{2, 4}), 4);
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
