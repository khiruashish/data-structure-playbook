import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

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

    // --8<-- [start:carFleet]
    // LC 853 Car Fleet: sort cars by position, closest to the target first. Compute each car's arrival
    // time if it drove alone. A car that would arrive no later than the fleet ahead catches it and joins;
    // a slower one starts a new fleet. The fleet times form a monotonic stack; only its top matters.
    // O(n log n) time, O(n) space.
    static int carFleet(int target, int[] position, int[] speed) {
        int n = position.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Integer.compare(position[b], position[a]));
        int fleets = 0;
        double aheadTime = 0;                                         // arrival time of the fleet in front
        for (int i : order) {
            double t = (double) (target - position[i]) / speed[i];
            if (t > aheadTime) {                                      // can't catch up: a new fleet
                fleets++;
                aheadTime = t;
            }
        }
        return fleets;
    }
    // --8<-- [end:carFleet]

    // --8<-- [start:findBuildings]
    // LC 1762 Buildings With an Ocean View (ocean on the right): scan from the right, keeping the tallest
    // height seen. A building taller than everything to its right has a view. Pushing indices onto a stack
    // while scanning right-to-left leaves them in ascending order. O(n) time, O(n) output.
    static int[] findBuildings(int[] heights) {
        Deque<Integer> stack = new ArrayDeque<>();
        int tallest = 0;
        for (int i = heights.length - 1; i >= 0; i--) {
            if (heights[i] > tallest) {
                stack.push(i);
                tallest = heights[i];
            }
        }
        int[] out = new int[stack.size()];
        int k = 0;
        for (int i : stack) out[k++] = i;                             // stack iterates top-first: smallest index first
        return out;
    }
    // --8<-- [end:findBuildings]

    // --8<-- [start:depthSum]
    /** LeetCode's NestedInteger interface, as a record: either a single integer or a list. */
    record NestedInteger(Integer value, List<NestedInteger> list) {
        boolean isInteger() { return value != null; }
        Integer getInteger() { return value; }
        List<NestedInteger> getList() { return list; }
    }

    // LC 339 Nested List Weight Sum: DFS, passing the depth down. Each integer adds value * depth.
    // O(total elements) time, O(max depth) space.
    static int depthSum(List<NestedInteger> list) {
        return depthSum(list, 1);
    }

    private static int depthSum(List<NestedInteger> list, int depth) {
        int sum = 0;
        for (NestedInteger ni : list)
            sum += ni.isInteger() ? ni.getInteger() * depth : depthSum(ni.getList(), depth + 1);
        return sum;
    }
    // --8<-- [end:depthSum]

    // --8<-- [start:nestedIterator]
    // LC 341 Flatten Nested List Iterator: lazy, with a stack of iterators (one per open list level).
    // hasNext() digs down until the next integer is ready, so empty lists like [[],[[]]] are skipped.
    // Amortized O(1) per element, O(max depth) space. Never flattens everything up front.
    static final class NestedIterator implements Iterator<Integer> {
        private final Deque<Iterator<NestedInteger>> stack = new ArrayDeque<>();
        private Integer ready;                                        // the next integer, once found

        NestedIterator(List<NestedInteger> list) {
            stack.push(list.iterator());
        }

        @Override
        public boolean hasNext() {
            while (ready == null && !stack.isEmpty()) {
                if (!stack.peek().hasNext()) { stack.pop(); continue; } // this level is used up
                NestedInteger ni = stack.peek().next();
                if (ni.isInteger()) ready = ni.getInteger();
                else stack.push(ni.getList().iterator());             // descend into the inner list
            }
            return ready != null;
        }

        @Override
        public Integer next() {
            if (!hasNext()) throw new NoSuchElementException();
            Integer v = ready;
            ready = null;
            return v;
        }
    }
    // --8<-- [end:nestedIterator]

    /** Parses LeetCode notation such as "[1,[4,[6]]]" into a list of NestedIntegers. */
    static List<NestedInteger> nested(String s) {
        return parseNested(s, new int[]{0}).getList();
    }

    private static NestedInteger parseNested(String s, int[] i) {
        if (s.charAt(i[0]) == '[') {
            i[0]++;
            List<NestedInteger> list = new ArrayList<>();
            while (s.charAt(i[0]) != ']') {
                list.add(parseNested(s, i));
                if (s.charAt(i[0]) == ',') i[0]++;
            }
            i[0]++;
            return new NestedInteger(null, list);
        }
        int start = i[0];
        while (s.charAt(i[0]) == '-' || Character.isDigit(s.charAt(i[0]))) i[0]++;
        return new NestedInteger(Integer.parseInt(s.substring(start, i[0])), null);
    }

    static List<Integer> drain(NestedIterator it) {
        List<Integer> out = new ArrayList<>();
        while (it.hasNext()) out.add(it.next());
        return out;
    }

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

        check("LC 853  carFleet(12, [10,8,0,5,3], [2,4,1,1,3])", carFleet(12, new int[]{10, 8, 0, 5, 3}, new int[]{2, 4, 1, 1, 3}), 3);
        check("LC 853  carFleet(10, [3], [3])", carFleet(10, new int[]{3}, new int[]{3}), 1);
        check("LC 853  carFleet(100, [0,2,4], [4,2,1])", carFleet(100, new int[]{0, 2, 4}, new int[]{4, 2, 1}), 1);

        check("LC 1762 findBuildings([4,2,3,1])", findBuildings(new int[]{4, 2, 3, 1}), new int[]{0, 2, 3});
        check("LC 1762 findBuildings([4,3,2,1])", findBuildings(new int[]{4, 3, 2, 1}), new int[]{0, 1, 2, 3});
        check("LC 1762 findBuildings([1,3,2,4])", findBuildings(new int[]{1, 3, 2, 4}), new int[]{3});
        check("LC 1762 findBuildings([2,2,2,2])  (equal height blocks the view)", findBuildings(new int[]{2, 2, 2, 2}), new int[]{3});

        check("LC 339  depthSum([[1,1],2,[1,1]])", depthSum(nested("[[1,1],2,[1,1]]")), 10);
        check("LC 339  depthSum([1,[4,[6]]])", depthSum(nested("[1,[4,[6]]]")), 27);
        check("LC 339  depthSum([0])", depthSum(nested("[0]")), 0);

        check("LC 341  NestedIterator([[1,1],2,[1,1]])", drain(new NestedIterator(nested("[[1,1],2,[1,1]]"))), "[1, 1, 2, 1, 1]");
        check("LC 341  NestedIterator([1,[4,[6]]])", drain(new NestedIterator(nested("[1,[4,[6]]]"))), "[1, 4, 6]");
        check("LC 341  NestedIterator([[],[[]],3])  (empty lists skipped)", drain(new NestedIterator(nested("[[],[[]],3]"))), "[3]");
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
