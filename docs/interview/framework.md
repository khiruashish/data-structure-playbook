# :material-target: The 45-Minute Interview Framework

## Timeline

| Minutes | Step | What to say / do |
|---|---|---|
| 0–5 | **Clarify** | Restate the problem. Ask about input size, value ranges, duplicates, negatives, empty input, the output format, and whether you may mutate the input. |
| 5–8 | **Examples** | Walk through the given example and make up one edge case. |
| 8–15 | **Approach** | Brute force with its complexity, then the bottleneck, then the optimization. **Get buy-in before you code.** |
| 15–35 | **Code** | Clean, modular code with meaningful names. Narrate as you go. |
| 35–42 | **Test** | Dry-run your example, then edge cases. Fix bugs calmly. |
| 42–45 | **Analyze & extend** | Time and space complexity, trade-offs, follow-ups. |

## The UMPIRE checklist

- **U**nderstand: clarifying questions
- **M**atch: which of the [20 patterns](patterns.md)?
- **P**lan: pseudocode
- **I**mplement: code
- **R**eview: dry run, edge cases
- **E**valuate: complexity, alternatives

## Clarifying questions bank

- What is the range of `n`? Of the values? (This decides O(n²) vs O(n log n), and `int` vs `long`.)
- Can the input be empty or null? Can it contain duplicates or negatives?
- Is the input sorted? Can I sort it, or must I preserve the order?
- Should I return indices or values? Any valid answer, or all of them? In any order?
- Is the graph directed? Weighted? Connected? Can it contain cycles?
- Is the data streaming? Does it fit in memory?

## How you're scored (typical FAANG rubric)

| Dimension | Strong hire looks like |
|---|---|
| **Problem solving** | finds the optimal approach with minimal hints and explains the trade-offs |
| **Coding** | correct, idiomatic, readable, modular; few syntax slips |
| **Verification** | tests proactively, finds their own bugs, covers edge cases |
| **Communication** | thinks aloud, takes hints well, organized |
| **Complexity analysis** | precise time and space, including the recursion stack |

## Behavioral: the STAR method

**S**ituation → **T**ask → **A**ction (spend about 60% of your time here, and say "I", not "we") → **R**esult (quantify it: "reduced p99 latency 40%"). Then add **Learning**.

Prepare 8–10 stories that can be reused across: conflict, failure, tight deadline, ambiguity, ownership beyond your role, disagreement with a manager, mentoring, customer impact, biggest technical challenge.

## Red flags to avoid

- :x: Coding immediately without clarifying the problem.
- :x: Staying silent for more than 2 minutes.
- :x: Hard-coding to the example or ignoring edge cases.
- :x: "It's O(n)" without justifying it.
- :x: Arguing with hints.
- :x: Ending without testing your code.
