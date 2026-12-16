import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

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
