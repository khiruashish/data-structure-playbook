# :material-chart-tree: Segment Tree & Fenwick Tree

Use these when you need **range queries AND updates** together. A prefix-sum array answers queries in O(1) but needs O(n) per update. These trees bring both operations down to O(log n).

| Structure | Build | Point update | Range query | Range update | Space | Supports |
|---|---|---|---|---|---|---|
| Prefix sum | O(n) | O(n) | O(1) | O(n) | O(n) | sum (static) |
| Fenwick (BIT) | O(n log n) / O(n) | O(log n) | O(log n) | O(log n)* | O(n) | invertible ops (sum, xor) |
| Segment tree | O(n) | O(log n) | O(log n) | O(log n) lazy | O(4n) | any associative op (min, max, gcd, sum) |
| Sparse table | O(n log n) | ✗ | **O(1)** | ✗ | O(n log n) | idempotent ops (min, max, gcd) |

\* with two BITs for range update + range query

## Fenwick tree (Binary Indexed Tree)

`i & -i` isolates the lowest set bit, and each index is responsible for a block of that length.

```java
public final class Fenwick {
    private final long[] bit;      // 1-indexed
    public Fenwick(int n) { bit = new long[n + 1]; }

    public void add(int i, long delta) {           // a[i] += delta (0-indexed input)
        for (i++; i < bit.length; i += i & -i) bit[i] += delta;
    }
    public long prefix(int i) {                    // sum of a[0..i]
        long s = 0;
        for (i++; i > 0; i -= i & -i) s += bit[i];
        return s;
    }
    public long range(int l, int r) { return prefix(r) - (l > 0 ? prefix(l - 1) : 0); }
}
```

**Classic use, counting inversions in O(n log n):** compress the values, scan from right to left, and for each element query how many smaller ones have been seen, then add the element.

## Segment tree (iterative, bottom-up, fast)

```java
public final class SegTree {
    private final int n; private final int[] t;
    public SegTree(int[] a) {
        n = a.length; t = new int[2 * n];
        System.arraycopy(a, 0, t, n, n);
        for (int i = n - 1; i > 0; i--) t[i] = Math.min(t[2 * i], t[2 * i + 1]);
    }
    public void update(int i, int v) {
        for (t[i += n] = v; i > 1; i >>= 1) t[i >> 1] = Math.min(t[i], t[i ^ 1]);
    }
    public int query(int l, int r) {               // min over [l, r)
        int res = Integer.MAX_VALUE;
        for (l += n, r += n; l < r; l >>= 1, r >>= 1) {
            if ((l & 1) == 1) res = Math.min(res, t[l++]);
            if ((r & 1) == 1) res = Math.min(res, t[--r]);
        }
        return res;
    }
}
```

## Segment tree with lazy propagation (range add, range sum)

```java
public final class LazySegTree {
    private final long[] sum, lazy; private final int n;
    public LazySegTree(int n) { this.n = n; sum = new long[4 * n]; lazy = new long[4 * n]; }

    private void apply(int node, int l, int r, long v) { sum[node] += v * (r - l + 1); lazy[node] += v; }
    private void push(int node, int l, int r) {
        if (lazy[node] != 0) {
            int m = (l + r) / 2;
            apply(2 * node, l, m, lazy[node]);
            apply(2 * node + 1, m + 1, r, lazy[node]);
            lazy[node] = 0;
        }
    }
    public void add(int ql, int qr, long v) { add(1, 0, n - 1, ql, qr, v); }
    private void add(int node, int l, int r, int ql, int qr, long v) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) { apply(node, l, r, v); return; }
        push(node, l, r);
        int m = (l + r) / 2;
        add(2 * node, l, m, ql, qr, v); add(2 * node + 1, m + 1, r, ql, qr, v);
        sum[node] = sum[2 * node] + sum[2 * node + 1];
    }
    public long query(int ql, int qr) { return query(1, 0, n - 1, ql, qr); }
    private long query(int node, int l, int r, int ql, int qr) {
        if (qr < l || r < ql) return 0;
        if (ql <= l && r <= qr) return sum[node];
        push(node, l, r);
        int m = (l + r) / 2;
        return query(2 * node, l, m, ql, qr) + query(2 * node + 1, m + 1, r, ql, qr);
    }
}
```

## Sparse table: O(1) range minimum

```java
int[][] sp; int[] lg;
void build(int[] a) {
    int n = a.length, K = 32 - Integer.numberOfLeadingZeros(n);
    sp = new int[K][n]; sp[0] = a.clone();
    for (int k = 1; k < K; k++)
        for (int i = 0; i + (1 << k) <= n; i++)
            sp[k][i] = Math.min(sp[k - 1][i], sp[k - 1][i + (1 << (k - 1))]);
}
int query(int l, int r) {                               // inclusive
    int k = 31 - Integer.numberOfLeadingZeros(r - l + 1);
    return Math.min(sp[k][l], sp[k][r - (1 << k) + 1]);  // two windows may overlap; fine for min
}
```

## Problem ladder

| # | Problem | Level | Structure | Companies |
|---|---|---|---|---|
| 303 | Range Sum Query – Immutable | <span class="e">Easy</span> | prefix sum | Meta |
| 307 | Range Sum Query – Mutable | <span class="m">Medium</span> | BIT / segment | Google, Amazon |
| 308 | Range Sum Query 2D – Mutable | <span class="h">Hard</span> | 2D BIT | Google |
| 315 | Count of Smaller Numbers After Self | <span class="h">Hard</span> | BIT / merge sort | Google, Amazon |
| 493 | Reverse Pairs | <span class="h">Hard</span> | BIT / merge sort | Google |
| 218 | The Skyline Problem | <span class="h">Hard</span> | heap / segment | Google, Microsoft |
| 699 | Falling Squares | <span class="h">Hard</span> | segment + compression | Uber |
| 732 | My Calendar III | <span class="h">Hard</span> | lazy segment / diff map | Google |
| 2407 | Longest Increasing Subsequence II | <span class="h">Hard</span> | max segment tree | Google |
