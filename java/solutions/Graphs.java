import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

/**
 * Interview solutions: graphs & grids. Run (Java 21+):  java Graphs.java
 */
public class Graphs {

    // --8<-- [start:numIslands]
    // LC 200 Number of Islands: every unvisited '1' starts a new island; flood-fill it to '0'
    // so it is never counted again. O(m·n) time. Iterative BFS avoids stack overflow on big grids.
    static int numIslands(char[][] grid) {
        int m = grid.length, n = grid[0].length, islands = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) {
                if (grid[r][c] != '1') continue;
                islands++;
                grid[r][c] = '0';                                // mark when ENQUEUED, not when polled
                Queue<int[]> q = new ArrayDeque<>();
                q.offer(new int[]{r, c});
                while (!q.isEmpty()) {
                    int[] cell = q.poll();
                    for (int[] d : dirs) {
                        int nr = cell[0] + d[0], nc = cell[1] + d[1];
                        if (nr >= 0 && nc >= 0 && nr < m && nc < n && grid[nr][nc] == '1') {
                            grid[nr][nc] = '0';
                            q.offer(new int[]{nr, nc});
                        }
                    }
                }
            }
        return islands;
    }
    // --8<-- [end:numIslands]

    // --8<-- [start:canFinish]
    // LC 207 Course Schedule: courses are nodes, prerequisites are edges; finishable <=> no cycle.
    // Kahn's algorithm: repeatedly take courses with no remaining prerequisites. O(V + E).
    static boolean canFinish(int numCourses, int[][] prerequisites) {
        List<List<Integer>> next = new ArrayList<>();
        for (int i = 0; i < numCourses; i++) next.add(new ArrayList<>());
        int[] indegree = new int[numCourses];
        for (int[] p : prerequisites) { next.get(p[1]).add(p[0]); indegree[p[0]]++; }   // p[1] before p[0]
        Queue<Integer> ready = new ArrayDeque<>();
        for (int i = 0; i < numCourses; i++) if (indegree[i] == 0) ready.offer(i);
        int taken = 0;
        while (!ready.isEmpty()) {
            int c = ready.poll();
            taken++;
            for (int d : next.get(c)) if (--indegree[d] == 0) ready.offer(d);
        }
        return taken == numCourses;                              // courses left over are stuck in a cycle
    }
    // --8<-- [end:canFinish]

    // --8<-- [start:orangesRotting]
    // LC 994 Rotting Oranges: MULTI-SOURCE BFS. All rotten oranges start in the queue at minute 0;
    // each BFS level is one minute. O(m·n).
    static int orangesRotting(int[][] grid) {
        int m = grid.length, n = grid[0].length, fresh = 0, minutes = 0;
        Queue<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) {
                if (grid[r][c] == 2) q.offer(new int[]{r, c});
                else if (grid[r][c] == 1) fresh++;
            }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty() && fresh > 0) {
            for (int size = q.size(); size > 0; size--) {        // one level = one minute
                int[] cell = q.poll();
                for (int[] d : dirs) {
                    int nr = cell[0] + d[0], nc = cell[1] + d[1];
                    if (nr >= 0 && nc >= 0 && nr < m && nc < n && grid[nr][nc] == 1) {
                        grid[nr][nc] = 2;
                        fresh--;
                        q.offer(new int[]{nr, nc});
                    }
                }
            }
            minutes++;
        }
        return fresh == 0 ? minutes : -1;                        // some orange can never be reached
    }
    // --8<-- [end:orangesRotting]

    // --8<-- [start:findItinerary]
    // LC 332 Reconstruct Itinerary: we must use every ticket once -> an EULERIAN PATH (Hierholzer).
    // Visit destinations in lexical order (min-heap); add an airport to the route only when it is a dead end,
    // then reverse. O(E log E).
    static List<String> findItinerary(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> graph = new HashMap<>();
        for (List<String> t : tickets) graph.computeIfAbsent(t.get(0), k -> new PriorityQueue<>()).offer(t.get(1));
        LinkedList<String> route = new LinkedList<>();
        visit("JFK", graph, route);
        return route;
    }

    private static void visit(String airport, Map<String, PriorityQueue<String>> graph, LinkedList<String> route) {
        PriorityQueue<String> dests = graph.get(airport);
        while (dests != null && !dests.isEmpty()) visit(dests.poll(), graph, route);   // use each ticket once
        route.addFirst(airport);                                 // post-order: prepend = reverse at the end
    }
    // --8<-- [end:findItinerary]

    // --8<-- [start:calcEquation]
    // LC 399 Evaluate Division: a/b = 2 is an edge a->b with weight 2 (and b->a with 1/2).
    // Each query is a DFS that multiplies weights along the path. O(Q·(V + E)).
    static double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
        Map<String, Map<String, Double>> g = new HashMap<>();
        for (int i = 0; i < values.length; i++) {
            String a = equations.get(i).get(0), b = equations.get(i).get(1);
            g.computeIfAbsent(a, k -> new HashMap<>()).put(b, values[i]);
            g.computeIfAbsent(b, k -> new HashMap<>()).put(a, 1 / values[i]);
        }
        double[] out = new double[queries.size()];
        for (int i = 0; i < out.length; i++) {
            String a = queries.get(i).get(0), b = queries.get(i).get(1);
            out[i] = !g.containsKey(a) || !g.containsKey(b) ? -1.0 : ratio(g, a, b, new java.util.HashSet<>());
        }
        return out;
    }

    private static double ratio(Map<String, Map<String, Double>> g, String cur, String target, java.util.Set<String> seen) {
        if (cur.equals(target)) return 1.0;
        seen.add(cur);
        for (Map.Entry<String, Double> e : g.get(cur).entrySet()) {
            if (seen.contains(e.getKey())) continue;
            double r = ratio(g, e.getKey(), target, seen);
            if (r != -1.0) return e.getValue() * r;
        }
        return -1.0;
    }
    // --8<-- [end:calcEquation]

    // --8<-- [start:criticalConnections]
    // LC 1192 Critical Connections (bridges, Tarjan): disc[u] = DFS discovery time,
    // low[u] = earliest time reachable from u's subtree using one back edge.
    // Edge u-v is a bridge when low[v] > disc[u]: v's subtree cannot reach u or above without it. O(V + E).
    static List<List<Integer>> criticalConnections(int n, List<List<Integer>> connections) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (List<Integer> e : connections) { g.get(e.get(0)).add(e.get(1)); g.get(e.get(1)).add(e.get(0)); }
        int[] disc = new int[n], low = new int[n];
        Arrays.fill(disc, -1);
        List<List<Integer>> bridges = new ArrayList<>();
        int[] timer = {0};
        for (int i = 0; i < n; i++) if (disc[i] == -1) dfs(i, -1, g, disc, low, timer, bridges);
        return bridges;
    }

    private static void dfs(int u, int parent, List<List<Integer>> g, int[] disc, int[] low, int[] timer, List<List<Integer>> bridges) {
        disc[u] = low[u] = timer[0]++;
        for (int v : g.get(u)) {
            if (v == parent) continue;                           // don't use the edge we came in on
            if (disc[v] == -1) {
                dfs(v, u, g, disc, low, timer, bridges);
                low[u] = Math.min(low[u], low[v]);
                if (low[v] > disc[u]) bridges.add(List.of(u, v));
            } else low[u] = Math.min(low[u], disc[v]);           // back edge
        }
    }
    // --8<-- [end:criticalConnections]

    // --8<-- [start:shortestPath]
    // LC 1293 Shortest Path with Obstacles Elimination: BFS where the STATE is (row, col, eliminations left).
    // The same cell with more eliminations left is a different, better state. O(m·n·k).
    static int shortestPath(int[][] grid, int k) {
        int m = grid.length, n = grid[0].length;
        if (k >= m + n - 2) return m + n - 2;                    // enough to walk straight through anything
        boolean[][][] seen = new boolean[m][n][k + 1];
        Queue<int[]> q = new ArrayDeque<>();                     // {row, col, eliminationsLeft}
        q.offer(new int[]{0, 0, k});
        seen[0][0][k] = true;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int steps = 0; !q.isEmpty(); steps++) {
            for (int size = q.size(); size > 0; size--) {
                int[] s = q.poll();
                if (s[0] == m - 1 && s[1] == n - 1) return steps;
                for (int[] d : dirs) {
                    int r = s[0] + d[0], c = s[1] + d[1];
                    if (r < 0 || c < 0 || r >= m || c >= n) continue;
                    int left = s[2] - grid[r][c];                // stepping on a wall costs one elimination
                    if (left >= 0 && !seen[r][c][left]) {
                        seen[r][c][left] = true;
                        q.offer(new int[]{r, c, left});
                    }
                }
            }
        }
        return -1;
    }
    // --8<-- [end:shortestPath]

    // --8<-- [start:ladderLength]
    // LC 127 Word Ladder: words are nodes, one-letter changes are edges; fewest steps = BFS.
    // Generate neighbours by trying all 26 letters at each position (cheaper than comparing all word pairs).
    // Remove a word from the set when it is enqueued, so it is never revisited. O(N · L · 26).
    static int ladderLength(String begin, String end, List<String> wordList) {
        Set<String> words = new HashSet<>(wordList);
        if (!words.contains(end)) return 0;
        Queue<String> q = new ArrayDeque<>(List.of(begin));
        for (int steps = 1; !q.isEmpty(); steps++) {
            for (int size = q.size(); size > 0; size--) {
                char[] w = q.poll().toCharArray();
                for (int i = 0; i < w.length; i++) {
                    char original = w[i];
                    for (char c = 'a'; c <= 'z'; c++) {
                        w[i] = c;
                        String next = new String(w);
                        if (next.equals(end)) return steps + 1;
                        if (words.remove(next)) q.offer(next);   // remove() == visited check + mark
                    }
                    w[i] = original;
                }
            }
        }
        return 0;
    }
    // --8<-- [end:ladderLength]

    // --8<-- [start:cloneGraph]
    static final class Node {
        int val;
        List<Node> neighbors = new ArrayList<>();
        Node(int val) { this.val = val; }
    }

    // LC 133 Clone Graph: DFS with a map original -> copy. Creating the copy BEFORE visiting neighbours
    // makes cycles safe: a revisit just returns the existing copy. O(V + E).
    static Node cloneGraph(Node node) {
        return clone(node, new HashMap<>());
    }

    private static Node clone(Node n, Map<Node, Node> copies) {
        if (n == null) return null;
        Node existing = copies.get(n);
        if (existing != null) return existing;
        Node copy = new Node(n.val);
        copies.put(n, copy);
        for (Node nb : n.neighbors) copy.neighbors.add(clone(nb, copies));
        return copy;
    }
    // --8<-- [end:cloneGraph]

    // --8<-- [start:findCircleNum]
    // LC 547 Number of Provinces: Union-Find. Start with n groups; every successful union of two
    // different groups removes one. Path compression + union by size: ~O(n² · α(n)).
    static int findCircleNum(int[][] isConnected) {
        int n = isConnected.length, groups = n;
        int[] parent = new int[n], size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                if (isConnected[i][j] == 0) continue;
                int a = root(parent, i), b = root(parent, j);
                if (a == b) continue;
                if (size[a] < size[b]) { int t = a; a = b; b = t; }
                parent[b] = a;                                   // hang the smaller tree under the larger
                size[a] += size[b];
                groups--;
            }
        return groups;
    }

    private static int root(int[] parent, int x) {
        while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; }   // path halving
        return x;
    }
    // --8<-- [end:findCircleNum]

    // --8<-- [start:networkDelayTime]
    // LC 743 Network Delay Time: Dijkstra from k; the answer is the LARGEST shortest distance
    // (the last node to hear the signal), or -1 if some node is unreachable. O(E log V).
    static int networkDelayTime(int[][] times, int n, int k) {
        List<List<int[]>> g = new ArrayList<>();
        for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
        for (int[] t : times) g.get(t[0]).add(new int[]{t[1], t[2]});
        int[] dist = new int[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
        pq.offer(new int[]{k, 0});
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            if (top[1] > dist[top[0]]) continue;                 // stale entry
            for (int[] e : g.get(top[0]))
                if (top[1] + e[1] < dist[e[0]]) { dist[e[0]] = top[1] + e[1]; pq.offer(new int[]{e[0], dist[e[0]]}); }
        }
        int worst = 0;
        for (int i = 1; i <= n; i++) worst = Math.max(worst, dist[i]);
        return worst == Integer.MAX_VALUE ? -1 : worst;
    }
    // --8<-- [end:networkDelayTime]

    // --8<-- [start:findCheapestPrice]
    // LC 787 Cheapest Flights Within K Stops: Bellman-Ford limited to k+1 rounds (k stops = k+1 edges).
    // Relax from a COPY of last round's prices so one round can't chain several flights. O(k · E).
    static int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        int[] price = new int[n];
        Arrays.fill(price, Integer.MAX_VALUE);
        price[src] = 0;
        for (int round = 0; round <= k; round++) {
            int[] next = price.clone();
            for (int[] f : flights)
                if (price[f[0]] != Integer.MAX_VALUE && price[f[0]] + f[2] < next[f[1]]) next[f[1]] = price[f[0]] + f[2];
            price = next;
        }
        return price[dst] == Integer.MAX_VALUE ? -1 : price[dst];
    }
    // --8<-- [end:findCheapestPrice]

    // --8<-- [start:pacificAtlantic]
    // LC 417 Pacific Atlantic Water Flow: instead of asking "where can water from this cell go?" for every
    // cell, flow BACKWARDS from each ocean's border uphill (to cells >= current). Cells reached from both
    // oceans are the answer. Two BFS passes, O(m·n).
    static List<List<Integer>> pacificAtlantic(int[][] h) {
        int m = h.length, n = h[0].length;
        boolean[][] pac = new boolean[m][n], atl = new boolean[m][n];
        Queue<int[]> pq = new ArrayDeque<>(), aq = new ArrayDeque<>();
        for (int r = 0; r < m; r++) { mark(pac, pq, r, 0); mark(atl, aq, r, n - 1); }
        for (int c = 0; c < n; c++) { mark(pac, pq, 0, c); mark(atl, aq, m - 1, c); }
        climb(h, pac, pq);
        climb(h, atl, aq);
        List<List<Integer>> out = new ArrayList<>();
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) if (pac[r][c] && atl[r][c]) out.add(List.of(r, c));
        return out;
    }

    private static void mark(boolean[][] seen, Queue<int[]> q, int r, int c) {
        if (!seen[r][c]) { seen[r][c] = true; q.offer(new int[]{r, c}); }
    }

    private static void climb(int[][] h, boolean[][] seen, Queue<int[]> q) {
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] cell = q.poll();
            for (int[] d : dirs) {
                int r = cell[0] + d[0], c = cell[1] + d[1];
                if (r >= 0 && c >= 0 && r < h.length && c < h[0].length && h[r][c] >= h[cell[0]][cell[1]]) mark(seen, q, r, c);
            }
        }
    }
    // --8<-- [end:pacificAtlantic]

    // --8<-- [start:alienOrder]
    // LC 269 Alien Dictionary: each adjacent word pair gives ONE ordering rule - the first position where
    // they differ. Topologically sort the letters (Kahn). Invalid input: a word before its own prefix
    // ("abc" before "ab"), or a cycle. O(total characters).
    static String alienOrder(String[] words) {
        Map<Character, Set<Character>> next = new HashMap<>();
        Map<Character, Integer> indegree = new java.util.TreeMap<>();   // sorted keys: deterministic output
        for (String w : words) for (char c : w.toCharArray()) { next.putIfAbsent(c, new HashSet<>()); indegree.putIfAbsent(c, 0); }
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            if (a.length() > b.length() && a.startsWith(b)) return "";  // prefix after longer word: impossible
            for (int j = 0; j < Math.min(a.length(), b.length()); j++) {
                if (a.charAt(j) == b.charAt(j)) continue;
                if (next.get(a.charAt(j)).add(b.charAt(j))) indegree.merge(b.charAt(j), 1, Integer::sum);
                break;                                           // only the first difference tells us anything
            }
        }
        Queue<Character> q = new ArrayDeque<>();
        indegree.forEach((c, d) -> { if (d == 0) q.offer(c); });
        StringBuilder order = new StringBuilder();
        while (!q.isEmpty()) {
            char c = q.poll();
            order.append(c);
            for (char d : next.get(c)) if (indegree.merge(d, -1, Integer::sum) == 0) q.offer(d);
        }
        return order.length() == indegree.size() ? order.toString() : "";   // leftover letters = cycle
    }
    // --8<-- [end:alienOrder]

    // --8<-- [start:minimumEffortPath]
    // LC 1631 Path With Minimum Effort: Dijkstra where a path's cost is its LARGEST single step,
    // not the sum. The "settle the cheapest frontier cell first" argument still holds. O(m·n·log(m·n)).
    static int minimumEffortPath(int[][] h) {
        int m = h.length, n = h[0].length;
        int[][] effort = new int[m][n];
        for (int[] row : effort) Arrays.fill(row, Integer.MAX_VALUE);
        effort[0][0] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[2], b[2]));
        pq.offer(new int[]{0, 0, 0});
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            if (cur[0] == m - 1 && cur[1] == n - 1) return cur[2];
            if (cur[2] > effort[cur[0]][cur[1]]) continue;
            for (int[] d : dirs) {
                int r = cur[0] + d[0], c = cur[1] + d[1];
                if (r < 0 || c < 0 || r >= m || c >= n) continue;
                int e = Math.max(cur[2], Math.abs(h[r][c] - h[cur[0]][cur[1]]));
                if (e < effort[r][c]) { effort[r][c] = e; pq.offer(new int[]{r, c, e}); }
            }
        }
        return 0;
    }
    // --8<-- [end:minimumEffortPath]

    // --8<-- [start:numIslands2]
    // LC 305 Number of Islands II: online connectivity is union-find's job. Each new land cell starts as
    // its own island (+1); every union with a land neighbour in a different set merges two islands (-1).
    // O(k * alpha(mn)) time for k additions, O(mn) space. A repeated position changes nothing.
    static List<Integer> numIslands2(int m, int n, int[][] positions) {
        int[] parent = new int[m * n];
        Arrays.fill(parent, -1);                                      // -1 = water
        List<Integer> out = new ArrayList<>();
        int islands = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] p : positions) {
            int id = p[0] * n + p[1];
            if (parent[id] == -1) {
                parent[id] = id;
                islands++;
                for (int[] d : dirs) {
                    int r = p[0] + d[0], c = p[1] + d[1];
                    if (r < 0 || c < 0 || r >= m || c >= n || parent[r * n + c] == -1) continue;
                    int a = findRoot(parent, id), b = findRoot(parent, r * n + c);
                    if (a != b) {
                        parent[a] = b;
                        islands--;                                    // two islands became one
                    }
                }
            }
            out.add(islands);
        }
        return out;
    }

    private static int findRoot(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];                            // path halving
            x = parent[x];
        }
        return x;
    }
    // --8<-- [end:numIslands2]

    // --8<-- [start:swimInWater]
    // LC 778 Swim in Rising Water: minimize the MAXIMUM elevation along a path (a bottleneck path).
    // Dijkstra with "cost = max(cost so far, cell)" instead of a sum: always expand the lowest reachable
    // cell. The first time the corner is popped, its cost is the answer. O(n^2 log n) time, O(n^2) space.
    static int swimInWater(int[][] grid) {
        int n = grid.length;
        boolean[][] seen = new boolean[n][n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));  // {time, r, c}
        pq.offer(new int[]{grid[0][0], 0, 0});
        seen[0][0] = true;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (true) {
            int[] cur = pq.poll();
            if (cur[1] == n - 1 && cur[2] == n - 1) return cur[0];
            for (int[] d : dirs) {
                int r = cur[1] + d[0], c = cur[2] + d[1];
                if (r < 0 || c < 0 || r >= n || c >= n || seen[r][c]) continue;
                seen[r][c] = true;
                pq.offer(new int[]{Math.max(cur[0], grid[r][c]), r, c});
            }
        }
    }
    // --8<-- [end:swimInWater]

    // --8<-- [start:numBusesToDestination]
    // LC 815 Bus Routes: the answer counts BUSES, not stops, so BFS by bus. Map each stop to the buses
    // that serve it. Each BFS level boards every unused bus at the frontier stops and reaches all of
    // their stops. Marking a bus as used makes each route's stop list scanned once.
    // O(sum of route lengths) time and space.
    static int numBusesToDestination(int[][] routes, int source, int target) {
        if (source == target) return 0;
        Map<Integer, List<Integer>> busesAt = new HashMap<>();
        for (int b = 0; b < routes.length; b++)
            for (int s : routes[b]) busesAt.computeIfAbsent(s, k -> new ArrayList<>()).add(b);
        boolean[] usedBus = new boolean[routes.length];
        Set<Integer> seenStop = new HashSet<>(List.of(source));
        Queue<Integer> q = new ArrayDeque<>(List.of(source));
        for (int buses = 1; !q.isEmpty(); buses++) {
            for (int size = q.size(); size > 0; size--) {
                for (int b : busesAt.getOrDefault(q.poll(), List.of())) {
                    if (usedBus[b]) continue;
                    usedBus[b] = true;
                    for (int s : routes[b]) {
                        if (s == target) return buses;
                        if (seenStop.add(s)) q.offer(s);
                    }
                }
            }
        }
        return -1;
    }
    // --8<-- [end:numBusesToDestination]

    // --8<-- [start:earliestAcq]
    // LC 1101 Earliest Moment When Everyone Become Friends: process the logs in time order with
    // union-find, counting groups. The first union that brings the count to 1 is the answer.
    // O(L log L) for the sort + O(L * alpha(n)), O(n) space.
    static int earliestAcq(int[][] logs, int n) {
        int[][] sorted = logs.clone();
        Arrays.sort(sorted, (a, b) -> Integer.compare(a[0], b[0]));
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        int groups = n;
        for (int[] log : sorted) {
            int a = findRoot(parent, log[1]), b = findRoot(parent, log[2]);
            if (a != b) {
                parent[a] = b;
                if (--groups == 1) return log[0];
            }
        }
        return -1;
    }
    // --8<-- [end:earliestAcq]

    // --8<-- [start:minKnightMoves]
    // LC 1197 Minimum Knight Moves (infinite board): plain BFS from the origin. The board is symmetric,
    // so solve for (|x|, |y|) and limit the search to cells with both coordinates >= -2. Near the origin a
    // shortest path can briefly go negative, e.g. to (1, 1). O(max(|x|,|y|)^2) time and space.
    static int minKnightMoves(int x, int y) {
        int tx = Math.abs(x), ty = Math.abs(y);
        int[][] moves = {{1, 2}, {2, 1}, {-1, 2}, {2, -1}, {1, -2}, {-2, 1}, {-1, -2}, {-2, -1}};
        Set<Long> seen = new HashSet<>(List.of(0L));
        Queue<int[]> q = new ArrayDeque<>(List.<int[]>of(new int[]{0, 0}));
        for (int steps = 0; ; steps++) {
            for (int size = q.size(); size > 0; size--) {
                int[] cur = q.poll();
                if (cur[0] == tx && cur[1] == ty) return steps;
                for (int[] mv : moves) {
                    int r = cur[0] + mv[0], c = cur[1] + mv[1];
                    if (r < -2 || c < -2) continue;
                    if (seen.add((long) r << 32 | (c & 0xffffffffL))) q.offer(new int[]{r, c});
                }
            }
        }
    }
    // --8<-- [end:minKnightMoves]

    // --8<-- [start:numOfMinutes]
    // LC 1376 Time Needed to Inform All Employees: the company is a tree rooted at the head. The time to
    // reach an employee is the sum of informTime along the path from the head; the answer is the longest
    // such path. Build the children lists, then DFS (an explicit stack, so a long chain can't overflow).
    // O(n) time, O(n) space.
    static int numOfMinutes(int n, int headID, int[] manager, int[] informTime) {
        List<List<Integer>> reports = new ArrayList<>();
        for (int i = 0; i < n; i++) reports.add(new ArrayList<>());
        for (int i = 0; i < n; i++) if (manager[i] != -1) reports.get(manager[i]).add(i);
        int longest = 0;
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{headID, 0});                             // {employee, minute they hear the news}
        while (!stack.isEmpty()) {
            int[] cur = stack.pop();
            longest = Math.max(longest, cur[1]);
            for (int r : reports.get(cur[0])) stack.push(new int[]{r, cur[1] + informTime[cur[0]]});
        }
        return longest;
    }
    // --8<-- [end:numOfMinutes]

    public static void main(String[] args) {
        char[][] g1 = {"11110".toCharArray(), "11010".toCharArray(), "11000".toCharArray(), "00000".toCharArray()};
        check("LC 200  numIslands(grid 1)", numIslands(g1), 1);
        char[][] g2 = {"11000".toCharArray(), "11000".toCharArray(), "00100".toCharArray(), "00011".toCharArray()};
        check("LC 200  numIslands(grid 2)", numIslands(g2), 3);

        check("LC 207  canFinish(2, [[1,0]])", canFinish(2, new int[][]{{1, 0}}), true);
        check("LC 207  canFinish(2, [[1,0],[0,1]])", canFinish(2, new int[][]{{1, 0}, {0, 1}}), false);

        check("LC 994  orangesRotting([[2,1,1],[1,1,0],[0,1,1]])", orangesRotting(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}), 4);
        check("LC 994  orangesRotting([[2,1,1],[0,1,1],[1,0,1]])", orangesRotting(new int[][]{{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}), -1);
        check("LC 994  orangesRotting([[0,2]])", orangesRotting(new int[][]{{0, 2}}), 0);

        check("LC 332  findItinerary([[MUC,LHR],[JFK,MUC],[SFO,SJC],[LHR,SFO]])",
                findItinerary(List.of(List.of("MUC", "LHR"), List.of("JFK", "MUC"), List.of("SFO", "SJC"), List.of("LHR", "SFO"))),
                "[JFK, MUC, LHR, SFO, SJC]");
        check("LC 332  findItinerary(JFK->SFO/ATL loop)",
                findItinerary(List.of(List.of("JFK", "SFO"), List.of("JFK", "ATL"), List.of("SFO", "ATL"), List.of("ATL", "JFK"), List.of("ATL", "SFO"))),
                "[JFK, ATL, JFK, SFO, ATL, SFO]");
        check("LC 332  findItinerary(dead-end first: [[JFK,KUL],[JFK,NRT],[NRT,JFK]])",
                findItinerary(List.of(List.of("JFK", "KUL"), List.of("JFK", "NRT"), List.of("NRT", "JFK"))),
                "[JFK, NRT, JFK, KUL]");

        check("LC 399  calcEquation(a/b=2, b/c=3; a/c, b/a, a/e, a/a, x/x)",
                calcEquation(List.of(List.of("a", "b"), List.of("b", "c")), new double[]{2.0, 3.0},
                        List.of(List.of("a", "c"), List.of("b", "a"), List.of("a", "e"), List.of("a", "a"), List.of("x", "x"))),
                "[6.0, 0.5, -1.0, 1.0, -1.0]");

        check("LC 1192 criticalConnections(4, [[0,1],[1,2],[2,0],[1,3]])",
                criticalConnections(4, List.of(List.of(0, 1), List.of(1, 2), List.of(2, 0), List.of(1, 3))), "[[1, 3]]");

        check("LC 1293 shortestPath([[0,0,0],[1,1,0],[0,0,0],[0,1,1],[0,0,0]], 1)",
                shortestPath(new int[][]{{0, 0, 0}, {1, 1, 0}, {0, 0, 0}, {0, 1, 1}, {0, 0, 0}}, 1), 6);
        check("LC 1293 shortestPath([[0,1,1],[1,1,1],[1,0,0]], 1)",
                shortestPath(new int[][]{{0, 1, 1}, {1, 1, 1}, {1, 0, 0}}, 1), -1);

        check("LC 127  ladderLength(hit -> cog)", ladderLength("hit", "cog", List.of("hot", "dot", "dog", "lot", "log", "cog")), 5);
        check("LC 127  ladderLength(hit -> cog, cog missing)", ladderLength("hit", "cog", List.of("hot", "dot", "dog", "lot", "log")), 0);

        Node[] g = new Node[5];
        for (int i = 1; i <= 4; i++) g[i] = new Node(i);
        int[][] adj = {{}, {2, 4}, {1, 3}, {2, 4}, {1, 3}};
        for (int i = 1; i <= 4; i++) for (int j : adj[i]) g[i].neighbors.add(g[j]);
        Node c1 = cloneGraph(g[1]);
        Map<Integer, Node> seen = new HashMap<>();
        Deque<Node> st = new ArrayDeque<>(List.of(c1));
        boolean deep = true;
        StringBuilder shape = new StringBuilder();
        while (!st.isEmpty()) {
            Node x = st.pop();
            if (seen.putIfAbsent(x.val, x) != null) continue;
            deep &= x != g[x.val];
            for (Node nb : x.neighbors) st.push(nb);
        }
        for (int i = 1; i <= 4; i++) {
            shape.append('[');
            for (Node nb : seen.get(i).neighbors) shape.append(nb.val);
            shape.append(']');
        }
        check("LC 133  cloneGraph([[2,4],[1,3],[2,4],[1,3]])", shape + (deep ? " deep copy" : " SHARED"), "[24][13][24][13] deep copy");

        check("LC 547  findCircleNum([[1,1,0],[1,1,0],[0,0,1]])", findCircleNum(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}), 2);
        check("LC 547  findCircleNum(identity 3x3)", findCircleNum(new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}), 3);

        check("LC 743  networkDelayTime([[2,1,1],[2,3,1],[3,4,1]], 4, 2)", networkDelayTime(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2), 2);
        check("LC 743  networkDelayTime([[1,2,1]], 2, 2)  (1 unreachable)", networkDelayTime(new int[][]{{1, 2, 1}}, 2, 2), -1);

        int[][] fl = {{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}};
        check("LC 787  findCheapestPrice(4 cities, 0->3, k=1)", findCheapestPrice(4, fl, 0, 3, 1), 700);
        int[][] fl2 = {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}};
        check("LC 787  findCheapestPrice(0->2, k=1)", findCheapestPrice(3, fl2, 0, 2, 1), 200);
        check("LC 787  findCheapestPrice(0->2, k=0)", findCheapestPrice(3, fl2, 0, 2, 0), 500);

        int[][] heights = {{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}};
        check("LC 417  pacificAtlantic(5x5)", pacificAtlantic(heights), "[[0, 4], [1, 3], [1, 4], [2, 2], [3, 0], [3, 1], [4, 0]]");

        check("LC 269  alienOrder([wrt,wrf,er,ett,rftt])", alienOrder(new String[]{"wrt", "wrf", "er", "ett", "rftt"}), "wertf");
        check("LC 269  alienOrder([z,x])", alienOrder(new String[]{"z", "x"}), "zx");
        check("LC 269  alienOrder([z,x,z])  (cycle)", alienOrder(new String[]{"z", "x", "z"}), "");
        check("LC 269  alienOrder([abc,ab])  (prefix)", alienOrder(new String[]{"abc", "ab"}), "");

        check("LC 1631 minimumEffortPath([[1,2,2],[3,8,2],[5,3,5]])", minimumEffortPath(new int[][]{{1, 2, 2}, {3, 8, 2}, {5, 3, 5}}), 2);
        check("LC 1631 minimumEffortPath([[1,2,3],[3,8,4],[5,3,5]])", minimumEffortPath(new int[][]{{1, 2, 3}, {3, 8, 4}, {5, 3, 5}}), 1);
        check("LC 1631 minimumEffortPath(all-1 corridor)",
                minimumEffortPath(new int[][]{{1, 2, 1, 1, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 1, 1, 2, 1}}), 0);

        check("LC 305  numIslands2(3, 3, [[0,0],[0,1],[1,2],[2,1]])", numIslands2(3, 3, new int[][]{{0, 0}, {0, 1}, {1, 2}, {2, 1}}), "[1, 1, 2, 3]");
        check("LC 305  numIslands2(1, 1, [[0,0]])", numIslands2(1, 1, new int[][]{{0, 0}}), "[1]");
        check("LC 305  numIslands2(2, 2, [[0,0],[0,0],[1,1],[0,1]])  (repeat, then a merge)",
                numIslands2(2, 2, new int[][]{{0, 0}, {0, 0}, {1, 1}, {0, 1}}), "[1, 1, 2, 1]");

        check("LC 778  swimInWater([[0,2],[1,3]])", swimInWater(new int[][]{{0, 2}, {1, 3}}), 3);
        check("LC 778  swimInWater(5x5 spiral)", swimInWater(new int[][]{{0, 1, 2, 3, 4}, {24, 23, 22, 21, 5},
                {12, 13, 14, 15, 16}, {11, 17, 18, 19, 20}, {10, 9, 8, 7, 6}}), 16);
        check("LC 778  swimInWater([[0]])", swimInWater(new int[][]{{0}}), 0);

        check("LC 815  numBusesToDestination([[1,2,7],[3,6,7]], 1, 6)", numBusesToDestination(new int[][]{{1, 2, 7}, {3, 6, 7}}, 1, 6), 2);
        check("LC 815  numBusesToDestination(5 routes, 15, 12)  (unreachable)",
                numBusesToDestination(new int[][]{{7, 12}, {4, 5, 15}, {6}, {15, 19}, {9, 12, 13}}, 15, 12), -1);
        check("LC 815  numBusesToDestination([[1,2]], 1, 1)  (already there)", numBusesToDestination(new int[][]{{1, 2}}, 1, 1), 0);

        check("LC 1101 earliestAcq(8 logs, n = 6)", earliestAcq(new int[][]{{20190101, 0, 1}, {20190104, 3, 4}, {20190107, 2, 3},
                {20190211, 1, 5}, {20190224, 2, 4}, {20190301, 0, 3}, {20190312, 1, 2}, {20190322, 4, 5}}, 6), 20190301);
        check("LC 1101 earliestAcq(5 logs, n = 4)", earliestAcq(new int[][]{{0, 2, 0}, {1, 0, 1}, {3, 0, 3}, {4, 1, 2}, {7, 3, 1}}, 4), 3);
        check("LC 1101 earliestAcq(never connected)", earliestAcq(new int[][]{{1, 0, 1}}, 3), -1);

        check("LC 1197 minKnightMoves(2, 1)", minKnightMoves(2, 1), 1);
        check("LC 1197 minKnightMoves(5, 5)", minKnightMoves(5, 5), 4);
        check("LC 1197 minKnightMoves(1, 1)  (path dips below zero)", minKnightMoves(1, 1), 2);
        check("LC 1197 minKnightMoves(0, 0)", minKnightMoves(0, 0), 0);
        check("LC 1197 minKnightMoves(-1, 0)", minKnightMoves(-1, 0), 3);
        check("LC 1197 minKnightMoves(300, 0)", minKnightMoves(300, 0), 150);

        check("LC 1376 numOfMinutes(1, 0, [-1], [0])", numOfMinutes(1, 0, new int[]{-1}, new int[]{0}), 0);
        check("LC 1376 numOfMinutes(6, 2, star)", numOfMinutes(6, 2, new int[]{2, 2, -1, 2, 2, 2}, new int[]{0, 0, 1, 0, 0, 0}), 1);
        check("LC 1376 numOfMinutes(7, 6, chain)", numOfMinutes(7, 6, new int[]{1, 2, 3, 4, 5, 6, -1}, new int[]{0, 6, 5, 4, 3, 2, 1}), 21);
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
        if (o instanceof double[] a) return Arrays.toString(a);
        if (o instanceof Object[] a) return Arrays.deepToString(a);
        return String.valueOf(o);
    }

    static void done() {
        System.out.println(failed == 0 ? "All tests passed." : failed + " test(s) FAILED");
        if (failed > 0) System.exit(1);
    }
}
