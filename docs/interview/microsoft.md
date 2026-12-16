# :fontawesome-brands-microsoft: Microsoft

## Process (SDE / SDE-2)

| Stage | What happens |
|---|---|
| Online assessment (campus / some lateral roles) | 2–3 coding problems on Codility or a similar platform |
| Loop (4–5 rounds) | DSA coding in every round; one round often has **design a class / LLD**; SDE-2+ adds system design |
| "As Appropriate" (AA) | a senior or hiring manager's final round: mix of design, coding and behavioral |

!!! tip "Microsoft specifics"
    - The favourite topics are **trees, linked lists, strings and matrices**, plus "implement a data structure."
    - Interviewers expect **compilable, well-structured code**: proper classes, null checks and tests.
    - Behavioral questions focus on **growth mindset**, collaboration and handling conflict.

## Most frequently reported coding questions

### Arrays, strings, matrices
| # | Problem | Level |
|---|---|---|
| 1 | Two Sum | <span class="e">Easy</span> |
| 13 | Roman to Integer | <span class="e">Easy</span> |
| 344 | Reverse String | <span class="e">Easy</span> |
| 151 | Reverse Words in a String | <span class="m">Medium</span> |
| 8 | String to Integer (atoi) | <span class="m">Medium</span> |
| 54 | Spiral Matrix | <span class="m">Medium</span> |
| 48 | Rotate Image | <span class="m">Medium</span> |
| 73 | Set Matrix Zeroes | <span class="m">Medium</span> |
| 240 | Search a 2D Matrix II | <span class="m">Medium</span> |
| 75 | Sort Colors | <span class="m">Medium</span> |
| 189 | Rotate Array | <span class="m">Medium</span> |
| 443 | String Compression | <span class="m">Medium</span> |
| 31 | Next Permutation | <span class="m">Medium</span> |
| 1328 | Break a Palindrome | <span class="m">Medium</span> |
| 41 | First Missing Positive | <span class="h">Hard</span> |
| 68 | Text Justification | <span class="h">Hard</span> |

### Linked lists & design
| # | Problem | Level |
|---|---|---|
| 206 | Reverse Linked List | <span class="e">Easy</span> |
| 160 | Intersection of Two Linked Lists | <span class="e">Easy</span> |
| 237 | Delete Node in a Linked List | <span class="m">Medium</span> |
| 2 / 445 | Add Two Numbers I / II | <span class="m">Medium</span> |
| 138 | Copy List with Random Pointer | <span class="m">Medium</span> |
| 142 | Linked List Cycle II | <span class="m">Medium</span> |
| 430 | Flatten a Multilevel Doubly Linked List | <span class="m">Medium</span> |
| 146 | LRU Cache | <span class="m">Medium</span> |
| 380 | Insert Delete GetRandom O(1) | <span class="m">Medium</span> |
| 232 | Implement Queue using Stacks | <span class="e">Easy</span> |
| 25 | Reverse Nodes in k-Group | <span class="h">Hard</span> |
| 460 | LFU Cache | <span class="h">Hard</span> |

### Trees
| # | Problem | Level |
|---|---|---|
| 101 | Symmetric Tree | <span class="e">Easy</span> |
| 104 | Maximum Depth of Binary Tree | <span class="e">Easy</span> |
| 98 | Validate BST | <span class="m">Medium</span> |
| 103 | Zigzag Level Order | <span class="m">Medium</span> |
| 105 | Construct Tree from Preorder and Inorder | <span class="m">Medium</span> |
| 116 | Populating Next Right Pointers | <span class="m">Medium</span> |
| 236 | Lowest Common Ancestor | <span class="m">Medium</span> |
| 450 | Delete Node in a BST | <span class="m">Medium</span> |
| 285 | Inorder Successor in BST | <span class="m">Medium</span> |
| 114 | Flatten Binary Tree to Linked List | <span class="m">Medium</span> |
| 297 | Serialize and Deserialize | <span class="h">Hard</span> |
| 124 | Maximum Path Sum | <span class="h">Hard</span> |
| 99 | Recover Binary Search Tree | <span class="m">Medium</span> |

### Graphs, DP, backtracking
| # | Problem | Level |
|---|---|---|
| 200 | Number of Islands | <span class="m">Medium</span> |
| 79 | Word Search | <span class="m">Medium</span> |
| 207 | Course Schedule | <span class="m">Medium</span> |
| 133 | Clone Graph | <span class="m">Medium</span> |
| 53 | Maximum Subarray | <span class="m">Medium</span> |
| 70 | Climbing Stairs | <span class="e">Easy</span> |
| 198 | House Robber | <span class="m">Medium</span> |
| 300 | Longest Increasing Subsequence | <span class="m">Medium</span> |
| 5 | Longest Palindromic Substring | <span class="m">Medium</span> |
| 46 / 47 | Permutations I / II | <span class="m">Medium</span> |
| 37 | Sudoku Solver | <span class="h">Hard</span> |
| 72 | Edit Distance | <span class="m">Medium</span> |
| 51 | N-Queens | <span class="h">Hard</span> |
| 212 | Word Search II | <span class="h">Hard</span> |

## Design-a-class favourites

- Design an elevator system, a parking lot, or Excel (LC 631) with formula cells.
- A file-system path API: `mkdir`, `ls`, `addContentToFile` (LC 588).
- Snake game (LC 353), Tic-Tac-Toe in O(1) per move (LC 348).
- A thread-safe bounded blocking queue (`ReentrantLock` + `Condition`).

??? example "Model answer: Tic-Tac-Toe with O(1) moves"
    ```java
    class TicTacToe {
        private final int[] rows, cols; private int diag, anti; private final int n;
        TicTacToe(int n) { this.n = n; rows = new int[n]; cols = new int[n]; }
        /** @return 0 if no winner yet, otherwise the winning player (1 or 2) */
        public int move(int r, int c, int player) {
            int d = player == 1 ? 1 : -1;
            rows[r] += d; cols[c] += d;
            if (r == c) diag += d;
            if (r + c == n - 1) anti += d;
            return (Math.abs(rows[r]) == n || Math.abs(cols[c]) == n
                 || Math.abs(diag) == n || Math.abs(anti) == n) ? player : 0;
        }
    }
    ```
