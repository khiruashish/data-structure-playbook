---
title: Data Structure Playbook
hide:
  - navigation
  - toc
---

<div class="dsp-hero">
<div>
<h1>Think in Data Structures.</h1>
<p class="lead">A senior-engineer playbook covering every data structure and algorithm from <b>arrays to segment trees</b>, with time and space complexity, solutions in <b>Java 25 LTS</b>, and curated interview question sets for <b>Amazon, Google, Microsoft, Meta</b> and the major service-based companies.</p>
<a class="md-button md-button--primary" href="roadmap/">Start the Roadmap →</a>
<a class="md-button" href="master-prompt/">Master Prompt</a>
<a class="md-button" href="cheatsheet/">Cheat Sheet</a>
</div>
<div class="dsp-scene"><div class="dsp-cube">
<div class="dsp-face">Array<small>O(1) index</small></div>
<div class="dsp-face">HashMap<small>O(1) avg</small></div>
<div class="dsp-face">Tree<small>O(log n)</small></div>
<div class="dsp-face">Graph<small>O(V + E)</small></div>
<div class="dsp-face">Heap<small>O(log n) push</small></div>
<div class="dsp-face">Trie<small>O(L) lookup</small></div>
</div></div>
</div>

<div class="dsp-stats">
  <div class="dsp-stat"><b>35+</b><span>Topic pages</span></div>
  <div class="dsp-stat"><b>400+</b><span>Interview questions</span></div>
  <div class="dsp-stat"><b>20</b><span>Coding patterns</span></div>
  <div class="dsp-stat"><b>Java 25</b><span>Modern idioms</span></div>
</div>

## :material-layers-triple: Learn by layer

<div class="dsp-grid">
  <a class="dsp-card" href="fundamentals/"><span class="dsp-tag easy">Level 0</span><span class="dsp-icon">🧭</span><strong>Fundamentals</strong><span class="dsp-desc">Big-O, amortized analysis, recursion, bit tricks, Java 25 for DSA.</span></a>
  <a class="dsp-card" href="data-structures/"><span class="dsp-tag medium">Level 1–3</span><span class="dsp-icon">🧱</span><strong>Data Structures</strong><span class="dsp-desc">Arrays → linked lists → trees → graphs → segment trees and LRU.</span></a>
  <a class="dsp-card" href="algorithms/"><span class="dsp-tag medium">Level 2–4</span><span class="dsp-icon">⚙️</span><strong>Algorithms</strong><span class="dsp-desc">Sorting, searching, graphs, DP, greedy, backtracking, strings.</span></a>
  <a class="dsp-card" href="interview/patterns/"><span class="dsp-tag hard">Level 4</span><span class="dsp-icon">🧩</span><strong>20 Coding Patterns</strong><span class="dsp-desc">Recognise the pattern and the solution usually follows.</span></a>
  <a class="dsp-card" href="interview/"><span class="dsp-tag hard">Level 5</span><span class="dsp-icon">🏢</span><strong>Company Question Banks</strong><span class="dsp-desc">Amazon, Google, Microsoft, Meta, Apple, service-based companies.</span></a>
  <a class="dsp-card" href="master-prompt/"><span class="dsp-tag">AI</span><span class="dsp-icon">🤖</span><strong>Master Prompt</strong><span class="dsp-desc">One prompt that turns any LLM into a DSA mentor and mock interviewer.</span></a>
</div>

## :material-map-marker-path: Path through this playbook

```mermaid
flowchart LR
  A[Complexity & Java] --> B[Arrays / Strings / Hashing]
  B --> C[Linked List / Stack / Queue]
  C --> D[Trees / BST / Heap / Trie]
  D --> E[Graphs / DSU]
  E --> F[Sorting / Searching / Two Pointers]
  F --> G[DP / Greedy / Backtracking]
  G --> H[Segment Tree / Advanced]
  H --> I[Company Mock Interviews]
```

!!! tip "How to use this site"
    1. Read each topic page **top to bottom**: concept → complexity table → Java template → problem ladder.
    2. Solve the problem ladder **without hints** first. Give each problem 25 minutes before you look anything up.
    3. Each week, run one mock interview with the [Master Prompt](master-prompt.md) and the [Interview Framework](interview/framework.md).
