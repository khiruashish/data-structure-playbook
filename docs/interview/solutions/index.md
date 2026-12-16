# :material-check-decagram: Solved Interview Questions

This section has **172 solved problems**: every coding question on the playbook's Amazon, Google, Microsoft and other product-company lists, plus the classics every interviewer expects you to know. On the company pages, a linked problem name takes you to its solution here.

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

- [**Arrays & Hashing**](arrays-hashing.md): 1, 49, 238, 560, 128, 41, 75, 189, 523, 304, 819, 929
- [**Two Pointers & Sliding Window**](two-pointers-window.md): 15, 42, 3, 76, 11, 680, 239
- [**Strings**](strings.md): 5, 8, 68, 443, 13, 151, 344, 408, 482, 937, 843
- [**Stacks & Monotonic Stack**](stacks.md): 20, 155, 739, 84, 1249, 227, 71, 901, 853, 1762, 339, 341
- [**Binary Search**](binary-search.md): 33, 875, 410, 162, 240, 4, 315, 1268
- [**Linked Lists**](linked-lists.md): 206, 21, 2, 23, 25, 138, 142, 160, 237, 430
- [**Trees**](trees.md): 104, 98, 124, 199, 236, 297, 101, 103, 105, 114, 173, 450, 863, 314, 1650, 99, 116, 222, 285, 938, 968, 1110
- [**Heaps & Top-K**](heaps.md): 215, 347, 295, 973, 692, 1167, 218, 1086
- [**Intervals & Greedy**](intervals-greedy.md): 56, 253, 55, 121, 53, 57, 763, 846, 731, 1328
- [**Graphs**](graphs.md): 200, 207, 994, 332, 399, 1192, 1293, 127, 133, 547, 743, 787, 417, 269, 1631, 305, 778, 815, 1101, 1197, 1376
- [**Backtracking**](backtracking.md): 17, 22, 79, 212, 37, 51, 301, 140
- [**Dynamic Programming**](dynamic-programming.md): 70, 322, 300, 1143, 72, 139, 1235, 198, 62, 64, 91, 152, 221, 10, 312, 1027, 1048, 1335, 1066, 472, 329, 2328
- [**Matrix & Math**](matrix-math.md): 48, 54, 31, 73, 50, 149, 166, 191, 384, 498
- [**Design**](design.md): 146, 380, 460, 981, 232, 528, 359, 362, 642, 1146, 2034

## All solved problems

"Lists" is how many company lists in this playbook include the problem.

| # | Problem | Level | Pattern page | Lists | Asked at |
|---|---|---|---|---|---|
| 1 | [Two Sum](arrays-hashing.md#lc-1) | <span class="e">Easy</span> | [Arrays & Hashing](arrays-hashing.md) | 4 | Amazon, Google, Microsoft, Apple |
| 2 | [Add Two Numbers](linked-lists.md#lc-2) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 2 | Amazon, Adobe / Salesforce / Oracle |
| 3 | [Longest Substring Without Repeating Characters](two-pointers-window.md#lc-3) | <span class="m">Medium</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 2 | Amazon, Goldman Sachs / Morgan Stanley / JPMorgan |
| 4 | [Median of Two Sorted Arrays](binary-search.md#lc-4) | <span class="h">Hard</span> | [Binary Search](binary-search.md) | 1 | Google |
| 5 | [Longest Palindromic Substring](strings.md#lc-5) | <span class="m">Medium</span> | [Strings](strings.md) | 2 | Amazon, Microsoft |
| 8 | [String to Integer (atoi)](strings.md#lc-8) | <span class="m">Medium</span> | [Strings](strings.md) | 2 | Microsoft, Adobe / Salesforce / Oracle |
| 10 | [Regular Expression Matching](dynamic-programming.md#lc-10) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 11 | [Container With Most Water](two-pointers-window.md#lc-11) | <span class="m">Medium</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 1 | Amazon |
| 13 | [Roman to Integer](strings.md#lc-13) | <span class="e">Easy</span> | [Strings](strings.md) | 1 | Microsoft |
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
| 50 | [Pow(x, n)](matrix-math.md#lc-50) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 1 | Meta |
| 51 | [N-Queens](backtracking.md#lc-51) | <span class="h">Hard</span> | [Backtracking](backtracking.md) | 1 | Microsoft |
| 53 | [Maximum Subarray](intervals-greedy.md#lc-53) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Microsoft |
| 54 | [Spiral Matrix](matrix-math.md#lc-54) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 2 | Microsoft, Adobe / Salesforce / Oracle |
| 55 | [Jump Game](intervals-greedy.md#lc-55) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Amazon |
| 56 | [Merge Intervals](intervals-greedy.md#lc-56) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 3 | Amazon, Google, Apple |
| 57 | [Insert Interval](intervals-greedy.md#lc-57) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Google |
| 62 | [Unique Paths](dynamic-programming.md#lc-62) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 64 | [Minimum Path Sum](dynamic-programming.md#lc-64) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Goldman Sachs / Morgan Stanley / JPMorgan |
| 68 | [Text Justification](strings.md#lc-68) | <span class="h">Hard</span> | [Strings](strings.md) | 2 | Google, Microsoft |
| 70 | [Climbing Stairs](dynamic-programming.md#lc-70) | <span class="e">Easy</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Amazon, Microsoft |
| 71 | [Simplify Path](stacks.md#lc-71) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Meta |
| 72 | [Edit Distance](dynamic-programming.md#lc-72) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Google, Microsoft |
| 73 | [Set Matrix Zeroes](matrix-math.md#lc-73) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 1 | Microsoft |
| 75 | [Sort Colors](arrays-hashing.md#lc-75) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Microsoft |
| 76 | [Minimum Window Substring](two-pointers-window.md#lc-76) | <span class="h">Hard</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 2 | Amazon, Meta |
| 79 | [Word Search](backtracking.md#lc-79) | <span class="m">Medium</span> | [Backtracking](backtracking.md) | 2 | Amazon, Microsoft |
| 84 | [Largest Rectangle in Histogram](stacks.md#lc-84) | <span class="h">Hard</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 91 | [Decode Ways](dynamic-programming.md#lc-91) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 98 | [Validate Binary Search Tree](trees.md#lc-98) | <span class="m">Medium</span> | [Trees](trees.md) | 2 | Amazon, Microsoft |
| 99 | [Recover Binary Search Tree](trees.md#lc-99) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 101 | [Symmetric Tree](trees.md#lc-101) | <span class="e">Easy</span> | [Trees](trees.md) | 1 | Microsoft |
| 103 | [Binary Tree Zigzag Level Order Traversal](trees.md#lc-103) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 104 | [Maximum Depth of Binary Tree](trees.md#lc-104) | <span class="e">Easy</span> | [Trees](trees.md) | 1 | Microsoft |
| 105 | [Construct Binary Tree from Preorder and Inorder Traversal](trees.md#lc-105) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 114 | [Flatten Binary Tree to Linked List](trees.md#lc-114) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 116 | [Populating Next Right Pointers in Each Node](trees.md#lc-116) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 121 | [Best Time to Buy and Sell Stock](intervals-greedy.md#lc-121) | <span class="e">Easy</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Amazon |
| 124 | [Binary Tree Maximum Path Sum](trees.md#lc-124) | <span class="h">Hard</span> | [Trees](trees.md) | 3 | Amazon, Microsoft, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 127 | [Word Ladder](graphs.md#lc-127) | <span class="h">Hard</span> | [Graphs](graphs.md) | 1 | Amazon |
| 128 | [Longest Consecutive Sequence](arrays-hashing.md#lc-128) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Google |
| 133 | [Clone Graph](graphs.md#lc-133) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Microsoft |
| 138 | [Copy List with Random Pointer](linked-lists.md#lc-138) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 2 | Amazon, Microsoft |
| 139 | [Word Break](dynamic-programming.md#lc-139) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Amazon, Google |
| 140 | [Word Break II](backtracking.md#lc-140) | <span class="h">Hard</span> | [Backtracking](backtracking.md) | 1 | Google |
| 142 | [Linked List Cycle II](linked-lists.md#lc-142) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 1 | Microsoft |
| 146 | [LRU Cache](design.md#lc-146) | <span class="m">Medium</span> | [Design](design.md) | 3 | Amazon, Microsoft, Apple |
| 149 | [Max Points on a Line](matrix-math.md#lc-149) | <span class="h">Hard</span> | [Matrix & Math](matrix-math.md) | 1 | Apple |
| 151 | [Reverse Words in a String](strings.md#lc-151) | <span class="m">Medium</span> | [Strings](strings.md) | 1 | Microsoft |
| 152 | [Maximum Product Subarray](dynamic-programming.md#lc-152) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Adobe / Salesforce / Oracle |
| 155 | [Min Stack](stacks.md#lc-155) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Amazon |
| 160 | [Intersection of Two Linked Lists](linked-lists.md#lc-160) | <span class="e">Easy</span> | [Linked Lists](linked-lists.md) | 1 | Microsoft |
| 162 | [Find Peak Element](binary-search.md#lc-162) | <span class="m">Medium</span> | [Binary Search](binary-search.md) | 1 | Google |
| 166 | [Fraction to Recurring Decimal](matrix-math.md#lc-166) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 1 | Goldman Sachs / Morgan Stanley / JPMorgan |
| 173 | [Binary Search Tree Iterator](trees.md#lc-173) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Google |
| 189 | [Rotate Array](arrays-hashing.md#lc-189) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Microsoft |
| 191 | [Number of 1 Bits](matrix-math.md#lc-191) | <span class="e">Easy</span> | [Matrix & Math](matrix-math.md) | 1 | Apple |
| 198 | [House Robber](dynamic-programming.md#lc-198) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Microsoft |
| 199 | [Binary Tree Right Side View](trees.md#lc-199) | <span class="m">Medium</span> | [Trees](trees.md) | 3 | Amazon, Meta, Adobe / Salesforce / Oracle |
| 200 | [Number of Islands](graphs.md#lc-200) | <span class="m">Medium</span> | [Graphs](graphs.md) | 4 | Amazon, Google, Microsoft, Apple |
| 206 | [Reverse Linked List](linked-lists.md#lc-206) | <span class="e">Easy</span> | [Linked Lists](linked-lists.md) | 1 | Microsoft |
| 207 | [Course Schedule](graphs.md#lc-207) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Microsoft |
| 212 | [Word Search II](backtracking.md#lc-212) | <span class="h">Hard</span> | [Backtracking](backtracking.md) | 2 | Amazon, Microsoft |
| 215 | [Kth Largest Element in an Array](heaps.md#lc-215) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 1 | Meta |
| 218 | [The Skyline Problem](heaps.md#lc-218) | <span class="h">Hard</span> | [Heaps & Top-K](heaps.md) | 1 | Google |
| 221 | [Maximal Square](dynamic-programming.md#lc-221) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 222 | [Count Complete Tree Nodes](trees.md#lc-222) | <span class="e">Easy</span> | [Trees](trees.md) | 1 | Google |
| 227 | [Basic Calculator II](stacks.md#lc-227) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Meta |
| 232 | [Implement Queue using Stacks](design.md#lc-232) | <span class="e">Easy</span> | [Design](design.md) | 1 | Microsoft |
| 236 | [Lowest Common Ancestor of a Binary Tree](trees.md#lc-236) | <span class="m">Medium</span> | [Trees](trees.md) | 4 | Amazon, Microsoft, Meta, Adobe / Salesforce / Oracle |
| 237 | [Delete Node in a Linked List](linked-lists.md#lc-237) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 1 | Microsoft |
| 238 | [Product of Array Except Self](arrays-hashing.md#lc-238) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 2 | Amazon, Apple |
| 239 | [Sliding Window Maximum](two-pointers-window.md#lc-239) | <span class="h">Hard</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 1 | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 240 | [Search a 2D Matrix II](binary-search.md#lc-240) | <span class="m">Medium</span> | [Binary Search](binary-search.md) | 1 | Microsoft |
| 253 | [Meeting Rooms II](intervals-greedy.md#lc-253) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Google |
| 269 | [Alien Dictionary](graphs.md#lc-269) | <span class="h">Hard</span> | [Graphs](graphs.md) | 1 | Google |
| 285 | [Inorder Successor in BST](trees.md#lc-285) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 295 | [Find Median from Data Stream](heaps.md#lc-295) | <span class="h">Hard</span> | [Heaps & Top-K](heaps.md) | 3 | Amazon, Google, Adobe / Salesforce / Oracle |
| 297 | [Serialize and Deserialize Binary Tree](trees.md#lc-297) | <span class="h">Hard</span> | [Trees](trees.md) | 3 | Amazon, Microsoft, Meta |
| 300 | [Longest Increasing Subsequence](dynamic-programming.md#lc-300) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Amazon, Microsoft |
| 301 | [Remove Invalid Parentheses](backtracking.md#lc-301) | <span class="h">Hard</span> | [Backtracking](backtracking.md) | 1 | Meta |
| 304 | [Range Sum Query 2D - Immutable](arrays-hashing.md#lc-304) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Google |
| 305 | [Number of Islands II](graphs.md#lc-305) | <span class="h">Hard</span> | [Graphs](graphs.md) | 1 | Google |
| 312 | [Burst Balloons](dynamic-programming.md#lc-312) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 314 | [Binary Tree Vertical Order Traversal](trees.md#lc-314) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Meta |
| 315 | [Count of Smaller Numbers After Self](binary-search.md#lc-315) | <span class="h">Hard</span> | [Binary Search](binary-search.md) | 1 | Google |
| 322 | [Coin Change](dynamic-programming.md#lc-322) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 329 | [Longest Increasing Path in a Matrix](dynamic-programming.md#lc-329) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 332 | [Reconstruct Itinerary](graphs.md#lc-332) | <span class="h">Hard</span> | [Graphs](graphs.md) | 2 | Google, Uber / Lyft |
| 339 | [Nested List Weight Sum](stacks.md#lc-339) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Meta |
| 341 | [Flatten Nested List Iterator](stacks.md#lc-341) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Apple |
| 344 | [Reverse String](strings.md#lc-344) | <span class="e">Easy</span> | [Strings](strings.md) | 1 | Microsoft |
| 347 | [Top K Frequent Elements](heaps.md#lc-347) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 1 | Amazon |
| 359 | [Logger Rate Limiter](design.md#lc-359) | <span class="e">Easy</span> | [Design](design.md) | 1 | Google |
| 362 | [Design Hit Counter](design.md#lc-362) | <span class="m">Medium</span> | [Design](design.md) | 1 | Google |
| 380 | [Insert Delete GetRandom O(1)](design.md#lc-380) | <span class="m">Medium</span> | [Design](design.md) | 2 | Microsoft, Apple |
| 384 | [Shuffle an Array](matrix-math.md#lc-384) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 1 | Apple |
| 399 | [Evaluate Division](graphs.md#lc-399) | <span class="m">Medium</span> | [Graphs](graphs.md) | 2 | Google, Uber / Lyft |
| 408 | [Valid Word Abbreviation](strings.md#lc-408) | <span class="e">Easy</span> | [Strings](strings.md) | 1 | Meta |
| 410 | [Split Array Largest Sum](binary-search.md#lc-410) | <span class="h">Hard</span> | [Binary Search](binary-search.md) | 2 | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 417 | [Pacific Atlantic Water Flow](graphs.md#lc-417) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Google |
| 430 | [Flatten a Multilevel Doubly Linked List](linked-lists.md#lc-430) | <span class="m">Medium</span> | [Linked Lists](linked-lists.md) | 1 | Microsoft |
| 443 | [String Compression](strings.md#lc-443) | <span class="m">Medium</span> | [Strings](strings.md) | 2 | Microsoft, Goldman Sachs / Morgan Stanley / JPMorgan |
| 450 | [Delete Node in a BST](trees.md#lc-450) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Microsoft |
| 460 | [LFU Cache](design.md#lc-460) | <span class="h">Hard</span> | [Design](design.md) | 1 | Microsoft |
| 472 | [Concatenated Words](dynamic-programming.md#lc-472) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 482 | [License Key Formatting](strings.md#lc-482) | <span class="e">Easy</span> | [Strings](strings.md) | 1 | Google |
| 498 | [Diagonal Traverse](matrix-math.md#lc-498) | <span class="m">Medium</span> | [Matrix & Math](matrix-math.md) | 1 | Meta |
| 523 | [Continuous Subarray Sum](arrays-hashing.md#lc-523) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Meta |
| 528 | [Random Pick with Weight](design.md#lc-528) | <span class="m">Medium</span> | [Design](design.md) | 1 | Meta |
| 547 | [Number of Provinces](graphs.md#lc-547) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Goldman Sachs / Morgan Stanley / JPMorgan |
| 560 | [Subarray Sum Equals K](arrays-hashing.md#lc-560) | <span class="m">Medium</span> | [Arrays & Hashing](arrays-hashing.md) | 2 | Amazon, Meta |
| 642 | [Design Search Autocomplete System](design.md#lc-642) | <span class="h">Hard</span> | [Design](design.md) | 1 | Google |
| 680 | [Valid Palindrome II](two-pointers-window.md#lc-680) | <span class="e">Easy</span> | [Two Pointers & Sliding Window](two-pointers-window.md) | 1 | Meta |
| 692 | [Top K Frequent Words](heaps.md#lc-692) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 1 | Amazon |
| 731 | [My Calendar II](intervals-greedy.md#lc-731) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Uber / Lyft |
| 739 | [Daily Temperatures](stacks.md#lc-739) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Amazon |
| 743 | [Network Delay Time](graphs.md#lc-743) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Google |
| 763 | [Partition Labels](intervals-greedy.md#lc-763) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Amazon |
| 778 | [Swim in Rising Water](graphs.md#lc-778) | <span class="h">Hard</span> | [Graphs](graphs.md) | 1 | Google |
| 787 | [Cheapest Flights Within K Stops](graphs.md#lc-787) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 815 | [Bus Routes](graphs.md#lc-815) | <span class="h">Hard</span> | [Graphs](graphs.md) | 1 | Uber / Lyft |
| 819 | [Most Common Word](arrays-hashing.md#lc-819) | <span class="e">Easy</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Amazon |
| 843 | [Guess the Word](strings.md#lc-843) | <span class="h">Hard</span> | [Strings](strings.md) | 1 | Google |
| 846 | [Hand of Straights](intervals-greedy.md#lc-846) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Google |
| 853 | [Car Fleet](stacks.md#lc-853) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Google |
| 863 | [All Nodes Distance K in Binary Tree](trees.md#lc-863) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Amazon |
| 875 | [Koko Eating Bananas](binary-search.md#lc-875) | <span class="m">Medium</span> | [Binary Search](binary-search.md) | 2 | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 901 | [Online Stock Span](stacks.md#lc-901) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Adobe / Salesforce / Oracle |
| 929 | [Unique Email Addresses](arrays-hashing.md#lc-929) | <span class="e">Easy</span> | [Arrays & Hashing](arrays-hashing.md) | 1 | Google |
| 937 | [Reorder Data in Log Files](strings.md#lc-937) | <span class="m">Medium</span> | [Strings](strings.md) | 1 | Amazon |
| 938 | [Range Sum of BST](trees.md#lc-938) | <span class="e">Easy</span> | [Trees](trees.md) | 1 | Meta |
| 968 | [Binary Tree Cameras](trees.md#lc-968) | <span class="h">Hard</span> | [Trees](trees.md) | 1 | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 973 | [K Closest Points to Origin](heaps.md#lc-973) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 2 | Amazon, Meta |
| 981 | [Time Based Key-Value Store](design.md#lc-981) | <span class="m">Medium</span> | [Design](design.md) | 1 | Google |
| 994 | [Rotting Oranges](graphs.md#lc-994) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Amazon |
| 1027 | [Longest Arithmetic Subsequence](dynamic-programming.md#lc-1027) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 1048 | [Longest String Chain](dynamic-programming.md#lc-1048) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 1066 | [Campus Bikes II](dynamic-programming.md#lc-1066) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
| 1086 | [High Five](heaps.md#lc-1086) | <span class="e">Easy</span> | [Heaps & Top-K](heaps.md) | 1 | Goldman Sachs / Morgan Stanley / JPMorgan |
| 1101 | [The Earliest Moment When Everyone Become Friends](graphs.md#lc-1101) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Google |
| 1110 | [Delete Nodes and Return Forest](trees.md#lc-1110) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Google |
| 1143 | [Longest Common Subsequence](dynamic-programming.md#lc-1143) | <span class="m">Medium</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 1146 | [Snapshot Array](design.md#lc-1146) | <span class="m">Medium</span> | [Design](design.md) | 1 | Google |
| 1167 | [Minimum Cost to Connect Sticks](heaps.md#lc-1167) | <span class="m">Medium</span> | [Heaps & Top-K](heaps.md) | 1 | Amazon |
| 1192 | [Critical Connections in a Network](graphs.md#lc-1192) | <span class="h">Hard</span> | [Graphs](graphs.md) | 2 | Amazon, Google |
| 1197 | [Minimum Knight Moves](graphs.md#lc-1197) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Google |
| 1235 | [Maximum Profit in Job Scheduling](dynamic-programming.md#lc-1235) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 2 | Google, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 1249 | [Minimum Remove to Make Valid Parentheses](stacks.md#lc-1249) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Meta |
| 1268 | [Search Suggestions System](binary-search.md#lc-1268) | <span class="m">Medium</span> | [Binary Search](binary-search.md) | 1 | Amazon |
| 1293 | [Shortest Path in a Grid with Obstacles Elimination](graphs.md#lc-1293) | <span class="h">Hard</span> | [Graphs](graphs.md) | 2 | Google, Uber / Lyft |
| 1328 | [Break a Palindrome](intervals-greedy.md#lc-1328) | <span class="m">Medium</span> | [Intervals & Greedy](intervals-greedy.md) | 1 | Microsoft |
| 1335 | [Minimum Difficulty of a Job Schedule](dynamic-programming.md#lc-1335) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Amazon |
| 1376 | [Time Needed to Inform All Employees](graphs.md#lc-1376) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Google |
| 1631 | [Path With Minimum Effort](graphs.md#lc-1631) | <span class="m">Medium</span> | [Graphs](graphs.md) | 1 | Google |
| 1650 | [Lowest Common Ancestor of a Binary Tree III](trees.md#lc-1650) | <span class="m">Medium</span> | [Trees](trees.md) | 1 | Meta |
| 1762 | [Buildings With an Ocean View](stacks.md#lc-1762) | <span class="m">Medium</span> | [Stacks & Monotonic Stack](stacks.md) | 1 | Meta |
| 2034 | [Stock Price Fluctuation](design.md#lc-2034) | <span class="m">Medium</span> | [Design](design.md) | 1 | Google |
| 2328 | [Number of Increasing Paths in a Grid](dynamic-programming.md#lc-2328) | <span class="h">Hard</span> | [Dynamic Programming](dynamic-programming.md) | 1 | Google |
