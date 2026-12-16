/* Sorting algorithm animations: bubble, selection, insertion, shell, merge, quick,
   heap, counting, radix, bucket, quickselect. */
(function () {
  const AV = window.AlgoViz, U = AV.util;

  // Recorder: frames carry a snapshot of the array plus a class map.
  function recorder() {
    const fr = [];
    return { fr, push: (arr, o = {}) => fr.push(Object.assign({ arr: arr.slice() }, o)) };
  }
  // done-set → class map, then overlay
  const mk = (done, over = {}) => { const c = {}; done.forEach((i) => { c[i] = "done"; }); return Object.assign(c, over); };
  const all = (n) => new Set(U.range(0, n));

  const base = (extra) => Object.assign({
    renderer: "bars", input: "array",
    sample: () => [29, 10, 14, 37, 13, 5, 41, 22, 8, 33],
    random: () => U.randArray(10, 2, 45),
    format: (a) => a.join(", "),
    placeholder: "numbers, e.g. 5, 2, 9, 1",
    legend: [["cmp"], ["swap"], ["done"]],
  }, extra);

  AV.register("bubble", base({
    title: "Bubble sort", complexity: "O(n²) time · O(1) space · stable",
    frames(a) {
      const { fr, push } = recorder(), n = a.length, done = new Set();
      push(a, { msg: "Walk through the array comparing <b>adjacent</b> pairs; swap when they're out of order. After each pass the largest remaining value has bubbled to the end." });
      for (let i = 0; i < n - 1; i++) {
        let swapped = false;
        for (let j = 0; j < n - 1 - i; j++) {
          push(a, { cls: mk(done, { [j]: "cmp", [j + 1]: "cmp" }), msg: `Pass ${i + 1}: compare <b>${a[j]}</b> and <b>${a[j + 1]}</b>` });
          if (a[j] > a[j + 1]) {
            [a[j], a[j + 1]] = [a[j + 1], a[j]]; swapped = true;
            push(a, { cls: mk(done, { [j]: "swap", [j + 1]: "swap" }), msg: `${a[j + 1]} > ${a[j]} → <b>swap</b>` });
          }
        }
        done.add(n - 1 - i);
        if (!swapped) {
          push(a, { cls: mk(all(n)), msg: "No swaps in this pass → the array is already sorted, so stop early (this is the O(n) best case)." });
          return fr;
        }
        push(a, { cls: mk(done), msg: `End of pass ${i + 1}: <b>${a[n - 1 - i]}</b> is in its final position.` });
      }
      push(a, { cls: mk(all(n)), msg: "✅ Sorted." });
      return fr;
    },
  }));

  AV.register("selection", base({
    title: "Selection sort", complexity: "O(n²) time · O(1) space · not stable",
    legend: [["cmp"], ["pivot", "Current minimum"], ["swap"], ["done"]],
    frames(a) {
      const { fr, push } = recorder(), n = a.length, done = new Set();
      push(a, { msg: "Find the <b>minimum</b> of the unsorted part and swap it to the front. Repeat." });
      for (let i = 0; i < n - 1; i++) {
        let min = i;
        for (let j = i + 1; j < n; j++) {
          push(a, { cls: mk(done, { [min]: "pivot", [j]: "cmp" }), ptr: { [i]: "i", [j]: "j" }, msg: `Is <b>${a[j]}</b> smaller than the current minimum <b>${a[min]}</b>?` });
          if (a[j] < a[min]) { min = j; push(a, { cls: mk(done, { [min]: "pivot" }), ptr: { [i]: "i" }, msg: `Yes → new minimum is <b>${a[min]}</b> at index ${min}.` }); }
        }
        if (min !== i) {
          [a[i], a[min]] = [a[min], a[i]];
          push(a, { cls: mk(done, { [i]: "swap", [min]: "swap" }), msg: `Swap the minimum into position ${i}.` });
        }
        done.add(i);
        push(a, { cls: mk(done), msg: `Position ${i} is final.` });
      }
      push(a, { cls: mk(all(n)), msg: "✅ Sorted with only n − 1 swaps (useful when writes are expensive)." });
      return fr;
    },
  }));

  AV.register("insertion", base({
    title: "Insertion sort", complexity: "O(n²) worst · O(n) best · stable",
    legend: [["pivot", "Key being inserted"], ["cmp"], ["swap", "Shifted right"], ["window", "Sorted prefix"]],
    frames(a) {
      const { fr, push } = recorder(), n = a.length;
      const pre = (k, over) => { const c = {}; for (let t = 0; t < k; t++) c[t] = "window"; return Object.assign(c, over); };
      push(a, { cls: pre(1), msg: "Grow a sorted prefix (blue). Take the next value as the <b>key</b> and shift larger values right until the key fits — like sorting playing cards in your hand." });
      for (let i = 1; i < n; i++) {
        const key = a[i]; let j = i - 1;
        push(a, { cls: pre(i, { [i]: "pivot" }), msg: `Key = <b>${key}</b>. Insert it into the sorted prefix a[0..${i - 1}].` });
        while (j >= 0 && a[j] > key) {
          push(a, { cls: pre(i + 1, { [j]: "cmp", [j + 1]: "pivot" }), msg: `${a[j]} > ${key} → shift ${a[j]} one place right.` });
          a[j + 1] = a[j]; a[j] = key; j--;
          push(a, { cls: pre(i + 1, { [j + 1]: "pivot", [j + 2]: "swap" }), msg: "Shifted." });
        }
        push(a, { cls: pre(i + 1, { [j + 1]: "found" }), msg: `Key <b>${key}</b> placed at index ${j + 1}.` });
      }
      push(a, { cls: mk(all(n)), msg: "✅ Sorted. On nearly-sorted input almost nothing shifts, which is why TimSort uses insertion sort for small runs." });
      return fr;
    },
  }));

  AV.register("shell", base({
    title: "Shell sort", complexity: "≈O(n^1.3) · O(1) space · not stable",
    legend: [["cmp"], ["swap"], ["done"]],
    frames(a) {
      const { fr, push } = recorder(), n = a.length;
      push(a, { msg: "Insertion sort on elements <b>gap</b> apart, then shrink the gap. Far-away elements move quickly early on." });
      for (let gap = Math.floor(n / 2); gap > 0; gap = Math.floor(gap / 2)) {
        push(a, { msg: `Gap = <b>${gap}</b>: sort every sub-list of elements ${gap} apart.` });
        for (let i = gap; i < n; i++) {
          let j = i;
          push(a, { cls: { [j]: "cmp", [j - gap]: "cmp" }, msg: `Compare a[${j - gap}]=${a[j - gap]} and a[${j}]=${a[j]} (gap ${gap}).` });
          while (j >= gap && a[j - gap] > a[j]) {
            [a[j], a[j - gap]] = [a[j - gap], a[j]];
            push(a, { cls: { [j]: "swap", [j - gap]: "swap" }, msg: "Out of order → swap." });
            j -= gap;
            if (j >= gap) push(a, { cls: { [j]: "cmp", [j - gap]: "cmp" }, msg: `Keep going: compare a[${j - gap}] and a[${j}].` });
          }
        }
      }
      push(a, { cls: mk(all(n)), msg: "✅ Sorted (the final pass is gap = 1, i.e. plain insertion sort on almost-sorted data)." });
      return fr;
    },
  }));

  AV.register("merge", base({
    title: "Merge sort", complexity: "O(n log n) time · O(n) space · stable",
    legend: [["window", "Range being merged"], ["cmp"], ["swap", "Written back"], ["done"]],
    frames(a) {
      const { fr, push } = recorder(), n = a.length;
      push(a, { msg: "<b>Divide</b> the array in halves until each part has one element, then <b>merge</b> sorted halves back together." });
      const rangeCls = (lo, hi, over) => { const c = {}; for (let t = lo; t <= hi; t++) c[t] = "window"; return Object.assign(c, over); };
      function sort(lo, hi, depth) {
        if (lo >= hi) return;
        const mid = (lo + hi) >> 1;
        push(a, { cls: rangeCls(lo, hi), ptr: { [lo]: "lo", [mid]: "mid", [hi]: "hi" }, msg: `${"&nbsp;".repeat(depth * 2)}Split [${lo}..${hi}] into [${lo}..${mid}] and [${mid + 1}..${hi}].` });
        sort(lo, mid, depth + 1); sort(mid + 1, hi, depth + 1);
        const L = a.slice(lo, mid + 1), R = a.slice(mid + 1, hi + 1);
        let i = 0, j = 0, k = lo;
        const aux = () => [{ label: "left", arr: L, cls: { [i]: "cmp" } }, { label: "right", arr: R, cls: { [j]: "cmp" } }];
        push(a, { cls: rangeCls(lo, hi), aux: aux(), msg: `Merge the sorted halves [${L.join(", ")}] and [${R.join(", ")}].` });
        while (i < L.length && j < R.length) {
          const takeLeft = L[i] <= R[j];
          push(a, { cls: rangeCls(lo, hi, { [k]: "cmp" }), aux: aux(), msg: `Compare ${L[i]} and ${R[j]} → take <b>${takeLeft ? L[i] : R[j]}</b> (ties go left, which keeps it stable).` });
          a[k] = takeLeft ? L[i++] : R[j++];
          push(a, { cls: rangeCls(lo, hi, { [k]: "swap" }), aux: aux(), msg: `Write ${a[k]} to index ${k}.` });
          k++;
        }
        while (i < L.length) { a[k] = L[i++]; push(a, { cls: rangeCls(lo, hi, { [k]: "swap" }), aux: aux(), msg: `Copy the leftover ${a[k]}.` }); k++; }
        while (j < R.length) { a[k] = R[j++]; push(a, { cls: rangeCls(lo, hi, { [k]: "swap" }), aux: aux(), msg: `Copy the leftover ${a[k]}.` }); k++; }
        push(a, { cls: rangeCls(lo, hi), msg: `[${lo}..${hi}] is now sorted.` });
      }
      sort(0, n - 1, 0);
      push(a, { cls: mk(all(n)), msg: "✅ Sorted. log₂n levels × O(n) merge work per level = O(n log n), every time." });
      return fr;
    },
  }));

  function quickFrames(a, selectK) {
    const { fr, push } = recorder(), n = a.length, done = new Set();
    const isSelect = selectK !== undefined;
    push(a, { msg: isSelect
      ? `Find the element that would be at index <b>${selectK}</b> after sorting (the ${selectK + 1}-th smallest). Partition like quick sort, but only recurse into the side containing index ${selectK}.`
      : "Pick a <b>pivot</b> (here the last element), move smaller values left of it, then recurse on both sides. Real implementations pick a random pivot to avoid the O(n²) worst case." });
    function part(lo, hi) {
      const pivot = a[hi]; let i = lo;
      const win = (over) => { const c = mk(done); for (let t = lo; t < hi; t++) if (!c[t]) c[t] = "window"; c[hi] = "pivot"; return Object.assign(c, over); };
      push(a, { cls: win(), ptr: { [lo]: "i" }, msg: `Partition [${lo}..${hi}] around pivot <b>${pivot}</b>. <code>i</code> marks where the next smaller value goes.` });
      for (let j = lo; j < hi; j++) {
        push(a, { cls: win({ [j]: "cmp" }), ptr: { [i]: "i", [j]: j === i ? "i,j" : "j" }, msg: `Is ${a[j]} &lt; pivot ${pivot}?` });
        if (a[j] < pivot) {
          [a[i], a[j]] = [a[j], a[i]];
          push(a, { cls: win({ [i]: "swap", [j]: "swap" }), ptr: { [i]: "i" }, msg: `Yes → swap it to position i=${i}, then advance i.` });
          i++;
        }
      }
      [a[i], a[hi]] = [a[hi], a[i]];
      done.add(i);
      push(a, { cls: mk(done, { [i]: "found" }), msg: `Place the pivot at index ${i}. Everything left is smaller, everything right is ≥ ${pivot}.` });
      return i;
    }
    if (isSelect) {
      let lo = 0, hi = n - 1;
      while (lo <= hi) {
        if (lo === hi) { done.add(lo); push(a, { cls: { [lo]: "found" }, msg: `Only one candidate left → answer is <b>${a[lo]}</b>.` }); return fr; }
        const p = part(lo, hi);
        if (p === selectK) { push(a, { cls: { [p]: "found" }, msg: `Pivot landed exactly at index ${selectK} → answer is <b>${a[p]}</b>. Average O(n): n + n/2 + n/4 + … = 2n.` }); return fr; }
        if (p < selectK) { push(a, { cls: { [p]: "dim" }, msg: `${p} &lt; ${selectK} → the answer is to the right; discard the left side.` }); lo = p + 1; }
        else { push(a, { cls: { [p]: "dim" }, msg: `${p} &gt; ${selectK} → the answer is to the left; discard the right side.` }); hi = p - 1; }
      }
      return fr;
    }
    (function qs(lo, hi) {
      if (lo > hi) return;
      if (lo === hi) { done.add(lo); push(a, { cls: mk(done), msg: `Single element at ${lo} is in place.` }); return; }
      const p = part(lo, hi);
      qs(lo, p - 1); qs(p + 1, hi);
    })(0, n - 1);
    push(a, { cls: mk(all(n)), msg: "✅ Sorted. Average O(n log n); in-place with O(log n) recursion stack." });
    return fr;
  }

  AV.register("quick", base({
    title: "Quick sort (Lomuto)", complexity: "O(n log n) avg · O(n²) worst · O(log n) space",
    legend: [["pivot"], ["window", "Partition range"], ["cmp"], ["swap"], ["done", "Pivot in final place"]],
    frames: (a) => quickFrames(a),
  }));

  AV.register("quickselect", base({
    title: "Quickselect (k-th smallest)", complexity: "O(n) avg · O(n²) worst · O(1) space",
    legend: [["pivot"], ["cmp"], ["swap"], ["found"]],
    placeholder: "numbers | k (1-based), e.g. 7, 2, 9, 4 | 2",
    sample: () => ({ arr: [29, 10, 14, 37, 13, 5, 41, 22, 8, 33], k: 4 }),
    random: () => { const arr = U.randArray(10, 2, 45); return { arr, k: U.randInt(1, arr.length) }; },
    format: (x) => `${x.arr.join(", ")} | ${x.k}`,
    parse(s) { const [a, k] = s.split("|"); const arr = U.parseNums(a); const kk = Number(k); if (!(kk >= 1 && kk <= arr.length)) throw new Error("k must be between 1 and n"); return { arr, k: kk }; },
    frames: (x) => quickFrames(x.arr, x.k - 1),
  }));

  AV.register("heap", base({
    title: "Heap sort", complexity: "O(n log n) time · O(1) space · not stable",
    legend: [["active", "Parent"], ["cmp", "Children"], ["swap"], ["done"]],
    frames(a) {
      const { fr, push } = recorder(), n = a.length, done = new Set();
      push(a, { msg: "Step 1: turn the array into a <b>max-heap</b> (parent ≥ children; children of i are 2i+1 and 2i+2). Step 2: repeatedly swap the max (index 0) to the end and restore the heap." });
      function sift(i, size, phase) {
        while (true) {
          const l = 2 * i + 1, r = l + 1; let m = i;
          if (l >= size) return;
          push(a, { cls: mk(done, { [i]: "active", [l]: "cmp", ...(r < size ? { [r]: "cmp" } : {}) }), msg: `${phase}: parent a[${i}]=${a[i]} vs children ${a[l]}${r < size ? " and " + a[r] : ""}.` });
          if (a[l] > a[m]) m = l;
          if (r < size && a[r] > a[m]) m = r;
          if (m === i) { push(a, { cls: mk(done, { [i]: "found" }), msg: "Parent is the largest → heap property holds here." }); return; }
          [a[i], a[m]] = [a[m], a[i]];
          push(a, { cls: mk(done, { [i]: "swap", [m]: "swap" }), msg: `Swap the parent with its larger child (${a[i]}), then keep sifting down.` });
          i = m;
        }
      }
      for (let i = Math.floor(n / 2) - 1; i >= 0; i--) sift(i, n, "Build heap");
      push(a, { cls: { 0: "found" }, msg: `Max-heap built in O(n). The maximum <b>${a[0]}</b> is at the root.` });
      for (let end = n - 1; end > 0; end--) {
        [a[0], a[end]] = [a[end], a[0]];
        done.add(end);
        push(a, { cls: mk(done, { 0: "swap", [end]: "swap" }), msg: `Move the max ${a[end]} to index ${end} (final). Shrink the heap to size ${end}.` });
        sift(0, end, "Restore heap");
      }
      push(a, { cls: mk(all(n)), msg: "✅ Sorted in place with a guaranteed O(n log n)." });
      return fr;
    },
  }));

  AV.register("counting", base({
    title: "Counting sort", complexity: "O(n + k) time · O(k) space · stable",
    legend: [["active"], ["swap", "Written"], ["done"]],
    sample: () => [4, 2, 2, 8, 3, 3, 1, 7, 5, 2],
    random: () => U.randArray(10, 0, 9),
    placeholder: "small non-negative integers (0–15)",
    parse(s) { const a = U.parseNums(s); if (a.some((x) => x < 0 || x > 15 || !Number.isInteger(x))) throw new Error("Use integers from 0 to 15"); return a; },
    frames(a) {
      const { fr, push } = recorder(), max = Math.max(...a), cnt = new Array(max + 1).fill(0), out = new Array(a.length).fill(null);
      const aux = (cc = {}, oc = {}) => [{ label: "count", arr: cnt.slice(), cls: cc, ptr: Object.fromEntries(cnt.map((_, i) => [i, i])) }, { label: "output", arr: out.slice(), cls: oc }];
      push(a, { aux: aux(), msg: `No comparisons: count how many times each value 0..${max} occurs, then compute positions from the counts.` });
      a.forEach((x, i) => { cnt[x]++; push(a, { cls: { [i]: "active" }, aux: aux({ [x]: "active" }), msg: `Count ${x}: count[${x}] = ${cnt[x]}.` }); });
      for (let v = 1; v <= max; v++) { cnt[v] += cnt[v - 1]; push(a, { aux: aux({ [v]: "cmp" }), msg: `Prefix sum: count[${v}] = ${cnt[v]} → values ≤ ${v} end before position ${cnt[v]}.` }); }
      for (let i = a.length - 1; i >= 0; i--) {
        const x = a[i]; const pos = --cnt[x]; out[pos] = x;
        push(a, { cls: { [i]: "active" }, aux: aux({ [x]: "cmp" }, { [pos]: "swap" }), msg: `Scan from the right (keeps it stable): place ${x} at output[${pos}].` });
      }
      out.forEach((v, i) => { a[i] = v; });
      push(a, { cls: mk(all(a.length)), aux: aux({}, Object.fromEntries(out.map((_, i) => [i, "done"]))), msg: "✅ Sorted in O(n + k). Great when the value range k is small." });
      return fr;
    },
  }));

  AV.register("radix", base({
    title: "Radix sort (LSD)", complexity: "O(d·(n + b)) time · O(n + b) space · stable",
    legend: [["active"], ["done"]],
    sample: () => [170, 45, 75, 90, 802, 24, 2, 66],
    random: () => U.randArray(8, 1, 999),
    placeholder: "non-negative integers",
    parse(s) { const a = U.parseNums(s); if (a.some((x) => x < 0 || !Number.isInteger(x))) throw new Error("Use non-negative integers"); return a; },
    frames(a) {
      const { fr, push } = recorder(), max = Math.max(...a);
      push(a, { msg: "Sort by the <b>last digit</b>, then the tens digit, then hundreds… Each pass is a stable bucket distribution, so earlier passes are never undone." });
      for (let exp = 1; Math.floor(max / exp) > 0; exp *= 10) {
        const buckets = Array.from({ length: 10 }, () => []);
        const place = exp === 1 ? "ones" : exp === 10 ? "tens" : exp === 100 ? "hundreds" : `10^${Math.log10(exp)}`;
        const aux = (hl) => buckets.map((b, d) => ({ label: `digit ${d}`, arr: b.slice(), cls: hl === d ? { [b.length - 1]: "active" } : {} })).filter((r, d) => r.arr.length || d === hl);
        a.forEach((x, i) => {
          const d = Math.floor(x / exp) % 10; buckets[d].push(x);
          push(a, { cls: { [i]: "active" }, aux: aux(d), msg: `${place} digit of ${x} is <b>${d}</b> → bucket ${d}.` });
        });
        let k = 0; buckets.forEach((b) => b.forEach((x) => { a[k++] = x; }));
        push(a, { aux: aux(-1), msg: `Collect buckets 0→9 in order. Array is now sorted by the ${place} digit.` });
      }
      push(a, { cls: mk(all(a.length)), msg: "✅ Sorted. d passes over n numbers with base b = 10." });
      return fr;
    },
  }));

  AV.register("bucket", base({
    title: "Bucket sort", complexity: "O(n + k) avg · O(n²) worst · O(n) space",
    legend: [["active"], ["done"]],
    sample: () => [42, 32, 33, 52, 37, 47, 51, 12, 7, 88, 64, 25],
    random: () => U.randArray(12, 0, 99),
    placeholder: "integers 0–99",
    parse(s) { const a = U.parseNums(s); if (a.some((x) => x < 0 || x > 99)) throw new Error("Use values from 0 to 99"); return a; },
    frames(a) {
      const { fr, push } = recorder(), k = 5, buckets = Array.from({ length: k }, () => []);
      const aux = (hl) => buckets.map((b, i) => ({ label: `${i * 20}–${i * 20 + 19}`, arr: b.slice(), cls: hl === i ? { [b.length - 1]: "active" } : {} }));
      push(a, { aux: aux(), msg: "Spread values into ranges (buckets), sort each small bucket, then concatenate. Fast when the input is uniformly distributed." });
      a.forEach((x, i) => { const b = Math.min(k - 1, Math.floor(x / 20)); buckets[b].push(x); push(a, { cls: { [i]: "active" }, aux: aux(b), msg: `${x} goes to bucket ${b} (${b * 20}–${b * 20 + 19}).` }); });
      buckets.forEach((b, i) => { b.sort((p, q) => p - q); push(a, { aux: aux(-1), msg: `Sort bucket ${i} with insertion sort → [${b.join(", ")}].` }); });
      let t = 0; buckets.forEach((b) => b.forEach((x) => { a[t++] = x; }));
      push(a, { cls: mk(all(a.length)), aux: aux(-1), msg: "✅ Concatenate the buckets in order." });
      return fr;
    },
  }));
})();
