import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Interview solutions: design-a-data-structure questions. Run (Java 21+):  java Design.java
 */
public class Design {

    // --8<-- [start:lruCache]
    // LC 146 LRU Cache: HashMap (key -> node) for O(1) lookup + doubly linked list ordered by recency
    // (most recent next to head). get/put are O(1). Sentinel head/tail nodes remove null checks.
    static final class LRUCache {
        private static final class Node {
            int key, value;
            Node prev, next;
            Node(int key, int value) { this.key = key; this.value = value; }
        }

        private final int capacity;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);

        LRUCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        int get(int key) {
            Node n = map.get(key);
            if (n == null) return -1;
            moveToFront(n);                                      // reading counts as "used"
            return n.value;
        }

        void put(int key, int value) {
            Node n = map.get(key);
            if (n != null) { n.value = value; moveToFront(n); return; }
            if (map.size() == capacity) {                        // evict the least recently used
                Node lru = tail.prev;
                unlink(lru);
                map.remove(lru.key);                             // why the node stores its key
            }
            n = new Node(key, value);
            map.put(key, n);
            addFront(n);
        }

        private void moveToFront(Node n) { unlink(n); addFront(n); }
        private void unlink(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
        private void addFront(Node n) {
            n.next = head.next; n.prev = head;
            head.next.prev = n; head.next = n;
        }
    }
    // --8<-- [end:lruCache]

    // --8<-- [start:randomizedSet]
    // LC 380 Insert Delete GetRandom O(1): ArrayList for O(1) random access + HashMap value -> index.
    // To remove from the middle in O(1), move the LAST element into the hole, then drop the last slot.
    static final class RandomizedSet {
        private final List<Integer> values = new ArrayList<>();
        private final Map<Integer, Integer> indexOf = new HashMap<>();
        private final Random random = new Random();

        boolean insert(int v) {
            if (indexOf.containsKey(v)) return false;
            indexOf.put(v, values.size());
            values.add(v);
            return true;
        }

        boolean remove(int v) {
            Integer i = indexOf.remove(v);
            if (i == null) return false;
            int last = values.removeLast();
            if (i < values.size()) {                             // v wasn't the last: fill its hole
                values.set(i, last);
                indexOf.put(last, i);
            }
            return true;
        }

        int getRandom() { return values.get(random.nextInt(values.size())); }
    }
    // --8<-- [end:randomizedSet]

    // --8<-- [start:lfuCache]
    // LC 460 LFU Cache: evict the LEAST FREQUENTLY used key, breaking ties by least recently used.
    // key -> value, key -> freq, and freq -> keys in insertion order (LinkedHashSet = LRU within a frequency).
    // minFreq is reset to 1 on every new key. All operations O(1).
    static final class LFUCache {
        private final int capacity;
        private final Map<Integer, Integer> value = new HashMap<>(), freq = new HashMap<>();
        private final Map<Integer, LinkedHashSet<Integer>> byFreq = new HashMap<>();
        private int minFreq = 0;

        LFUCache(int capacity) { this.capacity = capacity; }

        int get(int key) {
            if (!value.containsKey(key)) return -1;
            touch(key);
            return value.get(key);
        }

        void put(int key, int val) {
            if (capacity == 0) return;
            if (value.containsKey(key)) { value.put(key, val); touch(key); return; }
            if (value.size() == capacity) {
                LinkedHashSet<Integer> least = byFreq.get(minFreq);
                int evict = least.iterator().next();             // oldest key with the lowest frequency
                least.remove(evict);
                value.remove(evict);
                freq.remove(evict);
            }
            value.put(key, val);
            freq.put(key, 1);
            byFreq.computeIfAbsent(1, f -> new LinkedHashSet<>()).add(key);
            minFreq = 1;
        }

        private void touch(int key) {                            // move key from freq f to f + 1
            int f = freq.get(key);
            byFreq.get(f).remove(key);
            if (f == minFreq && byFreq.get(f).isEmpty()) minFreq++;
            freq.put(key, f + 1);
            byFreq.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(key);
        }
    }
    // --8<-- [end:lfuCache]

    // --8<-- [start:timeMap]
    // LC 981 Time Based Key-Value Store: per key, a TreeMap timestamp -> value.
    // get(key, t) = floorEntry(t): the latest value set at or before t. set/get O(log n).
    static final class TimeMap {
        private final Map<String, TreeMap<Integer, String>> store = new HashMap<>();

        void set(String key, String value, int timestamp) {
            store.computeIfAbsent(key, k -> new TreeMap<>()).put(timestamp, value);
        }

        String get(String key, int timestamp) {
            TreeMap<Integer, String> versions = store.get(key);
            if (versions == null) return "";
            Map.Entry<Integer, String> e = versions.floorEntry(timestamp);
            return e == null ? "" : e.getValue();
        }
    }
    // --8<-- [end:timeMap]

    // --8<-- [start:myQueue]
    // LC 232 Implement Queue using Stacks: push onto `in`; pop/peek from `out`, refilling it from `in`
    // only when empty (that reverses the order once). Each element moves at most once: amortised O(1).
    static final class MyQueue {
        private final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();

        void push(int x) { in.push(x); }
        int pop()        { peek(); return out.pop(); }
        int peek() {
            if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop());
            return out.peek();
        }
        boolean empty()  { return in.isEmpty() && out.isEmpty(); }
    }
    // --8<-- [end:myQueue]

    // --8<-- [start:randomPick]
    // LC 528 Random Pick with Weight: prefix sums turn weights into ranges on a number line
    // (w = [1,3] -> index 0 owns [1,1], index 1 owns [2,4]). Pick a random point and binary-search its owner.
    // Build O(n), pick O(log n).
    static final class RandomPick {
        private final int[] prefix;
        private final Random random;

        RandomPick(int[] w, Random random) {
            this.random = random;
            prefix = new int[w.length];
            for (int i = 0; i < w.length; i++) prefix[i] = w[i] + (i > 0 ? prefix[i - 1] : 0);
        }

        int pickIndex() { return indexFor(random.nextInt(prefix[prefix.length - 1]) + 1); }

        int indexFor(int target) {                               // first i with prefix[i] >= target
            int lo = 0, hi = prefix.length - 1;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (prefix[mid] < target) lo = mid + 1; else hi = mid;
            }
            return lo;
        }
    }
    // --8<-- [end:randomPick]

    public static void main(String[] args) {
        LRUCache lru = new LRUCache(2);
        StringBuilder sb = new StringBuilder();
        lru.put(1, 1);
        lru.put(2, 2);
        sb.append(lru.get(1)).append(' ');                       // 1 (now 2 is least recent)
        lru.put(3, 3);                                           // evicts 2
        sb.append(lru.get(2)).append(' ');                       // -1
        lru.put(4, 4);                                           // evicts 1
        sb.append(lru.get(1)).append(' ').append(lru.get(3)).append(' ').append(lru.get(4));
        check("LC 146  cap 2: put1 put2 get1 put3 get2 put4 get1 get3 get4", sb.toString(), "1 -1 -1 3 4");

        RandomizedSet rs = new RandomizedSet();
        String ops = rs.insert(1) + " " + rs.remove(2) + " " + rs.insert(2) + " ";
        int r = rs.getRandom();
        ops += (r == 1 || r == 2) + " " + rs.remove(1) + " " + rs.insert(2) + " " + rs.getRandom();
        check("LC 380  insert1 remove2 insert2 random-in-set remove1 insert2 getRandom", ops, "true false true true true false 2");

        LFUCache lfu = new LFUCache(2);
        StringBuilder lf = new StringBuilder();
        lfu.put(1, 1);
        lfu.put(2, 2);
        lf.append(lfu.get(1)).append(' ');                       // 1   (freq: 1->2, 2->1)
        lfu.put(3, 3);                                           // evicts 2 (lowest freq)
        lf.append(lfu.get(2)).append(' ').append(lfu.get(3)).append(' ');   // -1 3 (freq 3->2)
        lfu.put(4, 4);                                           // tie at freq 2: evicts 1 (least recent)
        lf.append(lfu.get(1)).append(' ').append(lfu.get(3)).append(' ').append(lfu.get(4));
        check("LC 460  cap 2: put1 put2 get1 put3 get2 get3 put4 get1 get3 get4", lf.toString(), "1 -1 3 -1 3 4");

        TimeMap tm = new TimeMap();
        tm.set("foo", "bar", 1);
        String t1 = tm.get("foo", 1) + " " + tm.get("foo", 3);
        tm.set("foo", "bar2", 4);
        check("LC 981  set(foo,bar,1) get@1 get@3 set(foo,bar2,4) get@4 get@5 get@0",
                t1 + " " + tm.get("foo", 4) + " " + tm.get("foo", 5) + " [" + tm.get("foo", 0) + "]", "bar bar bar2 bar2 []");

        MyQueue mq = new MyQueue();
        mq.push(1);
        mq.push(2);
        check("LC 232  push1 push2 peek pop empty", mq.peek() + " " + mq.pop() + " " + mq.empty(), "1 1 false");

        RandomPick rp = new RandomPick(new int[]{1, 3}, new Random(42));
        check("LC 528  indexFor(1..4) with w=[1,3]", rp.indexFor(1) + "" + rp.indexFor(2) + rp.indexFor(3) + rp.indexFor(4), "0111");
        int ones = 0;
        for (int i = 0; i < 100_000; i++) ones += rp.pickIndex();
        check("LC 528  pickIndex() returns 1 about 75% of the time", Math.abs(ones / 100_000.0 - 0.75) < 0.01, true);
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
