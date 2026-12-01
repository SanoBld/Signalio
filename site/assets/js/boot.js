/* Runs before first paint: theme, language and text direction, so nothing flashes. */
(function () {
  "use strict";
  var root = document.documentElement;
  var theme = localStorage.getItem("theme") ||
    (matchMedia("(prefers-color-scheme: light)").matches ? "light" : "dark");
  root.dataset.theme = theme;

  var supported = ["fr", "en", "es", "pt", "zh", "hi", "ar"];
  var lang = localStorage.getItem("lang");
  if (supported.indexOf(lang) < 0) {
    var nav = (navigator.language || "en").toLowerCase().slice(0, 2);
    lang = supported.indexOf(nav) >= 0 ? nav : "en";
  }
  root.lang = lang;
  root.dir = lang === "ar" ? "rtl" : "ltr";
  window.SIGNALIO_LANG = lang;

  // The HTML is written in French: hide it until the translation is applied (at most 1.5 s).
  if (lang !== "fr") {
    root.classList.add("i18n-pending");
    setTimeout(function () { root.classList.remove("i18n-pending"); }, 1500);
  }
})();
