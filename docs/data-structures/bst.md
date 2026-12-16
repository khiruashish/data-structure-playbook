# :material-family-tree: Binary Search Trees & Balanced Trees

## BST property

For every node: **all keys in the left subtree < node < all keys in the right subtree**. An inorder traversal therefore gives sorted output.

| Operation | Balanced | Skewed (worst) |
|---|---|---|
| Search / insert / delete | O(log n) | O(n) |
| Min / max | O(log n) | O(n) |
| Inorder successor | O(log n) | O(n) |
| Space | O(n) | O(n) |

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="bstinsert"></div>
<!-- dsp:viz:end -->

## Core operations

```java
TreeNode search(TreeNode root, int key) {
    while (root != null && root.val != key) root = key < root.val ? root.left : root.right;
    return root;
}

TreeNode insert(TreeNode root, int key) {
    if (root == null) return new TreeNode(key);
    if (key < root.val) root.left = insert(root.left, key);
    else if (key > root.val) root.right = insert(root.right, key);
    return root;
}

TreeNode delete(TreeNode root, int key) {
    if (root == null) return null;
    if (key < root.val) root.left = delete(root.left, key);
    else if (key > root.val) root.right = delete(root.right, key);
    else {
        if (root.left == null) return root.right;          // 0 or 1 child
        if (root.right == null) return root.left;
        TreeNode succ = root.right;                         // 2 children: inorder successor
        while (succ.left != null) succ = succ.left;
        root.val = succ.val;
        root.right = delete(root.right, succ.val);
    }
    return root;
}

// Validate a BST with bounds; use long or nullable bounds to handle Integer.MIN/MAX values
boolean isValid(TreeNode n, long lo, long hi) {
    if (n == null) return true;
    if (n.val <= lo || n.val >= hi) return false;
    return isValid(n.left, lo, n.val) && isValid(n.right, n.val, hi);
}

// K-th smallest: inorder with early exit
int kthSmallest(TreeNode root, int k) {
    Deque<TreeNode> st = new ArrayDeque<>();
    while (true) {
        while (root != null) { st.push(root); root = root.left; }
        root = st.pop();
        if (--k == 0) return root.val;
        root = root.right;
    }
}

// LCA in a BST: O(h)
TreeNode lcaBST(TreeNode root, TreeNode p, TreeNode q) {
    while (root != null) {
        if (p.val < root.val && q.val < root.val) root = root.left;
        else if (p.val > root.val && q.val > root.val) root = root.right;
        else return root;
    }
    return null;
}
```

!!! bug "Classic mistake"
    Checking only `left.val < node.val < right.val` is **wrong**. Each node must respect the bounds set by **all** of its ancestors.

## Self-balancing trees

| Tree | Balance rule | Height | Rotations per insert | Used in |
|---|---|---|---|---|
| AVL | \|h(L) − h(R)\| ≤ 1 | ≤ 1.44 log n | ≤ 2 | read-heavy, in-memory DBs |
| Red-black | color rules; black-height equal | ≤ 2 log n | ≤ 2 (+ recolors) | `TreeMap`, `HashMap` bins, Linux CFS |
| B-tree / B+ tree | node holds m keys | log_m n | splits | databases, file systems |
| Splay | move the accessed node to the root | amortized log n | — | caches |
| Treap | BST on key + heap on random priority | expected log n | — | competitive programming |

### AVL rotations

```mermaid
flowchart LR
  subgraph Before["Right-heavy (RR case)"]
    X((x)) --> A1[A]
    X --> Y((y))
    Y --> B1[B]
    Y --> Z((z))
  end
  subgraph After["After left rotation at x"]
    Y2((y)) --> X2((x))
    Y2 --> Z2((z))
    X2 --> A2[A]
    X2 --> B2[B]
  end
  Before --> After
```

```java
TreeNode rotateLeft(TreeNode x) {
    TreeNode y = x.right;
    x.right = y.left;
    y.left = x;
    // update heights of x then y in a real AVL implementation
    return y;
}
```

| Case | Fix |
|---|---|
| LL | rotate right |
| RR | rotate left |
| LR | rotate left on the child, then right |
| RL | rotate right on the child, then left |

**Red-black rules:** (1) every node is red or black, (2) the root is black, (3) null leaves are black, (4) a red node has no red child, (5) every root-to-leaf path has the same number of black nodes.

## `TreeMap` / `TreeSet`: your in-interview balanced BST

```java
TreeMap<Integer, String> tm = new TreeMap<>();
tm.floorKey(x);    // greatest key ≤ x
tm.ceilingKey(x);  // smallest key ≥ x
tm.lowerKey(x);    // greatest key < x
tm.higherKey(x);   // smallest key > x
tm.headMap(x);     // keys < x (view)
tm.tailMap(x, true);
tm.firstEntry(); tm.pollFirstEntry();
```

Typical uses: calendar booking, sliding-window median, the skyline problem, and "contains nearby almost duplicate" (LC 220).

## Problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 700 | Search in a BST | <span class="e">Easy</span> | Service-based |
| 108 | Sorted Array to BST | <span class="e">Easy</span> | Microsoft |
| 235 | LCA of a BST | <span class="m">Medium</span> | Amazon, Meta |
| 98 | Validate BST | <span class="m">Medium</span> | Amazon, Microsoft, Meta |
| 230 | Kth Smallest in BST | <span class="m">Medium</span> | Amazon, Google |
| 450 | Delete Node in BST | <span class="m">Medium</span> | Microsoft |
| 173 | BST Iterator | <span class="m">Medium</span> | Meta, Google |
| 285 | Inorder Successor | <span class="m">Medium</span> | Microsoft |
| 729 | My Calendar I | <span class="m">Medium</span> | Google (TreeMap) |
| 220 | Contains Duplicate III | <span class="h">Hard</span> | Google (TreeSet) |
| 99 | Recover BST | <span class="m">Medium</span> | Amazon |
| 1373 | Max Sum BST in Binary Tree | <span class="h">Hard</span> | Amazon |
