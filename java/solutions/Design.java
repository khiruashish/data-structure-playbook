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

    // --8<-- [start:logger]
    // LC 359 Logger Rate Limiter: map each message to the earliest time it may print again.
    // O(1) per call, O(distinct messages) space. Follow-up: evict old entries (a queue of recent
    // messages, or two maps swapped every 10 s) so memory stays bounded.
    static final class Logger {
        private final Map<String, Integer> nextAllowed = new HashMap<>();

        boolean shouldPrintMessage(int timestamp, String message) {
            if (timestamp < nextAllowed.getOrDefault(message, 0)) return false;
            nextAllowed.put(message, timestamp + 10);
            return true;
        }
    }
    // --8<-- [end:logger]

    // --8<-- [start:hitCounter]
    // LC 362 Design Hit Counter: a ring of 300 buckets, one per second of the window. Bucket t % 300
    // also stores which second it holds, so a stale bucket is reset when reused instead of shifted.
    // O(1) hit, O(300) getHits, O(300) space, however many hits arrive (the follow-up question).
    static final class HitCounter {
        private final int[] second = new int[300], hits = new int[300];

        void hit(int timestamp) {
            int i = timestamp % 300;
            if (second[i] != timestamp) {                             // the bucket holds an old second: reuse it
                second[i] = timestamp;
                hits[i] = 0;
            }
            hits[i]++;
        }

        int getHits(int timestamp) {
            int total = 0;
            for (int i = 0; i < 300; i++) if (timestamp - second[i] < 300) total += hits[i];
            return total;
        }
    }
    // --8<-- [end:hitCounter]

    // --8<-- [start:autocomplete]
    // LC 642 Design Search Autocomplete System: a trie. Each node keeps the counts of the sentences that
    // pass through it, so a query reads the matches straight from the node: no subtree walk.
    // The cursor `cur` follows the typed prefix one char at a time, so each keystroke is O(1) to find.
    // '#' saves the sentence. Insert O(L), query O(k log k) for k matches.
    // Follow-up: keep only a top-3 list per node to cap memory.
    static final class AutocompleteSystem {
        private static final class Node {
            final Map<Character, Node> next = new HashMap<>();
            final Map<String, Integer> counts = new HashMap<>();
        }

        private final Node root = new Node();
        private final StringBuilder typed = new StringBuilder();
        private Node cur = root;                                      // node for `typed`, or null once nothing matches

        AutocompleteSystem(String[] sentences, int[] times) {
            for (int i = 0; i < sentences.length; i++) add(sentences[i], times[i]);
        }

        private void add(String s, int times) {
            Node n = root;
            for (char c : s.toCharArray()) {
                n = n.next.computeIfAbsent(c, k -> new Node());
                n.counts.merge(s, times, Integer::sum);
            }
        }

        List<String> input(char c) {
            if (c == '#') {
                add(typed.toString(), 1);
                typed.setLength(0);
                cur = root;
                return List.of();
            }
            typed.append(c);
            cur = cur == null ? null : cur.next.get(c);
            if (cur == null) return List.of();
            return cur.counts.entrySet().stream()
                    .sorted((a, b) -> !a.getValue().equals(b.getValue())
                            ? Integer.compare(b.getValue(), a.getValue())    // hotter first
                            : a.getKey().compareTo(b.getKey()))              // then ASCII order
                    .limit(3)
                    .map(Map.Entry::getKey)
                    .toList();
        }
    }
    // --8<-- [end:autocomplete]

    // --8<-- [start:snapshotArray]
    // LC 1146 Snapshot Array: copying the array on every snap is O(n) each time. Instead each index keeps
    // its own history: snapId -> value, written only when it changes. get(i, s) is the latest entry with
    // snapId <= s: TreeMap.floorEntry, a binary search. O(log k) set/get, O(1) snap, O(n + sets) space.
    static final class SnapshotArray {
        private final List<TreeMap<Integer, Integer>> history = new ArrayList<>();
        private int snapId = 0;

        SnapshotArray(int length) {
            for (int i = 0; i < length; i++) {
                TreeMap<Integer, Integer> h = new TreeMap<>();
                h.put(0, 0);                                          // every index starts as 0
                history.add(h);
            }
        }

        void set(int index, int val) {
            history.get(index).put(snapId, val);                      // overwrites within the same snap
        }

        int snap() {
            return snapId++;
        }

        int get(int index, int snapId) {
            return history.get(index).floorEntry(snapId).getValue();
        }
    }
    // --8<-- [end:snapshotArray]

    // --8<-- [start:stockPrice]
    // LC 2034 Stock Price Fluctuation: updates can CORRECT an old timestamp, so max/min must allow
    // removals. Keep timestamp -> price, plus a TreeMap price -> count as a multiset of current prices.
    // A correction decrements the old price and increments the new one.
    // O(log n) update, O(1) current, O(log n) max/min, O(n) space.
    static final class StockPrice {
        private final Map<Integer, Integer> priceAt = new HashMap<>();
        private final TreeMap<Integer, Integer> prices = new TreeMap<>();
        private int latest = 0;

        void update(int timestamp, int price) {
            Integer old = priceAt.put(timestamp, price);
            if (old != null) prices.merge(old, -1, (a, b) -> a + b == 0 ? null : a + b);  // drop the wrong price
            prices.merge(price, 1, Integer::sum);
            latest = Math.max(latest, timestamp);
        }

        int current() { return priceAt.get(latest); }
        int maximum() { return prices.lastKey(); }
        int minimum() { return prices.firstKey(); }
    }
    // --8<-- [end:stockPrice]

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

        Logger logger = new Logger();
        StringBuilder printed = new StringBuilder();
        for (Object[] call : new Object[][]{{1, "foo"}, {2, "bar"}, {3, "foo"}, {8, "bar"}, {10, "foo"}, {11, "foo"}})
            printed.append(logger.shouldPrintMessage((Integer) call[0], (String) call[1])).append(' ');
        check("LC 359  Logger foo@1 bar@2 foo@3 bar@8 foo@10 foo@11", printed.toString().trim(), "true true false false false true");

        HitCounter hc = new HitCounter();
        hc.hit(1);
        hc.hit(2);
        hc.hit(3);
        int h4 = hc.getHits(4);
        hc.hit(300);
        int h300 = hc.getHits(300), h301 = hc.getHits(301);
        hc.hit(301);
        check("LC 362  HitCounter hits 1,2,3 | get 4 | hit 300 | get 300, 301 | hit 301 (reuses bucket 1) | get 301",
                h4 + " " + h300 + " " + h301 + " " + hc.getHits(301), "3 4 3 4");

        AutocompleteSystem ac = new AutocompleteSystem(new String[]{"i love you", "island", "iroman", "i love leetcode"}, new int[]{5, 3, 2, 2});
        List<String> replies = new ArrayList<>();
        for (char c : "i a#".toCharArray()) replies.add(ac.input(c).toString());
        check("LC 642  type \"i a#\"", replies, "[[i love you, island, i love leetcode], [i love you, i love leetcode], [], []]");
        replies.clear();
        for (char c : "i a".toCharArray()) replies.add(ac.input(c).toString());
        check("LC 642  type \"i a\" again (\"i a\" now saved once)", replies, "[[i love you, island, i love leetcode], [i love you, i love leetcode, i a], [i a]]");

        SnapshotArray snaps = new SnapshotArray(3);
        snaps.set(0, 5);
        int s0 = snaps.snap();
        snaps.set(0, 6);
        snaps.set(0, 7);
        int s1 = snaps.snap();
        check("LC 1146 set(0,5) snap set(0,6) set(0,7) snap | get(0,s0) get(0,s1) get(1,s0)",
                s0 + " " + s1 + " | " + snaps.get(0, s0) + " " + snaps.get(0, s1) + " " + snaps.get(1, s0), "0 1 | 5 7 0");

        StockPrice sp = new StockPrice();
        sp.update(1, 10);
        sp.update(2, 5);
        String r1 = sp.current() + " " + sp.maximum();
        sp.update(1, 3);
        String r2 = sp.maximum() + "";
        sp.update(4, 2);
        check("LC 2034 update(1,10) update(2,5) current max | update(1,3) max | update(4,2) min",
                r1 + " | " + r2 + " | " + sp.minimum(), "5 10 | 5 | 2");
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
