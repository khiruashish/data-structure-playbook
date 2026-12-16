# :fontawesome-brands-google: Google

## Process (L3 / L4 / L5)

| Stage | What happens |
|---|---|
| Recruiter screen | background, level calibration |
| Technical phone screen | 45 min, 1–2 problems in a shared doc (no autocomplete or execution) |
| Onsite / virtual loop | 4–5 rounds: ~3–4 coding (DSA), 1 "Googleyness & Leadership" behavioral. L5+ adds system design |
| Hiring committee | packets reviewed independently, then team matching |

!!! tip "Google specifics"
    - Problems are often **original or disguised**. Memorizing won't help, but **pattern fluency** will.
    - There are **always follow-ups**: "now with 10⁹ elements", "now online / streaming", "now 2D".
    - You are scored on **Algorithms, Coding, Communication, and Problem Solving**. Think aloud, state the complexity, and test with examples *before* the interviewer asks.
    - Graphs, DP and clever binary search show up more often than elsewhere.

## Most frequently reported coding questions

### Arrays, strings, hashing, intervals
| # | Problem | Level |
|---|---|---|
| 1 | [Two Sum](solutions/arrays-hashing.md#lc-1) | <span class="e">Easy</span> |
| 359 | [Logger Rate Limiter](solutions/design.md#lc-359) | <span class="e">Easy</span> |
| 482 | [License Key Formatting](solutions/strings.md#lc-482) | <span class="e">Easy</span> |
| 929 | [Unique Email Addresses](solutions/arrays-hashing.md#lc-929) | <span class="e">Easy</span> |
| 56 | [Merge Intervals](solutions/intervals-greedy.md#lc-56) | <span class="m">Medium</span> |
| 57 | [Insert Interval](solutions/intervals-greedy.md#lc-57) | <span class="m">Medium</span> |
| 128 | [Longest Consecutive Sequence](solutions/arrays-hashing.md#lc-128) | <span class="m">Medium</span> |
| 304 | [Range Sum Query 2D](solutions/arrays-hashing.md#lc-304) | <span class="m">Medium</span> |
| 846 | [Hand of Straights](solutions/intervals-greedy.md#lc-846) | <span class="m">Medium</span> |
| 1048 | [Longest String Chain](solutions/dynamic-programming.md#lc-1048) | <span class="m">Medium</span> |
| 853 | [Car Fleet](solutions/stacks.md#lc-853) | <span class="m">Medium</span> |
| 2034 | [Stock Price Fluctuation](solutions/design.md#lc-2034) | <span class="m">Medium</span> |
| 68 | [Text Justification](solutions/strings.md#lc-68) | <span class="h">Hard</span> |
| 4 | [Median of Two Sorted Arrays](solutions/binary-search.md#lc-4) | <span class="h">Hard</span> |
| 843 | [Guess the Word](solutions/strings.md#lc-843) | <span class="h">Hard</span> |

### Graphs (Google's favourite)
| # | Problem | Level |
|---|---|---|
| 200 | [Number of Islands](solutions/graphs.md#lc-200) | <span class="m">Medium</span> |
| 399 | [Evaluate Division](solutions/graphs.md#lc-399) | <span class="m">Medium</span> |
| 417 | [Pacific Atlantic Water Flow](solutions/graphs.md#lc-417) | <span class="m">Medium</span> |
| 743 | [Network Delay Time](solutions/graphs.md#lc-743) | <span class="m">Medium</span> |
| 1101 | [Earliest Moment When Everyone Become Friends](solutions/graphs.md#lc-1101) | <span class="m">Medium</span> |
| 1197 | [Minimum Knight Moves](solutions/graphs.md#lc-1197) | <span class="m">Medium</span> |
| 1631 | [Path With Minimum Effort](solutions/graphs.md#lc-1631) | <span class="m">Medium</span> |
| 269 | [Alien Dictionary](solutions/graphs.md#lc-269) | <span class="h">Hard</span> |
| 332 | [Reconstruct Itinerary](solutions/graphs.md#lc-332) | <span class="h">Hard</span> |
| 329 | [Longest Increasing Path in a Matrix](solutions/dynamic-programming.md#lc-329) | <span class="h">Hard</span> |
| 778 | [Swim in Rising Water](solutions/graphs.md#lc-778) | <span class="h">Hard</span> |
| 1293 | [Shortest Path in a Grid with Obstacles Elimination](solutions/graphs.md#lc-1293) | <span class="h">Hard</span> |
| 305 | [Number of Islands II](solutions/graphs.md#lc-305) | <span class="h">Hard</span> |
| 1192 | [Critical Connections](solutions/graphs.md#lc-1192) | <span class="h">Hard</span> |

### Trees, heaps, design
| # | Problem | Level |
|---|---|---|
| 222 | [Count Complete Tree Nodes](solutions/trees.md#lc-222) | <span class="e">Easy</span> |
| 1110 | [Delete Nodes and Return Forest](solutions/trees.md#lc-1110) | <span class="m">Medium</span> |
| 1376 | [Time Needed to Inform All Employees](solutions/graphs.md#lc-1376) | <span class="m">Medium</span> |
| 173 | [BST Iterator](solutions/trees.md#lc-173) | <span class="m">Medium</span> |
| 981 | [Time Based Key-Value Store](solutions/design.md#lc-981) | <span class="m">Medium</span> |
| 1146 | [Snapshot Array](solutions/design.md#lc-1146) | <span class="m">Medium</span> |
| 362 | [Design Hit Counter](solutions/design.md#lc-362) | <span class="m">Medium</span> |
| 729 / [731](solutions/intervals-greedy.md#lc-731) | My Calendar I / II | <span class="m">Medium</span> |
| 253 | [Meeting Rooms II](solutions/intervals-greedy.md#lc-253) | <span class="m">Medium</span> |
| 642 | [Design Search Autocomplete System](solutions/design.md#lc-642) | <span class="h">Hard</span> |
| 295 | [Find Median from Data Stream](solutions/heaps.md#lc-295) | <span class="h">Hard</span> |
| 218 | [The Skyline Problem](solutions/heaps.md#lc-218) | <span class="h">Hard</span> |
| 315 | [Count of Smaller Numbers After Self](solutions/binary-search.md#lc-315) | <span class="h">Hard</span> |

### DP, binary search, backtracking
| # | Problem | Level |
|---|---|---|
| 62 | [Unique Paths](solutions/dynamic-programming.md#lc-62) | <span class="m">Medium</span> |
| 91 | [Decode Ways](solutions/dynamic-programming.md#lc-91) | <span class="m">Medium</span> |
| 139 | [Word Break](solutions/dynamic-programming.md#lc-139) | <span class="m">Medium</span> |
| 1027 | [Longest Arithmetic Subsequence](solutions/dynamic-programming.md#lc-1027) | <span class="m">Medium</span> |
| 875 | [Koko Eating Bananas](solutions/binary-search.md#lc-875) | <span class="m">Medium</span> |
| 162 | [Find Peak Element](solutions/binary-search.md#lc-162) | <span class="m">Medium</span> |
| 1066 | [Campus Bikes II](solutions/dynamic-programming.md#lc-1066) | <span class="m">Medium</span> |
| 410 | [Split Array Largest Sum](solutions/binary-search.md#lc-410) | <span class="h">Hard</span> |
| 72 | [Edit Distance](solutions/dynamic-programming.md#lc-72) | <span class="m">Medium</span> |
| 10 | [Regular Expression Matching](solutions/dynamic-programming.md#lc-10) | <span class="h">Hard</span> |
| 312 | [Burst Balloons](solutions/dynamic-programming.md#lc-312) | <span class="h">Hard</span> |
| 1235 | [Maximum Profit in Job Scheduling](solutions/dynamic-programming.md#lc-1235) | <span class="h">Hard</span> |
| 2328 | [Number of Increasing Paths in a Grid](solutions/dynamic-programming.md#lc-2328) | <span class="h">Hard</span> |
| 37 | [Sudoku Solver](solutions/backtracking.md#lc-37) | <span class="h">Hard</span> |
| 140 | [Word Break II](solutions/backtracking.md#lc-140) | <span class="h">Hard</span> |

## Typical Google follow-up chains

| Base problem | Follow-up 1 | Follow-up 2 |
|---|---|---|
| Find duplicates in an array | O(1) extra space | the array is a stream larger than RAM |
| Shortest path in a grid | you may break k walls | multiple start points |
| Merge intervals | intervals arrive online | support deletions (TreeMap) |
| Top-K words | distributed across 1000 machines | sliding time window |
| Validate a BST | find the two swapped nodes | do it in O(1) space (Morris) |

??? example "Model answer: Maximum Profit in Job Scheduling (DP + binary search)"
    ```java
    static int jobScheduling(int[] start, int[] end, int[] profit) {
        int n = start.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> end[i]));
        int[] ends = new int[n], dp = new int[n + 1];          // dp[i] = best using the first i jobs by end time
        for (int i = 0; i < n; i++) ends[i] = end[idx[i]];
        for (int i = 1; i <= n; i++) {
            int j = idx[i - 1];
            // number of jobs ending ≤ start[j] (upper bound)
            int lo = 0, hi = i - 1;
            while (lo < hi) { int m = (lo + hi) >>> 1; if (ends[m] <= start[j]) lo = m + 1; else hi = m; }
            dp[i] = Math.max(dp[i - 1], dp[lo] + profit[j]);
        }
        return dp[n];
    }
    // O(n log n) time, O(n) space. This is the weighted interval scheduling problem.
    ```
