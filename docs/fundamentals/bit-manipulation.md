# :material-numeric: Bit Manipulation

## Core operators (Java)

| Op | Symbol | Example (`a=0b1100`, `b=0b1010`) |
|---|---|---|
| AND | `a & b` | `1000` |
| OR | `a \| b` | `1110` |
| XOR | `a ^ b` | `0110` |
| NOT | `~a` | flips all 32 bits |
| Left shift | `a << k` | multiply by 2ᵏ |
| Arithmetic right shift | `a >> k` | divide by 2ᵏ, keeps the sign |
| Logical right shift | `a >>> k` | fills with 0; use it for unsigned math |

**Two's complement**: `-x == ~x + 1`. `int` range is `[-2³¹, 2³¹ − 1]`.

## Tricks cheat sheet

| Goal | Code |
|---|---|
| Check the i-th bit | `(x >> i) & 1` |
| Set the i-th bit | `x \| (1 << i)` |
| Clear the i-th bit | `x & ~(1 << i)` |
| Toggle the i-th bit | `x ^ (1 << i)` |
| Lowest set bit | `x & -x` |
| Clear the lowest set bit | `x & (x - 1)` |
| Is a power of two | `x > 0 && (x & (x - 1)) == 0` |
| Count set bits | `Integer.bitCount(x)` (or Kernighan's loop) |
| Swap without temp | `a ^= b; b ^= a; a ^= b;` |
| Same sign | `(a ^ b) >= 0` |
| Iterate over all subsets of a mask | `for (int s = m; s > 0; s = (s - 1) & m)` |

## XOR properties

`x ^ x = 0`, `x ^ 0 = x`, and XOR is commutative and associative, so **pairs cancel out**.

```java
// Single Number (LC 136): every element appears twice except one
static int singleNumber(int[] nums) {
    int r = 0;
    for (int n : nums) r ^= n;
    return r;
}

// Missing Number (LC 268)
static int missingNumber(int[] nums) {
    int r = nums.length;
    for (int i = 0; i < nums.length; i++) r ^= i ^ nums[i];
    return r;
}

// Brian Kernighan: O(number of set bits)
static int popcount(int x) {
    int c = 0;
    while (x != 0) { x &= x - 1; c++; }
    return c;
}

// Generate all subsets with a bitmask: O(n · 2ⁿ)
static List<List<Integer>> subsets(int[] a) {
    var res = new ArrayList<List<Integer>>();
    for (int mask = 0; mask < (1 << a.length); mask++) {
        var cur = new ArrayList<Integer>();
        for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) cur.add(a[i]);
        res.add(cur);
    }
    return res;
}

// Counting Bits (LC 338): dp[i] = dp[i >> 1] + (i & 1)
static int[] countBits(int n) {
    int[] dp = new int[n + 1];
    for (int i = 1; i <= n; i++) dp[i] = dp[i >> 1] + (i & 1);
    return dp;
}
```

## Problem ladder

| # | Problem | Level | Companies |
|---|---|---|---|
| 136 | Single Number | <span class="e">Easy</span> | Amazon, Google |
| 191 | Number of 1 Bits | <span class="e">Easy</span> | Apple, Microsoft |
| 338 | Counting Bits | <span class="e">Easy</span> | Amazon |
| 268 | Missing Number | <span class="e">Easy</span> | Microsoft, Amazon |
| 190 | Reverse Bits | <span class="e">Easy</span> | Apple |
| 371 | Sum of Two Integers (no `+`) | <span class="m">Medium</span> | Meta |
| 137 | Single Number II | <span class="m">Medium</span> | Google |
| 260 | Single Number III | <span class="m">Medium</span> | Amazon |
| 201 | Bitwise AND of Numbers Range | <span class="m">Medium</span> | Microsoft |
| 421 | Maximum XOR of Two Numbers | <span class="m">Medium</span> | Google (trie) |
| 1349 | Maximum Students Taking Exam | <span class="h">Hard</span> | bitmask DP |
