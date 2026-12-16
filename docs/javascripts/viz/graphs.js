/* Graph, tree, linked list, heap and union-find animations. */
(function () {
  const AV = window.AlgoViz, U = AV.util;

  /* ---------------- sample graphs (coordinates in a 100×60 box) ---------------- */
  const UND_NODES = [
    { id: "A", x: 6, y: 30 }, { id: "B", x: 28, y: 6 }, { id: "C", x: 28, y: 54 }, { id: "D", x: 52, y: 30 },
    { id: "E", x: 74, y: 6 }, { id: "F", x: 74, y: 54 }, { id: "G", x: 96, y: 30 },
  ];
  const UND_EDGES = () => [
    ["A", "B", 4], ["A", "C", 3], ["B", "C", 1], ["B", "D", 2], ["C", "D", 4], ["C", "F", 7],
    ["B", "E", 6], ["D", "E", 3], ["D", "F", 2], ["E", "G", 2], ["F", "G", 5],
  ].map(([u, v, w]) => ({ u, v, w }));
  const DAG_NODES = [
    { id: "A", x: 6, y: 14 }, { id: "B", x: 6, y: 46 }, { id: "C", x: 34, y: 6 }, { id: "D", x: 34, y: 54 },
    { id: "E", x: 62, y: 30 }, { id: "F", x: 82, y: 8 }, { id: "G", x: 94, y: 50 },
  ];
  const DAG_EDGES = [["A", "C"], ["A", "D"], ["B", "D"], ["C", "E"], ["D", "E"], ["C", "F"], ["E", "F"], ["E", "G"], ["F", "G"]].map(([u, v]) => ({ u, v, directed: true }));

  function adj(nodes, edges, directed) {
    const g = {}; nodes.forEach((n) => { g[n.id] = []; });
    edges.forEach((e) => { g[e.u].push({ to: e.v, w: e.w }); if (!directed && !e.directed) g[e.v].push({ to: e.u, w: e.w }); });
    Object.values(g).forEach((l) => l.sort((p, q) => (p.to < q.to ? -1 : 1)));
    return g;
  }
  const ek = (u, v) => u + "-" + v;
  const randomWeights = () => UND_EDGES().map((e) => ({ ...e, w: U.randInt(1, 9) }));
  const parseStart = (nodes) => (s) => { s = s.trim().toUpperCase(); if (!nodes.some((n) => n.id === s)) throw new Error("Start must be one of " + nodes.map((n) => n.id).join(", ")); return { start: s, edges: UND_EDGES() }; };

  const graphDef = (extra) => Object.assign({
    renderer: "graph", input: "text", placeholder: "start node, e.g. A",
    sample: () => ({ start: "A", edges: UND_EDGES() }),
    random: () => ({ start: UND_NODES[U.randInt(0, 6)].id, edges: randomWeights() }),
    format: (x) => x.start, parse: parseStart(UND_NODES),
    legend: [["active"], ["frontier"], ["visited"], ["path", "Tree / chosen edge"]],
  }, extra);

  AV.register("bfs", graphDef({
    title: "Breadth-first search (BFS)", complexity: "O(V + E) time · O(V) space",
    frames({ start, edges }) {
      const g = adj(UND_NODES, edges), fr = [], nodeCls = {}, edgeCls = {}, dist = { [start]: 0 }, q = [start], order = [];
      const push = (msg, extra = {}) => fr.push({ nodes: UND_NODES, edges: edges.map(({ u, v }) => ({ u, v })), nodeCls: { ...nodeCls, ...(extra.nodeCls || {}) }, edgeCls: { ...edgeCls, ...(extra.edgeCls || {}) }, note: Object.fromEntries(Object.entries(dist).map(([k, d]) => [k, "d=" + d])), msg, panels: [{ label: "queue", items: q.slice() }, { label: "visit order", items: order.slice() }] });
      nodeCls[start] = "frontier";
      push(`Start at <b>${start}</b>. Explore in layers: everything 1 edge away, then 2 edges away… A queue (FIFO) keeps that order.`);
      while (q.length) {
        const u = q.shift(); nodeCls[u] = "active"; order.push(u);
        push(`Dequeue <b>${u}</b> (distance ${dist[u]}). Look at its neighbours.`);
        for (const { to } of g[u]) {
          if (dist[to] === undefined) {
            dist[to] = dist[u] + 1; q.push(to); nodeCls[to] = "frontier"; edgeCls[ek(u, to)] = "path";
            push(`${to} is new → mark it and enqueue (distance ${dist[to]}). Marking on enqueue prevents duplicates.`, { edgeCls: { [ek(u, to)]: "path" } });
          } else push(`${to} already seen → skip.`, { edgeCls: { [ek(u, to)]: edgeCls[ek(u, to)] || edgeCls[ek(to, u)] || "active" } });
        }
        nodeCls[u] = "visited";
      }
      push(`✅ Done. Green edges form the BFS tree; d = fewest edges from ${start} (shortest path in an unweighted graph).`);
      return fr;
    },
  }));

  AV.register("dfs", graphDef({
    title: "Depth-first search (DFS)", complexity: "O(V + E) time · O(V) space",
    legend: [["active"], ["frontier", "On the recursion stack"], ["visited", "Finished"], ["path", "Tree edge"]],
    frames({ start, edges }) {
      const g = adj(UND_NODES, edges), fr = [], nodeCls = {}, edgeCls = {}, stack = [], order = [], seen = new Set();
      const push = (msg) => fr.push({ nodes: UND_NODES, edges: edges.map(({ u, v }) => ({ u, v })), nodeCls: { ...nodeCls }, edgeCls: { ...edgeCls }, msg, panels: [{ label: "call stack", items: stack.slice() }, { label: "visit order", items: order.slice() }] });
      push(`Go as <b>deep</b> as possible before backing up. Recursion (or an explicit stack) remembers where to return.`);
      (function visit(u, parent) {
        seen.add(u); stack.push(u); order.push(u); nodeCls[u] = "active";
        if (parent) edgeCls[ek(parent, u)] = "path";
        push(`Visit <b>${u}</b>${parent ? ` (came from ${parent})` : ""}.`);
        for (const { to } of g[u]) {
          if (!seen.has(to)) { nodeCls[u] = "frontier"; visit(to, u); nodeCls[u] = "active"; push(`Back at <b>${u}</b>; continue with its next neighbour.`); }
        }
        stack.pop(); nodeCls[u] = "visited";
        push(`All neighbours of ${u} done → backtrack.`);
      })(start, null);
      push(`✅ DFS order: ${order.join(" → ")}. Used for connectivity, cycle detection, topological sort and backtracking.`);
      return fr;
    },
  }));

  AV.register("dijkstra", graphDef({
    title: "Dijkstra's shortest paths", complexity: "O((V + E) log V) time · O(V) space",
    legend: [["active", "Settled now"], ["frontier", "Tentative distance"], ["visited", "Settled"], ["path", "Shortest-path tree"], ["active", "Relaxing edge"]],
    frames({ start, edges }) {
      const g = adj(UND_NODES, edges), fr = [], dist = {}, prev = {}, done = new Set(), nodeCls = {};
      UND_NODES.forEach((n) => { dist[n.id] = Infinity; }); dist[start] = 0;
      const pqItems = () => UND_NODES.filter((n) => !done.has(n.id) && dist[n.id] < Infinity).sort((a, b) => dist[a.id] - dist[b.id]).map((n) => `${n.id}:${dist[n.id]}`);
      const tree = () => { const c = {}; Object.entries(prev).forEach(([v, u]) => { c[ek(u, v)] = "path"; }); return c; };
      const push = (msg, extraEdge = {}) => fr.push({ nodes: UND_NODES, edges, nodeCls: { ...nodeCls }, edgeCls: { ...tree(), ...extraEdge }, note: Object.fromEntries(UND_NODES.map((n) => [n.id, dist[n.id] === Infinity ? "∞" : dist[n.id]])), msg, panels: [{ label: "min-heap", items: pqItems() }] });
      nodeCls[start] = "frontier";
      push(`Distances start at ∞ except <b>${start} = 0</b>. Repeatedly settle the closest unsettled node, then relax its edges.`);
      while (true) {
        let u = null;
        UND_NODES.forEach((n) => { if (!done.has(n.id) && dist[n.id] < Infinity && (u === null || dist[n.id] < dist[u])) u = n.id; });
        if (u === null) break;
        done.add(u); nodeCls[u] = "active";
        push(`Pop <b>${u}</b> (distance ${dist[u]}). It is final: with non-negative weights nothing can reach it more cheaply later.`);
        for (const { to, w } of g[u]) {
          if (done.has(to)) continue;
          const nd = dist[u] + w;
          if (nd < dist[to]) {
            const old = dist[to]; dist[to] = nd; prev[to] = u; nodeCls[to] = "frontier";
            push(`Relax ${u}→${to}: ${dist[u]} + ${w} = ${nd} &lt; ${old === Infinity ? "∞" : old} → update ${to} to <b>${nd}</b>.`, { [ek(u, to)]: "active" });
          } else push(`Relax ${u}→${to}: ${dist[u]} + ${w} = ${nd} ≥ ${dist[to]} → no change.`, { [ek(u, to)]: "bad" });
        }
        nodeCls[u] = "visited";
      }
      push(`✅ Shortest distances from ${start}: ${UND_NODES.map((n) => `${n.id}=${dist[n.id]}`).join(", ")}.`);
      return fr;
    },
  }));

  const BF_NODES = [
    { id: "A", x: 6, y: 30 }, { id: "B", x: 32, y: 6 }, { id: "C", x: 32, y: 30 }, { id: "D", x: 32, y: 54 },
    { id: "E", x: 64, y: 14 }, { id: "F", x: 64, y: 50 }, { id: "G", x: 94, y: 30 },
  ];
  const BF_EDGES = [["A", "B", 6], ["A", "C", 5], ["A", "D", 5], ["C", "B", -2], ["D", "C", -2], ["B", "E", -1], ["C", "E", 1], ["D", "F", -1], ["E", "G", 3], ["F", "G", 3]]
    .map(([u, v, w]) => ({ u, v, w, directed: true }));

  AV.register("bellmanford", {
    title: "Bellman-Ford (negative edges)", renderer: "graph", input: "none", complexity: "O(V·E) time · O(V) space",
    legend: [["active", "Relaxing"], ["path", "Shortest-path tree"]],
    sample: () => null,
    frames() {
      const fr = [], dist = {}, prev = {};
      BF_NODES.forEach((n) => { dist[n.id] = Infinity; }); dist.A = 0;
      const tree = () => { const c = {}; Object.entries(prev).forEach(([v, u]) => { c[ek(u, v)] = "path"; }); return c; };
      const push = (msg, extra = {}, nodeCls = {}) => fr.push({ nodes: BF_NODES, edges: BF_EDGES, nodeCls, edgeCls: { ...tree(), ...extra }, note: Object.fromEntries(BF_NODES.map((n) => [n.id, dist[n.id] === Infinity ? "∞" : dist[n.id]])), msg });
      push("Directed graph with <b>negative</b> weights (Dijkstra would fail). Relax <b>every edge</b> V − 1 times; a shortest path has at most V − 1 edges.");
      for (let round = 1; round < BF_NODES.length; round++) {
        let changed = false;
        push(`Round ${round} of ${BF_NODES.length - 1}: relax all ${BF_EDGES.length} edges.`);
        for (const e of BF_EDGES) {
          if (dist[e.u] === Infinity) continue;
          const nd = dist[e.u] + e.w;
          if (nd < dist[e.v]) { const old = dist[e.v]; dist[e.v] = nd; prev[e.v] = e.u; changed = true; push(`${e.u}→${e.v} (${e.w}): ${dist[e.u]} + ${e.w} = ${nd} &lt; ${old === Infinity ? "∞" : old} → update.`, { [ek(e.u, e.v)]: "active" }, { [e.v]: "active" }); }
        }
        if (!changed) { push(`No distance changed in round ${round} → stop early.`); break; }
      }
      push("One more pass would detect a negative cycle (any further improvement). None here.");
      push(`✅ Distances from A: ${BF_NODES.map((n) => `${n.id}=${dist[n.id]}`).join(", ")}.`);
      return fr;
    },
  });

  AV.register("topo", {
    title: "Topological sort (Kahn's algorithm)", renderer: "graph", input: "none", complexity: "O(V + E) time · O(V) space",
    legend: [["frontier", "In-degree 0 (queue)"], ["active", "Taken"], ["visited", "In the order"], ["dim", "Removed edge"]],
    sample: () => null,
    frames() {
      const fr = [], indeg = {}, nodeCls = {}, edgeCls = {}, order = [];
      DAG_NODES.forEach((n) => { indeg[n.id] = 0; });
      DAG_EDGES.forEach((e) => { indeg[e.v]++; });
      const q = DAG_NODES.filter((n) => indeg[n.id] === 0).map((n) => n.id);
      q.forEach((v) => { nodeCls[v] = "frontier"; });
      const push = (msg) => fr.push({ nodes: DAG_NODES, edges: DAG_EDGES, nodeCls: { ...nodeCls }, edgeCls: { ...edgeCls }, note: Object.fromEntries(Object.entries(indeg).map(([k, d]) => [k, "in=" + d])), msg, panels: [{ label: "queue", items: q.slice() }, { label: "order", items: order.slice() }] });
      push("Arrows are dependencies (A before C). Start with every task that has <b>in-degree 0</b> (no prerequisites).");
      while (q.length) {
        const u = q.shift(); order.push(u); nodeCls[u] = "active";
        push(`Take <b>${u}</b> and append it to the order. Remove its outgoing edges.`);
        DAG_EDGES.filter((e) => e.u === u).forEach((e) => {
          indeg[e.v]--; edgeCls[ek(e.u, e.v)] = "dim";
          if (indeg[e.v] === 0) { q.push(e.v); nodeCls[e.v] = "frontier"; push(`${e.v}'s in-degree drops to 0 → all its prerequisites are done; enqueue it.`); }
          else push(`${e.v}'s in-degree drops to ${indeg[e.v]}.`);
        });
        nodeCls[u] = "visited";
      }
      push(order.length === DAG_NODES.length ? `✅ Topological order: <b>${order.join(" → ")}</b>.` : "❌ Some nodes never reached in-degree 0 → the graph has a cycle.");
      return fr;
    },
  });

  const CYC_NODES = [{ id: "A", x: 6, y: 30 }, { id: "B", x: 30, y: 8 }, { id: "C", x: 56, y: 8 }, { id: "D", x: 56, y: 52 }, { id: "E", x: 30, y: 52 }, { id: "F", x: 86, y: 30 }];
  const CYC_EDGES = [["A", "B"], ["B", "C"], ["C", "F"], ["C", "D"], ["D", "E"], ["E", "B"]].map(([u, v]) => ({ u, v, directed: true }));
  AV.register("cycle", {
    title: "Cycle detection (DFS, 3 colours)", renderer: "graph", input: "none", complexity: "O(V + E) time · O(V) space",
    legend: [["frontier", "Gray: on the stack"], ["visited", "Black: finished"], ["bad", "Back edge = cycle"]],
    sample: () => null,
    frames() {
      const fr = [], color = {}, nodeCls = {}, edgeCls = {}, g = adj(CYC_NODES, CYC_EDGES, true), stack = [];
      const push = (msg) => fr.push({ nodes: CYC_NODES, edges: CYC_EDGES, nodeCls: { ...nodeCls }, edgeCls: { ...edgeCls }, msg, panels: [{ label: "recursion stack", items: stack.slice() }] });
      push("White = unvisited, <b>gray</b> = on the current DFS path, black = finished. An edge into a <b>gray</b> node closes a cycle.");
      let found = false;
      (function visit(u) {
        color[u] = 1; nodeCls[u] = "frontier"; stack.push(u); push(`Enter ${u} (gray).`);
        for (const { to } of g[u]) {
          if (found) return;
          if (color[to] === 1) { edgeCls[ek(u, to)] = "bad"; nodeCls[to] = "bad"; found = true; push(`Edge ${u}→${to} points to a <b>gray</b> node that is still on the stack → ❌ cycle: ${stack.slice(stack.indexOf(to)).join(" → ")} → ${to}.`); return; }
          if (!color[to]) { edgeCls[ek(u, to)] = "path"; visit(to); }
        }
        if (found) return;
        color[u] = 2; nodeCls[u] = "visited"; stack.pop(); push(`Leave ${u} (black).`);
      })("A");
      if (!found) push("✅ No back edge → the graph is acyclic.");
      return fr;
    },
  });

  AV.register("bipartite", graphDef({
    title: "Bipartite check (BFS 2-colouring)", complexity: "O(V + E) time · O(V) space", input: "none",
    legend: [["frontier", "Colour 1"], ["visited", "Colour 2"], ["bad", "Conflict"]],
    sample: () => ({ start: "A", edges: [["A", "B"], ["A", "C"], ["B", "D"], ["C", "D"], ["D", "E"], ["D", "F"], ["E", "G"], ["F", "G"]].map(([u, v]) => ({ u, v })) }),
    random: undefined,
    frames({ edges }) {
      const g = adj(UND_NODES, edges), fr = [], col = {}, nodeCls = {}, edgeCls = {}, q = ["A"];
      const push = (msg) => fr.push({ nodes: UND_NODES, edges, nodeCls: { ...nodeCls }, edgeCls: { ...edgeCls }, msg, panels: [{ label: "queue", items: q.slice() }] });
      col.A = 0; nodeCls.A = "frontier";
      push("Colour the start node, then give every neighbour the <b>opposite</b> colour. A neighbour with the <b>same</b> colour means an odd cycle → not bipartite.");
      let ok = true;
      while (q.length && ok) {
        const u = q.shift();
        for (const { to } of g[u]) {
          if (col[to] === undefined) { col[to] = 1 - col[u]; nodeCls[to] = col[to] ? "visited" : "frontier"; q.push(to); edgeCls[ek(u, to)] = "path"; push(`${to} gets the opposite colour of ${u}.`); }
          else if (col[to] === col[u]) { edgeCls[ek(u, to)] = "bad"; nodeCls[to] = "bad"; ok = false; push(`❌ ${u} and ${to} share a colour → not bipartite.`); break; }
        }
      }
      if (ok) push("✅ Every edge joins two different colours → the graph is bipartite.");
      return fr;
    },
  }));

  AV.register("prim", graphDef({
    title: "Prim's minimum spanning tree", complexity: "O(E log V) time · O(V) space",
    legend: [["visited", "In the tree"], ["active", "Candidate edge"], ["path", "MST edge"], ["bad", "Skipped (cycle)"]],
    frames({ start, edges }) {
      const fr = [], inTree = new Set([start]), nodeCls = { [start]: "visited" }, mst = {}; let cost = 0;
      const cands = () => edges.filter((e) => inTree.has(e.u) !== inTree.has(e.v)).sort((a, b) => a.w - b.w);
      const push = (msg, extra = {}) => fr.push({ nodes: UND_NODES, edges, nodeCls: { ...nodeCls }, edgeCls: { ...mst, ...extra }, msg, panels: [{ label: "crossing edges (heap)", items: cands().map((e) => `${e.u}${e.v}:${e.w}`) }, { label: "cost", items: [cost] }] });
      push(`Grow one tree from <b>${start}</b>. Always add the cheapest edge leaving the tree (the "cut property").`);
      while (inTree.size < UND_NODES.length) {
        const c = cands(); if (!c.length) break;
        const e = c[0], nv = inTree.has(e.u) ? e.v : e.u;
        push(`Cheapest crossing edge is ${e.u}–${e.v} (${e.w}).`, { [ek(e.u, e.v)]: "active" });
        mst[ek(e.u, e.v)] = "path"; inTree.add(nv); nodeCls[nv] = "visited"; cost += e.w;
        push(`Add it; ${nv} joins the tree. Total cost <b>${cost}</b>.`);
      }
      push(`✅ MST cost = <b>${cost}</b> with ${UND_NODES.length - 1} edges.`);
      return fr;
    },
  }));

  AV.register("kruskal", graphDef({
    title: "Kruskal's minimum spanning tree", complexity: "O(E log E) time · O(V) space", input: "none",
    legend: [["active", "Considering"], ["path", "MST edge"], ["bad", "Would form a cycle"]],
    random: () => ({ start: "A", edges: randomWeights() }),
    frames({ edges }) {
      const fr = [], parent = {}, mst = {}, sorted = edges.slice().sort((a, b) => a.w - b.w); let cost = 0, used = 0;
      UND_NODES.forEach((n) => { parent[n.id] = n.id; });
      const find = (x) => (parent[x] === x ? x : (parent[x] = find(parent[x])));
      const comps = () => { const m = {}; UND_NODES.forEach((n) => { const r = find(n.id); (m[r] = m[r] || []).push(n.id); }); return Object.values(m).map((c) => "{" + c.join("") + "}"); };
      const push = (msg, extra = {}) => fr.push({ nodes: UND_NODES, edges, edgeCls: { ...mst, ...extra }, msg, panels: [{ label: "sorted edges", items: sorted.map((e) => `${e.u}${e.v}:${e.w}`) }, { label: "components (DSU)", items: comps() }, { label: "cost", items: [cost] }] });
      push("Sort all edges by weight. Take each edge unless it connects two nodes already in the same component (Union-Find answers that in ~O(1)).");
      for (const e of sorted) {
        if (used === UND_NODES.length - 1) break;
        const ru = find(e.u), rv = find(e.v);
        if (ru === rv) { push(`${e.u}–${e.v} (${e.w}): ${e.u} and ${e.v} are already connected → skip (it would form a cycle).`, { [ek(e.u, e.v)]: "bad" }); continue; }
        parent[ru] = rv; mst[ek(e.u, e.v)] = "path"; cost += e.w; used++;
        push(`${e.u}–${e.v} (${e.w}): different components → union them and add the edge. Cost <b>${cost}</b>.`, { [ek(e.u, e.v)]: "path" });
      }
      push(`✅ MST cost = <b>${cost}</b>. Same total as Prim, a different construction order.`);
      return fr;
    },
  }));

  AV.register("floyd", {
    title: "Floyd-Warshall all-pairs", renderer: "cells", input: "none", complexity: "O(V³) time · O(V²) space",
    legend: [["pivot", "Via row/column k"], ["active", "Updated"], ["cmp", "Checked"]],
    sample: () => null,
    frames() {
      const names = ["A", "B", "C", "D"], INF = "∞";
      const d = [[0, 3, INF, 7], [8, 0, 2, INF], [5, INF, 0, 1], [2, INF, INF, 0]];
      const v = (x) => (x === INF ? Infinity : x), fr = [];
      const push = (cls, msg) => fr.push({ grid: d.map((r) => r.slice()), rowLabels: names, colLabels: names, cls, msg });
      push({}, "dist[i][j] starts as the direct edge weight. For each intermediate node <b>k</b>, ask: is going i → k → j shorter than i → j?");
      for (let k = 0; k < 4; k++) {
        const kc = {}; for (let t = 0; t < 4; t++) { kc[k + "," + t] = "pivot"; kc[t + "," + k] = "pivot"; }
        push(kc, `Allow paths through <b>${names[k]}</b> (k = ${k}).`);
        for (let i = 0; i < 4; i++) for (let j = 0; j < 4; j++) {
          if (i === k || j === k || i === j) continue;
          const via = v(d[i][k]) + v(d[k][j]);
          if (via < v(d[i][j])) {
            const old = d[i][j]; d[i][j] = via;
            push({ ...kc, [i + "," + j]: "active", [i + "," + k]: "cmp", [k + "," + j]: "cmp" }, `${names[i]}→${names[k]}→${names[j]} = ${v(d[i][k])} + ${v(d[k][j])} = ${via} &lt; ${old} → update dist[${names[i]}][${names[j]}].`);
          }
        }
      }
      push({}, "✅ All-pairs shortest distances. Three nested loops with k outermost.");
      return fr;
    },
  });

  /* ---------------- trees ---------------- */
  function bstInsert(root, v) {
    if (!root) return { v, l: null, r: null };
    if (v < root.v) root.l = bstInsert(root.l, v); else if (v > root.v) root.r = bstInsert(root.r, v);
    return root;
  }
  function layout(root) {
    const nodes = [], edges = []; let idx = 0, depthMax = 0;
    (function walk(n, d) { if (!n) return; walk(n.l, d + 1); n.x = idx++; n.d = d; depthMax = Math.max(depthMax, d); walk(n.r, d + 1); })(root, 0);
    const total = Math.max(1, idx - 1);
    (function walk(n) {
      if (!n) return;
      nodes.push({ id: String(n.v), label: n.v, x: idx === 1 ? 50 : (n.x / total) * 100, y: depthMax ? (n.d / depthMax) * 56 + 2 : 30 });
      [n.l, n.r].forEach((c) => { if (c) { edges.push({ u: String(n.v), v: String(c.v) }); walk(c); } });
    })(root);
    return { nodes, edges };
  }
  const treeInput = {
    renderer: "graph", input: "array", placeholder: "values inserted into a BST",
    sample: () => [50, 30, 70, 20, 40, 60, 80, 35, 65],
    random: () => [...new Set(U.randArray(9, 1, 99))],
    format: (a) => a.join(", "),
    parse(s) { const a = [...new Set(U.parseNums(s))]; if (a.length > 15) throw new Error("Use at most 15 distinct values"); return a; },
  };

  const traversal = (kind, title, desc) => AV.register(kind, Object.assign({}, treeInput, {
    title, complexity: "O(n) time · O(h) space" + (kind === "levelorder" ? " (O(w) queue)" : ""),
    legend: [["active"], ["visited", "Output"]],
    frames(vals) {
      let root = null; vals.forEach((v) => { root = bstInsert(root, v); });
      const { nodes, edges } = layout(root), fr = [], nodeCls = {}, out = [];
      const push = (msg, cur) => fr.push({ nodes, edges, nodeCls: { ...nodeCls, ...(cur !== undefined ? { [cur]: "active" } : {}) }, msg, panels: [{ label: "output", items: out.slice() }] });
      push(desc);
      const emit = (n) => { out.push(n.v); nodeCls[n.v] = "visited"; push(`Output <b>${n.v}</b>.`, n.v); };
      if (kind === "levelorder") {
        const q = [root];
        while (q.length) {
          const size = q.length; push(`New level with ${size} node(s): ${q.map((n) => n.v).join(", ")}.`);
          for (let i = 0; i < size; i++) { const n = q.shift(); emit(n); if (n.l) q.push(n.l); if (n.r) q.push(n.r); }
        }
      } else {
        (function rec(n) {
          if (!n) return;
          push(`Arrive at ${n.v}.`, n.v);
          if (kind === "preorder") emit(n);
          rec(n.l);
          if (kind === "inorder") { push(`Left subtree of ${n.v} done.`, n.v); emit(n); }
          rec(n.r);
          if (kind === "postorder") { push(`Both subtrees of ${n.v} done.`, n.v); emit(n); }
        })(root);
      }
      push(`✅ ${title}: ${out.join(", ")}`);
      return fr;
    },
  }));
  traversal("preorder", "Preorder (Node, Left, Right)", "Preorder emits a node <b>before</b> its subtrees — used to copy or serialize a tree.");
  traversal("inorder", "Inorder (Left, Node, Right)", "Inorder emits left subtree, node, right subtree. On a BST this produces <b>sorted</b> order.");
  traversal("postorder", "Postorder (Left, Right, Node)", "Postorder emits a node <b>after</b> both subtrees — used for deleting trees and computing heights.");
  traversal("levelorder", "Level order (BFS)", "Level order visits the tree layer by layer with a queue.");

  AV.register("bstinsert", Object.assign({}, treeInput, {
    title: "BST insert & search", complexity: "O(h) per operation · O(log n) if balanced",
    placeholder: "values to insert | value to search",
    sample: () => ({ vals: [50, 30, 70, 20, 40, 60, 80, 35], t: 35 }),
    random: () => { const vals = [...new Set(U.randArray(9, 1, 99))]; return { vals, t: Math.random() < .7 ? vals[U.randInt(0, vals.length - 1)] : U.randInt(1, 99) }; },
    format: (x) => `${x.vals.join(", ")} | ${x.t}`,
    parse(s) { const [a, t] = s.split("|"); const vals = [...new Set(U.parseNums(a))]; if (vals.length > 15) throw new Error("Use at most 15 values"); const tt = Number(t); if (!Number.isFinite(tt)) throw new Error("Add a search value after |"); return { vals, t: tt }; },
    legend: [["cmp", "Comparing"], ["found"], ["path", "Search path"]],
    frames({ vals, t }) {
      const fr = []; let root = null;
      vals.forEach((v) => {
        root = bstInsert(root, v);
        const { nodes, edges } = layout(root), path = [];
        let n = root; while (n && n.v !== v) { path.push(n.v); n = v < n.v ? n.l : n.r; }
        const cls = {}; path.forEach((p) => { cls[p] = "cmp"; }); cls[v] = "found";
        fr.push({ nodes, edges, nodeCls: cls, msg: `Insert <b>${v}</b>: ${path.length ? path.map((p) => `${v} ${v < p ? "&lt;" : "&gt;"} ${p} → go ${v < p ? "left" : "right"}`).join("; ") + "; " : ""}empty spot → place it here.` });
      });
      const { nodes, edges } = layout(root), cls = {}, ecls = {};
      fr.push({ nodes, edges, msg: `Now search for <b>${t}</b>: at each node go left if smaller, right if larger.` });
      let n = root, prev = null;
      while (n) {
        cls[n.v] = "cmp"; if (prev !== null) ecls[ek(String(prev), String(n.v))] = "path";
        if (n.v === t) { cls[n.v] = "found"; fr.push({ nodes, edges, nodeCls: { ...cls }, edgeCls: { ...ecls }, msg: `✅ Found ${t}. Cost is the height h, not n.` }); return fr; }
        fr.push({ nodes, edges, nodeCls: { ...cls }, edgeCls: { ...ecls }, msg: `${t} ${t < n.v ? "&lt;" : "&gt;"} ${n.v} → go ${t < n.v ? "left" : "right"}.` });
        prev = n.v; n = t < n.v ? n.l : n.r;
      }
      fr.push({ nodes, edges, nodeCls: { ...cls }, edgeCls: { ...ecls }, msg: `❌ Reached an empty child → ${t} is not in the tree.` });
      return fr;
    },
  }));

  /* ---------------- binary heap (tree + array) ---------------- */
  function heapLayout(a) {
    const n = a.length, depthMax = Math.max(0, Math.floor(Math.log2(Math.max(1, n))));
    const nodes = a.map((v, i) => {
      const d = Math.floor(Math.log2(i + 1)), pos = i - (2 ** d - 1), slots = 2 ** d;
      return { id: "h" + i, label: v, x: ((pos + 0.5) / slots) * 100, y: depthMax ? (d / depthMax) * 56 + 2 : 30 };
    });
    const edges = []; for (let i = 1; i < n; i++) edges.push({ u: "h" + ((i - 1) >> 1), v: "h" + i });
    return { nodes, edges };
  }
  AV.register("heapops", {
    title: "Min-heap: insert (sift up) & poll (sift down)", renderer: "graph", input: "array", complexity: "O(log n) per operation",
    legend: [["active"], ["cmp"], ["swap", "Swapped"], ["found"]], placeholder: "values to insert",
    sample: () => [40, 20, 50, 10, 30, 5, 60], random: () => U.randArray(8, 1, 99), format: (a) => a.join(", "),
    parse(s) { const a = U.parseNums(s); if (a.length > 15) throw new Error("Use at most 15 values"); return a; },
    frames(vals) {
      const fr = [], a = [];
      const push = (cls, msg) => { const { nodes, edges } = heapLayout(a); const nc = {}; Object.entries(cls).forEach(([i, c]) => { nc["h" + i] = c; }); fr.push({ nodes, edges, nodeCls: nc, rows: [{ label: "array", arr: a.slice(), cls: { ...cls, ...Object.fromEntries(Object.entries(cls).map(([i, c]) => [i, c === "swap" ? "swap" : c])) }, ptr: Object.fromEntries(a.map((_, i) => [i, i])) }], msg }); };
      vals.forEach((v) => {
        a.push(v); let i = a.length - 1;
        push({ [i]: "active" }, `Insert <b>${v}</b> at the end (index ${i}), then sift it up while it is smaller than its parent (index (i−1)/2).`);
        while (i > 0) {
          const p = (i - 1) >> 1;
          if (a[p] <= a[i]) { push({ [i]: "found", [p]: "cmp" }, `Parent ${a[p]} ≤ ${a[i]} → heap property holds.`); break; }
          [a[p], a[i]] = [a[i], a[p]]; push({ [p]: "swap", [i]: "swap" }, `${a[p]} &lt; parent ${a[i]} → swap up.`); i = p;
        }
      });
      push({ 0: "found" }, `Minimum is always at the root: <b>${a[0]}</b>. Now poll it.`);
      const min = a[0]; a[0] = a[a.length - 1]; a.pop(); let i = 0;
      push({ 0: "active" }, `Removed ${min}. Move the last element ${a[0]} to the root and sift down.`);
      while (true) {
        const l = 2 * i + 1, r = l + 1; let m = i;
        if (l < a.length && a[l] < a[m]) m = l;
        if (r < a.length && a[r] < a[m]) m = r;
        if (m === i) { push({ [i]: "found" }, "Both children are larger → done. Heap restored in O(log n)."); break; }
        [a[i], a[m]] = [a[m], a[i]]; push({ [i]: "swap", [m]: "swap" }, `Swap with the smaller child ${a[i]}.`); i = m;
      }
      return fr;
    },
  });

  /* ---------------- linked list ---------------- */
  const listNodes = (vals) => vals.map((v, i) => ({ id: "n" + i, label: v, x: vals.length === 1 ? 50 : (i / (vals.length - 1)) * 100, y: 30 }));
  AV.register("listreverse", {
    title: "Reverse a linked list (iterative)", renderer: "graph", input: "array", complexity: "O(n) time · O(1) space",
    legend: [["active", "cur"], ["frontier", "prev"], ["cmp", "next"], ["path", "Reversed link"]], placeholder: "node values",
    sample: () => [1, 2, 3, 4, 5, 6], random: () => U.randArray(6, 1, 99), format: (a) => a.join(", "),
    parse(s) { const a = U.parseNums(s); if (a.length > 9) throw new Error("Use at most 9 nodes"); return a; },
    frames(vals) {
      const nodes = listNodes(vals), n = vals.length, next = vals.map((_, i) => (i + 1 < n ? i + 1 : null)), fr = [];
      let prev = null, cur = 0;
      const push = (msg, nx) => {
        const edges = [], edgeCls = {};
        next.forEach((t, i) => { if (t !== null) { edges.push({ u: "n" + i, v: "n" + t, directed: true }); if (t < i) edgeCls[ek("n" + i, "n" + t)] = "path"; } });
        const nodeCls = {}, note = {};
        if (prev !== null) { nodeCls["n" + prev] = "frontier"; note["n" + prev] = "prev"; }
        if (cur !== null) { nodeCls["n" + cur] = "active"; note["n" + cur] = "cur"; }
        if (nx !== undefined && nx !== null) { nodeCls["n" + nx] = "cmp"; note["n" + nx] = (note["n" + nx] ? note["n" + nx] + "," : "") + "next"; }
        fr.push({ nodes, edges, nodeCls, edgeCls, note, msg });
      };
      push("Three pointers: <b>prev</b> (reversed part), <b>cur</b> (node being processed), <b>next</b> (saved so we don't lose the rest of the list).");
      while (cur !== null) {
        const nx = next[cur];
        push(`1. Save next = ${nx === null ? "null" : vals[nx]}.`, nx);
        next[cur] = prev; push(`2. Point ${vals[cur]}.next back to ${prev === null ? "null" : vals[prev]}.`, nx);
        prev = cur; cur = nx; push(`3. Advance: prev = ${vals[prev]}, cur = ${cur === null ? "null" : vals[cur]}.`);
      }
      push(`✅ Reversed. New head = <b>${vals[prev]}</b>: ${vals.slice().reverse().join(" → ")} → null.`);
      return fr;
    },
  });

  AV.register("floydcycle", {
    title: "Floyd's cycle detection (tortoise & hare)", renderer: "graph", input: "none", complexity: "O(n) time · O(1) space",
    legend: [["frontier", "slow"], ["active", "fast"], ["found", "Cycle entry"]],
    sample: () => null,
    frames() {
      const vals = [1, 2, 3, 4, 5, 6, 7, 8], next = [1, 2, 3, 4, 5, 6, 7, 3];
      const pos = [[4, 30], [18, 30], [32, 30], [50, 8], [72, 8], [88, 30], [72, 52], [50, 52]];
      const nodes = vals.map((v, i) => ({ id: "n" + i, label: v, x: pos[i][0], y: pos[i][1] }));
      const edges = next.map((t, i) => ({ u: "n" + i, v: "n" + t, directed: true }));
      const fr = [];
      const push = (s, f, msg, extra = {}) => { const nodeCls = {}, note = {}; nodeCls["n" + s] = "frontier"; note["n" + s] = "slow"; nodeCls["n" + f] = "active"; note["n" + f] = s === f ? "slow,fast" : "fast"; Object.assign(nodeCls, extra); fr.push({ nodes, edges, nodeCls, note, msg }); };
      let s = 0, f = 0;
      push(s, f, "<b>slow</b> moves 1 step, <b>fast</b> moves 2. If there is a cycle, fast eventually laps slow and they meet inside it.");
      do { s = next[s]; f = next[next[f]]; push(s, f, `slow → ${vals[s]}, fast → ${vals[f]}.`); } while (s !== f);
      push(s, f, `They meet at ${vals[s]} → a cycle exists. Now reset one pointer to the head and move both 1 step at a time.`);
      let p = 0;
      while (p !== s) { p = next[p]; s = next[s]; push(p, s, `Move both one step: ${vals[p]} and ${vals[s]}.`); }
      push(p, p, `✅ They meet at <b>${vals[p]}</b> — the start of the cycle (because head→entry = k·cycle − meet→entry).`, { ["n" + p]: "found" });
      return fr;
    },
  });

  /* ---------------- union-find ---------------- */
  AV.register("unionfind", {
    title: "Union-Find with path compression", renderer: "graph", input: "none", complexity: "O(α(n)) amortized per operation",
    legend: [["active", "Root"], ["cmp", "On find path"], ["path", "Parent pointer"]],
    sample: () => null,
    frames() {
      const n = 8, parent = U.range(0, n), size = new Array(n).fill(1), fr = [];
      const nodes = U.range(0, n).map((i) => ({ id: "u" + i, label: i, x: (i % 4) * 30 + 5, y: i < 4 ? 10 : 50 }));
      const push = (msg, cls = {}) => {
        const edges = []; parent.forEach((p, i) => { if (p !== i) edges.push({ u: "u" + i, v: "u" + p, directed: true }); });
        const edgeCls = {}; edges.forEach((e) => { edgeCls[ek(e.u, e.v)] = "path"; });
        const nodeCls = {}; Object.entries(cls).forEach(([i, c]) => { nodeCls["u" + i] = c; });
        fr.push({ nodes, edges, edgeCls, nodeCls, rows: [{ label: "parent[]", arr: parent.slice(), ptr: Object.fromEntries(parent.map((_, i) => [i, i])) }], msg });
      };
      const find = (x, trail) => { while (parent[x] !== x) { trail.push(x); x = parent[x]; } return x; };
      push("Every node starts as its own set (its own root). Arrows point to the parent; the root identifies the set.");
      const ops = [["union", 0, 1], ["union", 2, 3], ["union", 0, 2], ["union", 4, 5], ["union", 6, 7], ["union", 4, 6], ["find", 3], ["union", 3, 7], ["find", 7]];
      ops.forEach(([op, a, b]) => {
        if (op === "find") {
          const trail = [], r = find(a, trail), cls = { [r]: "active" }; trail.forEach((t) => { cls[t] = "cmp"; });
          push(`find(${a}): follow parents ${[a, ...trail.slice(1), r].join(" → ")} to root <b>${r}</b>.`, cls);
          trail.forEach((t) => { parent[t] = r; });
          push(`Path compression: point every node on that path straight at root ${r}. Future finds are O(1).`, { [r]: "active" });
          return;
        }
        const ta = [], tb = [], ra = find(a, ta), rb = find(b, tb);
        if (ra === rb) { push(`union(${a}, ${b}): same root ${ra} → already connected.`, { [ra]: "active" }); return; }
        const [big, small] = size[ra] >= size[rb] ? [ra, rb] : [rb, ra];
        parent[small] = big; size[big] += size[small];
        push(`union(${a}, ${b}): roots ${ra} and ${rb}. Attach the smaller tree (root ${small}) under the larger (root ${big}) — union by size keeps trees shallow.`, { [big]: "active", [small]: "cmp" });
      });
      push("✅ Two operations, near-constant time each: α(n) ≤ 4 for any realistic n.");
      return fr;
    },
  });
})();
