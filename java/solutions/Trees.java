import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Interview solutions: binary trees & BSTs. Run (Java 21+):  java Trees.java
 */
public class Trees {

    // --8<-- [start:treeNode]
    static final class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }
    // --8<-- [end:treeNode]

    // --8<-- [start:maxDepth]
    // LC 104 Maximum Depth: depth = 1 + max(depth of children). O(n) time, O(h) stack.
    static int maxDepth(TreeNode root) {
        return root == null ? 0 : 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }
    // --8<-- [end:maxDepth]

    // --8<-- [start:isValidBST]
    // LC 98 Validate BST: every node must lie in an open (low, high) range inherited from its ancestors.
    // Checking only node vs. children is the classic WRONG answer. Long bounds survive Integer.MIN/MAX values.
    static boolean isValidBST(TreeNode root) {
        return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static boolean valid(TreeNode n, long low, long high) {
        if (n == null) return true;
        if (n.val <= low || n.val >= high) return false;
        return valid(n.left, low, n.val) && valid(n.right, n.val, high);
    }
    // --8<-- [end:isValidBST]

    // --8<-- [start:maxPathSum]
    // LC 124 Binary Tree Maximum Path Sum: postorder. Each node RETURNS its best downward path
    // (one side only, negatives dropped) but UPDATES the answer with the path bending through it (both sides).
    static int best;

    static int maxPathSum(TreeNode root) {
        best = Integer.MIN_VALUE;
        gain(root);
        return best;
    }

    private static int gain(TreeNode n) {
        if (n == null) return 0;
        int left = Math.max(0, gain(n.left));                    // a negative branch is better skipped
        int right = Math.max(0, gain(n.right));
        best = Math.max(best, n.val + left + right);             // path that peaks at n
        return n.val + Math.max(left, right);                    // parent can only extend one side
    }
    // --8<-- [end:maxPathSum]

    // --8<-- [start:rightSideView]
    // LC 199 Right Side View: BFS level by level; the last node of each level is visible. O(n).
    static List<Integer> rightSideView(TreeNode root) {
        List<Integer> view = new ArrayList<>();
        if (root == null) return view;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.offer(root);
        while (!q.isEmpty()) {
            int size = q.size();                                 // nodes on this level
            for (int i = 0; i < size; i++) {
                TreeNode n = q.poll();
                if (i == size - 1) view.add(n.val);
                if (n.left != null) q.offer(n.left);
                if (n.right != null) q.offer(n.right);
            }
        }
        return view;
    }
    // --8<-- [end:rightSideView]

    // --8<-- [start:lowestCommonAncestor]
    // LC 236 Lowest Common Ancestor: return p or q when found. If both subtrees report something,
    // this node is where the paths split, so it's the LCA. O(n) time, O(h) stack.
    static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode left = lowestCommonAncestor(root.left, p, q);
        TreeNode right = lowestCommonAncestor(root.right, p, q);
        if (left != null && right != null) return root;          // p and q are on different sides
        return left != null ? left : right;                      // both on one side (or none found)
    }
    // --8<-- [end:lowestCommonAncestor]

    // --8<-- [start:codec]
    // LC 297 Serialize / Deserialize: preorder with "#" for null. Preorder + null markers
    // identify the tree uniquely, so deserialize just replays the same recursion. O(n) both ways.
    static String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        write(root, sb);
        return sb.toString();
    }

    private static void write(TreeNode n, StringBuilder sb) {
        if (n == null) { sb.append("#,"); return; }
        sb.append(n.val).append(',');
        write(n.left, sb);
        write(n.right, sb);
    }

    static TreeNode deserialize(String data) {
        Deque<String> tokens = new ArrayDeque<>(Arrays.asList(data.split(",")));
        return read(tokens);
    }

    private static TreeNode read(Deque<String> tokens) {
        String t = tokens.poll();
        if (t.equals("#")) return null;
        TreeNode n = new TreeNode(Integer.parseInt(t));
        n.left = read(tokens);
        n.right = read(tokens);
        return n;
    }
    // --8<-- [end:codec]

    // --8<-- [start:isSymmetric]
    // LC 101 Symmetric Tree: two subtrees mirror each other when their roots match and
    // outer pairs (left.left, right.right) and inner pairs (left.right, right.left) mirror too. O(n).
    static boolean isSymmetric(TreeNode root) {
        return root == null || mirror(root.left, root.right);
    }

    private static boolean mirror(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && mirror(a.left, b.right) && mirror(a.right, b.left);
    }
    // --8<-- [end:isSymmetric]

    // --8<-- [start:zigzagLevelOrder]
    // LC 103 Zigzag Level Order: normal BFS; add each value to the back or the front of its level list
    // depending on direction. O(n). (Don't reverse the queue - only the output.)
    static List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        if (root == null) return out;
        Queue<TreeNode> q = new ArrayDeque<>(List.of(root));
        boolean leftToRight = true;
        while (!q.isEmpty()) {
            LinkedList<Integer> level = new LinkedList<>();
            for (int size = q.size(); size > 0; size--) {
                TreeNode n = q.poll();
                if (leftToRight) level.addLast(n.val); else level.addFirst(n.val);
                if (n.left != null) q.offer(n.left);
                if (n.right != null) q.offer(n.right);
            }
            out.add(level);
            leftToRight = !leftToRight;
        }
        return out;
    }
    // --8<-- [end:zigzagLevelOrder]

    // --8<-- [start:buildTree]
    // LC 105 Construct Tree from Preorder and Inorder: preorder's next value is the root;
    // its position in inorder splits the left and right subtrees. A map gives O(1) lookups -> O(n).
    static TreeNode buildTree(int[] preorder, int[] inorder) {
        Map<Integer, Integer> pos = new HashMap<>();
        for (int i = 0; i < inorder.length; i++) pos.put(inorder[i], i);
        int[] next = {0};                                        // index of the next root in preorder
        return build(preorder, pos, next, 0, inorder.length - 1);
    }

    private static TreeNode build(int[] pre, Map<Integer, Integer> pos, int[] next, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode root = new TreeNode(pre[next[0]++]);
        int mid = pos.get(root.val);
        root.left = build(pre, pos, next, lo, mid - 1);          // left first: preorder is root, LEFT, right
        root.right = build(pre, pos, next, mid + 1, hi);
        return root;
    }
    // --8<-- [end:buildTree]

    // --8<-- [start:flatten]
    // LC 114 Flatten Binary Tree to Linked List (preorder, using right pointers) in O(1) space:
    // for each node with a left child, hang its right subtree off the left subtree's rightmost node,
    // then move the left subtree to the right. O(n) time.
    static void flatten(TreeNode root) {
        for (TreeNode cur = root; cur != null; cur = cur.right) {
            if (cur.left == null) continue;
            TreeNode tail = cur.left;
            while (tail.right != null) tail = tail.right;        // last node of the left subtree in preorder
            tail.right = cur.right;
            cur.right = cur.left;
            cur.left = null;
        }
    }
    // --8<-- [end:flatten]

    // --8<-- [start:bstIterator]
    // LC 173 BST Iterator: a stack holds the path of left children ("controlled inorder").
    // next() pops a node and pushes its right subtree's left spine. Amortised O(1) time, O(h) space.
    static final class BSTIterator {
        private final Deque<TreeNode> stack = new ArrayDeque<>();

        BSTIterator(TreeNode root) { pushLeft(root); }

        boolean hasNext() { return !stack.isEmpty(); }

        int next() {
            TreeNode n = stack.pop();
            pushLeft(n.right);
            return n.val;
        }

        private void pushLeft(TreeNode n) {
            for (; n != null; n = n.left) stack.push(n);
        }
    }
    // --8<-- [end:bstIterator]

    // --8<-- [start:deleteNode]
    // LC 450 Delete Node in a BST: find the key; 0 or 1 child -> return the other child;
    // 2 children -> copy the inorder SUCCESSOR's value here, then delete the successor from the right. O(h).
    static TreeNode deleteNode(TreeNode root, int key) {
        if (root == null) return null;
        if (key < root.val) root.left = deleteNode(root.left, key);
        else if (key > root.val) root.right = deleteNode(root.right, key);
        else {
            if (root.left == null) return root.right;
            if (root.right == null) return root.left;
            TreeNode succ = root.right;
            while (succ.left != null) succ = succ.left;          // smallest value in the right subtree
            root.val = succ.val;
            root.right = deleteNode(root.right, succ.val);
        }
        return root;
    }
    // --8<-- [end:deleteNode]

    // --8<-- [start:distanceK]
    // LC 863 All Nodes Distance K: record each node's parent, then the tree is an undirected graph.
    // BFS k levels outward from the target (children AND parent). O(n).
    static List<Integer> distanceK(TreeNode root, TreeNode target, int k) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Deque<TreeNode> stack = new ArrayDeque<>(List.of(root));
        while (!stack.isEmpty()) {
            TreeNode n = stack.pop();
            if (n.left != null) { parent.put(n.left, n); stack.push(n.left); }
            if (n.right != null) { parent.put(n.right, n); stack.push(n.right); }
        }
        Queue<TreeNode> q = new ArrayDeque<>(List.of(target));
        java.util.Set<TreeNode> seen = new java.util.HashSet<>(List.of(target));
        for (int d = 0; d < k && !q.isEmpty(); d++) {
            for (int size = q.size(); size > 0; size--) {
                TreeNode n = q.poll();
                for (TreeNode next : new TreeNode[]{n.left, n.right, parent.get(n)})
                    if (next != null && seen.add(next)) q.offer(next);
            }
        }
        List<Integer> out = new ArrayList<>();
        for (TreeNode n : q) out.add(n.val);
        return out;
    }
    // --8<-- [end:distanceK]

    // --8<-- [start:verticalOrder]
    // LC 314 Vertical Order Traversal: BFS carrying each node's column (left = col-1, right = col+1).
    // BFS gives top-to-bottom, left-to-right order within a column for free. Track min/max column
    // instead of sorting. O(n).
    static List<List<Integer>> verticalOrder(TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        if (root == null) return out;
        Map<Integer, List<Integer>> cols = new HashMap<>();
        Queue<TreeNode> nodes = new ArrayDeque<>(List.of(root));
        Queue<Integer> colOf = new ArrayDeque<>(List.of(0));
        int min = 0, max = 0;
        while (!nodes.isEmpty()) {
            TreeNode n = nodes.poll();
            int c = colOf.poll();
            cols.computeIfAbsent(c, x -> new ArrayList<>()).add(n.val);
            min = Math.min(min, c);
            max = Math.max(max, c);
            if (n.left != null) { nodes.offer(n.left); colOf.offer(c - 1); }
            if (n.right != null) { nodes.offer(n.right); colOf.offer(c + 1); }
        }
        for (int c = min; c <= max; c++) out.add(cols.get(c));
        return out;
    }
    // --8<-- [end:verticalOrder]

    // --8<-- [start:lcaParent]
    static final class PNode {
        int val;
        PNode left, right, parent;
        PNode(int val) { this.val = val; }
    }

    // LC 1650 LCA of a Binary Tree III (nodes have parent pointers): each node's path to the root is a
    // linked list, so this is LC 160 (intersection of two lists). Switch heads at the end. O(h), O(1).
    static PNode lowestCommonAncestor(PNode p, PNode q) {
        PNode a = p, b = q;
        while (a != b) {
            a = a.parent == null ? q : a.parent;
            b = b.parent == null ? p : b.parent;
        }
        return a;
    }
    // --8<-- [end:lcaParent]

    // ------------------------------------------------------------------ helpers & tests
    static PNode withParents(TreeNode t, PNode parent) {
        if (t == null) return null;
        PNode n = new PNode(t.val);
        n.parent = parent;
        n.left = withParents(t.left, n);
        n.right = withParents(t.right, n);
        return n;
    }

    static PNode findP(PNode n, int v) {
        if (n == null || n.val == v) return n;
        PNode l = findP(n.left, v);
        return l != null ? l : findP(n.right, v);
    }

    static List<Integer> inorder(TreeNode n, List<Integer> out) {
        if (n != null) { inorder(n.left, out); out.add(n.val); inorder(n.right, out); }
        return out;
    }

    /** Builds a tree from LeetCode level-order notation, null = missing child. */
    static TreeNode tree(Integer... vals) {
        if (vals.length == 0 || vals[0] == null) return null;
        TreeNode root = new TreeNode(vals[0]);
        Queue<TreeNode> q = new ArrayDeque<>(List.of(root));
        for (int i = 1; i < vals.length; ) {
            TreeNode n = q.poll();
            if (i < vals.length && vals[i] != null) q.offer(n.left = new TreeNode(vals[i]));
            i++;
            if (i < vals.length && vals[i] != null) q.offer(n.right = new TreeNode(vals[i]));
            i++;
        }
        return root;
    }

    static TreeNode find(TreeNode n, int v) {
        if (n == null || n.val == v) return n;
        TreeNode l = find(n.left, v);
        return l != null ? l : find(n.right, v);
    }

    public static void main(String[] args) {
        check("LC 104  maxDepth([3,9,20,null,null,15,7])", maxDepth(tree(3, 9, 20, null, null, 15, 7)), 3);

        check("LC 98   isValidBST([2,1,3])", isValidBST(tree(2, 1, 3)), true);
        check("LC 98   isValidBST([5,1,4,null,null,3,6])", isValidBST(tree(5, 1, 4, null, null, 3, 6)), false);
        check("LC 98   isValidBST([5,4,6,null,null,3,7])  (3 is below 5)", isValidBST(tree(5, 4, 6, null, null, 3, 7)), false);
        check("LC 98   isValidBST([2147483647])", isValidBST(tree(Integer.MAX_VALUE)), true);

        check("LC 124  maxPathSum([1,2,3])", maxPathSum(tree(1, 2, 3)), 6);
        check("LC 124  maxPathSum([-10,9,20,null,null,15,7])", maxPathSum(tree(-10, 9, 20, null, null, 15, 7)), 42);
        check("LC 124  maxPathSum([-3])", maxPathSum(tree(-3)), -3);

        check("LC 199  rightSideView([1,2,3,null,5,null,4])", rightSideView(tree(1, 2, 3, null, 5, null, 4)), "[1, 3, 4]");
        check("LC 199  rightSideView([1,2,3,4])", rightSideView(tree(1, 2, 3, 4)), "[1, 3, 4]");

        TreeNode t = tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        check("LC 236  LCA(5, 1) in [3,5,1,6,2,0,8,null,null,7,4]", lowestCommonAncestor(t, find(t, 5), find(t, 1)).val, 3);
        check("LC 236  LCA(5, 4)", lowestCommonAncestor(t, find(t, 5), find(t, 4)).val, 5);

        String s = serialize(tree(1, 2, 3, null, null, 4, 5));
        check("LC 297  serialize([1,2,3,null,null,4,5])", s, "1,2,#,#,3,4,#,#,5,#,#,");
        check("LC 297  serialize(deserialize(s)) == s", serialize(deserialize(s)), s);

        check("LC 101  isSymmetric([1,2,2,3,4,4,3])", isSymmetric(tree(1, 2, 2, 3, 4, 4, 3)), true);
        check("LC 101  isSymmetric([1,2,2,null,3,null,3])", isSymmetric(tree(1, 2, 2, null, 3, null, 3)), false);

        check("LC 103  zigzagLevelOrder([3,9,20,null,null,15,7])", zigzagLevelOrder(tree(3, 9, 20, null, null, 15, 7)), "[[3], [20, 9], [15, 7]]");
        check("LC 103  zigzagLevelOrder([1,2,3,4,null,null,5])", zigzagLevelOrder(tree(1, 2, 3, 4, null, null, 5)), "[[1], [3, 2], [4, 5]]");

        check("LC 105  buildTree(pre [3,9,20,15,7], in [9,3,15,20,7])",
                serialize(buildTree(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7})), serialize(tree(3, 9, 20, null, null, 15, 7)));

        TreeNode fl = tree(1, 2, 5, 3, 4, null, 6);
        flatten(fl);
        StringBuilder chain = new StringBuilder();
        boolean noLeft = true;
        for (TreeNode n = fl; n != null; n = n.right) { chain.append(n.val).append(' '); noLeft &= n.left == null; }
        check("LC 114  flatten([1,2,5,3,4,null,6])", chain.toString().trim() + (noLeft ? " (all left = null)" : " (LEFT NOT NULL)"),
                "1 2 3 4 5 6 (all left = null)");

        BSTIterator it = new BSTIterator(tree(7, 3, 15, null, null, 9, 20));
        StringBuilder seq = new StringBuilder();
        while (it.hasNext()) seq.append(it.next()).append(' ');
        check("LC 173  BSTIterator([7,3,15,null,null,9,20])", seq.toString().trim(), "3 7 9 15 20");

        TreeNode del = deleteNode(tree(5, 3, 6, 2, 4, null, 7), 3);
        check("LC 450  deleteNode([5,3,6,2,4,null,7], 3) inorder + valid", inorder(del, new ArrayList<>()) + " " + isValidBST(del), "[2, 4, 5, 6, 7] true");
        TreeNode del2 = deleteNode(tree(5, 3, 6, 2, 4, null, 7), 5);
        check("LC 450  deleteNode(..., 5) (root, two children)", inorder(del2, new ArrayList<>()) + " " + isValidBST(del2), "[2, 3, 4, 6, 7] true");
        check("LC 450  deleteNode(..., 0) (absent)", inorder(deleteNode(tree(5, 3, 6), 0), new ArrayList<>()), "[3, 5, 6]");

        TreeNode dk = tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        List<Integer> dist = distanceK(dk, find(dk, 5), 2);
        dist.sort(null);
        check("LC 863  distanceK(target 5, k 2)", dist, "[1, 4, 7]");

        check("LC 314  verticalOrder([3,9,20,null,null,15,7])", verticalOrder(tree(3, 9, 20, null, null, 15, 7)), "[[9], [3, 15], [20], [7]]");
        check("LC 314  verticalOrder([3,9,8,4,0,1,7])", verticalOrder(tree(3, 9, 8, 4, 0, 1, 7)), "[[4], [9], [3, 0, 1], [8], [7]]");

        PNode pr = withParents(tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4), null);
        check("LC 1650 LCA with parents (5, 1)", lowestCommonAncestor(findP(pr, 5), findP(pr, 1)).val, 3);
        check("LC 1650 LCA with parents (5, 4)", lowestCommonAncestor(findP(pr, 5), findP(pr, 4)).val, 5);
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
        if (o instanceof Object[] a) return Arrays.deepToString(a);
        return String.valueOf(o);
    }

    static void done() {
        System.out.println(failed == 0 ? "All tests passed." : failed + " test(s) FAILED");
        if (failed > 0) System.exit(1);
    }
}
