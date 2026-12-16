# :material-check-decagram: Solved Interview Questions

This section has **66 solved problems**. Every problem asked by two or more companies on the playbook's company pages (Amazon, Google, Microsoft, Meta, Apple and others) is here, along with the classics every interviewer expects you to know. On the company pages, a linked problem name takes you to its solution here.

Each solution follows the same order you'd use in an interview:

1. **Problem**: one line, so you can confirm you've understood it.
2. **Brute force**, and why it isn't enough.
3. **Key insight**: the idea that makes it optimal.
4. **Approach**: the steps you'd say out loud.
5. **Java code**: runnable and tested.
6. **Complexity**, then **edge cases & follow-ups** that interviewers actually ask.

!!! success "Every solution is tested"
    The code on these pages is pulled straight from [`java/solutions/`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions), where each file's `main` checks every solution against known answers. CI runs them before each deploy, so what you read is exactly what passed.

## By pattern

- [**Arrays & Hashing**](arrays-hashing.md): 1, 49, 238, 560, 128, 41
- [**Two Pointers & Sliding Window**](two-pointers-window.md): 15, 42, 3, 76
- [**Strings**](strings.md): 5, 8, 68, 443
- [**Stacks & Monotonic Stack**](stacks.md): 20, 155, 739, 84
- [**Binary Search**](binary-search.md): 33, 875, 410
- [**Linked Lists**](linked-lists.md): 206, 21, 2, 23, 25, 138
- [**Trees**](trees.md): 104, 98, 124, 199, 236, 297
- [**Heaps & Top-K**](heaps.md): 215, 347, 295, 973
- [**Intervals & Greedy**](intervals-greedy.md): 56, 253, 55, 121, 53
- [**Graphs**](graphs.md): 200, 207, 994, 332, 399, 1192, 1293
- [**Backtracking**](backtracking.md): 17, 22, 79, 212, 37
- [**Dynamic Programming**](dynamic-programming.md): 70, 322, 300, 1143, 72, 139, 1235
- [**Matrix & Math**](matrix-math.md): 48, 54, 31
- [**Design**](design.md): 146, 380

## All solved problems

"Lists" is how many company lists in this playbook include the problem.

| # | Problem | Level | Pattern page | Lists | Asked at |
|---|---|---|---|---|---|
| 1 | [Two Sum](arrays-hashing.md#lc-1) | <span class="e">Easy</span> | [Arrays & Hashing](arrays-hashing.md) | 4 | Amazon, Google, Microsoft, Apple |
| 2 | [Add Two Numbers](linked-lists.md#lc-2) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 2 | Amazon, Adobe / Salesforce / Oracle |
| 3 | [Longest Substring Without Repeating Characters](two-pointers-window.md#lc-3) | <span class="m">Medium</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 2 | Amazon, Goldman Sachs / Morgan Stanley / JPMorgan |
| 5 | [Longest Palindromic Substring](strings.md#lc-5) | <span class="m">Medium</span> | [Strings](strings.md) | 2 | Amazon, Microsoft |
| 8 | [String to Integer (atoi)](strings.md#lc-8) | <span class="m">Medium</span> | [Strings](strings.md) | 2 | Microsoft, Adobe / Salesforce / Oracle |
| 15 | [3Sum](two-pointers-window.md#lc-15) | <span class="m">Medium</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 2 | Amazon, Meta |
| 17 | [Letter Combinations of a Phone Number](backtracking.md#lc-17) | <span class="m">Medium</span> | [Backtracking](backtracking.md) | 2 | Amazon, Uber / Lyft |
| 20 | [Valid Parentheses](stacks.md#lc-20) | <span class="e">Easy</span> | [Stacks & Monotonic Stack](stacks.md) | 2 | Amazon, Apple |
| 21 | [Merge Two Sorted Lists](linked-lists.md#lc-21) | <span class="e">Easy</span> | [Linked Lists](linked-lists.md) | 1 | Amazon |
| 22 | [Generate Parentheses](backtracking.md#lc-22) | <span class="m">Medium</span> | [Backtracking](backtracking.md) | 2 | Amazon, Apple |
| 23 | [Merge k Sorted Lists](linked-lists.md#lc-23) | <span class="h">Hard</span> | [Linked Lists](linked-lists.md) | 2 | Amazon, Meta |
| 25 | [Reverse Nodes in k-Group](linked-lists.md#lc-25) | <span class="h">Hard</span> | [Linked Lists](linked-lists.md) | 2 | Amazon, Microsoft |
| 31 | [Next Permutation](matrix-math.md#lc-31) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 2 | Microsoft, Meta |
| 33 | [Search in Rotated Sorted Array](binary-search.md#lc-33) | <span class="m">Medium</span> | [Binary Search](binary-search.md) | 1 | Adobe / Salesforce / Oracle |
| 37 | [Sudoku Solver](backtracking.md#lc-37) | <span class="h">Hard</span> | [Backtracking](backtracking.md) | 3 | Google, Microsoft, Uber / Lyft |
| 41 | [First Missing Positive](arrays-hashing.md#lc-41) | <span class="h">Hard</span> | [Arrays & Hashing](arrays-hashing.md) | 2 | Amazon, Microsoft |
| 42 | [Trapping Rain Water](two-pointers-window.md#lc-42) | <span class="h">Hard</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 4 | Amazon, Apple, Flipkart / Walmart / PhonePe / Swiggy (India), Goldman Sachs / Morgan Stanley / JPMorgan |
| 48 | [Rotate Image](matrix-math.md#lc-48) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 2 | Microsoft, Apple |
| 49 | [Group Anagrams](arrays-hashing.md#lc-49) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 3 | Amazon, Uber / Lyft, Goldman Sachs / Morgan Stanley / JPMorgan |
| 53 | [Maximum Subarray](intervals-greedy.md#lc-53) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Microsoft |
| 54 | [Spiral Matrix](matrix-math.md#lc-54) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 2 | Microsoft, Adobe / Salesforce / Oracle |
| 55 | [Jump Game](intervals-greedy.md#lc-55) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Amazon |
| 56 | [Merge Intervals](intervals-greedy.md#lc-56) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 3 | Amazon, Google, Apple |
| 68 | [Text Justification](strings.md#lc-68) | <span class="h">Hard</span> | [Strings](strings.md) | 2 | Google, Microsoft |
| 70 | [Climbing Stairs](dynamic-programming.md#lc-70) | <span class="e">Easy</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Amazon, Microsoft |
| 72 | [Edit Distance](dynamic-programming.md#lc-72) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Google, Microsoft |
| 76 | [Minimum Window Substring](two-pointers-window.md#lc-76) | <span class="h">Hard</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 2 | Amazon, Meta |
| 79 | [Word Search](backtracking.md#lc-79) | <span class="m">Medium</span> | [Backtracking](backtracking.md) | 2 | Amazon, Microsoft |
| 84 | [Largest Rectangle in Histogram](stacks.md#lc-84) | <span class="h">Hard</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 98 | [Validate Binary Search Tree](trees.md#lc-98) | <span class="m">Medium</span> | [Trees](trees.md) | 2 | Amazon, Microsoft |
| 104 | [Maximum Depth of Binary Tree](trees.md#lc-104) | <span class="e">Easy</span> | [Trees](trees.md) | 1 | Microsoft |
| 121 | [Best Time to Buy and Sell Stock](intervals-greedy.md#lc-121) | <span class="e">Easy</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Amazon |
| 124 | [Binary Tree Maximum Path Sum](trees.md#lc-124) | <span class="h">Hard</span> | [Trees](trees.md) | 3 | Amazon, Microsoft, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 128 | [Longest Consecutive Sequence](arrays-hashing.md#lc-128) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Google |
| 138 | [Copy List with Random Pointer](linked-lists.md#lc-138) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 2 | Amazon, Microsoft |
| 139 | [Word Break](dynamic-programming.md#lc-139) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Amazon, Google |
| 146 | [LRU Cache](design.md#lc-146) | <span class="m">Medium</span> | [Design](design.md) | 3 | Amazon, Microsoft, Apple |
| 155 | [Min Stack](stacks.md#lc-155) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Amazon |
| 199 | [Binary Tree Right Side View](trees.md#lc-199) | <span class="m">Medium</span> | [Trees](trees.md) | 3 | Amazon, Meta, Adobe / Salesforce / Oracle |
| 200 | [Number of Islands](graphs.md#lc-200) | <span class="m">Medium</span> | [Graphs](graphs.md) | 4 | Amazon, Google, Microsoft, Apple |
| 206 | [Reverse Linked List](linked-lists.md#lc-206) | <span class="e">Easy</span> | [Linked Lists](linked-lists.md) | 1 | Microsoft |
| 207 | [Course Schedule](graphs.md#lc-207) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Microsoft |
| 212 | [Word Search II](backtracking.md#lc-212) | <span class="h">Hard</span> | [Backtracking](backtracking.md) | 2 | Amazon, Microsoft |
| 215 | [Kth Largest Element in an Array](heaps.md#lc-215) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 1 | Meta |
| 236 | [Lowest Common Ancestor of a Binary Tree](trees.md#lc-236) | <span class="m">Medium</span> | [Trees](trees.md) | 4 | Amazon, Microsoft, Meta, Adobe / Salesforce / Oracle |
| 238 | [Product of Array Except Self](arrays-hashing.md#lc-238) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 2 | Amazon, Apple |
| 253 | [Meeting Rooms II](intervals-greedy.md#lc-253) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Google |
| 295 | [Find Median from Data Stream](heaps.md#lc-295) | <span class="h">Hard</span> | [Heaps & Top-K](heaps.md) | 3 | Amazon, Google, Adobe / Salesforce / Oracle |
| 297 | [Serialize and Deserialize Binary Tree](trees.md#lc-297) | <span class="h">Hard</span> | [Trees](trees.md) | 3 | Amazon, Microsoft, Meta |
| 300 | [Longest Increasing Subsequence](dynamic-programming.md#lc-300) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Amazon, Microsoft |
| 322 | [Coin Change](dynamic-programming.md#lc-322) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 332 | [Reconstruct Itinerary](graphs.md#lc-332) | <span class="h">Hard</span> | [Graphs](graphs.md) | 2 | Google, Uber / Lyft |
| 347 | [Top K Frequent Elements](heaps.md#lc-347) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 1 | Amazon |
| 380 | [Insert Delete GetRandom O(1)](design.md#lc-380) | <span class="m">Medium</span> | [Design](design.md) | 2 | Microsoft, Apple |
| 399 | [Evaluate Division](graphs.md#lc-399) | <span class="m">Medium</span> | [Graphs](graphs.md) | 2 | Google, Uber / Lyft |
| 410 | [Split Array Largest Sum](binary-search.md#lc-410) | <span class="h">Hard</span> | [Binary Search](binary-search.md) | 2 | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 443 | [String Compression](strings.md#lc-443) | <span class="m">Medium</span> | [Strings](strings.md) | 2 | Microsoft, Goldman Sachs / Morgan Stanley / JPMorgan |
| 560 | [Subarray Sum Equals K](arrays-hashing.md#lc-560) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 2 | Amazon, Meta |
| 739 | [Daily Temperatures](stacks.md#lc-739) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Amazon |
| 875 | [Koko Eating Bananas](binary-search.md#lc-875) | <span class="m">Medium</span> | [Binary Search](binary-search.md) | 2 | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 973 | [K Closest Points to Origin](heaps.md#lc-973) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 2 | Amazon, Meta |
| 994 | [Rotting Oranges](graphs.md#lc-994) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Amazon |
| 1143 | [Longest Common Subsequence](dynamic-programming.md#lc-1143) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 1192 | [Critical Connections in a Network](graphs.md#lc-1192) | <span class="h">Hard</span> | [Graphs](graphs.md) | 2 | Amazon, Google |
| 1235 | [Maximum Profit in Job Scheduling](dynamic-programming.md#lc-1235) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 1293 | [Shortest Path in a Grid with Obstacles Elimination](graphs.md#lc-1293) | <span class="h">Hard</span> | [Graphs](graphs.md) | 2 | Google, Uber / Lyft |
