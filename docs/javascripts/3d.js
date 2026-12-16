/* Data Structure Playbook — 3D interactions (tilt cards + reveal on scroll).
   Uses Material's document$ observable so it re-runs on instant navigation. */
(function () {
  const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  function tilt(card) {
    if (card.dataset.dspBound) return;
    card.dataset.dspBound = "1";
    card.addEventListener("pointermove", (e) => {
      const r = card.getBoundingClientRect();
      const x = (e.clientX - r.left) / r.width;
      const y = (e.clientY - r.top) / r.height;
      card.style.setProperty("--ry", `${(x - 0.5) * 16}deg`);
      card.style.setProperty("--rx", `${(0.5 - y) * 16}deg`);
      card.style.setProperty("--mx", `${x * 100}%`);
      card.style.setProperty("--my", `${y * 100}%`);
    });
    card.addEventListener("pointerleave", () => {
      card.style.setProperty("--rx", "0deg");
      card.style.setProperty("--ry", "0deg");
    });
  }

  function init() {
    if (!reduce) document.querySelectorAll(".dsp-card").forEach(tilt);

    // Reveal-on-scroll for cards and admonitions only (tables keep Material's own styling).
    if (reduce || !("IntersectionObserver" in window)) return;
    const targets = document.querySelectorAll(".dsp-card, .md-typeset .admonition");
    const io = new IntersectionObserver((entries) => {
      entries.forEach((en) => {
        if (en.isIntersecting) { en.target.dataset.dspReveal = "done"; io.unobserve(en.target); }
      });
    }, { threshold: 0.05 });
    targets.forEach((t) => {
      const r = t.getBoundingClientRect();
      if (r.top < window.innerHeight) { t.dataset.dspReveal = "done"; return; }   // already on screen
      t.dataset.dspReveal = "pending";
      io.observe(t);
    });
  }

  if (window.document$ && typeof window.document$.subscribe === "function") {
    window.document$.subscribe(init);
  } else {
    document.addEventListener("DOMContentLoaded", init);
  }
})();
