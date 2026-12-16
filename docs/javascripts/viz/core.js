/* =========================================================================
   AlgoViz — step-by-step algorithm animation engine for the playbook.

   Usage in Markdown:
     <div class="algo-viz" data-algos="bubble,selection,insertion"></div>

   Each algorithm registers a definition:
     AlgoViz.register("bubble", {
       title, renderer: "bars" | "cells" | "graph" | "intervals",
       complexity, legend: [[cls, label], ...],
       input: "array" | "text" | "none",
       sample(), random(), parse(str), format(input),
       frames(input) -> [frame, ...]
     });

   A frame is a plain object. Common keys: msg (caption), panels ([{label, items}]),
   plus renderer-specific keys documented on each renderer below.
   ========================================================================= */
(function () {
  "use strict";

  const AlgoViz = (window.AlgoViz = window.AlgoViz || { algos: {}, renderers: {} });

  AlgoViz.register = function (id, def) { AlgoViz.algos[id] = def; };

  /* ---------------- helpers shared by algorithm files ---------------- */
  AlgoViz.util = {
    randInt: (lo, hi) => lo + Math.floor(Math.random() * (hi - lo + 1)),
    randArray(n = 10, lo = 3, hi = 40) { return Array.from({ length: n }, () => this.randInt(lo, hi)); },
    parseNums(str) {
      const nums = String(str).split(/[\s,]+/).filter(Boolean).map(Number);
      if (!nums.length || nums.some((x) => !Number.isFinite(x))) throw new Error("Enter numbers separated by commas");
      if (nums.length > 24) throw new Error("Use at most 24 numbers so the animation stays readable");
      return nums;
    },
    /** cls({0:"cmp"}, [3,4], "done") → merges indices into a class map */
    cls(base, idxs, name) {
      const out = Object.assign({}, base || {});
      (Array.isArray(idxs) ? idxs : [idxs]).forEach((i) => { if (i !== undefined && i !== null) out[i] = name; });
      return out;
    },
    range: (a, b) => Array.from({ length: Math.max(0, b - a) }, (_, i) => a + i),
  };

  /* ---------------- renderers ---------------- */

  /** bars: { arr, cls:{i:cls}, ptr:{i:"label"}, water:[...], aux:[{label, arr, cls, ptr}] } */
  AlgoViz.renderers.bars = function (stage, f) {
    const max = Math.max(1, ...f.arr.map((v) => Math.abs(v)), ...(f.water || []).map((w, i) => w + (f.arr[i] || 0)));
    let html = '<div class="av-bars">';
    f.arr.forEach((v, i) => {
      const h = Math.max(4, (Math.abs(v) / max) * 100);
      const water = f.water && f.water[i] ? (f.water[i] / max) * 100 : 0;
      const c = (f.cls && f.cls[i]) || "";
      const p = f.ptr && f.ptr[i] !== undefined ? `<span class="av-ptr">${f.ptr[i]}</span>` : '<span class="av-ptr"></span>';
      html += `<div class="av-col">
        <div class="av-bar-wrap">${water ? `<div class="av-water" style="height:${water}%;bottom:${h}%"></div>` : ""}
          <div class="av-bar ${c}" style="height:${h}%"><span>${v}</span></div></div>
        <span class="av-idx">${i}</span>${p}</div>`;
    });
    html += "</div>";
    (f.aux || []).forEach((row) => { html += renderRow(row); });
    stage.innerHTML = html;
  };

  function renderRow(row) {
    let h = `<div class="av-row"><span class="av-row-label">${row.label}</span><div class="av-row-cells">`;
    if (!row.arr.length) h += '<span class="av-empty">empty</span>';
    row.arr.forEach((v, i) => {
      const c = (row.cls && row.cls[i]) || "";
      const p = row.ptr && row.ptr[i] !== undefined ? `<i>${row.ptr[i]}</i>` : "";
      h += `<span class="av-cell ${c}">${v === null || v === undefined ? "" : v}${p}</span>`;
    });
    return h + "</div></div>";
  }

  /** cells: { grid:[[..]], cls:{"r,c":cls}, rowLabels, colLabels, rows:[{label, arr, cls, ptr}] } */
  AlgoViz.renderers.cells = function (stage, f) {
    let html = "";
    (f.rowsBefore || []).forEach((row) => { html += renderRow(row); });
    if (f.grid) {
      const cols = f.grid[0] ? f.grid[0].length : 0;
      const hasRowLabels = !!f.rowLabels;
      html += `<div class="av-grid" style="grid-template-columns:${hasRowLabels ? "auto " : ""}repeat(${cols}, minmax(2rem, 1fr))">`;
      if (f.colLabels) {
        if (hasRowLabels) html += '<span class="av-gl"></span>';
        f.colLabels.forEach((l) => { html += `<span class="av-gl">${l}</span>`; });
      }
      f.grid.forEach((r, ri) => {
        if (hasRowLabels) html += `<span class="av-gl">${f.rowLabels[ri]}</span>`;
        r.forEach((v, ci) => {
          const c = (f.cls && f.cls[ri + "," + ci]) || "";
          html += `<span class="av-gc ${c}">${v === null || v === undefined ? "" : v}</span>`;
        });
      });
      html += "</div>";
    }
    (f.rows || []).forEach((row) => { html += renderRow(row); });
    stage.innerHTML = html;
  };

  /** graph: { nodes:[{id,x,y,label}], edges:[{u,v,w,directed}], nodeCls, edgeCls:{"u-v":cls}, note:{id:text} }
      Coordinates are in a 100×60 box. */
  AlgoViz.renderers.graph = function (stage, f) {
    const pos = {};
    f.nodes.forEach((n) => { pos[n.id] = n; });
    let svg = '<svg class="av-graph" viewBox="-6 -6 112 72" preserveAspectRatio="xMidYMid meet">';
    svg += '<defs><marker id="av-arrow" viewBox="0 0 10 10" refX="10" refY="5" markerWidth="5" markerHeight="5" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="currentColor"/></marker></defs>';
    (f.edges || []).forEach((e) => {
      const a = pos[e.u], b = pos[e.v];
      if (!a || !b) return;
      const key = e.u + "-" + e.v, rkey = e.v + "-" + e.u;
      const c = (f.edgeCls && (f.edgeCls[key] || (!e.directed && f.edgeCls[rkey]))) || "";
      const dx = b.x - a.x, dy = b.y - a.y, len = Math.hypot(dx, dy) || 1, r = 4.6;
      const x1 = a.x + (dx / len) * r, y1 = a.y + (dy / len) * r, x2 = b.x - (dx / len) * r, y2 = b.y - (dy / len) * r;
      svg += `<line class="av-edge ${c}" x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" ${e.directed ? 'marker-end="url(#av-arrow)"' : ""}/>`;
      if (e.w !== undefined) {
        const mx = (a.x + b.x) / 2 - (dy / len) * 2.4, my = (a.y + b.y) / 2 + (dx / len) * 2.4;
        svg += `<text class="av-ew ${c}" x="${mx}" y="${my}">${e.w}</text>`;
      }
    });
    f.nodes.forEach((n) => {
      const c = (f.nodeCls && f.nodeCls[n.id]) || "";
      svg += `<g class="av-node ${c}"><circle cx="${n.x}" cy="${n.y}" r="4.6"/><text x="${n.x}" y="${n.y}">${n.label !== undefined ? n.label : n.id}</text></g>`;
      if (f.note && f.note[n.id] !== undefined) svg += `<text class="av-note" x="${n.x}" y="${n.y - 6.6}">${f.note[n.id]}</text>`;
    });
    let rows = "";
    (f.rows || []).forEach((row) => { rows += renderRow(row); });
    stage.innerHTML = svg + "</svg>" + rows;
  };

  /** intervals: { items:[{s,e,label}], cls:{i:cls}, lo, hi, line } */
  AlgoViz.renderers.intervals = function (stage, f) {
    const lo = f.lo, hi = f.hi, span = hi - lo || 1;
    let html = '<div class="av-intervals">';
    f.items.forEach((it, i) => {
      const left = ((it.s - lo) / span) * 100, width = Math.max(1.5, ((it.e - it.s) / span) * 100);
      const c = (f.cls && f.cls[i]) || "";
      html += `<div class="av-iv-row"><span class="av-iv-label">${it.label || "#" + i}</span><div class="av-iv-track">
        <div class="av-iv ${c}" style="left:${left}%;width:${width}%">${it.s}–${it.e}</div>
        ${f.line !== undefined ? `<div class="av-iv-line" style="left:${((f.line - lo) / span) * 100}%"></div>` : ""}</div></div>`;
    });
    html += `<div class="av-iv-axis"><span>${lo}</span><span>${hi}</span></div></div>`;
    stage.innerHTML = html;
  };

  /* ---------------- player ---------------- */
  const LEGEND = {
    cmp: "Comparing", swap: "Swapping / writing", done: "Final / sorted", pivot: "Pivot / key",
    active: "Current", window: "In window / range", found: "Found / chosen", dim: "Discarded",
    visited: "Visited", frontier: "In queue / stack", path: "Path / tree edge", bad: "Rejected",
  };

  function build(el) {
    if (el.dataset.avReady) return;
    el.dataset.avReady = "1";
    const ids = (el.dataset.algos || el.dataset.algo || "").split(",").map((s) => s.trim()).filter((id) => AlgoViz.algos[id]);
    if (!ids.length) { el.textContent = "Visualizer not found."; return; }

    el.innerHTML = `
      <div class="av-head">
        <span class="av-badge">▶ Live animation</span>
        <select class="av-select" aria-label="Algorithm">${ids.map((id) => `<option value="${id}">${AlgoViz.algos[id].title}</option>`).join("")}</select>
        <span class="av-complexity"></span>
      </div>
      <div class="av-stage" aria-live="polite"></div>
      <div class="av-msg"></div>
      <div class="av-panels"></div>
      <div class="av-progress"><div></div></div>
      <div class="av-controls">
        <button class="av-btn" data-act="reset" title="Back to start">⏮</button>
        <button class="av-btn" data-act="prev" title="Step back">◀</button>
        <button class="av-btn av-play" data-act="play" title="Play / pause">▶ Play</button>
        <button class="av-btn" data-act="next" title="Step forward">▶|</button>
        <label class="av-speed">Speed <input type="range" min="1" max="10" value="5"></label>
        <span class="av-step"></span>
      </div>
      <div class="av-input">
        <input type="text" spellcheck="false" aria-label="Input">
        <button class="av-btn" data-act="apply">Use input</button>
        <button class="av-btn" data-act="random">🎲 Random</button>
        <span class="av-err"></span>
      </div>
      <div class="av-legend"></div>`;

    const $ = (s) => el.querySelector(s);
    const stage = $(".av-stage"), msg = $(".av-msg"), panels = $(".av-panels"), stepLbl = $(".av-step");
    const bar = $(".av-progress > div"), playBtn = $(".av-play"), speed = $(".av-speed input");
    const inputBox = $(".av-input"), inputField = $(".av-input input"), err = $(".av-err");
    let def, input, frames = [], k = 0, timer = null;

    function load(id, newInput) {
      stop();
      def = AlgoViz.algos[id];
      input = newInput !== undefined ? newInput : def.sample();
      try { frames = def.frames(structuredClone(input)); } catch (e) { frames = [{ msg: "Error: " + e.message }]; }
      k = 0;
      $(".av-complexity").textContent = def.complexity || "";
      inputBox.style.display = def.input === "none" ? "none" : "";
      inputField.value = def.format ? def.format(input) : String(input);
      inputField.placeholder = def.placeholder || "";
      const legend = def.legend || [];
      $(".av-legend").innerHTML = legend.map(([c, l]) => `<span><i class="av-sw ${c}"></i>${l || LEGEND[c] || c}</span>`).join("");
      err.textContent = "";
      draw();
    }

    function draw() {
      const f = frames[k] || {};
      const r = AlgoViz.renderers[def.renderer];
      if (r && (f.arr || f.grid || f.nodes || f.items || f.rows)) r(stage, f);
      msg.innerHTML = f.msg || "";
      panels.innerHTML = (f.panels || []).map((p) =>
        `<div class="av-panel"><b>${p.label}</b>${(p.items && p.items.length) ? p.items.map((x) => `<span>${x}</span>`).join("") : '<em>empty</em>'}</div>`).join("");
      stepLbl.textContent = `Step ${k + 1} / ${frames.length}`;
      bar.style.width = (frames.length > 1 ? (k / (frames.length - 1)) * 100 : 100) + "%";
    }

    function delay() { return 1500 / Math.pow(1.45, Number(speed.value)); }
    function tick() {
      if (k >= frames.length - 1) { stop(); return; }
      k++; draw();
      timer = setTimeout(tick, delay());
    }
    function play() {
      if (k >= frames.length - 1) k = 0;
      playBtn.textContent = "⏸ Pause"; playBtn.classList.add("on");
      timer = setTimeout(tick, 120);
    }
    function stop() { clearTimeout(timer); timer = null; playBtn.textContent = "▶ Play"; playBtn.classList.remove("on"); }

    el.addEventListener("click", (e) => {
      const act = e.target.closest("[data-act]");
      if (!act) return;
      switch (act.dataset.act) {
        case "play": timer ? stop() : play(); break;
        case "next": stop(); if (k < frames.length - 1) { k++; draw(); } break;
        case "prev": stop(); if (k > 0) { k--; draw(); } break;
        case "reset": stop(); k = 0; draw(); break;
        case "random": load($(".av-select").value, def.random ? def.random() : def.sample()); break;
        case "apply":
          try { load($(".av-select").value, def.parse ? def.parse(inputField.value) : AlgoViz.util.parseNums(inputField.value)); }
          catch (ex) { err.textContent = ex.message; }
          break;
      }
    });
    inputField.addEventListener("keydown", (e) => { if (e.key === "Enter") el.querySelector('[data-act="apply"]').click(); });
    $(".av-select").addEventListener("change", (e) => load(e.target.value));
    load(ids[0]);
  }

  // Started by boot.js, which loads after every algorithm file has registered.
  AlgoViz.init = function () { document.querySelectorAll(".algo-viz").forEach(build); };
})();
