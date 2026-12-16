/* Searching, two pointers, sliding window and array-technique animations. */
(function () {
  const AV = window.AlgoViz, U = AV.util;
  const recorder = () => { const fr = []; return { fr, push: (arr, o = {}) => fr.push(Object.assign({ arr: arr.slice() }, o)) }; };
  const span = (lo, hi, name = "window", over = {}) => { const c = {}; for (let t = lo; t <= hi; t++) c[t] = name; return Object.assign(c, over); };
  const dimOutside = (n, lo, hi, over = {}) => { const c = {}; for (let t = 0; t < n; t++) if (t < lo || t > hi) c[t] = "dim"; return Object.assign(c, over); };

  // "numbers | target" input shared by searches
  const withTarget = (extra) => Object.assign({
    renderer: "bars", input: "array", placeholder: "numbers | target",
    format: (x) => `${x.arr.join(", ")} | ${x.t}`,
    parse(s) {
      const [a, t] = s.split("|");
      if (t === undefined) throw new Error("Separate the target with |, e.g. 1, 3, 5 | 3");
      const arr = U.parseNums(a), tt = Number(t);
      if (!Number.isFinite(tt)) throw new Error("Target must be a number");
      return { arr: this.sorted ? arr.sort((p, q) => p - q) : arr, t: tt };
    },
  }, extra);
  const sortedSample = () => ({ arr: [2, 5, 8, 12, 16, 23, 38, 45, 56, 72, 91], t: 23 });
  const sortedRandom = () => { const arr = [...new Set(U.randArray(11, 1, 99))].sort((p, q) => p - q); return { arr, t: Math.random() < .8 ? arr[U.randInt(0, arr.length - 1)] : U.randInt(1, 99) }; };

  /* ---------------- searching ---------------- */
  AV.register("linear", withTarget({
    title: "Linear search", complexity: "O(n) time · O(1) space", legend: [["cmp"], ["dim", "Checked"], ["found"]],
    sample: () => ({ arr: [31, 8, 52, 17, 4, 66, 23, 9, 40], t: 23 }),
    random: () => { const arr = U.randArray(10, 1, 70); return { arr, t: arr[U.randInt(0, 9)] }; },
    frames({ arr, t }) {
      const { fr, push } = recorder();
      push(arr, { msg: `Check every element left to right until we find <b>${t}</b>. Works on unsorted data.` });
      for (let i = 0; i < arr.length; i++) {
        push(arr, { cls: Object.assign(span(0, i - 1, "dim"), { [i]: "cmp" }), ptr: { [i]: "i" }, msg: `a[${i}] = ${arr[i]} — is it ${t}?` });
        if (arr[i] === t) { push(arr, { cls: { [i]: "found" }, msg: `✅ Found ${t} at index ${i} after ${i + 1} comparisons.` }); return fr; }
      }
      push(arr, { cls: span(0, arr.length - 1, "dim"), msg: `❌ ${t} is not in the array (checked all ${arr.length} elements).` });
      return fr;
    },
  }));

  AV.register("binary", withTarget({
    title: "Binary search", complexity: "O(log n) time · O(1) space", sorted: true,
    legend: [["window", "Search range"], ["cmp", "mid"], ["dim", "Discarded"], ["found"]],
    sample: sortedSample, random: sortedRandom,
    frames({ arr, t }) {
      const { fr, push } = recorder(), n = arr.length; let lo = 0, hi = n - 1, steps = 0;
      push(arr, { cls: span(0, n - 1), msg: `Array is sorted. Look at the middle; each comparison throws away half of the range. Target <b>${t}</b>.` });
      while (lo <= hi) {
        const mid = lo + ((hi - lo) >> 1); steps++;
        push(arr, { cls: dimOutside(n, lo, hi, span(lo, hi, "window", { [mid]: "cmp" })), ptr: { [lo]: "lo", [mid]: lo === mid ? "lo,mid" : "mid", [hi]: hi === mid ? "mid,hi" : "hi" }, msg: `mid = ${lo} + (${hi} − ${lo}) / 2 = ${mid}; a[mid] = <b>${arr[mid]}</b>.` });
        if (arr[mid] === t) { push(arr, { cls: dimOutside(n, mid, mid, { [mid]: "found" }), msg: `✅ Found ${t} at index ${mid} in ${steps} steps (a linear scan could need ${n}).` }); return fr; }
        if (arr[mid] < t) { push(arr, { cls: dimOutside(n, mid + 1, hi, span(mid + 1, hi)), msg: `${arr[mid]} &lt; ${t} → the target must be to the right. lo = ${mid + 1}.` }); lo = mid + 1; }
        else { push(arr, { cls: dimOutside(n, lo, mid - 1, span(lo, mid - 1)), msg: `${arr[mid]} &gt; ${t} → the target must be to the left. hi = ${mid - 1}.` }); hi = mid - 1; }
      }
      push(arr, { cls: span(0, n - 1, "dim"), msg: `❌ lo (${lo}) passed hi (${hi}) → ${t} is not present. It would be inserted at index ${lo}.` });
      return fr;
    },
  }));

  AV.register("lowerbound", withTarget({
    title: "First occurrence (lower bound)", complexity: "O(log n) time · O(1) space", sorted: true,
    legend: [["window", "Search range"], ["cmp", "mid"], ["pivot", "Best answer so far"], ["found"]],
    sample: () => ({ arr: [1, 3, 3, 5, 5, 5, 5, 8, 9, 9, 12], t: 5 }),
    random: () => { const arr = U.randArray(11, 1, 9).sort((p, q) => p - q); return { arr, t: arr[U.randInt(0, 10)] }; },
    frames({ arr, t }) {
      const { fr, push } = recorder(), n = arr.length; let lo = 0, hi = n - 1, ans = -1;
      push(arr, { cls: span(0, n - 1), msg: `Find the <b>first</b> index with a[i] ≥ ${t}. When a[mid] ≥ target, remember mid and keep searching left.` });
      while (lo <= hi) {
        const mid = (lo + hi) >> 1;
        const base = dimOutside(n, lo, hi, span(lo, hi, "window", ans >= 0 ? { [ans]: "pivot" } : {}));
        push(arr, { cls: Object.assign(base, { [mid]: "cmp" }), ptr: { [lo]: "lo", [mid]: "mid", [hi]: "hi" }, msg: `a[${mid}] = ${arr[mid]}.` });
        if (arr[mid] >= t) { ans = mid; push(arr, { cls: dimOutside(n, lo, mid, { [mid]: "pivot" }), msg: `${arr[mid]} ≥ ${t} → candidate answer ${mid}; look further left (hi = ${mid - 1}).` }); hi = mid - 1; }
        else { push(arr, { cls: dimOutside(n, mid + 1, hi), msg: `${arr[mid]} &lt; ${t} → go right (lo = ${mid + 1}).` }); lo = mid + 1; }
      }
      if (ans >= 0 && arr[ans] === t) push(arr, { cls: { [ans]: "found" }, msg: `✅ First occurrence of ${t} is index ${ans}. (Last occurrence = lower_bound(${t}+1) − 1.)` });
      else push(arr, { cls: ans >= 0 ? { [ans]: "pivot" } : {}, msg: `${t} is not present; lower_bound = ${ans < 0 ? n : ans} (the insertion point).` });
      return fr;
    },
  }));

  AV.register("exponential", withTarget({
    title: "Exponential search", complexity: "O(log i) time · O(1) space", sorted: true,
    legend: [["cmp"], ["window", "Range for binary search"], ["found"]],
    sample: () => ({ arr: [2, 4, 7, 9, 11, 15, 19, 24, 28, 33, 40, 47, 55, 61, 70], t: 40 }),
    random: () => { const arr = [...new Set(U.randArray(15, 1, 99))].sort((p, q) => p - q); return { arr, t: arr[U.randInt(0, arr.length - 1)] }; },
    frames({ arr, t }) {
      const { fr, push } = recorder(), n = arr.length;
      push(arr, { msg: `Useful for unbounded or huge arrays: double an index (1, 2, 4, 8…) until a[i] ≥ ${t}, then binary search that range.` });
      if (arr[0] === t) { push(arr, { cls: { 0: "found" }, msg: "✅ Found at index 0." }); return fr; }
      let i = 1;
      while (i < n && arr[i] < t) { push(arr, { cls: { [i]: "cmp" }, ptr: { [i]: "i" }, msg: `a[${i}] = ${arr[i]} &lt; ${t} → double i to ${i * 2}.` }); i *= 2; }
      let lo = i >> 1, hi = Math.min(i, n - 1);
      push(arr, { cls: dimOutside(n, lo, hi, span(lo, hi)), ptr: { [lo]: "lo", [hi]: "hi" }, msg: `Bound found: the target can only be in [${lo}..${hi}]. Binary search there.` });
      while (lo <= hi) {
        const mid = (lo + hi) >> 1;
        push(arr, { cls: dimOutside(n, lo, hi, span(lo, hi, "window", { [mid]: "cmp" })), ptr: { [mid]: "mid" }, msg: `mid ${mid}: ${arr[mid]}` });
        if (arr[mid] === t) { push(arr, { cls: { [mid]: "found" }, msg: `✅ Found ${t} at index ${mid}.` }); return fr; }
        if (arr[mid] < t) lo = mid + 1; else hi = mid - 1;
      }
      push(arr, { msg: `❌ ${t} not found.` });
      return fr;
    },
  }));

  AV.register("interpolation", withTarget({
    title: "Interpolation search", complexity: "O(log log n) avg · O(n) worst", sorted: true,
    legend: [["window"], ["cmp", "Probe"], ["found"]],
    sample: () => ({ arr: [10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120], t: 90 }),
    random: () => { const arr = U.range(1, 13).map((x) => x * U.randInt(7, 9)); arr.sort((p, q) => p - q); return { arr, t: arr[U.randInt(0, 11)] }; },
    frames({ arr, t }) {
      const { fr, push } = recorder(), n = arr.length; let lo = 0, hi = n - 1;
      push(arr, { cls: span(0, n - 1), msg: "Like looking up a name in a phone book: instead of the middle, <b>estimate</b> where the target should be from its value." });
      while (lo <= hi && t >= arr[lo] && t <= arr[hi]) {
        const pos = arr[hi] === arr[lo] ? lo : lo + Math.floor(((t - arr[lo]) * (hi - lo)) / (arr[hi] - arr[lo]));
        push(arr, { cls: dimOutside(n, lo, hi, span(lo, hi, "window", { [pos]: "cmp" })), ptr: { [pos]: "pos" }, msg: `pos = lo + (t − a[lo])·(hi − lo)/(a[hi] − a[lo]) = <b>${pos}</b> → a[pos] = ${arr[pos]}.` });
        if (arr[pos] === t) { push(arr, { cls: { [pos]: "found" }, msg: `✅ Found ${t} at index ${pos}. On evenly spaced data this takes very few probes.` }); return fr; }
        if (arr[pos] < t) lo = pos + 1; else hi = pos - 1;
      }
      push(arr, { msg: `❌ ${t} not found.` });
      return fr;
    },
  }));

  AV.register("rotated", withTarget({
    title: "Search in rotated sorted array", complexity: "O(log n) time · O(1) space",
    legend: [["window", "Sorted half"], ["cmp", "mid"], ["dim"], ["found"]],
    sample: () => ({ arr: [38, 45, 56, 72, 91, 2, 5, 8, 12, 16, 23], t: 8 }),
    random: () => { const s = [...new Set(U.randArray(11, 1, 99))].sort((p, q) => p - q); const r = U.randInt(1, s.length - 1); const arr = s.slice(r).concat(s.slice(0, r)); return { arr, t: arr[U.randInt(0, arr.length - 1)] }; },
    frames({ arr, t }) {
      const { fr, push } = recorder(), n = arr.length; let lo = 0, hi = n - 1;
      push(arr, { msg: `A sorted array was rotated. At any mid, <b>one half is still sorted</b> — check whether the target lies inside that half.` });
      while (lo <= hi) {
        const mid = (lo + hi) >> 1;
        push(arr, { cls: dimOutside(n, lo, hi, { [mid]: "cmp" }), ptr: { [lo]: "lo", [mid]: "mid", [hi]: "hi" }, msg: `mid = ${mid}, a[mid] = ${arr[mid]}.` });
        if (arr[mid] === t) { push(arr, { cls: { [mid]: "found" }, msg: `✅ Found ${t} at index ${mid}.` }); return fr; }
        if (arr[lo] <= arr[mid]) {
          const inLeft = arr[lo] <= t && t < arr[mid];
          push(arr, { cls: dimOutside(n, lo, hi, span(lo, mid - 1, "window", { [mid]: "cmp" })), msg: `Left half [${lo}..${mid - 1}] is sorted (${arr[lo]} ≤ ${arr[mid]}). Is ${t} in [${arr[lo]}, ${arr[mid]})? ${inLeft ? "Yes → go left." : "No → go right."}` });
          if (inLeft) hi = mid - 1; else lo = mid + 1;
        } else {
          const inRight = arr[mid] < t && t <= arr[hi];
          push(arr, { cls: dimOutside(n, lo, hi, span(mid + 1, hi, "window", { [mid]: "cmp" })), msg: `Right half [${mid + 1}..${hi}] is sorted. Is ${t} in (${arr[mid]}, ${arr[hi]}]? ${inRight ? "Yes → go right." : "No → go left."}` });
          if (inRight) lo = mid + 1; else hi = mid - 1;
        }
      }
      push(arr, { msg: `❌ ${t} not found.` });
      return fr;
    },
  }));

  AV.register("peak", {
    title: "Find a peak element", renderer: "bars", input: "array", complexity: "O(log n) time · O(1) space",
    legend: [["window"], ["cmp"], ["found"]], placeholder: "numbers",
    sample: () => [1, 3, 6, 9, 12, 10, 7, 4, 8, 5, 2],
    random: () => U.randArray(11, 1, 40), format: (a) => a.join(", "),
    frames(a) {
      const { fr, push } = recorder(), n = a.length; let lo = 0, hi = n - 1;
      push(a, { cls: span(0, n - 1), msg: "A peak is bigger than its neighbours. Binary search on the <b>slope</b>: if we're going uphill, a peak exists to the right." });
      while (lo < hi) {
        const mid = (lo + hi) >> 1;
        push(a, { cls: dimOutside(n, lo, hi, span(lo, hi, "window", { [mid]: "cmp", [mid + 1]: "cmp" })), ptr: { [lo]: "lo", [mid]: "mid", [hi]: "hi" }, msg: `Compare a[${mid}]=${a[mid]} with a[${mid + 1}]=${a[mid + 1]}.` });
        if (a[mid] < a[mid + 1]) { push(a, { cls: dimOutside(n, mid + 1, hi), msg: "Uphill → a peak is to the right. lo = mid + 1." }); lo = mid + 1; }
        else { push(a, { cls: dimOutside(n, lo, mid), msg: "Downhill (or flat) → a peak is at mid or to its left. hi = mid." }); hi = mid; }
      }
      push(a, { cls: { [lo]: "found" }, msg: `✅ Peak at index ${lo} (value ${a[lo]}).` });
      return fr;
    },
  });

  AV.register("koko", {
    title: "Binary search on the answer (Koko)", renderer: "bars", input: "array", complexity: "O(n log max) time",
    legend: [["cmp", "Candidate speed"], ["window", "Answer range"], ["found"]],
    placeholder: "piles | hours, e.g. 3, 6, 7, 11 | 8",
    sample: () => ({ piles: [3, 6, 7, 11], h: 8 }),
    random: () => { const piles = U.randArray(5, 2, 20); return { piles, h: U.randInt(piles.length, piles.length * 3) }; },
    format: (x) => `${x.piles.join(", ")} | ${x.h}`,
    parse(s) { const [a, h] = s.split("|"); const piles = U.parseNums(a); const hh = Number(h); if (piles.some((p) => p > 24 || p < 1)) throw new Error("Use piles between 1 and 24"); if (!(hh >= piles.length)) throw new Error("hours must be ≥ number of piles"); return { piles, h: hh }; },
    frames({ piles, h }) {
      const fr = [], max = Math.max(...piles), speeds = U.range(1, max + 1);
      const push = (lo, hi, k, msg, found) => fr.push({ arr: piles, aux: [{ label: "speed k", arr: speeds, cls: Object.assign(span(lo - 1, hi - 1), k ? { [k - 1]: found ? "found" : "cmp" } : {}) }], msg });
      let lo = 1, hi = max;
      push(lo, hi, 0, `Koko eats at speed k bananas/hour and has <b>${h}</b> hours. Hours needed shrink as k grows (monotonic), so binary search k in [1, ${max}].`);
      while (lo < hi) {
        const k = (lo + hi) >> 1;
        const hours = piles.reduce((s, p) => s + Math.ceil(p / k), 0);
        push(lo, hi, k, `Try k = ${k}: hours = ${piles.map((p) => `⌈${p}/${k}⌉`).join(" + ")} = <b>${hours}</b> ${hours <= h ? `≤ ${h} → feasible, try slower (hi = ${k})` : `&gt; ${h} → too slow (lo = ${k + 1})`}.`);
        if (hours <= h) hi = k; else lo = k + 1;
      }
      push(lo, lo, lo, `✅ Minimum speed is <b>${lo}</b>.`, true);
      return fr;
    },
  });

  /* ---------------- two pointers & window ---------------- */
  AV.register("twosum", withTarget({
    title: "Two Sum (sorted, two pointers)", complexity: "O(n) time · O(1) space", sorted: true,
    legend: [["cmp", "l and r"], ["dim"], ["found"]],
    sample: () => ({ arr: [1, 3, 4, 6, 8, 10, 13, 15], t: 19 }),
    random: () => { const arr = [...new Set(U.randArray(9, 1, 30))].sort((p, q) => p - q); const i = U.randInt(0, arr.length - 2), j = U.randInt(i + 1, arr.length - 1); return { arr, t: arr[i] + arr[j] }; },
    frames({ arr, t }) {
      const { fr, push } = recorder(), n = arr.length; let l = 0, r = n - 1;
      push(arr, { msg: `Start at both ends. If the sum is too small move <b>l</b> right, if too big move <b>r</b> left. Target ${t}.` });
      while (l < r) {
        const s = arr[l] + arr[r];
        push(arr, { cls: dimOutside(n, l, r, { [l]: "cmp", [r]: "cmp" }), ptr: { [l]: "l", [r]: "r" }, msg: `${arr[l]} + ${arr[r]} = <b>${s}</b> ${s === t ? "= target!" : s < t ? `&lt; ${t} → l++` : `&gt; ${t} → r--`}` });
        if (s === t) { push(arr, { cls: { [l]: "found", [r]: "found" }, msg: `✅ Pair found at indices ${l} and ${r}. Each step discards one element, so O(n).` }); return fr; }
        if (s < t) l++; else r--;
      }
      push(arr, { msg: "❌ No pair sums to the target." });
      return fr;
    },
  }));

  AV.register("container", {
    title: "Container with most water", renderer: "bars", input: "array", complexity: "O(n) time · O(1) space",
    legend: [["cmp", "Walls l, r"], ["found", "Best so far"]], placeholder: "heights",
    sample: () => [1, 8, 6, 2, 5, 4, 8, 3, 7], random: () => U.randArray(10, 1, 12), format: (a) => a.join(", "),
    frames(h) {
      const { fr, push } = recorder(); let l = 0, r = h.length - 1, best = 0, bl = 0, br = 0;
      push(h, { msg: "Area = min(h[l], h[r]) × (r − l). Always move the <b>shorter</b> wall inward: keeping it can never give a larger area." });
      while (l < r) {
        const area = Math.min(h[l], h[r]) * (r - l);
        if (area > best) { best = area; bl = l; br = r; }
        push(h, { cls: { [bl]: "found", [br]: "found", [l]: "cmp", [r]: "cmp" }, ptr: { [l]: "l", [r]: "r" }, msg: `min(${h[l]}, ${h[r]}) × ${r - l} = <b>${area}</b> (best ${best}). Move the ${h[l] < h[r] ? "left" : "right"} wall.` });
        if (h[l] < h[r]) l++; else r--;
      }
      push(h, { cls: { [bl]: "found", [br]: "found" }, msg: `✅ Maximum area = <b>${best}</b> between indices ${bl} and ${br}.` });
      return fr;
    },
  });

  AV.register("trap", {
    title: "Trapping rain water", renderer: "bars", input: "array", complexity: "O(n) time · O(1) space",
    legend: [["cmp", "l / r"], ["active", "Max wall"]], placeholder: "heights",
    sample: () => [0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1], random: () => U.randArray(12, 0, 8), format: (a) => a.join(", "),
    frames(h) {
      const fr = [], n = h.length, water = new Array(n).fill(0); let l = 0, r = n - 1, lMax = 0, rMax = 0, total = 0;
      const push = (cls, ptr, msg) => fr.push({ arr: h, water: water.slice(), cls, ptr, msg });
      push({}, {}, "Water above i = min(max to the left, max to the right) − h[i]. Two pointers: the side with the <b>smaller</b> max is the bottleneck, so it can be settled now.");
      while (l < r) {
        if (h[l] < h[r]) {
          lMax = Math.max(lMax, h[l]); water[l] = lMax - h[l]; total += water[l];
          push({ [l]: "cmp" }, { [l]: "l", [r]: "r" }, `h[l]=${h[l]} &lt; h[r]=${h[r]} → settle the left side. leftMax = ${lMax}, water here = ${water[l]}. Total = <b>${total}</b>.`);
          l++;
        } else {
          rMax = Math.max(rMax, h[r]); water[r] = rMax - h[r]; total += water[r];
          push({ [r]: "cmp" }, { [l]: "l", [r]: "r" }, `h[r]=${h[r]} ≤ h[l]=${h[l]} → settle the right side. rightMax = ${rMax}, water here = ${water[r]}. Total = <b>${total}</b>.`);
          r--;
        }
      }
      push({}, {}, `✅ Total trapped water = <b>${total}</b> units.`);
      return fr;
    },
  });

  AV.register("windowsum", withTarget({
    title: "Fixed window: max sum of k", complexity: "O(n) time · O(1) space",
    placeholder: "numbers | k", legend: [["window"], ["found", "Best window"]],
    sample: () => ({ arr: [2, 1, 5, 1, 3, 2, 9, 1, 4, 2], t: 3 }),
    random: () => ({ arr: U.randArray(10, 1, 15), t: U.randInt(2, 4) }),
    frames({ arr, t: k }) {
      const { fr, push } = recorder(), n = arr.length;
      if (!(k >= 1 && k <= n)) return [{ arr, msg: "k must be between 1 and n." }];
      let sum = 0; for (let i = 0; i < k; i++) sum += arr[i];
      let best = sum, bs = 0;
      push(arr, { cls: span(0, k - 1), msg: `First window [0..${k - 1}] sum = <b>${sum}</b>. Then slide: add the new right element, subtract the one leaving.` });
      for (let i = k; i < n; i++) {
        sum += arr[i] - arr[i - k];
        if (sum > best) { best = sum; bs = i - k + 1; }
        push(arr, { cls: span(i - k + 1, i, "window", { [i]: "active", [i - k]: "dim" }), msg: `+${arr[i]} −${arr[i - k]} → window [${i - k + 1}..${i}] sum = <b>${sum}</b> (best ${best}).` });
      }
      push(arr, { cls: span(bs, bs + k - 1, "found"), msg: `✅ Best window [${bs}..${bs + k - 1}] with sum ${best}. O(n) instead of O(n·k).` });
      return fr;
    },
  }));

  // Text-based window algorithms render as a row of character cells.
  const textRow = (s, cls, ptr, label = "s") => ({ label, arr: s.split(""), cls, ptr });

  AV.register("longestunique", {
    title: "Longest substring without repeats", renderer: "cells", input: "text", complexity: "O(n) time · O(σ) space",
    legend: [["window"], ["bad", "Duplicate"], ["found", "Best"]], placeholder: "a string",
    sample: () => "abcabcbbxyz", random: () => Array.from({ length: 12 }, () => "abcde"[U.randInt(0, 4)]).join(""),
    format: (s) => s, parse(s) { s = s.trim(); if (!s || s.length > 24) throw new Error("Enter 1–24 characters"); return s; },
    frames(s) {
      const fr = [], last = {}; let l = 0, best = 0, bl = 0;
      const push = (cls, ptr, msg) => fr.push({ rows: [textRow(s, cls, ptr)], msg, panels: [{ label: "last seen", items: Object.entries(last).map(([c, i]) => `${c}:${i}`) }] });
      push({}, {}, "Expand <b>r</b> one character at a time. If the character is already inside the window, jump <b>l</b> past its previous position.");
      for (let r = 0; r < s.length; r++) {
        const c = s[r];
        if (last[c] !== undefined && last[c] >= l) {
          push(span(l, r - 1, "window", { [last[c]]: "bad", [r]: "bad" }), { [l]: "l", [r]: "r" }, `'${c}' already in the window at ${last[c]} → move l to ${last[c] + 1}.`);
          l = last[c] + 1;
        }
        last[c] = r;
        if (r - l + 1 > best) { best = r - l + 1; bl = l; }
        push(span(l, r, "window", { [r]: "active" }), { [l]: "l", [r]: "r" }, `Window "${s.slice(l, r + 1)}" length ${r - l + 1} (best ${best}).`);
      }
      push(span(bl, bl + best - 1, "found"), {}, `✅ Longest = "<b>${s.slice(bl, bl + best)}</b>" (length ${best}).`);
      return fr;
    },
  });

  AV.register("slidingmax", withTarget({
    title: "Sliding window maximum (deque)", complexity: "O(n) time · O(k) space", placeholder: "numbers | k",
    legend: [["window"], ["active", "New element"], ["found", "Window max"]],
    sample: () => ({ arr: [1, 3, -1, -3, 5, 3, 6, 7, 2, 4], t: 3 }), random: () => ({ arr: U.randArray(10, 1, 20), t: 3 }),
    frames({ arr, t: k }) {
      const fr = [], n = arr.length, dq = [], res = [];
      if (!(k >= 1 && k <= n)) return [{ arr, msg: "k must be between 1 and n." }];
      const push = (cls, msg) => fr.push({ arr: arr.slice(), cls, aux: [{ label: "deque (idx)", arr: dq.map((i) => `${i}:${arr[i]}`), cls: { 0: "found" } }, { label: "result", arr: res.slice() }], msg });
      push({}, "Keep a deque of indices whose values are <b>decreasing</b>. The front is always the max of the current window.");
      for (let i = 0; i < n; i++) {
        if (dq.length && dq[0] <= i - k) { const out = dq.shift(); push(span(Math.max(0, i - k + 1), i - 1), `Index ${out} left the window → pop it from the front.`); }
        while (dq.length && arr[dq[dq.length - 1]] < arr[i]) { const p = dq.pop(); push(span(Math.max(0, i - k + 1), i, "window", { [i]: "active", [p]: "dim" }), `${arr[p]} &lt; ${arr[i]} → ${arr[p]} can never be a max again; pop it from the back.`); }
        dq.push(i);
        if (i >= k - 1) { res.push(arr[dq[0]]); push(span(i - k + 1, i, "window", { [dq[0]]: "found" }), `Window [${i - k + 1}..${i}] max = <b>${arr[dq[0]]}</b> (deque front).`); }
        else push(span(0, i, "window", { [i]: "active" }), `Push index ${i}; window not full yet.`);
      }
      push({}, `✅ Maxima: [${res.join(", ")}]. Each index is pushed and popped at most once → O(n).`);
      return fr;
    },
  }));

  /* ---------------- array techniques (Arrays page) ---------------- */
  AV.register("kadane", {
    title: "Kadane's maximum subarray", renderer: "bars", input: "array", complexity: "O(n) time · O(1) space",
    legend: [["window", "Current run"], ["found", "Best subarray"]], placeholder: "numbers (negatives allowed)",
    sample: () => [-2, 1, -3, 4, -1, 2, 1, -5, 4], random: () => U.randArray(10, -9, 9), format: (a) => a.join(", "),
    frames(a) {
      const { fr, push } = recorder(); let cur = a[0], best = a[0], s = 0, bs = 0, be = 0;
      push(a, { cls: { 0: "window" }, msg: `Either <b>extend</b> the current run or <b>restart</b> at the new element — whichever is larger. cur = best = ${a[0]}.` });
      for (let i = 1; i < a.length; i++) {
        if (a[i] > cur + a[i]) { cur = a[i]; s = i; } else cur += a[i];
        if (cur > best) { best = cur; bs = s; be = i; }
        push(a, { cls: Object.assign(span(s, i), { [i]: "active" }), msg: `${s === i ? `Restart at ${a[i]} (better than extending)` : `Extend with ${a[i]}`} → cur = <b>${cur}</b>, best = <b>${best}</b>.` });
      }
      push(a, { cls: span(bs, be, "found"), msg: `✅ Max subarray sum = <b>${best}</b>, indices ${bs}..${be}.` });
      return fr;
    },
  });

  AV.register("dutchflag", {
    title: "Dutch national flag (sort 0/1/2)", renderer: "bars", input: "array", complexity: "O(n) one pass · O(1) space",
    legend: [["cmp", "mid"], ["swap"], ["done"]], placeholder: "only 0, 1, 2",
    sample: () => [2, 0, 2, 1, 1, 0, 0, 2, 1, 0], random: () => U.randArray(12, 0, 2), format: (a) => a.join(", "),
    parse(s) { const a = U.parseNums(s); if (a.some((x) => ![0, 1, 2].includes(x))) throw new Error("Only 0, 1 and 2 are allowed"); return a; },
    frames(a) {
      const { fr, push } = recorder(); let lo = 0, mid = 0, hi = a.length - 1;
      const shown = () => a.map((x) => x + 1); // bar height can't be 0
      const P = (o) => fr.push(Object.assign({ arr: shown(), ptr: { [lo]: "lo", [mid]: mid === lo ? "lo,mid" : "mid", [hi]: "hi" } }, o));
      fr.push({ arr: shown(), msg: "Bars show value+1. Invariant: [0..lo) are 0s, [lo..mid) are 1s, (hi..end] are 2s, and [mid..hi] is unknown." });
      while (mid <= hi) {
        P({ cls: { [mid]: "cmp" }, msg: `a[mid] = ${a[mid]}.` });
        if (a[mid] === 0) { [a[lo], a[mid]] = [a[mid], a[lo]]; P({ cls: { [lo]: "swap", [mid]: "swap" }, msg: "0 → swap into the 0-zone; lo++, mid++." }); lo++; mid++; }
        else if (a[mid] === 1) { mid++; P({ msg: "1 → already in the middle zone; mid++." }); }
        else { [a[mid], a[hi]] = [a[hi], a[mid]]; P({ cls: { [mid]: "swap", [hi]: "swap" }, msg: "2 → swap into the 2-zone; hi-- (don't advance mid: the swapped-in value is unchecked)." }); hi--; }
      }
      fr.push({ arr: shown(), cls: Object.fromEntries(a.map((_, i) => [i, "done"])), msg: `✅ Sorted: [${a.join(", ")}] in one pass.` });
      return fr;
    },
  });

  AV.register("prefixsum", withTarget({
    title: "Subarray sum = K (prefix sum + hash map)", complexity: "O(n) time · O(n) space", placeholder: "numbers | k",
    legend: [["active"], ["found", "Subarray found"]],
    sample: () => ({ arr: [3, 4, 7, 2, -3, 1, 4, 2], t: 7 }), random: () => ({ arr: U.randArray(9, -3, 8), t: U.randInt(3, 10) }),
    frames({ arr, t: k }) {
      const fr = [], seen = { 0: [-1] }; let sum = 0, count = 0;
      const push = (cls, msg) => fr.push({ arr, cls, msg, panels: [{ label: "prefix → indices", items: Object.entries(seen).map(([p, ix]) => `${p}: [${ix.join(",")}]`) }, { label: "count", items: [count] }] });
      push({}, `A subarray (j..i] sums to k exactly when prefix[i] − prefix[j] = k. So for each prefix, count earlier prefixes equal to <b>prefix − ${k}</b>.`);
      arr.forEach((x, i) => {
        sum += x;
        const need = sum - k, hits = seen[need] || [];
        count += hits.length;
        const cls = { [i]: "active" };
        hits.forEach((j) => { for (let t = j + 1; t <= i; t++) cls[t] = "found"; });
        push(cls, `prefix = ${sum}; need prefix ${need}: ${hits.length ? `seen at ${hits.join(", ")} → ${hits.length} subarray(s) ending here` : "not seen"}. count = <b>${count}</b>.`);
        (seen[sum] = seen[sum] || []).push(i);
      });
      push({}, `✅ ${count} subarray(s) sum to ${k}. Works with negative numbers, unlike a sliding window.`);
      return fr;
    },
  }));
})();
