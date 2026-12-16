import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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
