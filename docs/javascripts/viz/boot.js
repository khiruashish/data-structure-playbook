/* Loads last: every algorithm file has registered by now, so build the players. */
(function () {
  const run = () => window.AlgoViz && window.AlgoViz.init();
  if (window.document$ && typeof window.document$.subscribe === "function") window.document$.subscribe(run);
  else if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", run);
  else run();
})();
