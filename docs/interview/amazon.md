# :fontawesome-brands-amazon: Amazon

## Process (SDE-1 / SDE-2)

| Stage | What happens |
|---|---|
| Online assessment | 2 coding problems (70–90 min) + work-style survey (+ a debugging section for some roles) |
| Phone screen (sometimes) | 1 coding problem + Leadership Principles (LP) questions |
| Loop (4–5 rounds × 60 min) | Each round: about 20–25 min of LP stories + 30–35 min of coding. SDE-2 and above add **system design** (HLD) and often **LLD / OOD** |
| Bar Raiser | One interviewer from outside the team who can veto the hire |

!!! tip "Amazon specifics"
    - Prepare **2 STAR stories per Leadership Principle** (Customer Obsession, Ownership, Dive Deep, Bias for Action, Deliver Results, Earn Trust, and so on). LPs carry **as much weight** as coding.
    - The coding bar is clean, working, **optimal** code. Interviewers like you to talk through the **brute force → optimal** progression.
    - Expect follow-ups such as "what if the data doesn't fit in memory?" or "what if it's a stream?"

## Most frequently reported coding questions

### Arrays, strings & hashing
| # | Problem | Level |
|---|---|---|
| 1 | [Two Sum](solutions/arrays-hashing.md#lc-1) | <span class="e">Easy</span> |
| 121 | [Best Time to Buy and Sell Stock](solutions/intervals-greedy.md#lc-121) | <span class="e">Easy</span> |
| 937 | [Reorder Data in Log Files](solutions/strings.md#lc-937) | <span class="m">Medium</span> |
| 819 | [Most Common Word](solutions/arrays-hashing.md#lc-819) | <span class="e">Easy</span> |
| 238 | [Product of Array Except Self](solutions/arrays-hashing.md#lc-238) | <span class="m">Medium</span> |
| 49 | [Group Anagrams](solutions/arrays-hashing.md#lc-49) | <span class="m">Medium</span> |
| 3 | [Longest Substring Without Repeating Characters](solutions/two-pointers-window.md#lc-3) | <span class="m">Medium</span> |
| 5 | [Longest Palindromic Substring](solutions/strings.md#lc-5) | <span class="m">Medium</span> |
| 11 | [Container With Most Water](solutions/two-pointers-window.md#lc-11) | <span class="m">Medium</span> |
| 15 | [3Sum](solutions/two-pointers-window.md#lc-15) | <span class="m">Medium</span> |
| 56 | [Merge Intervals](solutions/intervals-greedy.md#lc-56) | <span class="m">Medium</span> |
| 763 | [Partition Labels](solutions/intervals-greedy.md#lc-763) | <span class="m">Medium</span> |
| 560 | [Subarray Sum Equals K](solutions/arrays-hashing.md#lc-560) | <span class="m">Medium</span> |
| 76 | [Minimum Window Substring](solutions/two-pointers-window.md#lc-76) | <span class="h">Hard</span> |
| 42 | [Trapping Rain Water](solutions/two-pointers-window.md#lc-42) | <span class="h">Hard</span> |
| 41 | [First Missing Positive](solutions/arrays-hashing.md#lc-41) | <span class="h">Hard</span> |

### Linked lists, stacks, heaps
| # | Problem | Level |
|---|---|---|
| 21 | [Merge Two Sorted Lists](solutions/linked-lists.md#lc-21) | <span class="e">Easy</span> |
| 2 | [Add Two Numbers](solutions/linked-lists.md#lc-2) | <span class="m">Medium</span> |
| 138 | [Copy List with Random Pointer](solutions/linked-lists.md#lc-138) | <span class="m">Medium</span> |
| 146 | [**LRU Cache**](solutions/design.md#lc-146) | <span class="m">Medium</span> |
| 20 | [Valid Parentheses](solutions/stacks.md#lc-20) | <span class="e">Easy</span> |
| 155 | [Min Stack](solutions/stacks.md#lc-155) | <span class="m">Medium</span> |
| 739 | [Daily Temperatures](solutions/stacks.md#lc-739) | <span class="m">Medium</span> |
| 973 | [K Closest Points to Origin](solutions/heaps.md#lc-973) | <span class="m">Medium</span> |
| 347 | [Top K Frequent Elements](solutions/heaps.md#lc-347) | <span class="m">Medium</span> |
| 692 | [Top K Frequent Words](solutions/heaps.md#lc-692) | <span class="m">Medium</span> |
| 1167 | [Minimum Cost to Connect Sticks](solutions/heaps.md#lc-1167) | <span class="m">Medium</span> |
| 23 | [Merge k Sorted Lists](solutions/linked-lists.md#lc-23) | <span class="h">Hard</span> |
| 295 | [Find Median from Data Stream](solutions/heaps.md#lc-295) | <span class="h">Hard</span> |
| 25 | [Reverse Nodes in k-Group](solutions/linked-lists.md#lc-25) | <span class="h">Hard</span> |

### Trees & graphs
| # | Problem | Level |
|---|---|---|
| 200 | [**Number of Islands** (very frequent)](solutions/graphs.md#lc-200) | <span class="m">Medium</span> |
| 994 | [Rotting Oranges](solutions/graphs.md#lc-994) | <span class="m">Medium</span> |
| [207](solutions/graphs.md#lc-207) / 210 | Course Schedule I / II | <span class="m">Medium</span> |
| 102 / [103](solutions/trees.md#lc-103) | Level Order / Zigzag Traversal | <span class="m">Medium</span> |
| 236 | [Lowest Common Ancestor](solutions/trees.md#lc-236) | <span class="m">Medium</span> |
| 98 | [Validate BST](solutions/trees.md#lc-98) | <span class="m">Medium</span> |
| 199 | [Binary Tree Right Side View](solutions/trees.md#lc-199) | <span class="m">Medium</span> |
| 863 | [All Nodes Distance K](solutions/trees.md#lc-863) | <span class="m">Medium</span> |
| 1192 | [Critical Connections in a Network](solutions/graphs.md#lc-1192) | <span class="h">Hard</span> |
| 127 | [Word Ladder](solutions/graphs.md#lc-127) | <span class="h">Hard</span> |
| 297 | [Serialize and Deserialize Binary Tree](solutions/trees.md#lc-297) | <span class="h">Hard</span> |
| 124 | [Binary Tree Maximum Path Sum](solutions/trees.md#lc-124) | <span class="h">Hard</span> |
| 212 | [Word Search II](solutions/backtracking.md#lc-212) | <span class="h">Hard</span> |
| 1268 | [Search Suggestions System](solutions/binary-search.md#lc-1268) | <span class="m">Medium</span> |

### DP, greedy, backtracking
| # | Problem | Level |
|---|---|---|
| 70 | [Climbing Stairs](solutions/dynamic-programming.md#lc-70) | <span class="e">Easy</span> |
| 322 | [Coin Change](solutions/dynamic-programming.md#lc-322) | <span class="m">Medium</span> |
| 139 | [Word Break](solutions/dynamic-programming.md#lc-139) | <span class="m">Medium</span> |
| 300 | [Longest Increasing Subsequence](solutions/dynamic-programming.md#lc-300) | <span class="m">Medium</span> |
| 1143 | [Longest Common Subsequence](solutions/dynamic-programming.md#lc-1143) | <span class="m">Medium</span> |
| 221 | [Maximal Square](solutions/dynamic-programming.md#lc-221) | <span class="m">Medium</span> |
| 55 | [Jump Game](solutions/intervals-greedy.md#lc-55) | <span class="m">Medium</span> |
| 79 | [Word Search](solutions/backtracking.md#lc-79) | <span class="m">Medium</span> |
| 17 | [Letter Combinations of a Phone Number](solutions/backtracking.md#lc-17) | <span class="m">Medium</span> |
| 22 | [Generate Parentheses](solutions/backtracking.md#lc-22) | <span class="m">Medium</span> |
| 1335 | [Minimum Difficulty of a Job Schedule](solutions/dynamic-programming.md#lc-1335) | <span class="h">Hard</span> |
| 472 | [Concatenated Words](solutions/dynamic-programming.md#lc-472) | <span class="h">Hard</span> |

### Online-assessment style (frequently reported themes)
- Count the items between compartments (prefix sums + binary search)
- Fresh promotion / shopping patterns (sliding window)
- Robot bounded in a circle (LC 1041)
- Load balancing / server allocation (binary search on the answer)
- Minimum swaps to group elements (sliding window)
- Package delivery / truck loading (greedy + sorting)

## Design rounds (SDE-2+)

| LLD / OOD | HLD |
|---|---|
| Parking lot, elevator, vending machine | Design Amazon's product page / cart |
| LRU / LFU cache | URL shortener, rate limiter |
| File system (`ls`, `find` with filters) | Notification service |
| Locker system (Amazon Hub) | Order-tracking system |
| Chess / Tic-Tac-Toe / Snake & Ladder | Recommendation ("customers also bought") |

??? example "Model answer: Number of Islands (Amazon's most reported question)"
    ```java
    // Clarify: 4-directional? may I mutate the grid? → if not, use a visited[][] array
    static int numIslands(char[][] g) {
        int count = 0;
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (g[r][c] == '1') { count++; bfs(g, r, c); }
        return count;
    }
    static void bfs(char[][] g, int sr, int sc) {
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        Deque<int[]> q = new ArrayDeque<>();
        q.offer(new int[]{sr, sc}); g[sr][sc] = '0';
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : dirs) {
                int r = p[0] + d[0], c = p[1] + d[1];
                if (r >= 0 && c >= 0 && r < g.length && c < g[0].length && g[r][c] == '1') {
                    g[r][c] = '0'; q.offer(new int[]{r, c});
                }
            }
        }
    }
    // O(m·n) time, O(min(m, n)) queue space. BFS avoids recursion overflow on a 1000×1000 grid.
    // Follow-ups: islands added over time → Union-Find (LC 305); distinct shapes → canonical path hash (LC 694).
    ```
