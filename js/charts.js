/* مصاريفي — الرسومات (canvas، من غير أي مكتبات خارجية) */
(function () {
  'use strict';

  function cssVar(name, fallback) {
    var v = getComputedStyle(document.documentElement).getPropertyValue(name);
    v = (v || '').trim();
    return v || fallback;
  }

  function fit(canvas) {
    var dpr = Math.min(window.devicePixelRatio || 1, 2.5);
    var rect = canvas.getBoundingClientRect();
    var w = Math.max(1, Math.round(rect.width));
    var h = Math.max(1, Math.round(rect.height));
    canvas.width = Math.round(w * dpr);
    canvas.height = Math.round(h * dpr);
    var ctx = canvas.getContext('2d');
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    return { ctx: ctx, w: w, h: h };
  }

  function donut(canvas, items, opts) {
    opts = opts || {};
    var f = fit(canvas);
    var ctx = f.ctx, w = f.w, h = f.h;
    var cx = w / 2, cy = h / 2;
    var thick = opts.thickness || Math.max(12, w * 0.115);
    var r = (Math.min(w, h) / 2) - thick / 2 - 2;
    var total = items.reduce(function (s, i) { return s + (i.value || 0); }, 0);
    var track = cssVar('--card-3', '#1d2a39');

    ctx.clearRect(0, 0, w, h);
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.lineWidth = thick;
    ctx.strokeStyle = track;
    ctx.stroke();

    if (total <= 0) return;

    var start = -Math.PI / 2;
    var gap = items.length > 1 ? 0.035 : 0;
    items.forEach(function (it) {
      var frac = (it.value || 0) / total;
      if (frac <= 0) return;
      var end = start + frac * Math.PI * 2;
      var a0 = start + gap / 2;
      var a1 = Math.max(a0 + 0.008, end - gap / 2);
      ctx.beginPath();
      ctx.arc(cx, cy, r, a0, a1);
      ctx.lineWidth = thick;
      ctx.lineCap = 'butt';
      ctx.strokeStyle = it.color || cssVar('--accent', '#2dd4a7');
      ctx.stroke();
      start = end;
    });
  }

  function roundTopRect(ctx, x, y, w, h, r) {
    r = Math.min(r, w / 2, Math.max(h, 0.1));
    ctx.beginPath();
    ctx.moveTo(x, y + h);
    ctx.lineTo(x, y + r);
    ctx.quadraticCurveTo(x, y, x + r, y);
    ctx.lineTo(x + w - r, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + r);
    ctx.lineTo(x + w, y + h);
    ctx.closePath();
    ctx.fill();
  }

  function bars(canvas, data, opts) {
    opts = opts || {};
    var f = fit(canvas);
    var ctx = f.ctx, w = f.w, h = f.h;
    ctx.clearRect(0, 0, w, h);

    var padBottom = 22;
    var padTop = 10;
    var plotH = h - padBottom - padTop;
    var max = 0;
    data.forEach(function (d) { max = Math.max(max, d.income || 0, d.expense || 0); });
    if (max <= 0) max = 1;

    var n = data.length || 1;
    var slot = w / n;
    var bw = Math.min(14, Math.max(7, slot * 0.22));
    var gap = Math.max(3, bw * 0.3);

    var gridColor = cssVar('--line', 'rgba(255,255,255,.08)');
    var labelColor = cssVar('--muted', '#8ea1b8');
    var cExp = opts.expenseColor || cssVar('--accent', '#2dd4a7');
    var cInc = opts.incomeColor || cssVar('--accent-2', '#38bdf8');

    // خطوط أفقية خفيفة
    ctx.strokeStyle = gridColor;
    ctx.lineWidth = 1;
    for (var g = 1; g <= 3; g++) {
      var gy = padTop + plotH * (g / 4) + 0.5;
      ctx.beginPath();
      ctx.moveTo(0, gy);
      ctx.lineTo(w, gy);
      ctx.stroke();
    }

    data.forEach(function (d, i) {
      var cx = slot * i + slot / 2;
      var baseY = padTop + plotH;
      var eh = d.expense > 0 ? Math.max(3, (d.expense / max) * plotH) : 0;
      var ih = d.income > 0 ? Math.max(3, (d.income / max) * plotH) : 0;

      if (eh > 0) {
        ctx.fillStyle = cExp;
        roundTopRect(ctx, cx - bw - gap / 2, baseY - eh, bw, eh, 4);
      }
      if (ih > 0) {
        ctx.fillStyle = cInc;
        roundTopRect(ctx, cx + gap / 2, baseY - ih, bw, ih, 4);
      }

      ctx.fillStyle = labelColor;
      ctx.font = '600 10px "Cairo", "Segoe UI", system-ui, sans-serif';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'top';
      ctx.fillText(d.label || '', cx, baseY + 6);
    });
  }

  window.Charts = { donut: donut, bars: bars, cssVar: cssVar };
})();
