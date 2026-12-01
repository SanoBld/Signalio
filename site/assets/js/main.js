/* Signalio site. No dependencies, no tracking. */
(function () {
  "use strict";

  var REPO = "SanoBld/Signalio";
  var RELEASES = "https://github.com/" + REPO + "/releases";
  var API = "https://api.github.com/repos/" + REPO + "/releases?per_page=15";
  var BUILDING = "https://github.com/" + REPO + "/blob/main/docs/building.md";
  var reduceMotion = matchMedia("(prefers-reduced-motion: reduce)").matches;

  /* ───────────────────────── i18n ───────────────────────── */

  var EN = {
    skip: "skip to content",
    navFeatures: "[features]", navPros: "[who it's for]", navDownload: "[download]",
    tagline: "wi-fi analyzer for field professionals_",
    lead: "Scan, map, measure and document a Wi-Fi network from an Android phone or a Windows, macOS or Linux PC. Open source, no account, no ads.",
    ctaDownload: "[ ↓ download ]", ctaGithub: "[ source code ↗ ]", chipLangs: "7 languages",
    readoutHint: "move the mouse: you are the device taking measurements",
    prosTitle: "who it's for",
    prosLead: "A field tool for people who install, troubleshoot and bill Wi-Fi.",
    pro1Title: "installers & integrators",
    pro1a: "find free channels before mounting access points",
    pro1b: "check coverage room by room on the floor plan",
    pro1c: "hand the client a clean PDF report",
    pro2Title: "it technicians & msps",
    pro2a: "diagnose “the Wi-Fi is slow” in minutes",
    pro2b: "spot overlaps and neighbours that are too loud",
    pro2c: "measure throughput before / after your work",
    pro3Title: "freelancers & small firms",
    pro3a: "one tool on phone and PC",
    pro3b: "no subscription, no account, data stays local",
    pro3c: "CSV / JSON exports for your own sheets",
    featTitle: "the app in detail",
    f1Title: "networks",
    f1Text: "Every access point around you: signal strength, channel, width, 2.4 / 5 / 6 GHz band, security, vendor and estimated distance. Favourites, sorting, filters and weak-signal alerts.",
    f2Title: "channels",
    f2Text: "2.4 / 5 / 6 GHz channel graphs, a score for each channel, overlaps, and the channels allowed in your country. The quietest channel stands out.",
    f3Title: "heatmap",
    f3Text: "Import a floor plan, calibrate it to real scale, place your measurements: coverage appears, per access point or as a threshold view. OpenStreetMap or satellite background outdoors. SVG, CSV and project export.",
    f4Title: "speed",
    f4Text: "Download / upload test, latency and jitter, with a choice of server (Cloudflare, OVHcloud, Hetzner, Tele2 or your own) and an exportable history.",
    f5Title: "time graph",
    f5Text: "Each network's signal over time, to catch drop-outs and interference. Record a session and export it as CSV.",
    f6Title: "reports & exports",
    f6Text: "Paginated PDF report, CSV (UTF-8, UTC timestamps), JSON, SVG. Back up and restore all your settings in one file.",
    m1Title: "diagnostics", m1Text: "open networks, WEP/WPA, crowded channels, overlaps",
    m2Title: "my device", m2Text: "network adapters, link speed, IP, driver, Wi-Fi capabilities",
    m3Title: "material you", m3Text: "light, dark, pure black theme, system colours",
    m4Title: "7 languages", m4Text: "French, English, Spanish, Portuguese, Chinese, Hindi, Arabic",
    m5Title: "lightweight", m5Text: "pauses in the background, memory kept in check",
    m6Title: "updates", m6Text: "the app tells you when a new version is out",
    flowTitle: "a typical job",
    s1: "scan", s1t: "neighbouring networks, their power and the freest channel",
    s2: "map", s2t: "import the plan, walk, place measurements, see weak spots",
    s3: "measure", s3t: "real throughput and latency, before and after tuning",
    s4: "deliver", s4t: "a PDF report and the CSV data for the client",
    dlTitle: "download",
    dlLoading: "looking for the latest version…",
    dlDetected: "detected system:",
    dlAll: "[ ↓ see versions ]", dlChangelog: "[ release notes ↗ ]",
    reqAndroid: "Android 8.0 or later", reqWindows: "Windows 10 / 11, 64-bit", reqMac: "Apple silicon (M1 and later)", reqLinux: "NetworkManager (nmcli)",
    dlNote: "Installers are not signed yet: Windows SmartScreen or macOS Gatekeeper may show a warning the first time. Every file comes straight from the project's GitHub releases.",
    q1: "Why does the app ask for location on Android?",
    a1: "Android requires it to list Wi-Fi networks (a network can reveal a place). Signalio neither stores nor sends your location: it is used for scanning and, if you turn it on, for the heatmap's map background.",
    q2: "Does my data go anywhere?",
    a2: "No. No account, no usage statistics. The app only goes online for what you ask: speed test, map background, and a small update check on GitHub (can be turned off).",
    q3: "How do I update?",
    a3: "The app checks for new versions and shows a banner, plus a system notification. One click downloads the right file for your device; installing it replaces the old version and keeps your settings.",
    q4: "Does scanning work on recent macOS?",
    a4: "Yes. Apple removed the “airport” tool in macOS 14.4: Signalio then uses system_profiler.",
    q5: "Which file should I pick on Android?",
    a5: "This site picks for you. Otherwise: “arm64-v8a” for almost every recent phone, “universal” if unsure.",
    q6: "Is it free for professional use?",
    a6: "Yes. Signalio is free software under the GPL-3.0 licence: use it at your clients' sites with no fee and no per-seat licence.",
    footLicense: "free software, GPL-3.0",
    footReleases: "[releases]", footCommits: "[commits]", footBug: "[report a bug]", footLicenseLink: "[licence]",
    footCredits: "Maple Mono font (OFL) · maps © OpenStreetMap · ASCII logo in ANSI Shadow"
  };

  // Texts built by the script, in both languages.
  var DYN = {
    fr: {
      themeToLight: "[clair]", themeToDark: "[sombre]", langOther: "[en]",
      position: "position", ch: "canal",
      latest: function (v, d) { return "dernière version : v" + v + (d ? " · " + d : ""); },
      beta: "bêta",
      none: "pas encore de version publiée",
      noneBody: "Les premiers installateurs arrivent bientôt. En attendant, suivez le dépôt ou compilez depuis les sources.",
      failed: "impossible de joindre github",
      failedBody: "Toutes les versions restent disponibles sur la page des releases.",
      downloadFor: function (os, kind, size) { return "[ ↓ télécharger pour " + os + " (" + kind + (size ? " · " + size : "") + ") ]"; },
      follow: "[ suivre le projet ↗ ]",
      build: "compiler depuis les sources ↗",
      soon: "bientôt",
      noFile: "pas de fichier dans cette version",
      ios: "iOS (non pris en charge : Apple interdit aux apps de scanner le Wi-Fi)",
      unknown: "inconnu",
      mb: "Mo", kb: "Ko",
      universal: "universel (tous les téléphones)",
      installer: "installateur", pkg: "paquet",
      published: function (d) { return "publiée le " + d; }
    },
    en: {
      themeToLight: "[light]", themeToDark: "[dark]", langOther: "[fr]",
      position: "position", ch: "ch",
      latest: function (v, d) { return "latest version: v" + v + (d ? " · " + d : ""); },
      beta: "beta",
      none: "no release yet",
      noneBody: "The first installers are coming soon. Meanwhile, watch the repository or build from source.",
      failed: "could not reach github",
      failedBody: "Every version is still available on the releases page.",
      downloadFor: function (os, kind, size) { return "[ ↓ download for " + os + " (" + kind + (size ? " · " + size : "") + ") ]"; },
      follow: "[ watch the project ↗ ]",
      build: "build from source ↗",
      soon: "soon",
      noFile: "no file in this release",
      ios: "iOS (not supported: Apple does not let apps scan Wi-Fi)",
      unknown: "unknown",
      mb: "MB", kb: "KB",
      universal: "universal (any phone)",
      installer: "installer", pkg: "package",
      published: function (d) { return "published " + d; }
    }
  };

  var FR = {};
  var lang = localStorage.getItem("lang") || ((navigator.language || "fr").toLowerCase().indexOf("fr") === 0 ? "fr" : "en");
  function D() { return DYN[lang]; }

  function applyLang() {
    document.documentElement.lang = lang;
    document.querySelectorAll("[data-i18n]").forEach(function (el) {
      var k = el.getAttribute("data-i18n");
      if (!(k in FR)) FR[k] = el.textContent;
      var v = lang === "en" ? EN[k] : FR[k];
      if (v != null) el.textContent = v;
    });
    document.getElementById("lang-toggle").textContent = D().langOther;
    applyThemeLabel();
    renderDownloads();
  }

  /* ───────────────────────── theme ───────────────────────── */

  function applyThemeLabel() {
    var dark = document.documentElement.dataset.theme !== "light";
    document.getElementById("theme-toggle").textContent = dark ? D().themeToLight : D().themeToDark;
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.content = dark ? "#0a0c0b" : "#f3f1e8";
  }

  document.getElementById("theme-toggle").addEventListener("click", function () {
    var next = document.documentElement.dataset.theme === "light" ? "dark" : "light";
    document.documentElement.dataset.theme = next;
    localStorage.setItem("theme", next);
    applyThemeLabel();
    readPalette();
    field.redraw();
    renderArts();
  });

  document.getElementById("lang-toggle").addEventListener("click", function () {
    lang = lang === "fr" ? "en" : "fr";
    localStorage.setItem("lang", lang);
    applyLang();
  });

  var palette = {};
  function readPalette() {
    var cs = getComputedStyle(document.documentElement);
    ["fg", "muted", "line", "blue", "green", "yellow", "red", "bg"].forEach(function (k) {
      palette[k] = cs.getPropertyValue("--" + k).trim();
    });
  }

  /* ───────────────────────── hero: ascii signal field ───────────────────────── */

  // Three access points drift slowly; every cell shows the strongest signal it receives,
  // drawn with a density ramp and the colour of that access point. The pointer is the
  // measuring device: the readout shows what it would receive there.
  var RAMP = " .·:-=+*#%@";

  var field = (function () {
    var canvas = document.getElementById("field");
    var ctx = canvas.getContext("2d");
    var readout = document.getElementById("readout");
    var aps = [
      { name: "Bureau-5G", ch: 36, color: "blue", ax: 0.78, ay: 0.38, rx: 0.10, ry: 0.16, sp: 0.07, ph: 0.0, tx: -28 },
      { name: "Atelier", ch: 6, color: "green", ax: 0.52, ay: 0.78, rx: 0.16, ry: 0.10, sp: 0.05, ph: 2.1, tx: -34 },
      { name: "Invités", ch: 11, color: "yellow", ax: 0.95, ay: 0.85, rx: 0.08, ry: 0.10, sp: 0.06, ph: 4.0, tx: -40 }
    ];
    var cw = 8, ch = 14, cols = 0, rows = 0, fs = 13, dpr = 1;
    var pointer = null;
    var running = false, visible = true, last = 0, t0 = performance.now();
    var LEVELS = 5;
    var buckets = [];

    function resize() {
      var r = canvas.getBoundingClientRect();
      dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.round(r.width * dpr);
      canvas.height = Math.round(r.height * dpr);
      fs = r.width < 600 ? 11 : 13;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      ctx.font = fs + "px " + getComputedStyle(document.body).fontFamily;
      ctx.textBaseline = "top";
      cw = ctx.measureText("M").width || fs * 0.6;
      ch = Math.round(fs * 1.25);
      cols = Math.ceil(r.width / cw);
      rows = Math.ceil(r.height / ch);
    }

    function apPos(ap, t) {
      return {
        x: (ap.ax + ap.rx * Math.sin(t * ap.sp * 2 + ap.ph)) * cols,
        y: (ap.ay + ap.ry * Math.cos(t * ap.sp * 3 + ap.ph)) * rows
      };
    }

    // Received power in dBm at a distance d (cells), log-distance path loss.
    function rssi(ap, d) { return ap.tx - 22 * Math.log10(1 + d / 2.5); }

    function draw(now) {
      var t = (now - t0) / 1000;
      var w = canvas.width / dpr, h = canvas.height / dpr;
      ctx.clearRect(0, 0, w, h);
      var pos = aps.map(function (ap) { return apPos(ap, t); });
      var aspect = ch / cw;
      for (var b = 0; b < aps.length * LEVELS; b++) buckets[b] = [];
      for (var y = 0; y < rows; y++) {
        for (var x = 0; x < cols; x++) {
          var best = -1, bestV = 0;
          for (var i = 0; i < aps.length; i++) {
            var dx = x - pos[i].x, dy = (y - pos[i].y) * aspect;
            var d = Math.sqrt(dx * dx + dy * dy);
            var s = (rssi(aps[i], d) + 92) / 62; // -92 dBm .. -30 dBm -> 0..1
            if (s <= 0) continue;
            // Wavefronts travelling outwards.
            s *= 0.74 + 0.26 * Math.sin(d * 0.5 - t * 2.4 + i);
            if (s > bestV) { bestV = s; best = i; }
          }
          if (best < 0 || bestV < 0.14) continue;
          var v = Math.min(bestV, 1);
          var c = RAMP.charAt(Math.max(1, Math.round(v * (RAMP.length - 1))));
          var lvl = Math.min(LEVELS - 1, Math.floor(v * LEVELS));
          buckets[best * LEVELS + lvl].push(x, y, c);
        }
      }
      for (var k = 0; k < buckets.length; k++) {
        var list = buckets[k];
        if (!list.length) continue;
        var ap = aps[Math.floor(k / LEVELS)];
        ctx.fillStyle = palette[ap.color];
        ctx.globalAlpha = 0.16 + 0.2 * (k % LEVELS);
        for (var j = 0; j < list.length; j += 3) ctx.fillText(list[j + 2], list[j] * cw, list[j + 1] * ch);
      }
      ctx.globalAlpha = 1;
      // Access point markers.
      ctx.fillStyle = palette.fg;
      pos.forEach(function (p, i) {
        var px = Math.round(p.x) * cw, py = Math.round(p.y) * ch;
        ctx.fillText("◆ " + aps[i].name, px, py);
      });
      if (pointer) drawPointer(pos, aspect);
    }

    function drawPointer(pos, aspect) {
      var bx = -1, bv = -999;
      for (var i = 0; i < aps.length; i++) {
        var dx = pointer.x / cw - pos[i].x, dy = (pointer.y / ch - pos[i].y) * aspect;
        var r = rssi(aps[i], Math.sqrt(dx * dx + dy * dy));
        if (r > bv) { bv = r; bx = i; }
      }
      ctx.fillStyle = palette.fg;
      ctx.fillText("+", Math.floor(pointer.x / cw) * cw, Math.floor(pointer.y / ch) * ch);
      var ap = aps[bx];
      var dbm = Math.round(Math.max(bv, -95));
      readout.innerHTML = "&gt; " + D().position + " : <b>" + ap.name + "</b> · " + D().ch + " " + ap.ch +
        " · <b>" + String(dbm).replace("-", "−") + " dBm</b>";
    }

    function loop(now) {
      if (!running) return;
      if (now - last > 50) { last = now; draw(now); } // ~20 fps is plenty for this
      requestAnimationFrame(loop);
    }

    function start() {
      if (running || reduceMotion || !visible || document.hidden) return;
      running = true;
      requestAnimationFrame(loop);
    }
    function stop() { running = false; }

    canvas.closest(".hero").addEventListener("pointermove", function (e) {
      var r = canvas.getBoundingClientRect();
      pointer = { x: e.clientX - r.left, y: e.clientY - r.top };
      if (!running) draw(performance.now());
    });
    canvas.closest(".hero").addEventListener("pointerleave", function () {
      pointer = null;
      readout.innerHTML = '&gt; <span data-i18n="readoutHint">' + esc(lang === "en" ? EN.readoutHint : FR.readoutHint) + "</span>";
      if (!running) draw(performance.now());
    });

    if ("IntersectionObserver" in window) {
      new IntersectionObserver(function (entries) {
        visible = entries[0].isIntersecting;
        visible ? start() : stop();
      }).observe(canvas);
    }
    document.addEventListener("visibilitychange", function () { document.hidden ? stop() : start(); });
    var rt;
    window.addEventListener("resize", function () {
      clearTimeout(rt);
      rt = setTimeout(function () { resize(); draw(performance.now()); }, 120);
    });

    return {
      init: function () { resize(); draw(t0 + 6000); start(); },
      redraw: function () { draw(performance.now()); }
    };
  })();

  /* ───────────────────────── feature illustrations ───────────────────────── */

  function esc(s) { return s.replace(/&/g, "&amp;").replace(/</g, "&lt;"); }

  // Joins a grid of [char, class] cells into HTML, grouping runs of the same class.
  function gridHtml(grid) {
    return grid.map(function (row) {
      var out = "", cur = null, buf = "";
      row.forEach(function (cell) {
        if (cell[1] !== cur) {
          if (buf) out += cur ? '<span class="' + cur + '">' + esc(buf) + "</span>" : esc(buf);
          cur = cell[1]; buf = "";
        }
        buf += cell[0];
      });
      if (buf) out += cur ? '<span class="' + cur + '">' + esc(buf) + "</span>" : esc(buf);
      return out;
    }).join("\n");
  }

  function blank(w, h) {
    var g = [];
    for (var y = 0; y < h; y++) { g.push([]); for (var x = 0; x < w; x++) g[y].push([" ", null]); }
    return g;
  }

  // 2.4 GHz channel graph: each network is a parabola centred on its channel (area chart with
  // partial blocks on the edge). Where curves overlap, the lower one is drawn in front.
  function channelArt() {
    var step = 2, x0 = 2, W = x0 + 12 * step + 4, H = 6;
    var EDGE = "▁▂▃▄▅▆▇█";
    var nets = [{ c: 1, lvl: 3.6, cls: "g" }, { c: 6, lvl: 5.7, cls: "b" }, { c: 8, lvl: 2.4, cls: "r" }, { c: 11, lvl: 4.3, cls: "y" }];
    var g = blank(W, H + 2);
    for (var x = 0; x < W; x++) {
      var hs = nets.map(function (n) {
        var u = (x - (x0 + (n.c - 1) * step)) / (2 * step + 0.5);
        return Math.abs(u) < 1 ? n.lvl * (1 - u * u) : 0;
      });
      for (var r = 0; r < H; r++) {
        var level = H - 1 - r; // 0 = bottom row
        var pick = -1;
        nets.forEach(function (n, i) {
          if (hs[i] > level && (pick < 0 || hs[i] < hs[pick])) pick = i;
        });
        if (pick < 0) continue;
        var top = hs[pick] - level < 1;
        g[r][x] = top ? [EDGE.charAt(Math.max(0, Math.min(7, Math.floor((hs[pick] - level) * 8)))), nets[pick].cls]
          : ["░", nets[pick].cls];
      }
    }
    for (x = 0; x < W; x++) g[H][x] = ["─", "dim"];
    [1, 3, 5, 7, 9, 11, 13].forEach(function (c) {
      String(c).split("").forEach(function (d, k) { g[H + 1][x0 + (c - 1) * step + k] = [d, "dim"]; });
    });
    return gridHtml(g);
  }

  // Coverage of a floor: two access points, strong = green, weak = red.
  function heatArt() {
    var W = 34, H = 8;
    var aps = [{ x: 8, y: 3 }, { x: 26, y: 5 }];
    var g = blank(W, H);
    for (var y = 0; y < H; y++) {
      for (var x = 0; x < W; x++) {
        var best = 0;
        aps.forEach(function (a) {
          var dx = x - a.x, dy = (y - a.y) * 2.1;
          var d = Math.sqrt(dx * dx + dy * dy);
          best = Math.max(best, 1 - d / 15);
        });
        // A wall between the two rooms.
        if (x === 17 && y !== 4) { g[y][x] = ["│", "dim"]; continue; }
        if (x === 17) best *= 0.6;
        var v = Math.max(0, best);
        var c = RAMP.charAt(Math.max(1, Math.round(v * (RAMP.length - 1))));
        g[y][x] = [c, v > 0.55 ? "g" : v > 0.3 ? "y" : "r"];
      }
    }
    aps.forEach(function (a) { g[a.y][a.x] = ["◆", "b"]; });
    return gridHtml(g);
  }

  // Scrolling sparklines, one per network.
  var timeSeries = null;
  var BARS = "▁▂▃▄▅▆▇█";
  function timeArt() {
    var N = 22;
    if (!timeSeries) {
      timeSeries = [
        { name: "Bureau-5G", base: 6, cls: "b", v: [] },
        { name: "Atelier  ", base: 3.6, cls: "g", v: [] },
        { name: "Invités  ", base: 1.6, cls: "y", v: [] }
      ];
      for (var i = 0; i < N; i++) timeSeries.forEach(stepSeries);
    }
    var lines = timeSeries.map(function (s) {
      return '<span class="dim">' + esc(s.name) + "</span> " + '<span class="' + s.cls + '">' +
        s.v.map(function (x) { return BARS.charAt(Math.max(0, Math.min(7, Math.round(x)))); }).join("") + "</span>";
    });
    lines.push('<span class="dim">          -90 dBm ·········· -30 dBm</span>');
    return lines.join("\n");
  }
  function stepSeries(s) {
    var drop = s.name.indexOf("Atelier") === 0 && Math.random() < 0.08 ? -2.6 : 0; // an occasional drop-out
    s.v.push(s.base + (Math.random() - 0.5) * 1.1 + drop);
    if (s.v.length > 22) s.v.shift();
  }

  function renderArts() {
    var c = document.getElementById("art-channels"); if (c) c.innerHTML = channelArt();
    var h = document.getElementById("art-heat"); if (h) h.innerHTML = heatArt();
    var t = document.getElementById("art-time"); if (t) t.innerHTML = timeArt();
  }

  (function animateTime() {
    var el = document.getElementById("art-time");
    if (!el || reduceMotion) return;
    var shown = false;
    if ("IntersectionObserver" in window) new IntersectionObserver(function (e) { shown = e[0].isIntersecting; }).observe(el);
    setInterval(function () {
      if (!shown || document.hidden) return;
      timeSeries.forEach(stepSeries);
      el.innerHTML = timeArt();
    }, 700);
  })();

  /* ───────────────────────── downloads ───────────────────────── */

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
    return mb >= 1 ? (Math.round(mb * 10) / 10).toString().replace(".", lang === "fr" ? "," : ".") + " " + D().mb
      : Math.round(bytes / 1024) + " " + D().kb;
  }

  // Same rules as the app's update checker (shared/.../core/update/Releases.kt).
  function classify(assets) {
    var out = { android: [], windows: [], macos: [], linux: [] };
    assets.forEach(function (a) {
      var n = a.name.toLowerCase();
      var f = { name: a.name, url: a.browser_download_url, size: a.size };
      if (n.endsWith(".apk")) {
        if (n.indexOf("debug") >= 0) return;
        var abi = ["arm64-v8a", "armeabi-v7a", "x86_64", "x86", "universal"].filter(function (x) { return n.indexOf(x) >= 0; })[0];
        f.label = abi === "universal" || !abi ? D().universal : abi;
        f.rank = abi === "universal" || !abi ? 0 : abi === "arm64-v8a" ? 1 : 2;
        if (n.indexOf("unsigned") >= 0) f.rank += 10;
        out.android.push(f);
      } else if (n.endsWith(".exe")) { f.label = D().installer + " .exe"; f.rank = 0; out.windows.push(f); }
      else if (n.endsWith(".msi")) { f.label = D().installer + " .msi"; f.rank = 1; out.windows.push(f); }
      else if (n.endsWith(".dmg")) { f.label = "disk image .dmg"; f.rank = 0; out.macos.push(f); }
      else if (n.endsWith(".deb")) { f.label = D().pkg + " .deb (Debian, Ubuntu)"; f.rank = 0; out.linux.push(f); }
      else if (n.endsWith(".rpm")) { f.label = D().pkg + " .rpm (Fedora, openSUSE)"; f.rank = 1; out.linux.push(f); }
      else if (n.endsWith(".appimage")) { f.label = "AppImage"; f.rank = 2; out.linux.push(f); }
    });
    Object.keys(out).forEach(function (k) { out[k].sort(function (a, b) { return a.rank - b.rank; }); });
    return out;
  }

  function cmpVersion(a, b) {
    function parts(v) {
      v = v.replace(/^v/i, "").split("+")[0];
      var core = v.split("-")[0].split(".").map(function (x) { return parseInt(x, 10) || 0; });
      return { core: core, pre: v.indexOf("-") >= 0 ? v.slice(v.indexOf("-") + 1) : "" };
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

  var release; // undefined = loading, null = none published, false = error

  function loadRelease() {
    var cached = sessionStorage.getItem("release");
    if (cached) {
      try {
        var c = JSON.parse(cached);
        if (Date.now() - c.at < 10 * 60 * 1000) { release = c.r; renderDownloads(); return; }
      } catch (e) { /* ignore */ }
    }
    fetch(API, { headers: { Accept: "application/vnd.github+json" } })
      .then(function (r) {
        if (r.status === 404) return [];
        if (!r.ok) throw new Error(r.status);
        return r.json();
      })
      .then(function (list) {
        var usable = list.filter(function (r) { return !r.draft && r.tag_name; });
        var stable = usable.filter(function (r) { return !r.prerelease; });
        var pool = stable.length ? stable : usable;
        pool.sort(function (a, b) { return cmpVersion(b.tag_name, a.tag_name); });
        var r = pool[0];
        release = r ? {
          version: r.tag_name.replace(/^v/i, ""),
          date: (r.published_at || "").slice(0, 10),
          url: r.html_url,
          pre: !!r.prerelease,
          assets: (r.assets || []).map(function (a) { return { name: a.name, browser_download_url: a.browser_download_url, size: a.size }; })
        } : null;
        sessionStorage.setItem("release", JSON.stringify({ at: Date.now(), r: release }));
        renderDownloads();
      })
      .catch(function () { release = false; renderDownloads(); });
  }

  function formatDate(iso) {
    if (!iso) return "";
    try {
      return new Date(iso + "T12:00:00Z").toLocaleDateString(lang === "fr" ? "fr-FR" : "en-GB", { day: "numeric", month: "long", year: "numeric" });
    } catch (e) { return iso; }
  }

  function renderDownloads() {
    var status = document.getElementById("dl-status");
    var osEl = document.getElementById("dl-os");
    var primary = document.getElementById("dl-primary");
    var meta = document.getElementById("dl-meta");
    if (!status) return;

    osEl.textContent = os === "ios" ? D().ios : OS_NAMES[os] || D().unknown;
    document.querySelectorAll(".platform").forEach(function (el) {
      el.classList.toggle("is-current", el.getAttribute("data-os") === os);
    });
    if (release === undefined) return; // still loading: keep the HTML defaults

    var lists = document.querySelectorAll("[data-files]");
    if (release === null || release === false) {
      status.textContent = release === null ? D().none : D().failed;
      meta.textContent = release === null ? D().noneBody : D().failedBody;
      primary.textContent = D().follow;
      primary.href = release === null ? "https://github.com/" + REPO : RELEASES;
      lists.forEach(function (ul) {
        ul.innerHTML = release === null
          ? '<li class="dim">' + esc(D().soon) + '</li><li><a href="' + BUILDING + '" rel="noopener">' + esc(D().build) + "</a></li>"
          : '<li><a href="' + RELEASES + '" rel="noopener">github releases</a></li>';
      });
      return;
    }

    var files = classify(release.assets);
    status.textContent = D().latest(release.version, release.pre ? D().beta : "");
    meta.textContent = release.date ? D().published(formatDate(release.date)) : "";
    var mine = files[os] && files[os][0];
    if (mine) {
      var kind = "." + mine.name.split(".").pop().toLowerCase();
      primary.textContent = D().downloadFor(OS_NAMES[os], kind, sizeText(mine.size));
      primary.href = mine.url;
    } else {
      primary.textContent = lang === "en" ? EN.dlAll : FR.dlAll;
      primary.href = release.url || RELEASES;
    }
    lists.forEach(function (ul) {
      var fs = files[ul.getAttribute("data-files")];
      ul.innerHTML = fs.length ? fs.map(function (f) {
        return '<li><a href="' + f.url + '" rel="noopener">' + esc(f.label) + '</a> <span class="size">' + esc(sizeText(f.size)) + "</span></li>";
      }).join("") : '<li class="dim">' + esc(D().noFile) + "</li>";
    });
  }

  /* ───────────────────────── start ───────────────────────── */

  readPalette();
  applyLang();
  renderArts();
  var startField = function () { field.init(); };
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(startField); else startField();
  loadRelease();
})();
