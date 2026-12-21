/* وِرْد — reveal, parallax, and library cards */
(function () {
  "use strict";

  var prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  /* ---------- Scroll reveal (IntersectionObserver) ---------- */
  var revealEls = Array.prototype.slice.call(document.querySelectorAll(".reveal"));
  if ("IntersectionObserver" in window && !prefersReduced) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add("is-visible");
          io.unobserve(entry.target);
        }
      });
    }, { rootMargin: "0px 0px -8% 0px", threshold: 0.12 });
    revealEls.forEach(function (el) { io.observe(el); });
  } else {
    revealEls.forEach(function (el) { el.classList.add("is-visible"); });
  }

  /* ---------- Gentle parallax on the hero composition ---------- */
  var layers = Array.prototype.slice.call(document.querySelectorAll("[data-parallax]"));
  if (layers.length && !prefersReduced) {
    var ticking = false;
    var update = function () {
      ticking = false;
      var vh = window.innerHeight;
      layers.forEach(function (el) {
        var rect = el.getBoundingClientRect();
        var progress = (rect.top + rect.height / 2 - vh / 2) / vh; // -0.5..0.5-ish
        var factor = parseFloat(el.getAttribute("data-parallax")) || 0;
        el.style.transform = "translate3d(0," + (progress * factor * 100).toFixed(2) + "px,0)";
      });
    };
    var onScroll = function () {
      if (!ticking) { ticking = true; window.requestAnimationFrame(update); }
    };
    window.addEventListener("scroll", onScroll, { passive: true });
    window.addEventListener("resize", onScroll, { passive: true });
    update();
  }

  /* ---------- Library cards ---------- */
  var state = { duas: null, benefits: null };

  function pick(list) { return list[Math.floor(Math.random() * list.length)]; }

  function setText(el, text) { el.textContent = text; }

  function swapCard(card, fill) {
    card.classList.add("is-swapping");
    window.setTimeout(function () {
      fill();
      card.classList.remove("is-swapping");
    }, prefersReduced ? 0 : 190);
  }

  function fillDua() {
    var card = document.getElementById("dua-card");
    var dua = pick(state.duas);
    setText(document.getElementById("dua-text"), dua.text);
    setText(document.getElementById("dua-ref"), dua.ref + (dua.repeat > 1 ? " • تُقال " + dua.repeat + " مرات" : ""));
    card.setAttribute("aria-busy", "false");
    card._current = dua;
  }

  function fillBenefit() {
    var card = document.getElementById("benefit-card");
    var b = pick(state.benefits);
    setText(document.getElementById("benefit-title"), b.title);
    setText(document.getElementById("benefit-text"), b.text);
    setText(document.getElementById("benefit-ref"), b.ref);
    card.setAttribute("aria-busy", "false");
    card._current = b;
  }

  function showError(msg) {
    var box = document.getElementById("library-error");
    if (msg) box.querySelector("p").textContent = msg;
    box.hidden = false;
  }

  function hideError() { document.getElementById("library-error").hidden = true; }

  function loadLibrary() {
    fetch("data/library.json")
      .then(function (res) {
        if (!res.ok) throw new Error("HTTP " + res.status);
        return res.json();
      })
      .then(function (data) {
        state.duas = data.duas || [];
        state.benefits = data.benefits || [];
        if (!state.duas.length || !state.benefits.length) throw new Error("empty library");
        fillDua();
        fillBenefit();
        hideError();
      })
      .catch(function () {
        showError("تعذّر تحميل بطاقات المكتبة الآن. تحقّق من اتصالك ثم أعد المحاولة.");
      });
  }

  document.getElementById("dua-next").addEventListener("click", function () {
    if (!state.duas) return;
    swapCard(document.getElementById("dua-card"), fillDua);
  });
  document.getElementById("benefit-next").addEventListener("click", function () {
    if (!state.benefits) return;
    swapCard(document.getElementById("benefit-card"), fillBenefit);
  });

  /* ---------- Copy buttons ---------- */
  var status = document.getElementById("copy-status");

  function announce(msg) {
    status.textContent = msg;
    window.clearTimeout(announce._t);
    announce._t = window.setTimeout(function () { status.textContent = ""; }, 2400);
  }

  function copyCard(cardId, label) {
    var card = document.getElementById(cardId);
    var current = card && card._current;
    if (!current) return;
    var text = current.text + (current.ref ? "\n— " + current.ref : "");
    function done() { announce("تم نسخ " + label); }
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(done, function () { fallbackCopy(text); done(); });
    } else {
      fallbackCopy(text);
      done();
    }
  }

  function fallbackCopy(text) {
    var ta = document.createElement("textarea");
    ta.value = text;
    ta.setAttribute("readonly", "");
    ta.style.position = "absolute";
    ta.style.left = "-9999px";
    document.body.appendChild(ta);
    ta.select();
    try { document.execCommand("copy"); } catch (e) { /* noop */ }
    document.body.removeChild(ta);
  }

  document.getElementById("dua-copy").addEventListener("click", function () { copyCard("dua-card", "الدعاء"); });
  document.getElementById("benefit-copy").addEventListener("click", function () { copyCard("benefit-card", "الفائدة"); });
  document.getElementById("library-retry").addEventListener("click", function () {
    hideError();
    loadLibrary();
  });

  /* ---------- Footer year ---------- */
  document.getElementById("year").textContent = String(new Date().getFullYear());

  loadLibrary();
})();
