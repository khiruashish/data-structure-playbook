# :material-file-tree: Trees & Binary Trees

## Intuition

A tree is a hierarchy with exactly **one path between any two nodes**: it is connected and has no cycles, so it has `n − 1` edges. In a binary tree each node has at most two children.

```mermaid
flowchart TD
  A((1)) --> B((2)) & C((3))
  B --> D((4)) & E((5))
  C --> F((6)) & G((7))
```

| Term | Meaning |
|---|---|
| Height | Edges on the longest root-to-leaf path |
| Depth | Edges from the root to the node |
| Full | Every node has 0 or 2 children |
| Complete | All levels full except possibly the last, which fills from the left (heaps) |
| Perfect | All internal nodes have 2 children and all leaves are at the same level, giving 2^(h+1) − 1 nodes |
| Balanced | Child heights differ by at most 1 everywhere, so height is O(log n) |

```java
public class TreeNode {
    int val; TreeNode left, right;
    TreeNode(int v) { val = v; }
}
```

<!-- dsp:viz:start -->
## :material-play-circle: See it run

Press **play**, step forward or back one frame at a time, change the speed, or type your own input and press **Apply**. Pick another algorithm from the drop-down list. Colours are explained under each player.

<div class="algo-viz" data-algos="inorder,preorder,postorder,levelorder"></div>
<!-- dsp:viz:end -->

## Traversals (know all of them, recursive AND iterative)

| Traversal | Order | Output on the tree above | Use |
|---|---|---|---|
| Preorder | N L R | 1 2 4 5 3 6 7 | copy or serialize a tree |
| Inorder | L N R | 4 2 5 1 6 3 7 | BST gives sorted order |
| Postorder | L R N | 4 5 2 6 7 3 1 | delete a tree, compute heights |
| Level order | by level | 1 2 3 4 5 6 7 | BFS, views, shortest path |

=== "Inorder (iterative)"

    ```java
    static List<Integer> inorder(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            res.add(cur.val);
            cur = cur.right;
        }
        return res;
    }
    ```

=== "Preorder (iterative)"

    ```java
    static List<Integer> preorder(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            res.add(n.val);
            if (n.right != null) st.push(n.right);   // push right first
            if (n.left != null) st.push(n.left);
        }
        return res;
    }
    ```

=== "Postorder (iterative)"

    ```java
    // Reverse of a modified preorder (N R L)
    static List<Integer> postorder(TreeNode root) {
        LinkedList<Integer> res = new LinkedList<>();
        if (root == null) return res;
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            res.addFirst(n.val);
            if (n.left != null) st.push(n.left);
            if (n.right != null) st.push(n.right);
        }
        return res;
    }
    ```

=== "Level order (BFS)"

    ```java
    static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            int size = q.size();                    // freeze the level size
            List<Integer> level = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                TreeNode n = q.poll();
                level.add(n.val);
                if (n.left != null) q.offer(n.left);
                if (n.right != null) q.offer(n.right);
            }
            res.add(level);
        }
        return res;
    }
    ```

=== "Morris inorder O(1) space"

    ```java
    static List<Integer> morris(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) { res.add(cur.val); cur = cur.right; continue; }
            TreeNode pred = cur.left;
            while (pred.right != null && pred.right != cur) pred = pred.right;
            if (pred.right == null) { pred.right = cur; cur = cur.left; }      // thread
            else { pred.right = null; res.add(cur.val); cur = cur.right; }    // unthread
        }
        return res;
    }
    ```

**Complexity:** every traversal is O(n) time. Space is O(h) for DFS (O(n) for a skewed tree), O(w) for BFS, and O(1) for Morris.

## The "return info upward" template (postorder DP)

Most tree problems are solved by asking: **"What does each child need to report to its parent?"**

```java
// Diameter: longest path between any two nodes (in edges)
private int diameter = 0;
int height(TreeNode n) {
    if (n == null) return 0;
    int l = height(n.left), r = height(n.right);
    diameter = Math.max(diameter, l + r);   // path through n
    return 1 + Math.max(l, r);              // what the parent needs
}

// Balanced check in O(n): −1 signals "unbalanced"
int check(TreeNode n) {
    if (n == null) return 0;
    int l = check(n.left);  if (l < 0) return -1;
    int r = check(n.right); if (r < 0) return -1;
    return Math.abs(l - r) > 1 ? -1 : 1 + Math.max(l, r);
}

// Maximum path sum (Hard, LC 124)
private int best = Integer.MIN_VALUE;
int gain(TreeNode n) {
    if (n == null) return 0;
    int l = Math.max(0, gain(n.left)), r = Math.max(0, gain(n.right));
    best = Math.max(best, n.val + l + r);
    return n.val + Math.max(l, r);
}

// Lowest common ancestor in a binary tree
TreeNode lca(TreeNode root, TreeNode p, TreeNode q) {
    if (root == null || root == p || root == q) return root;
    TreeNode l = lca(root.left, p, q), r = lca(root.right, p, q);
    return (l != null && r != null) ? root : (l != null ? l : r);
}
```

## Views & serialization

```java
// Right side view: the last node of each BFS level, or DFS visiting right first
void rightView(TreeNode n, int depth, List<Integer> res) {
    if (n == null) return;
    if (depth == res.size()) res.add(n.val);
    rightView(n.right, depth + 1, res);
    rightView(n.left, depth + 1, res);
}

// Serialize / deserialize with preorder and null markers
String serialize(TreeNode n) {
    var sb = new StringBuilder();
    ser(n, sb);
    return sb.toString();
}
void ser(TreeNode n, StringBuilder sb) {
    if (n == null) { sb.append("#,"); return; }
    sb.append(n.val).append(',');
    ser(n.left, sb); ser(n.right, sb);
}
TreeNode deserialize(String s) {
    var it = Arrays.asList(s.split(",")).iterator();
    return des(it);
}
TreeNode des(Iterator<String> it) {
    String v = it.next();
    if (v.equals("#")) return null;
    var n = new TreeNode(Integer.parseInt(v));
    n.left = des(it); n.right = des(it);
    return n;
}
```

Top and bottom views use BFS with a horizontal-distance column, stored in a `TreeMap<Integer, Integer>`.

## Problem ladder

| # | Problem | Level | Pattern | Companies |
|---|---|---|---|---|
| 104 | Maximum Depth | <span class="e">Easy</span> | postorder | All |
| 226 | Invert Binary Tree | <span class="e">Easy</span> | swap children | Google |
| 100 | Same Tree | <span class="e">Easy</span> | parallel DFS | Amazon |
| 101 | Symmetric Tree | <span class="e">Easy</span> | mirror DFS | Microsoft |
| 543 | Diameter of Binary Tree | <span class="e">Easy</span> | height + global | Meta, Amazon |
| 110 | Balanced Binary Tree | <span class="e">Easy</span> | −1 sentinel | Amazon |
| 102 | Level Order Traversal | <span class="m">Medium</span> | BFS | All |
| 103 | Zigzag Level Order | <span class="m">Medium</span> | BFS + flag | Amazon, Microsoft |
| 199 | Right Side View | <span class="m">Medium</span> | BFS / DFS | Meta, Amazon |
| 236 | LCA of Binary Tree | <span class="m">Medium</span> | postorder | Meta, Amazon, Microsoft |
| 105 | Construct from Preorder & Inorder | <span class="m">Medium</span> | index map | Amazon, Microsoft |
| 437 | Path Sum III | <span class="m">Medium</span> | prefix sum on tree | Amazon |
| 662 | Maximum Width | <span class="m">Medium</span> | index labelling | Amazon |
| 863 | All Nodes Distance K | <span class="m">Medium</span> | parent map + BFS | Amazon, Meta |
| 987 | Vertical Order Traversal | <span class="h">Hard</span> | TreeMap + sort | Meta, Amazon |
| 124 | Binary Tree Maximum Path Sum | <span class="h">Hard</span> | gain + global | Meta, Google, Amazon |
| 297 | Serialize & Deserialize | <span class="h">Hard</span> | preorder + nulls | Google, Meta, Amazon |
| 968 | Binary Tree Cameras | <span class="h">Hard</span> | greedy tree DP | Google |
