# 🧊 Data Structure Playbook

A senior-engineer guide to **data structures, algorithms, time and space complexity, and coding interviews**, from basic to advanced, with every solution in **modern Java (25 LTS)**. Built with [MkDocs Material](https://squidfunk.github.io/mkdocs-material/) and a custom **3D theme**: a rotating cube hero, tilt cards, a perspective grid and reveal-on-scroll.

## What's inside

| Section | Contents |
|---|---|
| **Fundamentals** | Big-O/Θ/Ω, Master theorem, amortized analysis, Java 25 for DSA, recursion, bit manipulation |
| **Data Structures** | Arrays & strings, linked lists, stacks & queues, hashing, trees, BST/AVL/red-black, heaps, tries, graphs, Union-Find, segment & Fenwick trees, LRU/LFU, skip list, Bloom filter |
| **Algorithms** | All sorts (bubble → TimSort), binary search (incl. on the answer), two pointers & sliding window, Dijkstra/Bellman-Ford/Floyd/MST/SCC/bridges, 10 DP families, greedy, backtracking, KMP/Z/Rabin-Karp/Manacher |
| **Interview Prep** | 20 coding patterns, question banks for Amazon, Google, Microsoft, Meta, Apple, Netflix, Uber, Adobe, Flipkart, Goldman and service-based companies (TCS, Infosys, Wipro, Accenture, Cognizant…), the 45-minute framework |
| **Animations** | 71 step-by-step visualizers (sorting, searching, two pointers, graphs, trees, DP tables, backtracking boards, string matching, greedy) with play/pause/step, speed control and your own input |
| **Runnable Java** | `java/`: one complete program per topic, one method per algorithm, each printing input → output (`java SortingAlgorithms.java`) |
| **Solved Questions** | 172 interview problems (every coding question on the Amazon, Google, Microsoft and other product-company lists, plus must-know classics), each with brute force → key insight → approach → tested Java → complexity → follow-ups; company lists link to them |
| **Master Prompt** | A copy-paste LLM prompt that turns any AI assistant into a DSA mentor and mock interviewer |

## Run locally

```bash
pip install -r requirements.txt
```

```bash
mkdocs serve
```

Open http://127.0.0.1:8000.

## Run the Java programs

Each file in `java/` is a standalone program (Java 21 or newer, no build tool):

```bash
java java/GraphAlgorithms.java
```

Interview solutions live in `java/solutions/`; each file's `main` checks its solutions against known answers and exits non-zero on a failure. `java/run-all.sh` runs all of them and saves the output to `java/output/`; the site shows those files. CI runs it before each deploy.

## Deploy

Pushing to `main` runs `.github/workflows/deploy.yml`, which builds the site and publishes it to **GitHub Pages**. Enable it once under *Settings → Pages → Source: GitHub Actions*.

## Project layout

```
mkdocs.yml                  # site config, navigation, theme
overrides/main.html         # announcement bar
docs/
  stylesheets/3d.css        # 3D theme layer
  javascripts/3d.js         # tilt + reveal interactions
  stylesheets/algo-viz.css  # animation player styles
  javascripts/viz/          # animation engine (core.js), algorithms, boot.js (loads last)
  index.md                  # 3D hero landing page
  master-prompt.md          # the master prompt
  fundamentals/  data-structures/  algorithms/  interview/
java/                       # complete runnable programs + output/
  solutions/                # tested interview solutions (one file per pattern)
```

## Contributing

To add a topic page, use the "Generate playbook page" variant in `docs/master-prompt.md` so the new page follows the same contract: intuition → diagram → complexity table → Java 25 code → edge cases → problem ladder.
