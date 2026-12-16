/* Dynamic programming, backtracking, string matching and greedy animations. */
(function () {
  const AV = window.AlgoViz, U = AV.util;
  const key = (r, c) => r + "," + c;
  const clone2 = (g) => g.map((r) => r.slice());
  const parseInts = (s, lo, hi, what) => { const a = U.parseNums(s); if (a.some((x) => !Number.isInteger(x) || x < lo || x > hi)) throw new Error(`${what}: integers from ${lo} to ${hi}`); return a; };

  /* ======================= DYNAMIC PROGRAMMING ======================= */
  AV.register("fib", {
    title: "Fibonacci: recursion vs DP table", renderer: "cells", input: "array", complexity: "O(n) time · O(1) space (rolling)",
    legend: [["cmp", "Read"], ["active", "Computed"]], placeholder: "n (2–20)",
    sample: () => 10, random: () => U.randInt(6, 18), format: String,
    parse(s) { const n = Number(s); if (!(Number.isInteger(n) && n >= 2 && n <= 20)) throw new Error("n must be 2–20"); return n; },
    frames(n) {
      const dp = new Array(n + 1).fill(null), fr = []; dp[0] = 0; dp[1] = 1;
      const push = (cls, msg) => fr.push({ rows: [{ label: "dp[i]", arr: dp.slice(), cls, ptr: Object.fromEntries(dp.map((_, i) => [i, i])) }], msg });
      push({ 0: "active", 1: "active" }, `Naive recursion recomputes fib(${n - 2}) and others again and again: O(2ⁿ). Instead fill a table <b>bottom-up</b>: dp[0] = 0, dp[1] = 1.`);
      for (let i = 2; i <= n; i++) { dp[i] = dp[i - 1] + dp[i - 2]; push({ [i - 1]: "cmp", [i - 2]: "cmp", [i]: "active" }, `dp[${i}] = dp[${i - 1}] + dp[${i - 2}] = ${dp[i - 1]} + ${dp[i - 2]} = <b>${dp[i]}</b>.`); }
      push({ [n]: "found" }, `✅ fib(${n}) = <b>${dp[n]}</b>. Only the last two values are ever read, so two variables are enough (O(1) space).`);
      return fr;
    },
  });

  AV.register("coinchange", {
    title: "Coin change (min coins)", renderer: "cells", input: "array", complexity: "O(amount × coins) time · O(amount) space",
    legend: [["cmp", "dp[a − coin]"], ["active", "Updated"], ["found"]], placeholder: "coins | amount",
    sample: () => ({ coins: [1, 3, 4], amt: 6 }), random: () => ({ coins: [1, U.randInt(2, 4), U.randInt(5, 7)], amt: U.randInt(8, 15) }),
    format: (x) => `${x.coins.join(", ")} | ${x.amt}`,
    parse(s) { const [c, a] = s.split("|"); const coins = parseInts(c, 1, 50, "Coins"); const amt = Number(a); if (!(Number.isInteger(amt) && amt >= 1 && amt <= 20)) throw new Error("Amount must be 1–20"); return { coins, amt }; },
    frames({ coins, amt }) {
      const INF = "∞", dp = new Array(amt + 1).fill(INF), fr = []; dp[0] = 0;
      const push = (cls, msg) => fr.push({ rows: [{ label: "dp[amount]", arr: dp.slice(), cls, ptr: Object.fromEntries(dp.map((_, i) => [i, i])) }], panels: [{ label: "coins", items: coins }], msg });
      push({ 0: "active" }, `dp[a] = fewest coins that make amount a. dp[0] = 0. Greedy fails here (coins ${coins.join(",")}), DP doesn't.`);
      for (let a = 1; a <= amt; a++) for (const c of coins) {
        if (c > a || dp[a - c] === INF) continue;
        const cand = dp[a - c] + 1;
        if (dp[a] === INF || cand < dp[a]) { const old = dp[a]; dp[a] = cand; push({ [a - c]: "cmp", [a]: "active" }, `Amount ${a}, use coin ${c}: dp[${a - c}] + 1 = ${cand} &lt; ${old} → dp[${a}] = <b>${cand}</b>.`); }
      }
      push({ [amt]: "found" }, dp[amt] === INF ? `❌ Amount ${amt} cannot be made.` : `✅ Minimum coins for ${amt} = <b>${dp[amt]}</b>.`);
      return fr;
    },
  });

  AV.register("knapsack", {
    title: "0/1 knapsack (table)", renderer: "cells", input: "array", complexity: "O(n × W) time · O(W) space possible",
    legend: [["cmp", "Skip item"], ["pivot", "Take item"], ["active", "Cell computed"], ["found", "Chosen items"]],
    placeholder: "weights | values | capacity",
    sample: () => ({ w: [1, 3, 4, 5], v: [1, 4, 5, 7], W: 7 }),
    random: () => { const n = 4; return { w: U.randArray(n, 1, 5), v: U.randArray(n, 1, 9), W: U.randInt(5, 9) }; },
    format: (x) => `${x.w.join(", ")} | ${x.v.join(", ")} | ${x.W}`,
    parse(s) { const [a, b, c] = s.split("|"); const w = parseInts(a, 1, 10, "Weights"), v = parseInts(b, 0, 99, "Values"), W = Number(c); if (w.length !== v.length || w.length > 6) throw new Error("Need the same number of weights and values (max 6)"); if (!(Number.isInteger(W) && W >= 1 && W <= 12)) throw new Error("Capacity must be 1–12"); return { w, v, W }; },
    frames({ w, v, W }) {
      const n = w.length, dp = Array.from({ length: n + 1 }, () => new Array(W + 1).fill(0)), fr = [];
      const rowLabels = ["∅", ...w.map((wi, i) => `#${i + 1} (w${wi},v${v[i]})`)];
      const push = (cls, msg) => fr.push({ grid: clone2(dp), rowLabels, colLabels: U.range(0, W + 1), cls, msg });
      push({}, "dp[i][c] = best value using the first i items with capacity c. Each item: <b>skip</b> it (cell above) or <b>take</b> it (above-left by its weight, + value).");
      for (let i = 1; i <= n; i++) for (let c = 0; c <= W; c++) {
        const skip = dp[i - 1][c];
        if (w[i - 1] > c) { dp[i][c] = skip; push({ [key(i - 1, c)]: "cmp", [key(i, c)]: "active" }, `Item ${i} (w=${w[i - 1]}) doesn't fit in capacity ${c} → copy ${skip}.`); continue; }
        const take = dp[i - 1][c - w[i - 1]] + v[i - 1];
        dp[i][c] = Math.max(skip, take);
        push({ [key(i - 1, c)]: "cmp", [key(i - 1, c - w[i - 1])]: "pivot", [key(i, c)]: "active" }, `cap ${c}: skip = ${skip}, take = dp[${i - 1}][${c - w[i - 1]}] + ${v[i - 1]} = ${take} → <b>${dp[i][c]}</b>.`);
      }
      const cls = {}, chosen = []; let c = W;
      for (let i = n; i > 0; i--) if (dp[i][c] !== dp[i - 1][c]) { cls[key(i, c)] = "found"; chosen.push(i); c -= w[i - 1]; }
      push(cls, `✅ Best value = <b>${dp[n][W]}</b>. Walking back up the table, take items ${chosen.reverse().map((i) => "#" + i).join(", ")}.`);
      return fr;
    },
  });

  function twoString(id, title, complexity, legend, sample, init, step, finish) {
    AV.register(id, {
      title, renderer: "cells", input: "text", complexity, legend, placeholder: "first | second",
      sample: () => sample, random: () => { const g = (n) => Array.from({ length: n }, () => "ABCD"[U.randInt(0, 3)]).join(""); return { a: g(U.randInt(4, 7)), b: g(U.randInt(4, 7)) }; },
      format: (x) => `${x.a} | ${x.b}`,
      parse(s) { const [a, b] = s.split("|").map((t) => (t || "").trim()); if (!a || !b || a.length > 10 || b.length > 10) throw new Error("Two strings of 1–10 characters, separated by |"); return { a, b }; },
      frames({ a, b }) {
        const m = a.length, n = b.length, dp = Array.from({ length: m + 1 }, () => new Array(n + 1).fill(null)), fr = [];
        const push = (cls, msg) => fr.push({ grid: clone2(dp), rowLabels: ["∅", ...a], colLabels: ["∅", ...b], cls, msg });
        init(dp, m, n, push);
        for (let i = 1; i <= m; i++) for (let j = 1; j <= n; j++) step(dp, a, b, i, j, push);
        finish(dp, a, b, m, n, push);
        return fr;
      },
    });
  }

  twoString("lcs", "Longest common subsequence", "O(m·n) time · O(min(m,n)) space possible",
    [["found", "Match (diagonal + 1)"], ["cmp", "Neighbours read"], ["active", "Computed"]],
    { a: "ABCBDAB", b: "BDCABA" },
    (dp, m, n, push) => { for (let i = 0; i <= m; i++) dp[i][0] = 0; for (let j = 0; j <= n; j++) dp[0][j] = 0; push({}, "dp[i][j] = LCS length of the first i chars of A and first j chars of B. Empty prefix → 0."); },
    (dp, a, b, i, j, push) => {
      if (a[i - 1] === b[j - 1]) { dp[i][j] = dp[i - 1][j - 1] + 1; push({ [key(i - 1, j - 1)]: "cmp", [key(i, j)]: "found" }, `'${a[i - 1]}' = '${b[j - 1]}' → diagonal + 1 = <b>${dp[i][j]}</b>.`); }
      else { dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]); push({ [key(i - 1, j)]: "cmp", [key(i, j - 1)]: "cmp", [key(i, j)]: "active" }, `'${a[i - 1]}' ≠ '${b[j - 1]}' → max(up ${dp[i - 1][j]}, left ${dp[i][j - 1]}) = ${dp[i][j]}.`); }
    },
    (dp, a, b, m, n, push) => {
      const cls = {}, out = []; let i = m, j = n;
      while (i > 0 && j > 0) { if (a[i - 1] === b[j - 1]) { cls[key(i, j)] = "found"; out.push(a[i - 1]); i--; j--; } else if (dp[i - 1][j] >= dp[i][j - 1]) i--; else j--; }
      push(cls, `✅ LCS length = <b>${dp[m][n]}</b>, e.g. "<b>${out.reverse().join("")}</b>" (traced back from the bottom-right corner).`);
    });

  twoString("editdistance", "Edit distance (Levenshtein)", "O(m·n) time · O(min(m,n)) space possible",
    [["found", "Chars equal (free)"], ["cmp", "Neighbours read"], ["active", "Computed"]],
    { a: "HORSE", b: "ROS" },
    (dp, m, n, push) => { for (let i = 0; i <= m; i++) dp[i][0] = i; for (let j = 0; j <= n; j++) dp[0][j] = j; push({}, "dp[i][j] = edits to turn A[0..i) into B[0..j). First row/column = insert/delete everything."); },
    (dp, a, b, i, j, push) => {
      if (a[i - 1] === b[j - 1]) { dp[i][j] = dp[i - 1][j - 1]; push({ [key(i - 1, j - 1)]: "cmp", [key(i, j)]: "found" }, `'${a[i - 1]}' = '${b[j - 1]}' → no edit, copy the diagonal: ${dp[i][j]}.`); }
      else { dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], dp[i - 1][j], dp[i][j - 1]); push({ [key(i - 1, j - 1)]: "cmp", [key(i - 1, j)]: "cmp", [key(i, j - 1)]: "cmp", [key(i, j)]: "active" }, `'${a[i - 1]}' ≠ '${b[j - 1]}' → 1 + min(replace ${dp[i - 1][j - 1]}, delete ${dp[i - 1][j]}, insert ${dp[i][j - 1]}) = <b>${dp[i][j]}</b>.`); }
    },
    (dp, a, b, m, n, push) => push({ [key(m, n)]: "found" }, `✅ "${a}" → "${b}" needs <b>${dp[m][n]}</b> edit(s).`));

  AV.register("lis", {
    title: "Longest increasing subsequence (O(n²) DP)", renderer: "cells", input: "array", complexity: "O(n²) here · O(n log n) with patience sorting",
    legend: [["active", "i"], ["cmp", "j &lt; i"], ["found", "LIS"]], placeholder: "numbers",
    sample: () => [10, 9, 2, 5, 3, 7, 101, 18], random: () => U.randArray(9, 1, 50), format: (a) => a.join(", "),
    frames(a) {
      const n = a.length, dp = new Array(n).fill(1), prev = new Array(n).fill(-1), fr = [];
      const push = (cls, msg) => fr.push({ rows: [{ label: "nums", arr: a, cls }, { label: "dp (LIS ending here)", arr: dp.slice(), cls }], msg });
      push({}, "dp[i] = length of the longest increasing subsequence that <b>ends at</b> i. Start at 1 (the element alone).");
      for (let i = 1; i < n; i++) for (let j = 0; j < i; j++) {
        if (a[j] < a[i] && dp[j] + 1 > dp[i]) { dp[i] = dp[j] + 1; prev[i] = j; push({ [i]: "active", [j]: "cmp" }, `${a[j]} &lt; ${a[i]} → extend the LIS ending at ${a[j]}: dp[${i}] = <b>${dp[i]}</b>.`); }
        else push({ [i]: "active", [j]: "cmp" }, `${a[j]} ${a[j] < a[i] ? "&lt;" : "≥"} ${a[i]} → ${a[j] < a[i] ? "no improvement" : "can't extend"}.`);
      }
      let best = 0; dp.forEach((v, i) => { if (v > dp[best]) best = i; });
      const cls = {}, seq = []; for (let t = best; t >= 0; t = prev[t]) { cls[t] = "found"; seq.push(a[t]); }
      push(cls, `✅ LIS length = <b>${dp[best]}</b>: ${seq.reverse().join(" → ")}.`);
      return fr;
    },
  });

  AV.register("uniquepaths", {
    title: "Unique paths in a grid (with obstacles)", renderer: "cells", input: "none", complexity: "O(m·n) time · O(n) space",
    legend: [["cmp", "Up / left"], ["active", "Computed"], ["bad", "Obstacle"]],
    sample: () => null,
    frames() {
      const R = 4, C = 6, obs = new Set(["1,1", "2,3"]), dp = Array.from({ length: R }, () => new Array(C).fill(null)), fr = [];
      const base = () => { const c = {}; obs.forEach((o) => { c[o] = "bad"; }); return c; };
      const push = (cls, msg) => fr.push({ grid: dp.map((r, i) => r.map((v, j) => (obs.has(key(i, j)) ? "✖" : v))), cls: { ...base(), ...cls }, msg });
      push({}, "Move only right or down. Paths into a cell = paths from above + paths from the left. Obstacles hold 0.");
      for (let i = 0; i < R; i++) for (let j = 0; j < C; j++) {
        if (obs.has(key(i, j))) { dp[i][j] = 0; continue; }
        if (i === 0 && j === 0) { dp[i][j] = 1; push({ [key(i, j)]: "active" }, "Start cell: 1 way."); continue; }
        const up = i > 0 ? dp[i - 1][j] : 0, left = j > 0 ? dp[i][j - 1] : 0; dp[i][j] = up + left;
        push({ ...(i > 0 ? { [key(i - 1, j)]: "cmp" } : {}), ...(j > 0 ? { [key(i, j - 1)]: "cmp" } : {}), [key(i, j)]: "active" }, `(${i},${j}) = up ${up} + left ${left} = <b>${dp[i][j]}</b>.`);
      }
      push({ [key(R - 1, C - 1)]: "found" }, `✅ ${dp[R - 1][C - 1]} distinct paths from the top-left to the bottom-right.`);
      return fr;
    },
  });

  /* ======================= BACKTRACKING ======================= */
  AV.register("nqueens", {
    title: "N-Queens", renderer: "cells", input: "array", complexity: "O(n!) time · O(n) space",
    legend: [["active", "Trying"], ["bad", "Attacked"], ["found", "Placed queen"]], placeholder: "n (4–6)",
    sample: () => 5, random: () => U.randInt(4, 6), format: String,
    parse(s) { const n = Number(s); if (!(Number.isInteger(n) && n >= 4 && n <= 6)) throw new Error("n must be 4, 5 or 6"); return n; },
    frames(n) {
      const q = [], fr = []; let solved = false;
      const board = (cls) => { const g = Array.from({ length: n }, () => new Array(n).fill("")); const c = {}; for (let r = 0; r < n; r++) for (let k = 0; k < n; k++) if ((r + k) % 2) c[key(r, k)] = "dark"; q.forEach((col, r) => { g[r][col] = "♛"; c[key(r, col)] = "found queen"; }); return { grid: g, cls: Object.assign(c, cls) }; };
      const push = (cls, msg) => fr.push(Object.assign(board(cls), { msg }));
      push({}, `Place one queen per row. For each column, check whether any earlier queen attacks it (same column or diagonal). If no column works, <b>backtrack</b>.`);
      const safe = (r, c) => q.every((qc, qr) => qc !== c && Math.abs(qc - c) !== r - qr);
      (function place(r) {
        if (r === n) { solved = true; push({}, `✅ All ${n} queens placed: columns [${q.join(", ")}].`); return; }
        for (let c = 0; c < n && !solved; c++) {
          if (!safe(r, c)) { push({ [key(r, c)]: "bad" }, `Row ${r}, col ${c} is attacked → try the next column.`); continue; }
          q.push(c); push({ [key(r, c)]: "active" }, `Row ${r}, col ${c} is safe → place a queen and move to row ${r + 1}.`);
          place(r + 1);
          if (!solved) { q.pop(); push({ [key(r, c)]: "bad" }, `Dead end below → remove the queen from row ${r}, col ${c} (backtrack).`); }
        }
      })(0);
      return fr;
    },
  });

  function treeOfChoices(id, title, complexity, desc, gen) {
    AV.register(id, {
      title, renderer: "cells", input: "array", complexity, placeholder: "distinct numbers (max 4)",
      legend: [["active", "Chosen"], ["dim", "Not available"]],
      sample: () => [1, 2, 3], random: () => [...new Set(U.randArray(3, 1, 9))], format: (a) => a.join(", "),
      parse(s) { const a = U.parseNums(s); if (a.length > 4) throw new Error("Use at most 4 numbers"); return a; },
      frames(a) {
        const fr = [], results = [];
        const push = (path, cls, msg) => fr.push({ rows: [{ label: "nums", arr: a, cls }, { label: "path", arr: path.slice() }], panels: [{ label: `results (${results.length})`, items: results.map((r) => `[${r.join(",")}]`) }], msg });
        push([], {}, desc);
        gen(a, results, push);
        push([], {}, `✅ ${results.length} results generated.`);
        return fr;
      },
    });
  }
  treeOfChoices("subsets", "Subsets (power set)", "O(n·2ⁿ) time · O(n) space", "Every node of the decision tree is a subset. From index <b>start</b>, choose each later element, recurse, then <b>un-choose</b> it.",
    (a, results, push) => {
      const path = [], chosen = new Set();
      (function dfs(start) {
        results.push(path.slice()); push(path, Object.fromEntries([...chosen].map((i) => [i, "active"])), `Record subset [${path.join(", ")}].`);
        for (let i = start; i < a.length; i++) {
          path.push(a[i]); chosen.add(i);
          push(path, Object.fromEntries([...chosen].map((k) => [k, "active"])), `Choose ${a[i]} → path [${path.join(", ")}].`);
          dfs(i + 1);
          path.pop(); chosen.delete(i);
          push(path, Object.fromEntries([...chosen].map((k) => [k, "active"])), `Un-choose ${a[i]} (backtrack).`);
        }
      })(0);
    });
  treeOfChoices("permutations", "Permutations", "O(n·n!) time · O(n) space", "Build each permutation position by position, using a <b>used[]</b> flag so every element appears once.",
    (a, results, push) => {
      const path = [], used = new Array(a.length).fill(false);
      const cls = () => Object.fromEntries(used.map((u, i) => [i, u ? "dim" : ""]));
      (function dfs() {
        if (path.length === a.length) { results.push(path.slice()); push(path, cls(), `Full length → record [${path.join(", ")}].`); return; }
        for (let i = 0; i < a.length; i++) {
          if (used[i]) continue;
          used[i] = true; path.push(a[i]); push(path, cls(), `Use ${a[i]} → [${path.join(", ")}].`);
          dfs();
          used[i] = false; path.pop(); push(path, cls(), `Release ${a[i]} (backtrack).`);
        }
      })();
    });

  AV.register("combinationsum", {
    title: "Combination sum (reuse allowed)", renderer: "cells", input: "array", complexity: "O(2^(target/min)) time",
    legend: [["active", "Candidate tried"], ["found", "Hit target"], ["bad", "Overshoot → prune"]], placeholder: "candidates | target",
    sample: () => ({ c: [2, 3, 5], t: 8 }), random: () => ({ c: [2, 3, U.randInt(4, 6)], t: U.randInt(6, 9) }),
    format: (x) => `${x.c.join(", ")} | ${x.t}`,
    parse(s) { const [a, b] = s.split("|"); const c = [...new Set(parseInts(a, 1, 20, "Candidates"))].sort((p, q) => p - q); const t = Number(b); if (c.length > 4 || !(t >= 1 && t <= 12)) throw new Error("Up to 4 candidates and a target of 1–12"); return { c, t }; },
    frames({ c, t }) {
      const fr = [], results = [], path = [];
      const push = (cls, msg) => fr.push({ rows: [{ label: "candidates", arr: c, cls }, { label: "path", arr: path.slice() }], panels: [{ label: "remaining", items: [t - path.reduce((s, x) => s + x, 0)] }, { label: "results", items: results.map((r) => `[${r.join(",")}]`) }], msg });
      push({}, `Candidates are sorted, so once one overshoots the remaining amount, all larger ones do too → <b>break</b>. Recurse with the same index to allow reuse.`);
      (function dfs(start, rem) {
        if (rem === 0) { results.push(path.slice()); push({}, `Remaining 0 → record [${path.join(", ")}].`); return; }
        for (let i = start; i < c.length; i++) {
          if (c[i] > rem) { push({ [i]: "bad" }, `${c[i]} &gt; remaining ${rem} → prune this and every larger candidate.`); break; }
          path.push(c[i]); push({ [i]: "active" }, `Take ${c[i]} → remaining ${rem - c[i]}.`);
          dfs(i, rem - c[i]);
          path.pop();
        }
      })(0, t);
      push({}, `✅ ${results.length} combination(s) sum to ${t}.`);
      return fr;
    },
  });

  AV.register("wordsearch", {
    title: "Word search in a grid", renderer: "cells", input: "text", complexity: "O(m·n·4^L) time · O(L) space",
    legend: [["active", "Current path"], ["bad", "Mismatch"], ["found", "Word found"]], placeholder: "word to find",
    sample: () => "ABCCED", random: () => ["SEE", "ABCB", "ADEE", "FCS", "ABFDE"][U.randInt(0, 4)], format: (s) => s,
    parse(s) { s = s.trim().toUpperCase(); if (!/^[A-Z]{1,8}$/.test(s)) throw new Error("1–8 letters"); return s; },
    frames(word) {
      const b = [["A", "B", "C", "E"], ["S", "F", "C", "S"], ["A", "D", "E", "E"]], fr = [], path = [];
      const push = (extra, msg) => { const cls = {}; path.forEach(([r, c]) => { cls[key(r, c)] = "active"; }); fr.push({ grid: b, cls: Object.assign(cls, extra), rows: [{ label: "word", arr: word.split(""), cls: Object.fromEntries(path.map((_, i) => [i, "active"])) }], msg }); };
      push({}, `Start a DFS from every cell matching '${word[0]}'. Mark cells on the current path as used; unmark them when backtracking.`);
      let found = false;
      const dfs = (r, c, i) => {
        if (found) return;
        if (r < 0 || c < 0 || r >= 3 || c >= 4 || path.some(([pr, pc]) => pr === r && pc === c)) return;
        if (b[r][c] !== word[i]) { push({ [key(r, c)]: "bad" }, `(${r},${c}) = '${b[r][c]}' ≠ '${word[i]}' → dead end.`); return; }
        path.push([r, c]); push({}, `(${r},${c}) = '${word[i]}' ✓ (${i + 1}/${word.length}).`);
        if (i === word.length - 1) { found = true; const cls = {}; path.forEach(([pr, pc]) => { cls[key(pr, pc)] = "found"; }); push(cls, `✅ Found "${word}".`); return; }
        dfs(r - 1, c, i + 1); dfs(r + 1, c, i + 1); dfs(r, c - 1, i + 1); dfs(r, c + 1, i + 1);
        if (!found) { path.pop(); push({ [key(r, c)]: "dim" }, `Backtrack from (${r},${c}).`); }
      };
      for (let r = 0; r < 3 && !found; r++) for (let c = 0; c < 4 && !found; c++) if (b[r][c] === word[0]) dfs(r, c, 0);
      if (!found) push({}, `❌ "${word}" is not in the grid.`);
      return fr;
    },
  });

  AV.register("sudoku", {
    title: "Sudoku solver (4×4)", renderer: "cells", input: "none", complexity: "O(9^empty) worst · fast with pruning",
    legend: [["active", "Trying"], ["bad", "Conflict"], ["done", "Given"]],
    sample: () => null,
    frames() {
      const g = [[1, 0, 0, 0], [0, 0, 3, 0], [0, 4, 0, 0], [0, 0, 0, 2]], given = {}, fr = [];
      g.forEach((r, i) => r.forEach((v, j) => { if (v) given[key(i, j)] = "done"; }));
      const push = (cls, msg) => fr.push({ grid: g.map((r) => r.map((v) => v || "")), cls: { ...given, ...cls }, msg });
      const ok = (r, c, v) => { for (let k = 0; k < 4; k++) if (g[r][k] === v || g[k][c] === v) return false; const br = r - (r % 2), bc = c - (c % 2); for (let i = br; i < br + 2; i++) for (let j = bc; j < bc + 2; j++) if (g[i][j] === v) return false; return true; };
      push({}, "Fill the empty cells with 1–4 so every row, column and 2×2 box has each digit once. Try a digit, recurse, and undo it if a later cell gets stuck.");
      (function solve() {
        for (let r = 0; r < 4; r++) for (let c = 0; c < 4; c++) {
          if (g[r][c]) continue;
          for (let v = 1; v <= 4; v++) {
            if (!ok(r, c, v)) { push({ [key(r, c)]: "bad" }, `(${r},${c}) = ${v}? Conflicts with its row, column or box.`); continue; }
            g[r][c] = v; push({ [key(r, c)]: "active" }, `(${r},${c}) = <b>${v}</b> fits → go to the next empty cell.`);
            if (solve()) return true;
            g[r][c] = 0; push({ [key(r, c)]: "bad" }, `Later cells got stuck → undo (${r},${c}).`);
          }
          return false;
        }
        push({}, "✅ Solved.");
        return true;
      })();
      return fr;
    },
  });

  /* ======================= STRING MATCHING ======================= */
  const tp = {
    renderer: "cells", input: "text", placeholder: "text | pattern",
    format: (x) => `${x.text} | ${x.pat}`,
    parse(s) { const [t, p] = s.split("|").map((x) => (x || "").trim()); if (!t || !p || t.length > 24 || p.length > t.length) throw new Error("text (≤ 24 chars) | pattern (no longer than text)"); return { text: t, pat: p }; },
    random() { const t = Array.from({ length: 16 }, () => "AB"[U.randInt(0, 1)]).join(""); const i = U.randInt(0, 12); return { text: t, pat: t.slice(i, i + U.randInt(3, 4)) }; },
  };
  const align = (text, pat, shift, tcls, pcls, extraRows = []) => [
    { label: "text", arr: text.split(""), cls: tcls, ptr: Object.fromEntries(text.split("").map((_, i) => [i, i])) },
    { label: "pattern", arr: Array(shift).fill(null).concat(pat.split("")), cls: Object.fromEntries(Object.entries(pcls).map(([k, v]) => [Number(k) + shift, v])) },
    ...extraRows];

  AV.register("naivematch", Object.assign({}, tp, {
    title: "Naive pattern matching", complexity: "O(n·m) time · O(1) space",
    legend: [["found", "Match"], ["bad", "Mismatch"]],
    sample: () => ({ text: "AABAACAADAABAABA", pat: "AABA" }),
    frames({ text, pat }) {
      const fr = [], hits = [], n = text.length, m = pat.length;
      fr.push({ rows: align(text, pat, 0, {}, {}), msg: "Slide the pattern one position at a time and compare character by character." });
      for (let s = 0; s + m <= n; s++) {
        let j = 0; const tc = {}, pc = {};
        while (j < m && text[s + j] === pat[j]) { tc[s + j] = "found"; pc[j] = "found"; j++; }
        if (j < m) { tc[s + j] = "bad"; pc[j] = "bad"; }
        if (j === m) hits.push(s);
        fr.push({ rows: align(text, pat, s, tc, pc), msg: j === m ? `Shift ${s}: ✅ full match.` : `Shift ${s}: mismatch at pattern index ${j} → shift by 1 and start over.`, panels: [{ label: "matches at", items: hits.slice() }] });
      }
      fr.push({ rows: align(text, pat, 0, Object.fromEntries(hits.flatMap((h) => U.range(h, h + m).map((i) => [i, "found"]))), {}), msg: `Done: ${hits.length} match(es). Re-checking characters makes this O(n·m) in the worst case.`, panels: [{ label: "matches at", items: hits }] });
      return fr;
    },
  }));

  AV.register("kmp", Object.assign({}, tp, {
    title: "KMP (Knuth-Morris-Pratt)", complexity: "O(n + m) time · O(m) space",
    legend: [["found", "Match"], ["bad", "Mismatch"], ["pivot", "lps used"]],
    sample: () => ({ text: "ABABDABACDABABCABAB", pat: "ABABCABAB" }),
    frames({ text, pat }) {
      const fr = [], m = pat.length, n = text.length, lps = new Array(m).fill(0);
      const lpsRow = (cls = {}) => ({ label: "lps", arr: lps.slice(), cls });
      fr.push({ rows: [{ label: "pattern", arr: pat.split("") }, lpsRow()], msg: "Step 1: lps[i] = length of the longest proper prefix of pattern[0..i] that is also a suffix. It says how far we can <b>fall back</b> without re-reading text." });
      for (let i = 1, len = 0; i < m;) {
        if (pat[i] === pat[len]) { lps[i++] = ++len; fr.push({ rows: [{ label: "pattern", arr: pat.split(""), cls: { [i - 1]: "found", [len - 1]: "pivot" } }, lpsRow({ [i - 1]: "found" })], msg: `pattern[${i - 1}] = pattern[${len - 1}] → lps[${i - 1}] = ${len}.` }); }
        else if (len > 0) { fr.push({ rows: [{ label: "pattern", arr: pat.split(""), cls: { [i]: "bad", [len]: "bad" } }, lpsRow({ [len - 1]: "pivot" })], msg: `Mismatch → fall back: len = lps[${len - 1}] = ${lps[len - 1]}.` }); len = lps[len - 1]; }
        else { lps[i++] = 0; fr.push({ rows: [{ label: "pattern", arr: pat.split(""), cls: { [i - 1]: "bad" } }, lpsRow()], msg: `No prefix fits → lps[${i - 1}] = 0.` }); }
      }
      const hits = [];
      fr.push({ rows: align(text, pat, 0, {}, {}, [lpsRow()]), msg: "Step 2: scan the text once. The text pointer <b>never moves backwards</b>." });
      for (let i = 0, j = 0; i < n;) {
        const shift = i - j, tc = {}, pc = {};
        for (let t = 0; t < j; t++) { tc[shift + t] = "found"; pc[t] = "found"; }
        if (text[i] === pat[j]) {
          tc[i] = "found"; pc[j] = "found"; i++; j++;
          if (j === m) { hits.push(i - j); fr.push({ rows: align(text, pat, shift, tc, pc, [lpsRow({ [j - 1]: "pivot" })]), msg: `✅ Match at ${i - j}. Continue with j = lps[${j - 1}] = ${lps[j - 1]}.`, panels: [{ label: "matches at", items: hits.slice() }] }); j = lps[j - 1]; }
          else fr.push({ rows: align(text, pat, shift, tc, pc, [lpsRow()]), msg: `text[${i - 1}] = pattern[${j - 1}] → advance both.` });
        } else if (j > 0) {
          tc[i] = "bad"; pc[j] = "bad";
          fr.push({ rows: align(text, pat, shift, tc, pc, [lpsRow({ [j - 1]: "pivot" })]), msg: `Mismatch at text[${i}]. Don't move i; slide the pattern so j = lps[${j - 1}] = ${lps[j - 1]}.` });
          j = lps[j - 1];
        } else { tc[i] = "bad"; pc[0] = "bad"; fr.push({ rows: align(text, pat, shift, tc, pc, [lpsRow()]), msg: `Mismatch at the first pattern char → advance i.` }); i++; }
      }
      fr.push({ rows: align(text, pat, 0, {}, {}, [lpsRow()]), msg: `Done: matches at [${hits.join(", ")}] in O(n + m).`, panels: [{ label: "matches at", items: hits }] });
      return fr;
    },
  }));

  AV.register("zfunc", Object.assign({}, tp, {
    title: "Z-algorithm", complexity: "O(n + m) time · O(n + m) space",
    legend: [["window", "Z-box [l, r)"], ["active", "Computing"], ["found", "Match"]],
    sample: () => ({ text: "BAABAABAAB", pat: "AAB" }),
    frames({ text, pat }) {
      const s = pat + "$" + text, n = s.length, z = new Array(n).fill(0), fr = [];
      const push = (cls, msg) => fr.push({ rows: [{ label: "p$text", arr: s.split(""), cls, ptr: Object.fromEntries(s.split("").map((_, i) => [i, i])) }, { label: "Z", arr: z.slice(), cls }], msg });
      push({}, `Build Z for <b>pattern + '$' + text</b>. z[i] = length of the longest substring starting at i that matches a prefix. z[i] = ${pat.length} means a match.`);
      for (let i = 1, l = 0, r = 0; i < n; i++) {
        if (i < r) z[i] = Math.min(r - i, z[i - l]);
        while (i + z[i] < n && s[z[i]] === s[i + z[i]]) z[i]++;
        const cls = {}; for (let t = l; t < r; t++) cls[t] = "window";
        cls[i] = z[i] === pat.length ? "found" : "active";
        push(cls, `z[${i}] = ${z[i]}${i < r ? " (reused from inside the Z-box, then extended)" : ""}${z[i] === pat.length ? ` → match at text index ${i - pat.length - 1}` : ""}.`);
        if (i + z[i] > r) { l = i; r = i + z[i]; }
      }
      const hits = []; z.forEach((v, i) => { if (v === pat.length) hits.push(i - pat.length - 1); });
      push({}, `Done: matches at [${hits.join(", ")}].`);
      return fr;
    },
  }));

  AV.register("rabinkarp", Object.assign({}, tp, {
    title: "Rabin-Karp (rolling hash)", complexity: "O(n + m) avg · O(n·m) worst",
    legend: [["window"], ["found", "Hash equal + verified"], ["bad", "Hash differs"]],
    sample: () => ({ text: "GEEKSFORGEEKS", pat: "GEEK" }),
    frames({ text, pat }) {
      const B = 31, M = 101, m = pat.length, n = text.length, fr = [], hits = [];
      const code = (ch) => ch.charCodeAt(0) % 32;
      let hp = 0, ht = 0, pw = 1;
      for (let i = 0; i < m; i++) { hp = (hp * B + code(pat[i])) % M; ht = (ht * B + code(text[i])) % M; if (i) pw = (pw * B) % M; }
      const push = (s, cls, msg) => fr.push({ rows: align(text, pat, s, cls, {}), panels: [{ label: "hash(pattern)", items: [hp] }, { label: "hash(window)", items: [ht] }, { label: "matches", items: hits.slice() }], msg });
      push(0, {}, `Compare a <b>hash</b> of the window with the pattern's hash (base ${B}, mod ${M}). Only when the hashes match do we compare characters.`);
      for (let s = 0; s + m <= n; s++) {
        const cls = {}; for (let t = s; t < s + m; t++) cls[t] = "window";
        if (ht === hp) {
          const real = text.substr(s, m) === pat;
          if (real) hits.push(s);
          for (let t = s; t < s + m; t++) cls[t] = real ? "found" : "bad";
          push(s, cls, real ? `Hashes equal (${ht}) and characters match → ✅ match at ${s}.` : `Hashes equal but characters differ → a <b>spurious hit</b> (collision).`);
        } else push(s, Object.assign(cls, { [s]: "bad" }), `Window ${s}: hash ${ht} ≠ ${hp} → skip without comparing characters.`);
        if (s + m < n) ht = (((ht - code(text[s]) * pw) % M + M) * B + code(text[s + m])) % M;
      }
      push(0, {}, `Done: matches at [${hits.join(", ")}]. Each roll is O(1): drop the left char, add the right char.`);
      return fr;
    },
  }));

  AV.register("palindrome", {
    title: "Longest palindrome (expand around centre)", renderer: "cells", input: "text", complexity: "O(n²) time · O(1) space",
    legend: [["window", "Expanding"], ["bad", "Mismatch"], ["found", "Best"]], placeholder: "a string",
    sample: () => "forgeeksskeegfor", random: () => Array.from({ length: 12 }, () => "abc"[U.randInt(0, 2)]).join(""), format: (s) => s,
    parse(s) { s = s.trim(); if (!s || s.length > 20) throw new Error("1–20 characters"); return s; },
    frames(s) {
      const fr = []; let bs = 0, bl = 1;
      const push = (cls, msg) => fr.push({ rows: [{ label: "s", arr: s.split(""), cls }], panels: [{ label: "best", items: [s.substr(bs, bl)] }], msg });
      push({}, "Every palindrome mirrors around a centre. Try all 2n − 1 centres (on a char, and between chars) and expand while both ends match.");
      for (let c = 0; c < s.length; c++) for (let k = 0; k < 2; k++) {
        let l = c, r = c + k;
        while (l >= 0 && r < s.length && s[l] === s[r]) { l--; r++; }
        const len = r - l - 1;
        if (len <= 0) continue;
        const cls = {}; for (let t = l + 1; t < r; t++) cls[t] = "window";
        if (l >= 0 && r < s.length) { cls[l] = "bad"; cls[r] = "bad"; }
        if (len > bl) { bl = len; bs = l + 1; }
        if (len > 1) push(cls, `Centre ${k ? `between ${c} and ${c + 1}` : `at ${c}`}: expands to "${s.slice(l + 1, r)}" (length ${len}).`);
      }
      const cls = {}; for (let t = bs; t < bs + bl; t++) cls[t] = "found";
      push(cls, `✅ Longest palindrome: "<b>${s.substr(bs, bl)}</b>".`);
      return fr;
    },
  });

  /* ======================= GREEDY ======================= */
  const ivParse = (s) => {
    const items = s.split(/[;\n]/).map((p) => p.trim()).filter(Boolean).map((p) => { const [a, b] = p.split(/[-–,\s]+/).map(Number); if (!(Number.isFinite(a) && Number.isFinite(b) && a < b)) throw new Error("Write intervals as start-end; e.g. 1-3; 2-5"); return { s: a, e: b }; });
    if (items.length < 1 || items.length > 12) throw new Error("Use 1–12 intervals");
    return items;
  };
  const ivFormat = (items) => items.map((x) => `${x.s}-${x.e}`).join("; ");
  const ivRandom = () => Array.from({ length: 8 }, () => { const s = U.randInt(0, 20); return { s, e: s + U.randInt(1, 6) }; });
  const ivBounds = (items) => ({ lo: Math.min(...items.map((x) => x.s)), hi: Math.max(...items.map((x) => x.e)) });

  AV.register("activity", {
    title: "Activity selection (max non-overlapping)", renderer: "intervals", input: "text", complexity: "O(n log n) time · O(1) space",
    legend: [["cmp", "Considering"], ["found", "Chosen"], ["dim", "Overlaps → skip"]], placeholder: "start-end; start-end; …",
    sample: () => [{ s: 1, e: 4 }, { s: 3, e: 5 }, { s: 0, e: 6 }, { s: 5, e: 7 }, { s: 3, e: 9 }, { s: 5, e: 9 }, { s: 6, e: 10 }, { s: 8, e: 11 }, { s: 8, e: 12 }, { s: 2, e: 14 }, { s: 12, e: 16 }],
    random: ivRandom, format: ivFormat, parse: ivParse,
    frames(items) {
      const sorted = items.slice().sort((a, b) => a.e - b.e).map((x, i) => ({ ...x, label: "#" + (i + 1) })), fr = [], cls = {}, { lo, hi } = ivBounds(items); let end = -Infinity, count = 0;
      const push = (msg, extra = {}) => fr.push({ items: sorted, lo, hi, cls: { ...cls, ...extra }, line: end === -Infinity ? undefined : end, msg });
      push("Sort by <b>end time</b>. Always pick the activity that finishes first — it leaves the most room for the rest (exchange argument).");
      sorted.forEach((x, i) => {
        if (x.s >= end) { cls[i] = "found"; end = x.e; count++; push(`${x.s}–${x.e} starts after the last chosen end → choose it. Count = ${count}. New end = ${end}.`); }
        else { cls[i] = "dim"; push(`${x.s}–${x.e} starts before ${end} (overlap) → skip.`, { [i]: "dim" }); }
      });
      push(`✅ ${count} non-overlapping activities. (Removing the rest answers "minimum removals" = ${sorted.length - count}.)`);
      return fr;
    },
  });

  AV.register("mergeintervals", {
    title: "Merge intervals", renderer: "intervals", input: "text", complexity: "O(n log n) time · O(n) space",
    legend: [["cmp", "Current"], ["found", "Merged result"]], placeholder: "start-end; start-end; …",
    sample: () => [{ s: 1, e: 3 }, { s: 8, e: 10 }, { s: 2, e: 6 }, { s: 15, e: 18 }, { s: 9, e: 12 }, { s: 17, e: 20 }],
    random: ivRandom, format: ivFormat, parse: ivParse,
    frames(items) {
      const sorted = items.slice().sort((a, b) => a.s - b.s), fr = [], out = [], { lo, hi } = ivBounds(items);
      const view = (ci) => sorted.map((x, i) => ({ ...x, label: "in #" + (i + 1) })).concat(out.map((x, i) => ({ ...x, label: "out " + (i + 1) })));
      const push = (msg, ci) => { const cls = {}; if (ci !== undefined) cls[ci] = "cmp"; out.forEach((_, i) => { cls[sorted.length + i] = "found"; }); fr.push({ items: view(), lo, hi, cls, msg }); };
      push("Sort by <b>start</b>. Then each interval either overlaps the last merged one (extend it) or starts a new one.");
      sorted.forEach((x, i) => {
        const last = out[out.length - 1];
        if (!last || last.e < x.s) { out.push({ s: x.s, e: x.e }); push(`${x.s}–${x.e} doesn't overlap → start a new merged interval.`, i); }
        else { const old = last.e; last.e = Math.max(last.e, x.e); push(`${x.s}–${x.e} overlaps ${last.s}–${old} → extend the end to ${last.e}.`, i); }
      });
      push(`✅ Merged: ${out.map((x) => `[${x.s},${x.e}]`).join(" ")}.`);
      return fr;
    },
  });

  AV.register("meetingrooms", {
    title: "Meeting rooms II (min-heap of end times)", renderer: "intervals", input: "text", complexity: "O(n log n) time · O(n) space",
    legend: [["cmp", "Current meeting"], ["active", "In progress"], ["dim", "Finished"]], placeholder: "start-end; start-end; …",
    sample: () => [{ s: 0, e: 30 }, { s: 5, e: 10 }, { s: 15, e: 20 }, { s: 10, e: 25 }, { s: 22, e: 35 }, { s: 31, e: 40 }],
    random: ivRandom, format: ivFormat, parse: ivParse,
    frames(items) {
      const sorted = items.slice().sort((a, b) => a.s - b.s).map((x, i) => ({ ...x, label: "#" + (i + 1) })), fr = [], heap = [], { lo, hi } = ivBounds(items); let best = 0;
      const push = (msg, ci) => { const cls = {}; sorted.forEach((x, i) => { if (i < ci && heap.some((h) => h.i === i)) cls[i] = "active"; else if (i < ci) cls[i] = "dim"; }); const live = ci >= 0 && ci < sorted.length; if (live) cls[ci] = "cmp"; fr.push({ items: sorted, lo, hi, cls, line: live ? sorted[ci].s : undefined, msg, panels: [{ label: "end-time heap", items: heap.map((h) => h.e).sort((a, b) => a - b) }, { label: "rooms needed", items: [best] }] }); };
      push("Sort by start. Keep a min-heap of the end times of meetings in progress. Its size is the number of rooms in use.", -1);
      sorted.forEach((x, i) => {
        heap.sort((a, b) => a.e - b.e);
        if (heap.length && heap[0].e <= x.s) { const f = heap.shift(); push(`A room frees up at ${f.e} ≤ ${x.s} → reuse it.`, i); }
        heap.push({ e: x.e, i }); best = Math.max(best, heap.length);
        push(`Start ${x.s}–${x.e}. Rooms in use: ${heap.length}.`, i);
      });
      push(`✅ Minimum rooms = <b>${best}</b>.`, sorted.length);
      return fr;
    },
  });

  AV.register("jumpgame", {
    title: "Jump game II (min jumps, greedy BFS)", renderer: "bars", input: "array", complexity: "O(n) time · O(1) space",
    legend: [["active", "i"], ["window", "Current jump's range"], ["found", "Jump boundary"]], placeholder: "max jump at each index",
    sample: () => [2, 3, 1, 1, 4, 2, 1, 3, 1], random: () => U.randArray(10, 1, 4), format: (a) => a.join(", "),
    parse(s) { const a = parseInts(s, 0, 9, "Jump lengths"); return a; },
    frames(a) {
      const fr = [], n = a.length; let jumps = 0, end = 0, far = 0, start = 0;
      const span = (lo, hi) => { const c = {}; for (let t = lo; t <= Math.min(hi, n - 1); t++) c[t] = "window"; return c; };
      fr.push({ arr: a, msg: "Treat it as BFS by levels: all indices reachable with k jumps form a range. Track the farthest index reachable from the current range." });
      for (let i = 0; i < n - 1; i++) {
        far = Math.max(far, i + a[i]);
        fr.push({ arr: a, cls: Object.assign(span(start, end), { [i]: "active" }), ptr: { [i]: "i", [Math.min(far, n - 1)]: "far" }, msg: `From ${i} we can reach ${i + a[i]}. farthest = ${far}.` });
        if (i === end) {
          if (far <= i) { fr.push({ arr: a, cls: { [i]: "bad" }, msg: "❌ Stuck: can't move past this index." }); return fr; }
          jumps++; start = end + 1; end = far;
          fr.push({ arr: a, cls: Object.assign(span(start, end), { [Math.min(end, n - 1)]: "found" }), msg: `End of the current range → jump #${jumps}. Next range is ${start}..${Math.min(end, n - 1)}.` });
          if (end >= n - 1) break;
        }
      }
      fr.push({ arr: a, cls: { [n - 1]: "found" }, msg: `✅ Minimum jumps = <b>${jumps}</b>.` });
      return fr;
    },
  });

  AV.register("gasstation", {
    title: "Gas station (circular tour)", renderer: "bars", input: "array", complexity: "O(n) time · O(1) space",
    legend: [["window", "Current start"], ["bad", "Tank went negative"], ["found", "Answer"]], placeholder: "gas | cost",
    sample: () => ({ gas: [1, 2, 3, 4, 5], cost: [3, 4, 5, 1, 2] }),
    random: () => { const gas = U.randArray(6, 1, 8); return { gas, cost: U.randArray(6, 1, 8) }; },
    format: (x) => `${x.gas.join(", ")} | ${x.cost.join(", ")}`,
    parse(s) { const [g, c] = s.split("|"); const gas = U.parseNums(g), cost = U.parseNums(c); if (gas.length !== cost.length) throw new Error("gas and cost need the same length"); return { gas, cost }; },
    frames({ gas, cost }) {
      const fr = [], n = gas.length, net = gas.map((g, i) => g - cost[i]); let total = 0, tank = 0, start = 0;
      const push = (cls, msg) => fr.push({ arr: net, cls, aux: [{ label: "gas", arr: gas }, { label: "cost", arr: cost }], panels: [{ label: "tank", items: [tank] }, { label: "total", items: [total] }, { label: "start", items: [start] }], msg });
      push({}, "Bars are gas[i] − cost[i]. If the total is ≥ 0 a solution exists. When the tank drops below zero, no station from start..i can be the answer → restart at i + 1.");
      for (let i = 0; i < n; i++) {
        total += net[i]; tank += net[i];
        const cls = {}; for (let t = start; t <= i; t++) cls[t] = "window";
        if (tank < 0) { cls[i] = "bad"; push(cls, `Station ${i}: net ${net[i]} → tank ${tank} &lt; 0. Restart from ${i + 1}.`); start = i + 1; tank = 0; }
        else push(cls, `Station ${i}: net ${net[i]} → tank ${tank}.`);
      }
      push(total < 0 ? {} : { [start]: "found" }, total < 0 ? `❌ Total gas − cost = ${total} &lt; 0 → impossible.` : `✅ Start at station <b>${start}</b>.`);
      return fr;
    },
  });

  AV.register("fractionalknapsack", {
    title: "Fractional knapsack (by value/weight)", renderer: "cells", input: "array", complexity: "O(n log n) time · O(1) space",
    legend: [["found", "Taken fully"], ["active", "Taken partly"], ["dim", "Not taken"]], placeholder: "weights | values | capacity",
    sample: () => ({ w: [10, 20, 30], v: [60, 100, 120], W: 50 }),
    random: () => ({ w: U.randArray(4, 5, 30), v: U.randArray(4, 10, 99), W: U.randInt(30, 60) }),
    format: (x) => `${x.w.join(", ")} | ${x.v.join(", ")} | ${x.W}`,
    parse(s) { const [a, b, c] = s.split("|"); const w = U.parseNums(a), v = U.parseNums(b), W = Number(c); if (w.length !== v.length || !(W > 0)) throw new Error("weights | values | capacity"); return { w, v, W }; },
    frames({ w, v, W }) {
      const items = w.map((wi, i) => ({ i, w: wi, v: v[i], r: v[i] / wi })).sort((a, b) => b.r - a.r), fr = [], cls = {}; let cap = W, value = 0;
      const grid = () => [items.map((x) => "#" + (x.i + 1)), items.map((x) => x.w), items.map((x) => x.v), items.map((x) => x.r.toFixed(2))];
      const push = (msg) => fr.push({ grid: grid(), rowLabels: ["item", "weight", "value", "value/wt"], cls: { ...cls }, panels: [{ label: "capacity left", items: [cap] }, { label: "value", items: [value.toFixed(2)] }], msg });
      push("Items can be split, so greedy is optimal: sort by <b>value per unit weight</b> and take the best ratio first.");
      items.forEach((x, col) => {
        const mark = (c) => { for (let r = 0; r < 4; r++) cls[key(r, col)] = c; };
        if (cap <= 0) { mark("dim"); push(`Bag full → skip item #${x.i + 1}.`); return; }
        if (x.w <= cap) { cap -= x.w; value += x.v; mark("found"); push(`Take all of #${x.i + 1} (ratio ${x.r.toFixed(2)}): +${x.v}.`); }
        else { const part = cap / x.w; value += x.v * part; mark("active"); push(`Only ${cap} of ${x.w} fits → take ${(part * 100).toFixed(0)}% of #${x.i + 1}: +${(x.v * part).toFixed(2)}.`); cap = 0; }
      });
      push(`✅ Maximum value = <b>${value.toFixed(2)}</b>. (For 0/1 knapsack greedy fails — use DP.)`);
      return fr;
    },
  });
})();
