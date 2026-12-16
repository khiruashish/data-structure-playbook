# :material-file-tree: Trees: Solved Interview Questions

Nearly every tree problem is one of two shapes. Either **DFS that returns information upward** (a postorder: compute the children, then combine), or **BFS level by level** (a queue plus the level size). Decide which shape fits before you write anything. Each solution below uses this node:

```java
--8<-- "java/solutions/Trees.java:treeNode"
```

!!! tip "How to use each answer in an interview"
    1. **Restate and clarify** the input size, duplicates, negatives and empty input.
    2. **Say the brute force** and its complexity. It shows you can always get *something* working.
    3. **Name the key insight**: that one sentence is what the interviewer is listening for.
    4. **Code it**, talking through each step.
    5. **Test it** on the sample, then on the edge cases listed, and state the time and space complexity.

| # | Problem | Level | Pattern | Time | Asked at |
|---|---|---|---|---|---|
| 104 | [Maximum Depth of Binary Tree](#lc-104) | <span class="e">Easy</span> | DFS (postorder) | O(n) | Microsoft |
| 98 | [Validate Binary Search Tree](#lc-98) | <span class="m">Medium</span> | DFS with value bounds | O(n) | Amazon, Microsoft |
| 124 | [Binary Tree Maximum Path Sum](#lc-124) | <span class="h">Hard</span> | Postorder: return one thing, record another | O(n) | Amazon, Microsoft, Flipkart / Walmart / PhonePe / Swiggy (India) |
| 199 | [Binary Tree Right Side View](#lc-199) | <span class="m">Medium</span> | BFS level order | O(n) | Amazon, Meta, Adobe / Salesforce / Oracle |
| 236 | [Lowest Common Ancestor of a Binary Tree](#lc-236) | <span class="m">Medium</span> | Postorder DFS | O(n) | Amazon, Microsoft, Meta, Adobe / Salesforce / Oracle |
| 297 | [Serialize and Deserialize Binary Tree](#lc-297) | <span class="h">Hard</span> | Preorder with null markers | O(n) each way | Amazon, Microsoft, Meta |
| 101 | [Symmetric Tree](#lc-101) | <span class="e">Easy</span> | Mirror recursion | O(n) | Microsoft |
| 103 | [Binary Tree Zigzag Level Order Traversal](#lc-103) | <span class="m">Medium</span> | BFS + alternate insertion end | O(n) | Microsoft |
| 105 | [Construct Binary Tree from Preorder and Inorder Traversal](#lc-105) | <span class="m">Medium</span> | Divide and conquer + index map | O(n) | Microsoft |
| 114 | [Flatten Binary Tree to Linked List](#lc-114) | <span class="m">Medium</span> | Morris-style rewiring | O(n) | Microsoft |
| 173 | [Binary Search Tree Iterator](#lc-173) | <span class="m">Medium</span> | Controlled inorder with a stack | amortised O(1) per call | Google |
| 450 | [Delete Node in a BST](#lc-450) | <span class="m">Medium</span> | Recursive delete with the inorder successor | O(h) | Microsoft |
| 863 | [All Nodes Distance K in Binary Tree](#lc-863) | <span class="m">Medium</span> | Parent map + BFS | O(n) | Amazon |
| 314 | [Binary Tree Vertical Order Traversal](#lc-314) | <span class="m">Medium</span> | BFS with column indices | O(n) | Meta |
| 1650 | [Lowest Common Ancestor of a Binary Tree III](#lc-1650) | <span class="m">Medium</span> | Two pointers on parent chains | O(h) | Meta |
| 99 | [Recover Binary Search Tree](#lc-99) | <span class="m">Medium</span> | Inorder walk, find the two drops | O(n) | Microsoft |
| 116 | [Populating Next Right Pointers in Each Node](#lc-116) | <span class="m">Medium</span> | Use the linked level above | O(n) | Microsoft |
| 222 | [Count Complete Tree Nodes](#lc-222) | <span class="e">Easy</span> | Perfect-subtree shortcut | O(log² n) | Google |
| 285 | [Inorder Successor in BST](#lc-285) | <span class="m">Medium</span> | Walk down, remember the last left turn | O(h) | Microsoft |
| 938 | [Range Sum of BST](#lc-938) | <span class="e">Easy</span> | DFS with BST pruning | O(n) worst, about O(h + k) typically | Meta |
| 968 | [Binary Tree Cameras](#lc-968) | <span class="h">Hard</span> | Greedy postorder with 3 states | O(n) | Flipkart / Walmart / PhonePe / Swiggy (India) |
| 1110 | [Delete Nodes and Return Forest](#lc-1110) | <span class="m">Medium</span> | Postorder, return the new child | O(n + d) | Google |

## 104. Maximum Depth of Binary Tree {#lc-104}

<span class="e">Easy</span> · **Pattern:** DFS (postorder) · **Asked at:** Microsoft

**Problem.** Return the number of nodes on the longest root-to-leaf path.

**Brute force.** This is already optimal. It's a warm-up to check you can write tree recursion cleanly.

**Key insight.** The depth of a tree is 1 plus the deeper of its subtrees. The base case `null → 0` does the rest.

**Approach.**

1. `return root == null ? 0 : 1 + max(depth(left), depth(right))`.

```java
--8<-- "java/solutions/Trees.java:maxDepth"
```

**Complexity.** Time **O(n)** · Space **O(h): h = log n balanced, n skewed**

**Edge cases & follow-ups.**

- For a very deep, skewed tree, use BFS counting levels to avoid stack overflow.
- Minimum depth (LC 111) is a trap: a node with one child isn't a leaf.

## 98. Validate Binary Search Tree {#lc-98}

<span class="m">Medium</span> · **Pattern:** DFS with value bounds · **Asked at:** Amazon, Microsoft

**Problem.** Is the tree a valid BST (strict ordering)?

**Brute force.** Checking only `left < node < right` at each node is **wrong**: a value deep in the right subtree can still be smaller than the root.

**Key insight.** Each node must lie in an open interval `(low, high)` inherited from all its ancestors. Going left tightens `high`; going right tightens `low`.

**Approach.**

1. Start with the bounds `(-∞, +∞)`. Use `long` so that nodes equal to `Integer.MIN_VALUE` or `MAX_VALUE` work.
2. Fail if `val ≤ low || val ≥ high`.
3. Recurse: `left` in `(low, val)`, `right` in `(val, high)`.

```java
--8<-- "java/solutions/Trees.java:isValidBST"
```

**Complexity.** Time **O(n)** · Space **O(h)**

**Edge cases & follow-ups.**

- Alternative: an inorder traversal must be strictly increasing; keep `prev`.
- Clarify whether duplicates are allowed, and on which side.

## 124. Binary Tree Maximum Path Sum {#lc-124}

<span class="h">Hard</span> · **Pattern:** Postorder: return one thing, record another · **Asked at:** Amazon, Microsoft, Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** Find the maximum sum of any path. A path can start and end at any nodes, but can't branch.

**Brute force.** Try every pair of endpoints: O(n²) or worse.

**Key insight.** At each node, **two different quantities** matter. The **best path through it** can use both children (this updates the global answer). The **best path extending to its parent** can use only one child (this is what it returns). Drop negative children with `max(0, …)`.

**Approach.**

1. `left = max(0, gain(left))`, `right = max(0, gain(right))`.
2. `best = max(best, val + left + right)`.
3. Return `val + max(left, right)`.

```java
--8<-- "java/solutions/Trees.java:maxPathSum"
```

**Complexity.** Time **O(n)** · Space **O(h)**

**Edge cases & follow-ups.**

- An all-negative tree: the answer is the largest single node, so start `best` at `MIN_VALUE`, not 0.
- This return-one-record-another template also solves Diameter (LC 543) and Longest Univalue Path (LC 687).

## 199. Binary Tree Right Side View {#lc-199}

<span class="m">Medium</span> · **Pattern:** BFS level order · **Asked at:** Amazon, Meta, Adobe / Salesforce / Oracle

**Problem.** Return the values you'd see standing to the right of the tree, top to bottom.

**Brute force.** This is already optimal. The trap is only looking at right children: a left subtree can be deeper.

**Key insight.** You see the **last node of each level**. Level-order BFS with a `size` snapshot gives you each level's boundaries.

**Approach.**

1. Queue the root.
2. For each level, take `size = q.size()`, process that many nodes, and record the value at `i == size - 1`.
3. Enqueue left then right.

```java
--8<-- "java/solutions/Trees.java:rightSideView"
```

**Complexity.** Time **O(n)** · Space **O(width)**

**Edge cases & follow-ups.**

- `[1,2,3,4]`: 4 is visible even though it's on the left.
- DFS alternative: visit right first and record the first node at each new depth.
- The left view, zigzag (LC 103) and level averages are the same template.

## 236. Lowest Common Ancestor of a Binary Tree {#lc-236}

<span class="m">Medium</span> · **Pattern:** Postorder DFS · **Asked at:** Amazon, Microsoft, Meta, Adobe / Salesforce / Oracle

**Problem.** Find the lowest node that has both p and q as descendants. A node counts as its own descendant.

**Brute force.** Record the root-to-p and root-to-q paths, then compare them: O(n) but two passes and O(n) space.

**Key insight.** Return p or q upward as soon as you meet one. If a node receives non-null from **both** sides, it's where the paths split, so it's the LCA. If only one side is non-null, pass that result up.

**Approach.**

1. Base: `null`, `p` or `q` → return it.
2. Recurse left and right.
3. Both non-null → return the node; otherwise return the non-null side.

```java
--8<-- "java/solutions/Trees.java:lowestCommonAncestor"
```

**Complexity.** Time **O(n)** · Space **O(h)**

**Edge cases & follow-ups.**

- p is an ancestor of q: returns p immediately, which is correct.
- In a BST (LC 235) use the values: go left or right until they split, O(h).
- With parent pointers (LC 1650): this is the same as LC 160, intersecting two lists.

## 297. Serialize and Deserialize Binary Tree {#lc-297}

<span class="h">Hard</span> · **Pattern:** Preorder with null markers · **Asked at:** Amazon, Microsoft, Meta

**Problem.** Convert a tree to a string and back.

**Brute force.** Storing inorder plus preorder doubles the size and fails with duplicate values.

**Key insight.** A preorder traversal **with explicit null markers** identifies the tree uniquely. To deserialize, replay the same recursion, consuming tokens from a queue.

**Approach.**

1. serialize: write `val,` or `#,`, then recurse left, then right.
2. deserialize: poll a token; `#` → null; otherwise make a node and build left, then right.

```java
--8<-- "java/solutions/Trees.java:codec"
```

**Complexity.** Time **O(n) each way** · Space **O(n)**

**Edge cases & follow-ups.**

- Negative and multi-digit values are why we use a delimiter.
- A BST variant (LC 449) can drop the null markers by using the value bounds.
- A level-order (BFS) format also works and matches LeetCode's own format.

## 101. Symmetric Tree {#lc-101}

<span class="e">Easy</span> · **Pattern:** Mirror recursion · **Asked at:** Microsoft

**Problem.** Is the tree a mirror image of itself?

**Brute force.** Record the level-order values with nulls and check that each level is a palindrome. It works, but it's clumsy.

**Key insight.** Compare two subtrees **as mirrors**: their roots must match, the left child's left must mirror the right child's right, and the inner pair must mirror too.

**Approach.**

1. `mirror(a, b)`: both null → true; one null → false.
2. `a.val == b.val && mirror(a.left, b.right) && mirror(a.right, b.left)`.

```java
--8<-- "java/solutions/Trees.java:isSymmetric"
```

**Complexity.** Time **O(n)** · Space **O(h)**

**Edge cases & follow-ups.**

- Iterative version: a queue that holds pairs to compare.
- Related: Same Tree (LC 100) compares left with left; Invert Tree (LC 226) swaps the children.

## 103. Binary Tree Zigzag Level Order Traversal {#lc-103}

<span class="m">Medium</span> · **Pattern:** BFS + alternate insertion end · **Asked at:** Microsoft

**Problem.** Do a level-order traversal, alternating left-to-right and right-to-left.

**Brute force.** BFS, then reverse every other level: O(n). That's fine, but you can avoid the extra pass.

**Key insight.** Keep the BFS order normal. Change only **where** each value goes in its level list: at the back when going left to right, at the front otherwise.

**Approach.**

1. Standard BFS with the level size.
2. Use a `LinkedList` per level: `addLast` or `addFirst` depending on a direction flag.
3. Flip the flag after each level.

```java
--8<-- "java/solutions/Trees.java:zigzagLevelOrder"
```

**Complexity.** Time **O(n)** · Space **O(width)**

**Edge cases & follow-ups.**

- Never reverse the queue itself: that breaks the order of the next level.
- Two-stack variant: push the children in the opposite order on alternate levels.

## 105. Construct Binary Tree from Preorder and Inorder Traversal {#lc-105}

<span class="m">Medium</span> · **Pattern:** Divide and conquer + index map · **Asked at:** Microsoft

**Problem.** Rebuild the tree from its preorder and inorder sequences (values are unique).

**Brute force.** Search the inorder array for each root: O(n²) on a skewed tree.

**Key insight.** Preorder's next value is always the root of the current subtree. Its position in the inorder array splits the inorder range into the left and right subtrees. A value → index map makes each split O(1).

**Approach.**

1. Map each inorder value to its index.
2. `build(lo, hi)`: the root is `pre[next++]`, and `mid = pos[root]`.
3. Build the **left** subtree `(lo, mid-1)` first, then the right `(mid+1, hi)`, because preorder lists the left subtree first.

```java
--8<-- "java/solutions/Trees.java:buildTree"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Building the right subtree first breaks the preorder counter.
- Postorder + inorder (LC 106): take roots from the back and build the **right** subtree first.
- Duplicate values make the tree ambiguous, so mention that.

## 114. Flatten Binary Tree to Linked List {#lc-114}

<span class="m">Medium</span> · **Pattern:** Morris-style rewiring · **Asked at:** Microsoft

**Problem.** Flatten the tree in place into a 'list' along the right pointers, in preorder.

**Brute force.** Collect the preorder into a list, then relink: O(n) extra space.

**Key insight.** In preorder, a node's right subtree comes right after the **last node of its left subtree**. So attach the right subtree there, move the left subtree to the right, and continue down the right pointers.

**Approach.**

1. For each `cur` (following `right`): if `cur.left` exists, find the rightmost node of the left subtree.
2. `tail.right = cur.right`; `cur.right = cur.left`; `cur.left = null`.

```java
--8<-- "java/solutions/Trees.java:flatten"
```

**Complexity.** Time **O(n): each edge is walked a constant number of times** · Space **O(1)**

**Edge cases & follow-ups.**

- Recursive alternative: reverse postorder (right, left, root) with a `prev` pointer, O(h) stack.
- Remember to set `left = null`: a common bug.

## 173. Binary Search Tree Iterator {#lc-173}

<span class="m">Medium</span> · **Pattern:** Controlled inorder with a stack · **Asked at:** Google

**Problem.** Build an iterator over a BST in sorted order: `next()` and `hasNext()` in O(1) average time and O(h) memory.

**Brute force.** Flatten the inorder into a list in the constructor: O(n) memory.

**Key insight.** Iterative inorder traversal, paused between steps. The stack holds the path of left children still to visit. `next()` pops the smallest node, then pushes the left spine of its right subtree.

**Approach.**

1. Constructor: push the left spine of the root.
2. `next()`: pop a node, push the left spine of `node.right`, return its value.
3. `hasNext()`: the stack isn't empty.

```java
--8<-- "java/solutions/Trees.java:bstIterator"
```

**Complexity.** Time **amortised O(1) per call** · Space **O(h)**

**Edge cases & follow-ups.**

- Each node is pushed and popped exactly once, hence amortised O(1).
- Two BSTIterators (one forward, one reverse) solve Two Sum IV on a BST in O(h) space.

## 450. Delete Node in a BST {#lc-450}

<span class="m">Medium</span> · **Pattern:** Recursive delete with the inorder successor · **Asked at:** Microsoft

**Problem.** Delete a key from a BST and return the root.

**Brute force.** Rebuild the BST from the inorder list without the key: O(n).

**Key insight.** Find the node by following BST order. With 0 or 1 child, replace it with that child. With 2 children, its **inorder successor** (the smallest node in the right subtree) can take its place without breaking the ordering. Copy the successor's value, then delete the successor from the right subtree.

**Approach.**

1. Go left or right by comparing with the key.
2. When found: no left child → return the right; no right child → return the left.
3. Otherwise copy the successor's value, then `right = deleteNode(right, successor)`.

```java
--8<-- "java/solutions/Trees.java:deleteNode"
```

**Complexity.** Time **O(h)** · Space **O(h)**

**Edge cases & follow-ups.**

- Deleting the root and deleting a key that isn't present are both covered by the tests.
- The inorder predecessor (the largest node on the left) works equally well.

## 863. All Nodes Distance K in Binary Tree {#lc-863}

<span class="m">Medium</span> · **Pattern:** Parent map + BFS · **Asked at:** Amazon

**Problem.** Return every node exactly k edges away from the target node.

**Brute force.** For each node, compute its distance to the target using LCA: O(n²).

**Key insight.** Distance can go **up** through parents as well as down. Record each node's parent, so the tree becomes an undirected graph, then BFS k levels from the target.

**Approach.**

1. DFS to fill `parent`.
2. BFS from the target over left, right and parent, with a `seen` set.
3. After k levels, the queue holds the answer.

```java
--8<-- "java/solutions/Trees.java:distanceK"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- Without the `seen` set you'd walk back down the edge you came up.
- k = 0 → just the target.
- Alternative without a parent map: a DFS that returns the distance to the target, plus a 'collect at depth' helper.

## 314. Binary Tree Vertical Order Traversal {#lc-314}

<span class="m">Medium</span> · **Pattern:** BFS with column indices · **Asked at:** Meta

**Problem.** Group the nodes by column, from left to right. Within a column, list them top to bottom, and left to right within a row.

**Brute force.** DFS with (column, row) labels, then sort: O(n log n).

**Key insight.** **BFS** already visits top to bottom and left to right, so appending each node to its column's list gives the required order with no sorting. Track the min and max column so the columns can be emitted without sorting the keys.

**Approach.**

1. BFS carrying `col` (left child → col − 1, right child → col + 1).
2. `cols[col].add(val)` and update min and max.
3. Output `cols[min..max]`.

```java
--8<-- "java/solutions/Trees.java:verticalOrder"
```

**Complexity.** Time **O(n)** · Space **O(n)**

**Edge cases & follow-ups.**

- The DFS version gets the within-column order wrong unless you also sort by row.
- LC 987 (the 'vertical traversal' variant) breaks ties by **value**: there you need the sort.

## 1650. Lowest Common Ancestor of a Binary Tree III {#lc-1650}

<span class="m">Medium</span> · **Pattern:** Two pointers on parent chains · **Asked at:** Meta

**Problem.** Each node has a `parent` pointer. Given p and q (no root), return their LCA.

**Brute force.** Put all of p's ancestors in a HashSet, then walk up from q until you hit one: O(h) space.

**Key insight.** Each node's path to the root is a linked list. The LCA is where those two lists **intersect**, which is exactly LC 160: walk both pointers up and switch to the other node when one passes the root.

**Approach.**

1. `a = p`, `b = q`.
2. Until they're equal: `a = a.parent ?? q`, `b = b.parent ?? p`.

```java
--8<-- "java/solutions/Trees.java:lcaParent"
```

**Complexity.** Time **O(h)** · Space **O(1)**

**Edge cases & follow-ups.**

- This works even when p is an ancestor of q.
- Mention the link to LC 160. Spotting it is the point of the question.

## 99. Recover Binary Search Tree {#lc-99}

<span class="m">Medium</span> · **Pattern:** Inorder walk, find the two drops · **Asked at:** Microsoft

**Problem.** Exactly two nodes of a BST were swapped. Fix the tree without changing its structure.

**Brute force.** Collect the inorder values, sort them, and write them back: O(n log n) time and O(n) space.

**Key insight.** A BST's inorder sequence is sorted, and swapping two values creates one or two **drops** (prev > cur). The first wrong node is the `prev` of the **first** drop; the second is the `cur` of the **last** drop. Swap their values.

**Approach.**

1. Inorder walk, tracking `prev`.
2. At a drop: set `first` once (to `prev`), and always set `second = cur`.
3. After the walk, swap `first.val` and `second.val`.

```java
--8<-- "java/solutions/Trees.java:recoverTree"
```

**Complexity.** Time **O(n)** · Space **O(h), or O(1) with Morris**

**Edge cases & follow-ups.**

- Adjacent swapped nodes make one drop, and the same code handles it because `second` is set on every drop.
- The O(1)-space follow-up is a Morris traversal (threading the tree temporarily). Know that it exists, even if you don't code it.
- Swap the **values**, not the nodes. The problem asks you to keep the structure.

## 116. Populating Next Right Pointers in Each Node {#lc-116}

<span class="m">Medium</span> · **Pattern:** Use the linked level above · **Asked at:** Microsoft

**Problem.** In a perfect binary tree, point each node's `next` at the node to its right on the same level (null at the end).

**Brute force.** BFS with a queue, linking each node to the next one dequeued on its level: O(n) space.

**Key insight.** Once a level is linked, it **is** a linked list, so walk it to link the level below. A left child points to its sibling, and a right child points to the left child of its parent's `next`.

**Approach.**

1. For each level start (`level = level.left`), walk `n` along `next`:
2. `n.left.next = n.right`.
3. If `n.next != null`: `n.right.next = n.next.left`.

```java
--8<-- "java/solutions/Trees.java:connect"
```

**Complexity.** Time **O(n)** · Space **O(1)**

**Edge cases & follow-ups.**

- A single node or an empty tree: the loop never runs.
- LC 117 (not perfect): keep a dummy head and tail for the next level while walking the current one. Still O(1) space.
- Tell the interviewer that "O(1) space" rules out the queue, which is why you're using this approach.

## 222. Count Complete Tree Nodes {#lc-222}

<span class="e">Easy</span> · **Pattern:** Perfect-subtree shortcut · **Asked at:** Google

**Problem.** Count the nodes of a **complete** binary tree in less than O(n).

**Brute force.** Visit every node: O(n). That's correct but ignores the "complete" guarantee.

**Key insight.** If the leftmost depth equals the rightmost depth, the subtree is **perfect** and has `2^h − 1` nodes, with no walk needed. Otherwise recurse. In a complete tree at least one child is always perfect, so only one path is really explored.

**Approach.**

1. Measure `lh` down the left edge and `rh` down the right edge.
2. If they're equal, return `(1 << lh) - 1`.
3. Otherwise return `1 + count(left) + count(right)`.

```java
--8<-- "java/solutions/Trees.java:countNodes"
```

**Complexity.** Time **O(log² n)** · Space **O(log n)**

**Edge cases & follow-ups.**

- The other answer: binary search on the last level's index (each probe is O(log n)), which is also O(log² n).
- Use `1 << h` rather than `Math.pow`, which returns a double.
- Saying *why* one child is always perfect is what earns the credit.

## 285. Inorder Successor in BST {#lc-285}

<span class="m">Medium</span> · **Pattern:** Walk down, remember the last left turn · **Asked at:** Microsoft

**Problem.** Return the node with the smallest value greater than `p`'s value, or null if there isn't one.

**Brute force.** Do a full inorder traversal and return the node after `p`: O(n).

**Key insight.** Walk down from the root. When `p.val < node.val`, this node is a candidate; remember it and go **left** to look for something smaller but still bigger than p. Otherwise go right. The last candidate is the answer.

**Approach.**

1. `succ = null`.
2. While `node`: if `p.val < node.val`, set `succ = node` and go left; else go right.

```java
--8<-- "java/solutions/Trees.java:inorderSuccessor"
```

**Complexity.** Time **O(h)** · Space **O(1)**

**Edge cases & follow-ups.**

- The largest node has no successor (null).
- If `p` has a right subtree, the answer is the leftmost node in it; the same loop finds it anyway.
- The predecessor is the mirror image. With parent pointers (LC 510), walk up until you arrive from a left child.

## 938. Range Sum of BST {#lc-938}

<span class="e">Easy</span> · **Pattern:** DFS with BST pruning · **Asked at:** Meta

**Problem.** Sum the values of all the nodes in `[low, high]`.

**Brute force.** Visit every node and add the ones in range: O(n), with no pruning.

**Key insight.** Use the BST order. A node below `low` means its whole left subtree is too small, so go right only. A node above `high` means go left only. Inside the range, count the node and check both sides.

**Approach.**

1. null → 0.
2. `val < low` → recurse right. `val > high` → recurse left.
3. Otherwise `val + left + right`.

```java
--8<-- "java/solutions/Trees.java:rangeSumBST"
```

**Complexity.** Time **O(n) worst, about O(h + k) typically** · Space **O(h)**

**Edge cases & follow-ups.**

- This is a warm-up. Write it fast and cleanly, and point out the pruning.
- With many queries, store subtree sums (or an inorder prefix-sum array) for O(log n) per query.

## 968. Binary Tree Cameras {#lc-968}

<span class="h">Hard</span> · **Pattern:** Greedy postorder with 3 states · **Asked at:** Flipkart / Walmart / PhonePe / Swiggy (India)

**Problem.** A camera on a node watches the node, its parent and its children. What's the minimum number of cameras?

**Brute force.** Try every subset of nodes: exponential. A tree DP with 3 states per node works, but it's heavier than needed.

**Key insight.** Greedy, bottom-up: **never put a camera on a leaf**; its parent covers strictly more. Each node reports a state to its parent: `NEEDS` cover, `HAS_CAMERA`, or `COVERED`. A child that needs cover forces a camera here.

**Approach.**

1. null → `COVERED` (so leaves report `NEEDS`).
2. Any child `NEEDS` → put a camera here and return `HAS_CAMERA`.
3. Any child `HAS_CAMERA` → return `COVERED`. Otherwise → `NEEDS`.
4. If the root returns `NEEDS`, add one more camera.

```java
--8<-- "java/solutions/Trees.java:minCameraCover"
```

**Complexity.** Time **O(n)** · Space **O(h)**

**Edge cases & follow-ups.**

- The root case is the classic bug: nobody above it can cover it.
- Single node → 1.
- Checking for `NEEDS` **before** `HAS_CAMERA` matters: a child that needs cover overrides a covered sibling.

## 1110. Delete Nodes and Return Forest {#lc-1110}

<span class="m">Medium</span> · **Pattern:** Postorder, return the new child · **Asked at:** Google

**Problem.** Delete every node whose value is in `to_delete` and return the roots of the trees that remain.

**Brute force.** Delete the nodes one at a time, each time searching for the parent: O(n · d).

**Key insight.** Have the DFS **return the node to put in the parent's slot** (null if this node is deleted). A node becomes a new root exactly when its parent was deleted (or it's the original root) and it survives.

**Approach.**

1. Put `to_delete` in a set.
2. `prune(node, parentGone)`: if `parentGone` and the node isn't deleted, add it to the forest.
3. `node.left = prune(left, deleted)`, the same for the right. Return null if deleted, else the node.

```java
--8<-- "java/solutions/Trees.java:delNodes"
```

**Complexity.** Time **O(n + d)** · Space **O(h + d)**

**Edge cases & follow-ups.**

- Deleting the root makes its children the new roots.
- Deleting a leaf: its parent's slot becomes null, so no dangling reference is left.
- The "return the new subtree" style also solves LC 450 and LC 814; reuse it.

## Run every solution on this page

All of these are methods in [`java/solutions/Trees.java`](https://github.com/khiruashish/data-structure-playbook/blob/main/java/solutions/Trees.java). `main` runs each one on test cases with known answers and prints `PASS` or `FAIL`. CI runs it before every deploy, so a wrong solution can't reach the site.

```bash
java java/solutions/Trees.java
```

```text
--8<-- "java/output/solutions/Trees.txt"
```
