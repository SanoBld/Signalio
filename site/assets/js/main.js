/* Signalio site. No dependencies, no tracking. Data comes from the public GitHub API. */
(function () {
  "use strict";

  var REPO = "SanoBld/Signalio";
  var API = "https://api.github.com/repos/" + REPO;
  var RELEASES_PAGE = "https://github.com/" + REPO + "/releases";
  var BUILDING_DOC = "https://github.com/" + REPO + "/blob/main/docs/building.md";
  var reduceMotion = matchMedia("(prefers-reduced-motion: reduce)").matches;
  var page = document.body.getAttribute("data-page");
  var root = document.documentElement;

  /* ───────────────────────── i18n ───────────────────────── */

  var I18N = window.SIGNALIO_I18N;
  var lang = window.SIGNALIO_LANG || "fr";
  var renderers = []; // re-run when the language changes

  function T(key) {
    var d = I18N.dict;
    var v = d[lang] && d[lang][key];
    if (v == null) v = d.en[key];
    if (v == null) v = d.fr[key];
    return v;
  }
  function locale() { return T("_locale"); }

  function applyLang() {
    root.lang = lang;
    root.dir = T("_rtl") ? "rtl" : "ltr";
    document.querySelectorAll("[data-i18n]").forEach(function (el) {
      var v = T(el.getAttribute("data-i18n"));
      if (typeof v === "string") el.textContent = v;
    });
    applyThemeLabel();
    renderers.forEach(function (fn) { fn(); });
    root.classList.remove("i18n-pending");
  }

  function setupLangSelect() {
    var sel = document.getElementById("lang-select");
    if (!sel) return;
    sel.innerHTML = I18N.order.map(function (code) {
      return '<option value="' + code + '">[' + code + "] " + I18N.dict[code]._name + "</option>";
    }).join("");
    sel.value = lang;
    sel.addEventListener("change", function () {
      lang = sel.value;
      localStorage.setItem("lang", lang);
      applyLang();
    });
  }

  /* ───────────────────────── theme ───────────────────────── */

  var palette = {};
  function readPalette() {
    var cs = getComputedStyle(root);
    ["fg", "muted", "line", "blue", "green", "yellow", "red", "bg"].forEach(function (k) {
      palette[k] = cs.getPropertyValue("--" + k).trim();
    });
    palette.alpha = parseFloat(cs.getPropertyValue("--field-alpha")) || 1;
  }

  function applyThemeLabel() {
    var dark = root.dataset.theme !== "light";
    var btn = document.getElementById("theme-toggle");
    if (btn) btn.textContent = dark ? T("themeToLight") : T("themeToDark");
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.content = dark ? "#0a0c0b" : "#f3f1e8";
  }

  var themeListeners = [];
  var themeBtn = document.getElementById("theme-toggle");
  if (themeBtn) themeBtn.addEventListener("click", function () {
    root.dataset.theme = root.dataset.theme === "light" ? "dark" : "light";
    localStorage.setItem("theme", root.dataset.theme);
    applyThemeLabel();
    readPalette();
    themeListeners.forEach(function (fn) { fn(); });
  });

  /* ───────────────────────── helpers ───────────────────────── */

  function esc(s) {
    return String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  function number(n) {
    try { return Number(n).toLocaleString(locale()); } catch (e) { return String(n); }
  }

  function formatDate(iso, withTime) {
    if (!iso) return "";
    var opts = withTime ? { hour: "2-digit", minute: "2-digit" } : { day: "numeric", month: "long", year: "numeric" };
    try { return new Date(iso).toLocaleString(locale(), opts); } catch (e) { return iso.slice(0, 10); }
  }

  /** Runs [fn] once when [el] scrolls into view (immediately without IntersectionObserver). */
  function onVisible(el, fn) {
    if (!("IntersectionObserver" in window)) { fn(); return; }
    var io = new IntersectionObserver(function (entries) {
      if (entries[0].isIntersecting) { io.disconnect(); fn(); }
    }, { rootMargin: "0px 0px -10% 0px" });
    io.observe(el);
  }

  /** GET JSON with a 10-minute session cache: keeps well under GitHub's 60 requests/hour. */
  function getJson(url) {
    var key = "gh:" + url;
    try {
      var c = JSON.parse(sessionStorage.getItem(key) || "null");
      if (c && Date.now() - c.at < 10 * 60 * 1000) return Promise.resolve(c.data);
    } catch (e) { /* ignore */ }
    return fetch(url, { headers: { Accept: "application/vnd.github+json" } }).then(function (r) {
      if (r.status === 404) return null;
      if (!r.ok) throw new Error("HTTP " + r.status);
      return r.json();
    }).then(function (data) {
      try { sessionStorage.setItem(key, JSON.stringify({ at: Date.now(), data: data })); } catch (e) { /* quota */ }
      return data;
    });
  }

  function cmpVersion(a, b) {
    function parts(v) {
      v = String(v).replace(/^v/i, "").split("+")[0];
      var dash = v.indexOf("-");
      return {
        core: (dash >= 0 ? v.slice(0, dash) : v).split(".").map(function (x) { return parseInt(x, 10) || 0; }),
        pre: dash >= 0 ? v.slice(dash + 1) : ""
      };
    }
    var pa = parts(a), pb = parts(b);
    for (var i = 0; i < Math.max(pa.core.length, pb.core.length); i++) {
      var d = (pa.core[i] || 0) - (pb.core[i] || 0);
      if (d) return d;
    }
    if (pa.pre === pb.pre) return 0;
    if (!pa.pre) return 1;
    if (!pb.pre) return -1;
    return pa.pre < pb.pre ? -1 : 1;
  }

  /** Published releases, newest first (drafts dropped). */
  function loadReleases() {
    return getJson(API + "/releases?per_page=30").then(function (list) {
      return (list || []).filter(function (r) { return !r.draft && r.tag_name; })
        .sort(function (a, b) { return cmpVersion(b.tag_name, a.tag_name); });
    });
  }

  function newestStable(releases) {
    var stable = releases.filter(function (r) { return !r.prerelease; });
    return stable[0] || releases[0] || null;
  }

  function totalDownloads(releases) {
    var total = 0;
    releases.forEach(function (r) { (r.assets || []).forEach(function (a) { total += a.download_count || 0; }); });
    return total;
  }

  /* ───────────────────────── ascii effects ───────────────────────── */

  var NOISE = "abcdefghijklmnopqrstuvwxyz0123456789#%&@*+=-:.";
  function randomGlyph() { return NOISE.charAt(Math.floor(Math.random() * NOISE.length)); }

  /** "Decoding" text: random glyphs settle into the real text from the start of the line. */
  function scramble(el, duration) {
    if (reduceMotion) return;
    var target = el.textContent;
    var start = performance.now();
    duration = duration || 650;
    (function frame(now) {
      var k = Math.min(1, (now - start) / duration);
      var shown = Math.floor(target.length * k);
      var out = target.slice(0, shown);
      for (var i = shown; i < target.length; i++) out += target.charAt(i) === " " ? " " : randomGlyph();
      el.textContent = out;
      if (k < 1) requestAnimationFrame(frame); else el.textContent = target;
    })(start);
  }

  function setupScrambles() {
    document.querySelectorAll("[data-scramble]").forEach(function (el) {
      onVisible(el, function () { scramble(el); });
    });
  }

  /**
   * Animated title, every effect made of characters:
   *  - intro: each character settles out of random letters and digits, in a diagonal wave;
   *  - sweep: every few seconds a "signal" band (.:+%#) crosses the logo;
   *  - hover: characters around the pointer scramble, then settle back.
   */
  function setupLogo() {
    var el = document.getElementById("logo");
    if (!el || reduceMotion) return;
    var lines = el.textContent.replace(/^\n/, "").split("\n");
    var H = lines.length;
    var W = Math.max.apply(null, lines.map(function (l) { return l.length; }));
    var base = lines.map(function (l) { return (l + new Array(W + 1).join(" ")).slice(0, W); });
    var GLYPHS = "0123456789abcdefPYd8#%&@*+=";
    var BAND = "#%+:.";
    var settleAt = new Float32Array(W * H);
    var heat = new Float32Array(W * H);
    for (var y = 0; y < H; y++) {
      for (var x = 0; x < W; x++) settleAt[y * W + x] = (x / W) * 750 + (y / H) * 220 + Math.random() * 260;
    }
    var start = performance.now();
    var sweepStart = start + 2600; // the first sweep follows the intro
    var SWEEP_MS = 1300, SWEEP_EVERY = 5200, BAND_HALF = 2.5;
    var running = false, visible = true, last = 0, hot = false;

    function glyph() { return GLYPHS.charAt(Math.floor(Math.random() * GLYPHS.length)); }

    function frame() {
      var now = performance.now(); // one clock for start, intro and sweep
      if (!visible || document.hidden) { running = false; return; }
      if (now - last < 28) { requestAnimationFrame(frame); return; } // ~35 fps
      last = now;
      var t = now - start;
      var intro = false;
      hot = false;
      if (now > sweepStart + SWEEP_MS) sweepStart += SWEEP_EVERY * Math.ceil((now - sweepStart - SWEEP_MS) / SWEEP_EVERY);
      var sweeping = now >= sweepStart && now <= sweepStart + SWEEP_MS;
      var band = sweeping ? -BAND_HALF + (W + 2 * BAND_HALF) * ((now - sweepStart) / SWEEP_MS) : -999;
      var out = "";
      for (var yy = 0; yy < H; yy++) {
        var row = base[yy];
        for (var xx = 0; xx < W; xx++) {
          var i = yy * W + xx, c = row.charAt(xx);
          if (c === " ") { out += " "; continue; }
          if (t < settleAt[i]) {
            intro = true;
            out += t < settleAt[i] - 380 ? " " : glyph();
            continue;
          }
          if (heat[i] > 0.04) {
            hot = true;
            heat[i] *= 0.88;
            out += glyph();
            continue;
          }
          var d = Math.abs(xx - band);
          out += d < BAND_HALF ? BAND.charAt(Math.min(BAND.length - 1, Math.floor(d * 2))) : c;
        }
        if (yy < H - 1) out += "\n";
      }
      el.textContent = out;
      if (intro || hot || sweeping) { requestAnimationFrame(frame); return; }
      // Idle until the next sweep (or a hover wakes it up).
      running = false;
      setTimeout(wake, Math.max(50, sweepStart - performance.now()));
    }

    function wake() {
      if (running || !visible || document.hidden) return;
      running = true;
      requestAnimationFrame(frame);
    }

    el.addEventListener("pointermove", function (e) {
      var r = el.getBoundingClientRect();
      var cx = ((e.clientX - r.left) / r.width) * W;
      var cy = ((e.clientY - r.top) / r.height) * H;
      // Character cells are about twice as tall as wide: a round brush needs half the rows.
      for (var y = Math.max(0, Math.floor(cy - 2)); y <= Math.min(H - 1, Math.ceil(cy + 2)); y++) {
        for (var x = Math.max(0, Math.floor(cx - 5)); x <= Math.min(W - 1, Math.ceil(cx + 5)); x++) {
          var dx = (x - cx) / 5, dy = (y - cy) / 2.2;
          var k = 1 - Math.sqrt(dx * dx + dy * dy);
          if (k > 0) heat[y * W + x] = Math.max(heat[y * W + x], k);
        }
      }
      wake();
    });
    if ("IntersectionObserver" in window) {
      new IntersectionObserver(function (e) { visible = e[0].isIntersecting; if (visible) wake(); }).observe(el);
    }
    document.addEventListener("visibilitychange", wake);
    wake();
  }

  /** Frame titles decode again when the frame is hovered. */
  function setupFrameHover() {
    if (reduceMotion) return;
    document.addEventListener("mouseover", function (e) {
      var frame = e.target.closest && e.target.closest(".frame");
      if (!frame || frame.contains(e.relatedTarget)) return;
      var title = frame.querySelector(".frame-title");
      if (!title || title.dataset.busy) return;
      title.dataset.busy = "1";
      scramble(title, 420);
      setTimeout(function () { delete title.dataset.busy; }, 460);
    });
  }

  /** First-visit loader: a signal indicator made of characters, filling up while fonts load. */
  function runLoader() {
    var el = document.getElementById("loader");
    if (!el) return Promise.resolve();
    var bars = document.getElementById("loader-bars");
    var text = document.getElementById("loader-text");
    var levels = ["....", ".:..", ".:|.", ".:|#", ".:|#"];
    var i = 0, dots = 0;
    if (text) text.textContent = T("loading");
    var timer = setInterval(function () {
      i = Math.min(levels.length - 1, i + 1);
      dots = (dots + 1) % 4;
      if (bars) bars.textContent = levels[i];
      if (text) text.textContent = T("loading") + new Array(dots + 1).join(".");
    }, 110);
    var minTime = new Promise(function (res) { setTimeout(res, 560); });
    var fonts = document.fonts && document.fonts.ready ? document.fonts.ready : Promise.resolve();
    var maxTime = new Promise(function (res) { setTimeout(res, 1400); });
    return Promise.race([Promise.all([minTime, fonts]), maxTime]).then(function () {
      clearInterval(timer);
      if (bars) bars.textContent = levels[levels.length - 1];
      sessionStorage.setItem("seen", "1");
      el.classList.add("done");
      setTimeout(function () { el.remove(); }, 400);
    });
  }

  /** Strips that look like a live Wi-Fi spectrum (one peak per access point, drifting slowly), drawn with characters. */
  function setupSpectrums() {
    var strips = Array.prototype.slice.call(document.querySelectorAll(".spectrum"));
    if (!strips.length) return;
    var ROWS = 3;
    var probe = document.createElement("span");
    probe.textContent = "M";
    probe.style.cssText = "position:absolute;visibility:hidden;font-size:12px";
    strips[0].appendChild(probe);
    var cw = probe.getBoundingClientRect().width || 7.2;
    probe.remove();
    var CLASSES = ["b", "g", "y"];
    // Character for a cell given how much of it is filled and how strong the peak is.
    function glyph(fill, strength) {
      if (fill >= 1) return strength > 0.75 ? "#" : strength > 0.5 ? "%" : strength > 0.3 ? "+" : "=";
      if (fill > 0.6) return ":";
      if (fill > 0.25) return ".";
      return " ";
    }
    strips.forEach(function (el, n) {
      var peaks = [0, 1, 2, 3].map(function (i) {
        return { x: Math.random(), w: 0.025 + Math.random() * 0.05, h: 0.45 + Math.random() * 0.55, cls: CLASSES[(i + n) % 3], v: (Math.random() - 0.5) * 0.0015 };
      });
      var visible = false;
      function draw() {
        var cols = Math.max(10, Math.floor(el.clientWidth / cw));
        var rows = [];
        for (var r = 0; r < ROWS; r++) rows.push("");
        for (var x = 0; x < cols; x++) {
          var u = x / cols, best = 0, cls = "";
          for (var p = 0; p < peaks.length; p++) {
            var d = (u - peaks[p].x) / peaks[p].w;
            var v = peaks[p].h * Math.exp(-d * d) * (0.9 + Math.random() * 0.1);
            if (v > best) { best = v; cls = peaks[p].cls; }
          }
          var noise = Math.random() * 0.12;
          var height = Math.max(best, noise) * ROWS;
          for (var row = 0; row < ROWS; row++) {
            var fromBottom = ROWS - 1 - row;
            var c = glyph(height - fromBottom, best);
            var k = best > 0.12 ? cls : "dim";
            rows[row] += c === " " ? " " : '<span class="' + k + '">' + c + "</span>";
          }
        }
        el.innerHTML = rows.join("\n");
      }
      function tick() {
        if (!visible || document.hidden) return;
        peaks.forEach(function (p) {
          p.x += p.v;
          if (p.x < 0.02 || p.x > 0.98) p.v = -p.v;
        });
        draw();
      }
      draw();
      window.addEventListener("resize", draw);
      if (reduceMotion) return;
      if ("IntersectionObserver" in window) {
        new IntersectionObserver(function (e) { visible = e[0].isIntersecting; }).observe(el);
      } else visible = true;
      setInterval(tick, 160);
    });
  }

  /* ───────────────────────── home: signal field ───────────────────────── */

  // Three access points drift slowly; every cell shows the strongest signal it receives as a
  // character (denser letters and digits for a stronger signal), in the colour of that access point.
  var FIELD_RAMP = " .,:;i1tfLCG08@";

  function setupField() {
    var canvas = document.getElementById("field");
    if (!canvas) return;
    var ctx = canvas.getContext("2d");
    var aps = [
      { name: "Maison-5G", ch: 36, color: "blue", ax: 0.80, ay: 0.36, rx: 0.10, ry: 0.16, sp: 0.07, ph: 0.0, tx: -28 },
      { name: "Maison", ch: 6, color: "green", ax: 0.56, ay: 0.78, rx: 0.16, ry: 0.10, sp: 0.05, ph: 2.1, tx: -34 },
      { name: "Voisin_2.4", ch: 11, color: "yellow", ax: 0.95, ay: 0.86, rx: 0.08, ry: 0.10, sp: 0.06, ph: 4.0, tx: -40 }
    ];
    var cw = 8, chh = 14, cols = 0, rows = 0, dpr = 1;
    var running = false, visible = true, last = 0, t0 = performance.now();
    var LEVELS = 5, buckets = [];

    function resize() {
      var r = canvas.getBoundingClientRect();
      dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.round(r.width * dpr);
      canvas.height = Math.round(r.height * dpr);
      var fs = r.width < 600 ? 11 : 13;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      ctx.font = fs + "px " + getComputedStyle(document.body).fontFamily;
      ctx.textBaseline = "top";
      cw = ctx.measureText("M").width || fs * 0.6;
      chh = Math.round(fs * 1.25);
      cols = Math.ceil(r.width / cw);
      rows = Math.ceil(r.height / chh);
    }

    function apPos(ap, t) {
      var x = ap.ax + ap.rx * Math.sin(t * ap.sp * 2 + ap.ph);
      if (root.dir === "rtl") x = 1 - x; // keep the access points away from the text
      return { x: x * cols, y: (ap.ay + ap.ry * Math.cos(t * ap.sp * 3 + ap.ph)) * rows };
    }

    // Received power in dBm at a distance d (cells): log-distance path loss.
    function rssi(ap, d) { return ap.tx - 22 * Math.log10(1 + d / 2.5); }

    function draw(now) {
      var t = (now - t0) / 1000;
      ctx.clearRect(0, 0, canvas.width / dpr, canvas.height / dpr);
      var pos = aps.map(function (ap) { return apPos(ap, t); });
      var aspect = chh / cw;
      for (var b = 0; b < aps.length * LEVELS; b++) buckets[b] = [];
      for (var y = 0; y < rows; y++) {
        for (var x = 0; x < cols; x++) {
          var best = -1, bestV = 0;
          for (var i = 0; i < aps.length; i++) {
            var dx = x - pos[i].x, dy = (y - pos[i].y) * aspect;
            var d = Math.sqrt(dx * dx + dy * dy);
            var s = (rssi(aps[i], d) + 92) / 62; // -92 dBm .. -30 dBm -> 0..1
            if (s <= 0) continue;
            s *= 0.72 + 0.28 * Math.sin(d * 0.5 - t * 2.4 + i); // wavefronts travelling outwards
            if (s > bestV) { bestV = s; best = i; }
          }
          if (best < 0 || bestV < 0.22) continue;
          var v = Math.min(bestV, 1);
          var c = FIELD_RAMP.charAt(Math.max(1, Math.min(FIELD_RAMP.length - 1, Math.round(v * (FIELD_RAMP.length - 1)))));
          buckets[best * LEVELS + Math.min(LEVELS - 1, Math.floor(v * LEVELS))].push(x, y, c);
        }
      }
      for (var k = 0; k < buckets.length; k++) {
        var list = buckets[k];
        if (!list.length) continue;
        ctx.fillStyle = palette[aps[Math.floor(k / LEVELS)].color];
        ctx.globalAlpha = Math.min(1, (0.14 + 0.19 * (k % LEVELS)) * palette.alpha);
        for (var j = 0; j < list.length; j += 3) ctx.fillText(list[j + 2], list[j] * cw, list[j + 1] * chh);
      }
      ctx.globalAlpha = 1;
      ctx.fillStyle = palette.fg;
      pos.forEach(function (p, i) { ctx.fillText("[" + aps[i].name + "]", Math.round(p.x) * cw, Math.round(p.y) * chh); });
    }

    function loop(now) {
      if (!running) return;
      if (now - last > 50) { last = now; draw(now); } // ~20 fps is plenty
      requestAnimationFrame(loop);
    }
    function start() {
      if (running || reduceMotion || !visible || document.hidden) return;
      running = true;
      requestAnimationFrame(loop);
    }
    function stop() { running = false; }
    if ("IntersectionObserver" in window) {
      new IntersectionObserver(function (e) { visible = e[0].isIntersecting; if (visible) start(); else stop(); }).observe(canvas);
    }
    document.addEventListener("visibilitychange", function () { if (document.hidden) stop(); else start(); });
    var rt;
    window.addEventListener("resize", function () {
      clearTimeout(rt);
      rt = setTimeout(function () { resize(); draw(performance.now()); }, 120);
    });
    themeListeners.push(function () { draw(performance.now()); });
    renderers.push(function () { draw(performance.now()); });

    resize();
    draw(t0 + 6000);
    start();
  }

  /* ───────────────────────── home: feature illustrations ───────────────────────── */

  function blank(w, h) {
    var g = [];
    for (var y = 0; y < h; y++) { g.push([]); for (var x = 0; x < w; x++) g[y].push([" ", null]); }
    return g;
  }

  // Joins a grid of [char, class] cells into HTML, grouping runs of the same class.
  function gridHtml(grid) {
    return grid.map(function (row) {
      var out = "", cur = null, buf = "";
      function flush() { if (buf) out += cur ? '<span class="' + cur + '">' + esc(buf) + "</span>" : esc(buf); }
      row.forEach(function (cell) {
        if (cell[1] !== cur) { flush(); cur = cell[1]; buf = ""; }
        buf += cell[0];
      });
      flush();
      return out;
    }).join("\n");
  }

  // 2.4 GHz channel graph: each network is a parabola centred on its channel. Where curves
  // overlap, the lower one is drawn in front.
  function channelArt() {
    var step = 2, x0 = 2, W = x0 + 12 * step + 4, H = 6;
    var nets = [{ c: 1, lvl: 3.6, cls: "g", ch: "o" }, { c: 6, lvl: 5.7, cls: "b", ch: "#" }, { c: 8, lvl: 2.4, cls: "r", ch: "x" }, { c: 11, lvl: 4.3, cls: "y", ch: "%" }];
    var g = blank(W, H + 2);
    for (var x = 0; x < W; x++) {
      var hs = nets.map(function (n) {
        var u = (x - (x0 + (n.c - 1) * step)) / (2 * step + 0.5);
        return Math.abs(u) < 1 ? n.lvl * (1 - u * u) : 0;
      });
      for (var r = 0; r < H; r++) {
        var level = H - 1 - r;
        var pick = -1;
        for (var i = 0; i < nets.length; i++) if (hs[i] > level && (pick < 0 || hs[i] < hs[pick])) pick = i;
        if (pick < 0) continue;
        var frac = hs[pick] - level;
        g[r][x] = frac < 1 ? [frac > 0.66 ? ":" : frac > 0.33 ? "." : "_", nets[pick].cls] : [nets[pick].ch, nets[pick].cls];
      }
    }
    for (x = 0; x < W; x++) g[H][x] = ["-", "dim"];
    [1, 3, 5, 7, 9, 11, 13].forEach(function (c) {
      String(c).split("").forEach(function (d, k) { g[H + 1][x0 + (c - 1) * step + k] = [d, "dim"]; });
    });
    return gridHtml(g);
  }

  // Coverage of a two-room home: strong = green, weak = red, a wall in the middle.
  function heatArt() {
    var W = 34, H = 8, RAMP = " .,:-=+*#%@";
    var aps = [{ x: 8, y: 3 }, { x: 26, y: 5 }];
    var g = blank(W, H);
    for (var y = 0; y < H; y++) {
      for (var x = 0; x < W; x++) {
        if (x === 17 && y !== 4) { g[y][x] = ["|", "dim"]; continue; }
        var best = 0;
        aps.forEach(function (a) {
          var dx = x - a.x, dy = (y - a.y) * 2.1;
          best = Math.max(best, 1 - Math.sqrt(dx * dx + dy * dy) / 15);
        });
        if (x === 17) best *= 0.6;
        var v = Math.max(0, best);
        g[y][x] = [RAMP.charAt(Math.max(1, Math.round(v * (RAMP.length - 1)))), v > 0.55 ? "g" : v > 0.3 ? "y" : "r"];
      }
    }
    aps.forEach(function (a) { g[a.y][a.x] = ["A", "b"]; });
    return gridHtml(g);
  }

  // Scrolling sparklines, one per network.
  var LEVEL_CHARS = "_.,-~*'^";
  var series = [
    { name: "Maison-5G ", base: 6, cls: "b", v: [] },
    { name: "Maison    ", base: 3.6, cls: "g", v: [] },
    { name: "Voisin_2.4", base: 1.6, cls: "y", v: [] }
  ];
  function stepSeries(s, i) {
    var drop = i === 1 && Math.random() < 0.08 ? -2.6 : 0; // an occasional drop-out
    s.v.push(s.base + (Math.random() - 0.5) * 1.1 + drop);
    if (s.v.length > 22) s.v.shift();
  }
  for (var n = 0; n < 22; n++) series.forEach(stepSeries);
  function timeArt() {
    var lines = series.map(function (s) {
      return '<span class="dim">' + esc(s.name) + '</span> <span class="' + s.cls + '">' +
        s.v.map(function (x) { return LEVEL_CHARS.charAt(Math.max(0, Math.min(7, Math.round(x)))); }).join("") + "</span>";
    });
    lines.push('<span class="dim">           -90 dBm .......... -30 dBm</span>');
    return lines.join("\n");
  }

  function setupArts() {
    var c = document.getElementById("art-channels"); if (c) c.innerHTML = channelArt();
    var h = document.getElementById("art-heat"); if (h) h.innerHTML = heatArt();
    var t = document.getElementById("art-time");
    if (!t) return;
    t.innerHTML = timeArt();
    if (reduceMotion) return;
    var shown = false;
    if ("IntersectionObserver" in window) new IntersectionObserver(function (e) { shown = e[0].isIntersecting; }).observe(t);
    setInterval(function () {
      if (!shown || document.hidden) return;
      series.forEach(stepSeries);
      t.innerHTML = timeArt();
    }, 700);
  }

  /* ───────────────────────── home: stats & downloads ───────────────────────── */

  function detectOs() {
    var ua = navigator.userAgent || "";
    var p = ((navigator.userAgentData && navigator.userAgentData.platform) || navigator.platform || "").toLowerCase();
    if (/android/i.test(ua)) return "android";
    if (/iphone|ipad|ipod/i.test(ua) || (p === "macintel" && navigator.maxTouchPoints > 1)) return "ios";
    if (/win/.test(p) || /windows/i.test(ua)) return "windows";
    if (/mac/.test(p) || /mac os/i.test(ua)) return "macos";
    if (/linux|x11|cros/.test(p) || /linux/i.test(ua)) return "linux";
    return "unknown";
  }
  var OS_NAMES = { android: "Android", windows: "Windows", macos: "macOS", linux: "Linux" };
  var os = detectOs();

  function sizeText(bytes) {
    if (!bytes) return "";
    var mb = bytes / 1048576;
    if (mb >= 1) {
      var v = Math.round(mb * 10) / 10;
      try { v = v.toLocaleString(locale()); } catch (e) { /* keep */ }
      return v + " " + T("mb");
    }
    return Math.round(bytes / 1024) + " " + T("kb");
  }

  // Same rules as the app's update checker (shared/.../core/update/Releases.kt).
  function classify(assets) {
    var out = { android: [], windows: [], macos: [], linux: [] };
    (assets || []).forEach(function (a) {
      var n = a.name.toLowerCase();
      var f = { name: a.name, url: a.browser_download_url, size: a.size };
      if (/\.apk$/.test(n)) {
        if (n.indexOf("debug") >= 0) return;
        var abi = ["arm64-v8a", "armeabi-v7a", "x86_64", "x86", "universal"].filter(function (x) { return n.indexOf(x) >= 0; })[0];
        f.label = !abi || abi === "universal" ? T("universal") : abi;
        f.rank = (!abi || abi === "universal" ? 0 : abi === "arm64-v8a" ? 1 : 2) + (n.indexOf("unsigned") >= 0 ? 10 : 0);
        out.android.push(f);
      } else if (/\.exe$/.test(n)) { f.label = T("installer") + " .exe"; f.rank = 0; out.windows.push(f); }
      else if (/\.msi$/.test(n)) { f.label = T("installer") + " .msi"; f.rank = 1; out.windows.push(f); }
      else if (/\.dmg$/.test(n)) { f.label = T("diskImage") + " .dmg"; f.rank = 0; out.macos.push(f); }
      else if (/\.deb$/.test(n)) { f.label = T("pkg") + " .deb (Debian, Ubuntu)"; f.rank = 0; out.linux.push(f); }
      else if (/\.rpm$/.test(n)) { f.label = T("pkg") + " .rpm (Fedora, openSUSE)"; f.rank = 1; out.linux.push(f); }
      else if (/\.appimage$/.test(n)) { f.label = "AppImage"; f.rank = 2; out.linux.push(f); }
    });
    Object.keys(out).forEach(function (k) { out[k].sort(function (a, b) { return a.rank - b.rank; }); });
    return out;
  }

  function countUp(el, value) {
    if (reduceMotion) { el.textContent = number(value); return; }
    var start = performance.now(), duration = 900;
    (function frame(now) {
      var k = Math.min(1, (now - start) / duration);
      el.textContent = number(Math.round(value * (1 - Math.pow(1 - k, 3))));
      if (k < 1) requestAnimationFrame(frame);
    })(start);
  }

  var homeData; // undefined = loading, false = failed, else { releases, stars }

  function setupHome() {
    setupField();
    setupArts();
    setupLogo();
    renderers.push(renderDownloads, function () { renderStats(false); });
    Promise.all([loadReleases(), getJson(API).catch(function () { return null; })])
      .then(function (r) { homeData = { releases: r[0], stars: r[1] ? r[1].stargazers_count : null }; })
      .catch(function () { homeData = false; })
      .then(function () { renderDownloads(); renderStats(true); });
  }

  function renderStats(animate) {
    var stars = document.getElementById("stat-stars");
    if (!stars || homeData === undefined) return;
    var version = document.getElementById("stat-version");
    var downloads = document.getElementById("stat-downloads");
    if (!homeData) { stars.textContent = version.textContent = downloads.textContent = "—"; return; }
    var latest = newestStable(homeData.releases);
    var total = totalDownloads(homeData.releases);
    version.textContent = latest ? "v" + latest.tag_name.replace(/^v/i, "") : "—";
    if (animate) {
      if (homeData.stars != null) countUp(stars, homeData.stars); else stars.textContent = "—";
      countUp(downloads, total);
    } else {
      stars.textContent = homeData.stars != null ? number(homeData.stars) : "—";
      downloads.textContent = number(total);
    }
  }

  function renderDownloads() {
    var status = document.getElementById("dl-status");
    if (!status) return;
    var osEl = document.getElementById("dl-os");
    var primary = document.getElementById("dl-primary");
    var meta = document.getElementById("dl-meta");
    osEl.textContent = os === "ios" ? T("ios") : OS_NAMES[os] || T("unknown");
    document.querySelectorAll(".platform").forEach(function (el) {
      el.classList.toggle("is-current", el.getAttribute("data-os") === os);
    });
    if (homeData === undefined) return; // still loading: keep the HTML defaults

    var lists = document.querySelectorAll("[data-files]");
    var release = homeData ? newestStable(homeData.releases) : null;
    if (!release) {
      var none = homeData !== false;
      status.textContent = none ? T("none") : T("failed");
      meta.textContent = none ? T("noneBody") : T("failedBody");
      primary.textContent = T("follow");
      primary.href = none ? "https://github.com/" + REPO : RELEASES_PAGE;
      lists.forEach(function (ul) {
        ul.innerHTML = none
          ? '<li class="dim">' + esc(T("soon")) + '</li><li><a href="' + BUILDING_DOC + '" rel="noopener">' + esc(T("build")) + "</a></li>"
          : '<li><a href="' + RELEASES_PAGE + '" rel="noopener">github releases</a></li>';
      });
      return;
    }
    var files = classify(release.assets);
    status.textContent = T("latest")(release.tag_name.replace(/^v/i, ""), release.prerelease ? T("beta") : "");
    meta.textContent = release.published_at ? T("published")(formatDate(release.published_at)) : "";
    var mine = files[os] && files[os][0];
    if (mine) {
      primary.textContent = T("downloadFor")(OS_NAMES[os], "." + mine.name.split(".").pop().toLowerCase(), sizeText(mine.size));
      primary.href = mine.url;
    } else {
      primary.textContent = T("dlAll");
      primary.href = "releases.html";
    }
    lists.forEach(function (ul) {
      var fs = files[ul.getAttribute("data-files")];
      ul.innerHTML = fs.length ? fs.map(function (f) {
        return '<li><a href="' + esc(f.url) + '" rel="noopener">' + esc(f.label) + '</a> <span class="size">' + esc(sizeText(f.size)) + "</span></li>";
      }).join("") : '<li class="dim">' + esc(T("noFile")) + "</li>";
    });
  }

  /* ───────────────────────── releases page ───────────────────────── */

  // Minimal Markdown for release notes: headings, lists, paragraphs, bold, code, links.
  function markdown(md) {
    function inline(s) {
      return esc(s)
        .replace(/`([^`]+)`/g, "<code>$1</code>")
        .replace(/\*\*([^*]+)\*\*/g, "<b>$1</b>")
        .replace(/\[([^\]]+)\]\((https?:\/\/[^)\s"]+)\)/g, '<a href="$2" rel="noopener">$1</a>');
    }
    var html = "", inList = false, para = [];
    function flushPara() { if (para.length) { html += "<p>" + inline(para.join(" ")) + "</p>"; para = []; } }
    function closeList() { if (inList) { html += "</ul>"; inList = false; } }
    String(md || "").replace(/\r/g, "").split("\n").forEach(function (line) {
      var t = line.trim();
      var h = /^#{1,6}\s+(.*)$/.exec(t);
      var li = /^[-*+]\s+(.*)$/.exec(t);
      if (!t) { flushPara(); closeList(); }
      else if (h) { flushPara(); closeList(); html += "<h4>" + inline(h[1]) + "</h4>"; }
      else if (li) { flushPara(); if (!inList) { html += "<ul>"; inList = true; } html += "<li>" + inline(li[1]) + "</li>"; }
      else { closeList(); para.push(t); }
    });
    flushPara(); closeList();
    return html;
  }

  // A Wi-Fi symbol whose arcs have faded out: no release yet.
  var EMPTY_ART =
    " .-~~~~~~~~~-.\n" +
    "'   .-~~~-.   '\n" +
    "   '   .   '\n" +
    "       ·\n";

  function setupReleases() {
    var list = document.getElementById("list");
    var summary = document.getElementById("summary");
    var data; // undefined = loading, false = failed
    function render() {
      if (data === undefined) return;
      if (data === false) { summary.textContent = ""; list.innerHTML = '<p class="dim">' + esc(T("relFailed")) + "</p>"; return; }
      if (!data.length) {
        summary.textContent = "";
        list.innerHTML = '<div class="empty"><pre class="dim" lang="en">' + esc(EMPTY_ART) + "</pre><p><b>" + esc(T("relNone")) + "</b></p><p>" +
          esc(T("relNoneBody")) + '</p><p><a class="btn" href="commits.html">' + esc(T("navCommits")) + "</a></p></div>";
        return;
      }
      summary.textContent = T("relSummary")(data.length, totalDownloads(data));
      var latest = newestStable(data);
      list.innerHTML = data.map(function (r) {
        var count = totalDownloads([r]);
        var badges = (r === latest ? '<span class="badge latest">' + esc(T("relLatest")) + "</span>" : "") +
          (r.prerelease ? '<span class="badge beta">' + esc(T("beta")) + "</span>" : "");
        var files = (r.assets || []).map(function (a) {
          return '<li><a href="' + esc(a.browser_download_url) + '" rel="noopener">' + esc(a.name) + '</a> <span class="size">' +
            esc(sizeText(a.size)) + " · " + esc(T("relDownloads")(a.download_count || 0)) + "</span></li>";
        }).join("");
        return '<article class="frame release"><h2 class="frame-title">' + esc(r.tag_name) + badges + "</h2>" +
          '<p class="release-meta">' + esc(formatDate(r.published_at)) + " · " + esc(T("relDownloads")(count)) +
          ' · <a href="' + esc(r.html_url) + '" rel="noopener">github ↗</a></p>' +
          '<div class="notes">' + (r.body ? markdown(r.body) : '<p class="dim">' + esc(T("relNoNotes")) + "</p>") + "</div>" +
          (files ? '<h4 class="dim small">' + esc(T("relFiles")) + '</h4><ul class="files">' + files + "</ul>" : "") +
          "</article>";
      }).join("");
    }
    renderers.push(render);
    loadReleases().then(function (r) { data = r; }).catch(function () { data = false; }).then(render);
  }

  /* ───────────────────────── commits page ───────────────────────── */

  function setupCommits() {
    var list = document.getElementById("list");
    var more = document.getElementById("more");
    var commits = [], pageNo = 1, done = false, failed = false, PER_PAGE = 30;

    function render() {
      if (failed && !commits.length) { list.innerHTML = '<p class="dim">' + esc(T("commitsFailed")) + "</p>"; more.hidden = true; return; }
      var html = "", lastDay = "";
      commits.forEach(function (c) {
        var when = (c.commit.author && c.commit.author.date) || (c.commit.committer && c.commit.committer.date) || "";
        var day = formatDate(when);
        if (day !== lastDay) { html += '<h2 class="day">' + esc(day) + "</h2>"; lastDay = day; }
        var first = (c.commit.message || "").split("\n")[0];
        var m = /^([a-z]+)(\([^)]*\))?(!?):\s*(.*)$/i.exec(first);
        var msg = m ? '<span class="type">' + esc(m[1] + (m[2] || "") + m[3]) + ":</span> " + esc(m[4]) : esc(first);
        var author = (c.commit.author && c.commit.author.name) || (c.author && c.author.login) || "";
        html += '<div class="commit"><a class="sha" href="' + esc(c.html_url) + '" rel="noopener">' + esc(c.sha.slice(0, 7)) + "</a>" +
          '<span class="msg">' + msg + "</span>" +
          '<span class="meta">' + esc(T("commitsBy")) + " " + esc(author) + " · " + esc(formatDate(when, true)) + "</span></div>";
      });
      if (done && commits.length) html += '<p class="dim small">— ' + esc(T("commitsEnd")) + " —</p>";
      list.innerHTML = html;
      more.hidden = done || failed;
    }

    function load() {
      more.disabled = true;
      getJson(API + "/commits?per_page=" + PER_PAGE + "&page=" + pageNo).then(function (batch) {
        batch = batch || [];
        commits = commits.concat(batch);
        if (batch.length < PER_PAGE) done = true;
        pageNo++;
      }).catch(function () { failed = true; }).then(function () { more.disabled = false; render(); });
    }

    more.addEventListener("click", load);
    renderers.push(render);
    load();
  }

  /* ───────────────────────── start ───────────────────────── */

  readPalette();
  setupLangSelect();
  applyLang();
  runLoader();
  setupScrambles();
  setupSpectrums();
  setupFrameHover();
  if (page === "home") setupHome();
  else if (page === "releases") setupReleases();
  else if (page === "commits") setupCommits();
})();
