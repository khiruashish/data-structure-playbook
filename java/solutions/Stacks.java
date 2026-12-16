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

    // --8<-- [start:minRemoveToMakeValid]
    // LC 1249 Minimum Remove to Make Valid Parentheses: a stack of indices of unmatched '('.
    // A ')' with nothing to match is removed at once; '(' still on the stack at the end are removed. O(n).
    static String minRemoveToMakeValid(String s) {
        StringBuilder sb = new StringBuilder(s);
        Deque<Integer> open = new ArrayDeque<>();
        for (int i = 0; i < sb.length(); i++) {
            char c = sb.charAt(i);
            if (c == '(') open.push(i);
            else if (c == ')') {
                if (open.isEmpty()) sb.setCharAt(i, '*');        // mark unmatched ')'
                else open.pop();
            }
        }
        while (!open.isEmpty()) sb.setCharAt(open.pop(), '*');   // mark unmatched '('
        return sb.toString().replace("*", "");
    }
    // --8<-- [end:minRemoveToMakeValid]

    // --8<-- [start:calculate]
    // LC 227 Basic Calculator II (+ - * /, no parentheses): push signed numbers; apply * and / immediately
    // to the top of the stack (higher precedence); the answer is the sum of the stack. O(n).
    static int calculate(String s) {
        Deque<Integer> stack = new ArrayDeque<>();
        int num = 0;
        char op = '+';                                           // operator BEFORE the current number
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            if ((!Character.isDigit(c) && c != ' ') || i == s.length() - 1) {
                switch (op) {
                    case '+' -> stack.push(num);
                    case '-' -> stack.push(-num);
                    case '*' -> stack.push(stack.pop() * num);
                    case '/' -> stack.push(stack.pop() / num);   // Java truncates toward zero, as required
                    default -> throw new IllegalStateException();
                }
                op = c;
                num = 0;
            }
        }
        int sum = 0;
        for (int v : stack) sum += v;
        return sum;
    }
    // --8<-- [end:calculate]

    // --8<-- [start:simplifyPath]
    // LC 71 Simplify Path: split on '/', push directory names, pop on "..", ignore "" and ".". O(n).
    static String simplifyPath(String path) {
        Deque<String> dirs = new ArrayDeque<>();
        for (String part : path.split("/")) {
            if (part.isEmpty() || part.equals(".")) continue;
            if (part.equals("..")) { if (!dirs.isEmpty()) dirs.pollLast(); }
            else dirs.offerLast(part);
        }
        return "/" + String.join("/", dirs);
    }
    // --8<-- [end:simplifyPath]

    // --8<-- [start:stockSpanner]
    // LC 901 Online Stock Span: monotonic decreasing stack of {price, span}. A new price absorbs
    // the spans of every smaller-or-equal price below it. Amortised O(1) per call.
    static final class StockSpanner {
        private final Deque<int[]> stack = new ArrayDeque<>();

        int next(int price) {
            int span = 1;
            while (!stack.isEmpty() && stack.peek()[0] <= price) span += stack.pop()[1];
            stack.push(new int[]{price, span});
            return span;
        }
    }
    // --8<-- [end:stockSpanner]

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

        check("LC 1249 minRemoveToMakeValid(\"lee(t(c)o)de)\")", minRemoveToMakeValid("lee(t(c)o)de)"), "lee(t(c)o)de");
        check("LC 1249 minRemoveToMakeValid(\"a)b(c)d\")", minRemoveToMakeValid("a)b(c)d"), "ab(c)d");
        check("LC 1249 minRemoveToMakeValid(\"))((\")", minRemoveToMakeValid("))(("), "");

        check("LC 227  calculate(\"3+2*2\")", calculate("3+2*2"), 7);
        check("LC 227  calculate(\" 3/2 \")", calculate(" 3/2 "), 1);
        check("LC 227  calculate(\" 3+5 / 2 \")", calculate(" 3+5 / 2 "), 5);
        check("LC 227  calculate(\"14-3/2\")", calculate("14-3/2"), 13);

        check("LC 71   simplifyPath(\"/home//foo/\")", simplifyPath("/home//foo/"), "/home/foo");
        check("LC 71   simplifyPath(\"/../\")", simplifyPath("/../"), "/");
        check("LC 71   simplifyPath(\"/a/./b/../../c/\")", simplifyPath("/a/./b/../../c/"), "/c");
        check("LC 71   simplifyPath(\"/.../a\")  ('...' is a name)", simplifyPath("/.../a"), "/.../a");

        StockSpanner sp = new StockSpanner();
        StringBuilder spans = new StringBuilder();
        for (int p : new int[]{100, 80, 60, 70, 60, 75, 85}) spans.append(sp.next(p)).append(' ');
        check("LC 901  spans of 100,80,60,70,60,75,85", spans.toString().trim(), "1 1 1 2 1 4 6");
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
