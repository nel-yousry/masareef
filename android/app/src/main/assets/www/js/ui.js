/* مصاريفي — الواجهة */
(function () {
  'use strict';

  var S = window.Store;
  var C = window.Charts;
  var APP_VERSION = '1.0.0';

  var state = {
    screen: 'home',
    month: S.currentMonth(),
    filter: 'all',
    q: ''
  };

  /* ---------- أدوات ---------- */
  function clear(node) { while (node.firstChild) node.removeChild(node.firstChild); }

  function h(tag, attrs, kids) {
    var e = document.createElement(tag);
    if (attrs) {
      Object.keys(attrs).forEach(function (k) {
        var v = attrs[k];
        if (v === null || v === undefined || v === false) return;
        if (k === 'class') e.className = v;
        else if (k === 'text') e.textContent = v;
        else if (k === 'html') e.innerHTML = v;
        else if (k === 'style' && typeof v === 'object') Object.keys(v).forEach(function (p) { e.style[p] = v[p]; });
        else if (k === 'dataset' && typeof v === 'object') Object.keys(v).forEach(function (p) { e.dataset[p] = v[p]; });
        else if (k.slice(0, 2) === 'on' && typeof v === 'function') e.addEventListener(k.slice(2).toLowerCase(), v);
        else e.setAttribute(k, v === true ? '' : v);
      });
    }
    addKids(e, kids);
    return e;
  }

  function addKids(e, kids) {
    if (kids === null || kids === undefined || kids === false) return;
    if (Array.isArray(kids)) { kids.forEach(function (k) { addKids(e, k); }); return; }
    if (kids instanceof Node) { e.appendChild(kids); return; }
    e.appendChild(document.createTextNode(String(kids)));
  }

  var nf0 = new Intl.NumberFormat('en-US', { maximumFractionDigits: 0 });
  var nf2 = new Intl.NumberFormat('en-US', { maximumFractionDigits: 2 });

  function fmt(n) {
    n = Number(n) || 0;
    var r = Math.round(n * 100) / 100;
    return r % 1 === 0 ? nf0.format(r) : nf2.format(r);
  }
  function money(n) { return fmt(n) + ' ج.م'; }

  var ICONS = {
    home: '<path d="M4 10.4 12 3.5l8 6.9"/><path d="M6 9.6V20h12V9.6"/><path d="M10 20v-5h4v5"/>',
    wallet: '<rect x="3" y="6" width="18" height="13" rx="3.4"/><path d="M3 10.5h18"/><circle cx="17" cy="14.6" r="1.2"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    chart: '<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>',
    gear: '<circle cx="12" cy="12" r="3.2"/><path d="M19.4 14.6a1.7 1.7 0 0 0 .3 1.9l.1.1a2 2 0 1 1-2.9 2.9l-.1-.1a1.7 1.7 0 0 0-2.9 1.2v.2a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-2.9-1.2l-.1.1a2 2 0 1 1-2.9-2.9l.1-.1a1.7 1.7 0 0 0-1.2-2.9H2a2 2 0 1 1 0-4h.2A1.7 1.7 0 0 0 3.4 6l-.1-.1a2 2 0 1 1 2.9-2.9l.1.1a1.7 1.7 0 0 0 2.9-1.2V2a2 2 0 1 1 4 0v.2a1.7 1.7 0 0 0 2.9 1.2l.1-.1a2 2 0 1 1 2.9 2.9l-.1.1a1.7 1.7 0 0 0 1.2 2.9h.2a2 2 0 1 1 0 4h-.2a1.7 1.7 0 0 0-1.8 1.3z"/>',
    back: '<path d="M9 6l6 6-6 6"/>',
    del: '<path d="M20 5H9.5L3 12l6.5 7H20a1 1 0 0 0 1-1V6a1 1 0 0 0-1-1z"/><path d="M17 9l-6 6M11 9l6 6"/>',
    chevLeft: '<path d="M14.5 6 8.5 12l6 6"/>',
    chevRight: '<path d="M9.5 6l6 6-6 6"/>',
    eye: '<path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z"/><circle cx="12" cy="12" r="3"/>',
    eyeOff: '<path d="M3 3l18 18"/><path d="M10.6 6.1A9.9 9.9 0 0 1 12 6c6 0 9.5 6 9.5 6a17 17 0 0 1-2.6 3.4"/><path d="M6.2 7.7A16.6 16.6 0 0 0 2.5 12S6 18 12 18a9.7 9.7 0 0 0 4.2-.9"/><path d="M9.9 10a3 3 0 0 0 4.2 4.2"/>',
    trash: '<path d="M4 7h16"/><path d="M9 7V5h6v2"/><path d="M6.5 7l.8 12.2A1.8 1.8 0 0 0 9.1 21h5.8a1.8 1.8 0 0 0 1.8-1.8L17.5 7"/>',
    close: '<path d="M6 6l12 12M18 6 6 18"/>',
    check: '<path d="M4 12.5 9.5 18 20 6.5"/>',
    download: '<path d="M12 4v11"/><path d="M7.5 11.5 12 16l4.5-4.5"/><path d="M4 20h16"/>',
    upload: '<path d="M12 16V5"/><path d="M7.5 9.5 12 5l4.5 4.5"/><path d="M4 20h16"/>',
    repeat: '<path d="M4 9.5A4 4 0 0 1 8 5.5h9"/><path d="M14.5 2.5 17.5 5.5l-3 3"/><path d="M20 14.5a4 4 0 0 1-4 4H7"/><path d="M9.5 21.5 6.5 18.5l3-3"/>',
    target: '<circle cx="12" cy="12" r="8.5"/><circle cx="12" cy="12" r="4.5"/><circle cx="12" cy="12" r="1"/>',
    tag: '<path d="M20.5 13.5 13 21l-9-9V4.5h7.5l9 9z"/><circle cx="8.4" cy="8.4" r="1.4"/>',
    info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5.5"/><path d="M12 7.8h.01"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="M16.5 16.5 21 21"/>',
    arrowOut: '<path d="M7 17 17 7"/><path d="M9 7h8v8"/>',
    arrowIn: '<path d="M17 7 7 17"/><path d="M15 17H7V9"/>',
    swap: '<path d="M4 8h13"/><path d="M14 5l3 3-3 3"/><path d="M20 16H7"/><path d="M10 13l-3 3 3 3"/>',
    calendar: '<rect x="3.5" y="5" width="17" height="16" rx="3"/><path d="M3.5 10h17"/><path d="M8 3v4M16 3v4"/>',
    shield: '<path d="M12 3l7 3v5.5c0 4.4-3 8-7 9.5-4-1.5-7-5.1-7-9.5V6l7-3z"/><path d="M9 12l2.2 2.2L15.5 10"/>',
    moon: '<path d="M20 14.5A8.5 8.5 0 1 1 9.5 4a7 7 0 0 0 10.5 10.5z"/>',
    phone: '<rect x="6.5" y="2.5" width="11" height="19" rx="2.6"/><path d="M10.6 5.5h2.8"/><path d="M12 18.2h.01"/>',
    edit: '<path d="M4 20h4L20 8l-4-4L4 16v4z"/>',
    pause: '<path d="M9 5v14M15 5v14"/>'
  };

  function icon(name, cls) {
    var s = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    s.setAttribute('viewBox', '0 0 24 24');
    s.setAttribute('fill', 'none');
    s.setAttribute('stroke', 'currentColor');
    s.setAttribute('stroke-width', '1.8');
    s.setAttribute('stroke-linecap', 'round');
    s.setAttribute('stroke-linejoin', 'round');
    s.setAttribute('aria-hidden', 'true');
    if (cls) s.setAttribute('class', cls);
    s.innerHTML = ICONS[name] || '';
    return s;
  }

  function byDateDesc(a, b) {
    if (a.date !== b.date) return a.date < b.date ? 1 : -1;
    return (a.createdAt || '') < (b.createdAt || '') ? 1 : -1;
  }

  var TYPE_LABEL = {
    expense: 'مصروف',
    income: 'دخل',
    transfer: 'تحويل',
    save: 'توفير',
    unsave: 'سحب من التوفير'
  };

  function txCat(t) {
    if (t.goalId) {
      var g = S.goalById(t.goalId);
      if (g) return { name: g.name, icon: g.icon || '🎯', color: g.color || '#34d399' };
    }
    var c = t.catId ? S.catById(t.catId) : null;
    if (c) return c;
    if (t.type === 'income') return { name: 'دخل', icon: '💰', color: '#4ade80' };
    if (t.type === 'transfer') return { name: 'تحويل', icon: '🔁', color: '#38bdf8' };
    return { name: 'من غير تصنيف', icon: '🏷️', color: '#94a3b8' };
  }

  function txAmountText(t) {
    if (t.type === 'income' || t.type === 'unsave') return '+' + money(t.amount);
    if (t.type === 'transfer') return money(t.amount);
    return '\u200e-' + money(t.amount);
  }

  /* ---------- توست ---------- */
  var toastTimer = null;
  function toast(msg) {
    var root = document.getElementById('toast-root');
    var span = root.querySelector('span');
    span.textContent = msg;
    root.classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { root.classList.add('hidden'); }, 2400);
  }

  /* ---------- الشيت ---------- */
  function openSheet(renderFn) {
    var root = document.getElementById('sheet-root');
    var wrap = h('div', { class: 'sheet' });
    var card = h('div', { class: 'sheet-card', role: 'dialog', 'aria-modal': 'true' });
    var head = h('div', { class: 'sheet-head' });
    var body = h('div', { class: 'sheet-body' });
    var foot = h('div', { class: 'sheet-foot hidden' });

    card.appendChild(h('div', { class: 'sheet-grip' }));
    card.appendChild(head);
    card.appendChild(body);
    card.appendChild(foot);

    var api = { close: close, rerender: draw };

    wrap.appendChild(h('div', { class: 'sheet-backdrop', onclick: close }));
    wrap.appendChild(card);
    root.appendChild(wrap);

    function close() {
      if (wrap.parentNode) wrap.parentNode.removeChild(wrap);
      api.closed = true;
    }

    function draw() {
      if (api.closed) return;
      clear(head); clear(body); clear(foot);
      var out = renderFn(api) || {};
      head.appendChild(h('h3', { text: out.title || '' }));
      head.appendChild(h('button', { class: 'icon-btn', 'aria-label': 'إغلاق', onclick: close }, icon('close')));
      addKids(body, out.body || null);
      if (out.foot) {
        foot.classList.remove('hidden');
        addKids(foot, out.foot);
      } else {
        foot.classList.add('hidden');
      }
      if (out.after) out.after();
    }

    draw();
    return api;
  }

  function confirmSheet(opts) {
    return openSheet(function (api) {
      return {
        title: opts.title || 'متأكد؟',
        body: h('p', { class: 'li-sub', style: { fontSize: '13.5px', lineHeight: '1.7', color: 'var(--muted)' }, text: opts.body || '' }),
        foot: h('div', { class: 'row2' }, [
          h('button', { class: 'btn ghost', text: 'إلغاء', onclick: api.close }),
          h('button', { class: 'btn ' + (opts.danger ? 'danger' : 'primary'), text: opts.ok || 'تأكيد', onclick: function () { api.close(); opts.onOk(); } })
        ])
      };
    });
  }

  /* ---------- التوجيه ---------- */
  function go(screen, opts) {
    state.screen = screen;
    if (opts && opts.month) state.month = opts.month;
    render();
    window.scrollTo(0, 0);
  }

  function shiftMonth(n) {
    state.month = S.addMonths(state.month, n);
    if (state.month > S.currentMonth()) state.month = S.currentMonth();
    render();
  }

  function applyTheme() {
    var t = S.get().settings.theme || 'dark';
    if (t === 'auto') {
      var dark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
      t = dark ? 'dark' : 'light';
    }
    document.documentElement.setAttribute('data-theme', t);
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', t === 'dark' ? '#0a0f16' : '#f1f5fa');
  }

  function monthNav() {
    var cur = S.currentMonth();
    var isCur = state.month === cur;
    return h('div', { class: 'month-nav' }, [
      h('button', { class: 'm-btn', 'aria-label': 'الشهر السابق', onclick: function () { shiftMonth(-1); } }, icon('chevRight')),
      h('div', { class: 'm-label num', text: S.monthLabel(state.month) }),
      h('button', {
        class: 'm-btn', 'aria-label': 'الشهر التالي',
        onclick: function () { shiftMonth(1); },
        style: isCur ? { opacity: '.3' } : null
      }, icon('chevLeft')),
      !isCur ? h('button', { class: 'm-today', text: 'الشهر الحالي', onclick: function () { state.month = cur; render(); } }) : null
    ]);
  }

  function topbar(opts) {
    opts = opts || {};
    return h('div', { class: 'topbar' }, [
      opts.back
        ? h('button', { class: 'icon-btn', 'aria-label': 'رجوع', onclick: opts.back }, icon('back'))
        : h('div', { class: 'brand' }, [
            h('span', { class: 'brand-mark', text: 'م' }),
            h('span', { text: opts.title || 'مصاريفي' })
          ]),
      opts.back && opts.title ? h('div', { class: 'brand', style: { fontSize: '16px' } }, h('span', { text: opts.title })) : null,
      h('div', { class: 'topbar-actions' }, opts.actions || [])
    ]);
  }

  function show(n) {
    return S.get().settings.hide ? '••••' : money(n);
  }

  /* ---------- عناصر مشتركة ---------- */
  function envRow(cat, spent, opts) {
    opts = opts || {};
    var budget = Number(cat.budget) || 0;
    var left = budget - spent;
    var pct = budget > 0 ? Math.min(100, (spent / budget) * 100) : 0;
    var cls = 'env-left';
    if (budget > 0 && left <= 0) cls += ' zero';
    else if (budget > 0 && left <= budget * 0.2) cls += ' low';

    var bar = h('div', { class: 'bar' }, h('i', { style: { width: pct + '%', background: cat.color || 'var(--accent)' } }));

    var sub = budget > 0
      ? [h('span', { text: 'اتصرف ' + show(spent) }), h('span', { text: 'من ' + show(budget) })]
      : [h('span', { text: 'اتصرف ' + show(spent) }), h('span', { text: 'من غير ميزانية' })];

    return h('button', {
      class: 'env',
      onclick: function () { catSheet(cat); }
    }, [
      h('span', { class: 'env-ic', text: cat.icon || '🏷️' }),
      h('div', { class: 'env-main' }, [
        h('div', { class: 'env-top' }, [
          h('span', { class: 'env-name', text: cat.name }),
          budget > 0
            ? h('span', { class: cls }, [h('span', { text: show(Math.abs(left)) }), h('small', { text: left < 0 ? 'زيادة' : 'فاضي' })])
            : h('span', { class: 'env-left', style: { color: 'var(--muted)' } }, h('small', { text: 'حدد ميزانية' }))
        ]),
        bar,
        h('div', { class: 'env-sub' }, sub)
      ])
    ]);
  }

  function txRow(t) {
    var cat = txCat(t);
    var w = S.walletById(t.walletId);
    var w2 = t.toWalletId ? S.walletById(t.toWalletId) : null;
    var subParts = [];
    if (t.type === 'transfer') {
      subParts.push((w ? w.name : 'محفظة') + ' ← ' + (w2 ? w2.name : 'محفظة'));
    } else if (w) {
      subParts.push(w.name);
    }
    if (t.note && t.note !== cat.name) subParts.push(t.note);
    if (t.auto) subParts.push('ثابت');

    var amtCls = t.type === 'income' || t.type === 'unsave' ? 'in' : (t.type === 'transfer' ? 'mv' : 'out');

    return h('button', { class: 'tx', onclick: function () { txDetailSheet(t); } }, [
      h('span', { class: 'tx-ic', text: cat.icon || '🏷️' }),
      h('div', { class: 'tx-main' }, [
        h('div', { class: 'tx-title', text: cat.name }),
        h('div', { class: 'tx-sub', text: subParts.join(' · ') || TYPE_LABEL[t.type] })
      ]),
      h('span', { class: 'tx-amt ' + amtCls, text: S.get().settings.hide ? '•••' : txAmountText(t) })
    ]);
  }

  function emptyBox(iconText, title, sub) {
    return h('div', { class: 'empty' }, [
      h('span', { class: 'em-ic', text: iconText }),
      h('b', { text: title }),
      h('p', { text: sub })
    ]);
  }

  function secHead(title, moreLabel, onMore) {
    return h('div', { class: 'sec-head' }, [
      h('h2', { text: title }),
      moreLabel ? h('button', { class: 'more', text: moreLabel, onclick: onMore }) : null
    ]);
  }

  /* ---------- الشاشة الرئيسية ---------- */
  function screenHome() {
    var mk = state.month;
    var totals = S.monthTotals(mk);
    var bud = S.budgetTotals(mk);
    var hide = !!S.get().settings.hide;

    var hasBudget = bud.budget > 0;
    var remaining = hasBudget ? (bud.budget - bud.used) : (totals.income - totals.expense);
    var heroLabel = hasBudget ? 'المتبقي من ميزانية الشهر' : 'المتبقي هذا الشهر';
    var ratio = hasBudget
      ? (bud.budget > 0 ? Math.min(100, (bud.used / bud.budget) * 100) : 0)
      : (totals.income > 0 ? Math.min(100, (totals.expense / totals.income) * 100) : 0);

    var hero = h('div', { class: 'hero' }, [
      h('div', { class: 'hero-top' }, [
        h('span', { class: 'hero-label', text: heroLabel }),
        hasBudget
          ? h('span', { class: 'hero-hint', text: 'استخدمت ' + Math.round((bud.used / (bud.budget || 1)) * 100) + '%' })
          : null
      ]),
      h('div', { class: 'hero-amount' + (remaining < 0 ? ' neg' : '') }, [
        h('span', { class: 'num', text: hide ? '••••' : fmt(remaining) }),
        h('span', { class: 'cur', text: 'ج.م' })
      ]),
      h('div', { class: 'hero-bar' + (remaining < 0 ? ' over' : '') }, h('i', { style: { width: ratio + '%' } })),
      h('div', { class: 'hero-grid' }, [
        h('div', null, [
          h('b', { text: 'المصروف' }),
          h('span', { class: 'out num', text: hide ? '•••' : fmt(totals.expense) })
        ]),
        h('div', null, [
          h('b', { text: 'الدخل' }),
          h('span', { class: 'in num', text: hide ? '•••' : fmt(totals.income) })
        ]),
        h('div', null, [
          h('b', { text: 'في المحافظ' }),
          h('span', { class: 'num', text: hide ? '•••' : fmt(S.totalBalance()) })
        ])
      ])
    ]);

    var cats = S.cats().slice();
    var spent = S.spentByCat(mk);
    cats.sort(function (a, b) {
      var pa = (a.budget > 0) ? (spent[a.id] || 0) / a.budget : -1;
      var pb = (b.budget > 0) ? (spent[b.id] || 0) / b.budget : -1;
      return pb - pa;
    });
    var envList = cats.length
      ? h('div', { class: 'env-list' }, cats.map(function (c) { return envRow(c, spent[c.id] || 0); }))
      : emptyBox('🏷️', 'مفيش تصنيفات', 'ضيف تصنيف من شاشة المظاريف.');

    var recent = S.txsInMonth(mk).slice().sort(byDateDesc).slice(0, 6);
    var recentBox = recent.length
      ? h('div', { class: 'card' }, h('div', { class: 'tx-list' }, recent.map(txRow)))
      : h('div', { class: 'card' }, emptyBox('🧾', 'مفيش حركات الشهر ده', 'دوس على + وسجّل أول مصروف.'));

    return h('div', null, [
      topbar({
        actions: [
          h('button', {
            class: 'icon-btn', 'aria-label': hide ? 'إظهار المبالغ' : 'إخفاء المبالغ',
            onclick: function () { S.setSetting('hide', !hide); render(); }
          }, icon(hide ? 'eyeOff' : 'eye'))
        ]
      }),
      monthNav(),
      hero,
      h('div', { class: 'sec' }, [
        secHead('المظاريف', 'إدارة', function () { go('budget'); }),
        envList
      ]),
      h('div', { class: 'sec' }, [
        secHead('آخر الحركات', 'كل الحركات', function () { go('tx'); }),
        recentBox
      ])
    ]);
  }

  /* ---------- شاشة المظاريف ---------- */
  function screenBudget() {
    var mk = state.month;
    var spent = S.spentByCat(mk);
    var bud = S.budgetTotals(mk);
    var left = bud.budget - bud.used;
    var pct = bud.budget > 0 ? Math.min(100, (bud.used / bud.budget) * 100) : 0;

    var summary = h('div', { class: 'card pad' }, [
      h('div', { class: 'env-top' }, [
        h('span', { class: 'hero-label', text: 'إجمالي الميزانية الشهرية' }),
        h('span', { class: 'li-val num', text: money(bud.budget) })
      ]),
      h('div', { class: 'bar', style: { margin: '10px 0 8px', height: '8px' } }, h('i', {
        style: { width: pct + '%', background: left < 0 ? 'var(--danger)' : 'linear-gradient(90deg, var(--accent), var(--accent-2))' }
      })),
      h('div', { class: 'env-sub' }, [
        h('span', { text: 'اتصرف ' + money(bud.used) }),
        h('span', { class: left < 0 ? 'neg' : '', text: 'فاضي ' + money(left) })
      ])
    ]);

    var cats = S.cats().slice().sort(function (a, b) {
      return (Number(b.budget) || 0) - (Number(a.budget) || 0);
    });

    var list = cats.length
      ? h('div', { class: 'env-list', style: { marginTop: '10px' } }, cats.map(function (c) { return envRow(c, spent[c.id] || 0); }))
      : emptyBox('🏷️', 'مفيش تصنيفات', 'ضيف أول تصنيف وتحته ميزانيته.');

    var noBudget = cats.filter(function (c) { return !(Number(c.budget) > 0); }).length;

    return h('div', null, [
      topbar({}),
      monthNav(),
      summary,
      h('div', { class: 'sec' }, [
        secHead('تصنيفات الشهر', 'تصنيف جديد', function () { catSheet(null); }),
        list,
        noBudget > 0
          ? h('p', { class: 'li-sub', style: { marginTop: '10px', textAlign: 'center' }, text: noBudget + ' تصنيف من غير ميزانية — دوس عليه وحدد مبلغ.' })
          : null
      ]),
      h('div', { class: 'sec' }, h('button', { class: 'btn block ghost', onclick: function () { catSheet(null); } }, [
        icon('plus'), h('span', { text: 'تصنيف جديد' })
      ]))
    ]);
  }

  /* ---------- شاشة الحركات ---------- */
  function screenTx() {
    var listBox = h('div', { class: 'card' });

    var search = h('input', {
      class: 'input',
      type: 'search',
      placeholder: 'دور على حركة…',
      value: state.q,
      'aria-label': 'بحث في الحركات',
      oninput: function (e) { state.q = e.target.value; drawList(); }
    });

    var filters = ['all', 'expense', 'income', 'transfer'];
    var seg = h('div', { class: 'seg', style: { marginBottom: '10px' } }, [
      ['all', 'الكل'], ['expense', 'مصروف'], ['income', 'دخل'], ['transfer', 'تحويل']
    ].map(function (p) {
      return h('button', {
        class: 'seg-btn' + (state.filter === p[0] ? ' on' : ''),
        text: p[1],
        onclick: function () {
          state.filter = p[0];
          Array.prototype.forEach.call(seg.children, function (b, i) {
            b.classList.toggle('on', filters[i] === state.filter);
          });
          drawList();
        }
      });
    }));

    function drawList() {
      clear(listBox);
      var txs = S.txsInMonth(state.month).slice();
      if (state.filter !== 'all') txs = txs.filter(function (t) { return t.type === state.filter; });
      var q = (state.q || '').trim();
      if (q) {
        txs = txs.filter(function (t) {
          var cat = txCat(t);
          var w = S.walletById(t.walletId);
          var hay = [cat.name, t.note, w ? w.name : '', String(t.amount)].join(' ').toLowerCase();
          return hay.indexOf(q.toLowerCase()) >= 0;
        });
      }
      txs.sort(byDateDesc);
      if (!txs.length) {
        listBox.appendChild(emptyBox('🔍', 'مفيش نتايج', 'جرّب شهر تاني أو غيّر الفلتر.'));
        return;
      }
      var groups = [];
      var last = '';
      txs.forEach(function (t) {
        if (t.date !== last) { groups.push({ date: t.date, items: [] }); last = t.date; }
        groups[groups.length - 1].items.push(t);
      });
      groups.forEach(function (g) {
        listBox.appendChild(h('div', { class: 'tx-day', text: dayLabel(g.date) }));
        g.items.forEach(function (t) { listBox.appendChild(txRow(t)); });
      });
    }

    var node = h('div', null, [
      topbar({ back: function () { go('home'); }, title: 'الحركات' }),
      monthNav(),
      seg,
      h('div', { style: { marginBottom: '12px' } }, search),
      listBox
    ]);
    drawList();
    return node;
  }

  function dayLabel(dateStr) {
    var today = S.todayStr();
    var y = new Date();
    y.setDate(y.getDate() - 1);
    var yest = S.todayStr(y);
    if (dateStr === today) return 'النهاردة';
    if (dateStr === yest) return 'امبارح';
    var p = String(dateStr).split('-');
    var d = new Date(parseInt(p[0], 10), parseInt(p[1], 10) - 1, parseInt(p[2], 10));
    var days = ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'];
    var mname = S.monthLabel(dateStr.slice(0, 7)).split(' ')[0];
    return days[d.getDay()] + ' ' + parseInt(p[2], 10) + ' ' + mname;
  }

  /* ---------- التقارير ---------- */
  function daysInMonth(mk) {
    var p = String(mk).split('-');
    return new Date(parseInt(p[0], 10), parseInt(p[1], 10), 0).getDate();
  }

  function screenReports() {
    var mk = state.month;
    var totals = S.monthTotals(mk);
    var spent = S.spentByCat(mk);
    var cats = S.cats();

    var items = cats.map(function (c) {
      return { name: c.name, color: c.color || '#94a3b8', value: spent[c.id] || 0 };
    }).filter(function (i) { return i.value > 0; }).sort(function (a, b) { return b.value - a.value; });

    var top = items.slice(0, 6);
    var restVal = items.slice(6).reduce(function (s, i) { return s + i.value; }, 0);
    if (restVal > 0) top.push({ name: 'تصنيفات تانية', color: '#5b6b80', value: restVal });

    var donutCard = h('div', { class: 'card report-card' }, [
      h('div', { class: 'donut-wrap' }, [
        h('div', { class: 'donut-box' }, [
          h('canvas', { id: 'donut', 'aria-label': 'توزيع المصاريف على التصنيفات' }),
          h('div', { class: 'donut-center' }, [
            h('b', { class: 'num', text: fmt(totals.expense) }),
            h('span', { text: 'مصروف الشهر' })
          ])
        ]),
        h('div', { class: 'legend' }, top.length
          ? top.map(function (i) {
              var pct = totals.expense > 0 ? Math.round((i.value / totals.expense) * 100) : 0;
              return h('div', { class: 'legend-item' }, [
                h('span', { class: 'legend-dot', style: { background: i.color } }),
                h('span', { class: 'legend-name', text: i.name }),
                h('span', { class: 'legend-val num', text: fmt(i.value) }),
                h('span', { class: 'legend-pct num', text: pct + '%' })
              ]);
            })
          : [h('span', { class: 'li-sub', text: 'مفيش مصاريف الشهر ده' })])
      ])
    ]);

    var days = mk === S.currentMonth() ? new Date().getDate() : daysInMonth(mk);
    var avg = totals.expense / Math.max(1, days);

    var prevMk = S.addMonths(mk, -1);
    var prev = S.monthTotals(prevMk);
    var diffPct = prev.expense > 0 ? Math.round(((totals.expense - prev.expense) / prev.expense) * 100) : null;

    var kpis = h('div', { class: 'kpi-grid' }, [
      h('div', { class: 'kpi' }, [
        h('b', { text: 'مصروف الشهر' }),
        h('span', { class: 'num', text: money(totals.expense) }),
        diffPct === null
          ? h('small', { text: 'مفيش مقارنة بالشهر اللي فات' })
          : h('small', {
              style: { color: diffPct > 0 ? 'var(--danger)' : 'var(--income)' },
              text: (diffPct > 0 ? 'أعلى ' : 'أقل ') + Math.abs(diffPct) + '% من ' + S.monthLabel(prevMk)
            })
      ]),
      h('div', { class: 'kpi' }, [
        h('b', { text: 'دخل الشهر' }),
        h('span', { class: 'num', text: money(totals.income) }),
        h('small', { text: 'توفير ' + money(Math.max(0, totals.save - totals.unsave)) })
      ]),
      h('div', { class: 'kpi' }, [
        h('b', { text: 'الفرق' }),
        h('span', { class: 'num', style: { color: (totals.income - totals.expense) < 0 ? 'var(--danger)' : 'var(--income)' }, text: money(totals.income - totals.expense) }),
        h('small', { text: 'دخل ناقص مصروف' })
      ]),
      h('div', { class: 'kpi' }, [
        h('b', { text: 'متوسط اليوم' }),
        h('span', { class: 'num', text: money(avg) }),
        h('small', { text: 'على مدى ' + days + ' يوم' })
      ])
    ]);

    var SHORT = ['ينا', 'فبر', 'مار', 'أبر', 'ماي', 'يون', 'يول', 'أغس', 'سبت', 'أكت', 'نوف', 'ديس'];
    var months = S.lastMonths(6, mk);
    var barsData = months.map(function (m) {
      var t = S.monthTotals(m);
      return { label: SHORT[parseInt(String(m).slice(5, 7), 10) - 1], expense: t.expense, income: t.income };
    });

    var barsCard = h('div', { class: 'card report-card' }, [
      h('div', { class: 'sec-head', style: { marginBottom: '4px' } }, h('h2', { text: 'آخر 6 شهور' })),
      h('div', { class: 'bars-box' }, h('canvas', { id: 'bars', 'aria-label': 'مقارنة المصروف والدخل آخر 6 شهور' })),
      h('div', { class: 'bars-legend' }, [
        h('span', null, [h('i', { style: { background: 'var(--accent)' } }), 'مصروف']),
        h('span', null, [h('i', { style: { background: 'var(--accent-2)' } }), 'دخل'])
      ])
    ]);

    var node = h('div', null, [
      topbar({}),
      monthNav(),
      items.length ? donutCard : h('div', { class: 'card' }, emptyBox('📊', 'مفيش بيانات الشهر ده', 'سجّل مصاريف الأول وبعدين شوف التقرير.')),
      h('div', { class: 'sec' }, kpis),
      h('div', { class: 'sec' }, barsCard)
    ]);

    node.__after = function () {
      if (items.length) {
        var dc = document.getElementById('donut');
        if (dc) C.donut(dc, top);
      }
      var bc = document.getElementById('bars');
      if (bc) C.bars(bc, barsData);
    };
    return node;
  }

  /* ---------- الإعدادات ---------- */
  function screenSettings() {
    var s = S.get();
    var theme = s.settings.theme || 'dark';

    var themeSeg = h('div', { class: 'seg' }, [
      ['dark', 'داكن'], ['light', 'فاتح'], ['auto', 'تلقائي']
    ].map(function (p) {
      return h('button', {
        class: 'seg-btn' + (theme === p[0] ? ' on' : ''),
        text: p[1],
        onclick: function () { S.setSetting('theme', p[0]); applyTheme(); render(); }
      });
    }));

    function item(iconName, title, sub, onClick, value) {
      return h('button', { class: 'list-item', onclick: onClick }, [
        h('span', { class: 'li-ic' }, icon(iconName)),
        h('div', { class: 'li-main' }, [
          h('div', { class: 'li-title', text: title }),
          sub ? h('div', { class: 'li-sub', text: sub }) : null
        ]),
        value ? h('span', { class: 'li-val', text: value }) : null,
        h('span', { class: 'li-arrow' }, icon('chevLeft'))
      ]);
    }

    return h('div', null, [
      topbar({}),
      h('div', { class: 'sec', style: { marginTop: '6px' } }, h('div', { class: 'list' }, [
        item('wallet', 'المحافظ', 'الكاش والمحفظة الإلكترونية', function () { go('wallets'); }, fmt(S.totalBalance())),
        item('tag', 'المظاريف والتصنيفات', 'ميزانية كل تصنيف', function () { go('budget'); }),
        item('repeat', 'المصاريف الثابتة', 'بتتسجل لوحدها كل شهر', function () { go('recurring'); }, String(s.recurring.filter(function (r) { return r.active; }).length)),
        item('target', 'أهداف التوفير', 'هدف وبتشوفه بيتحقق', function () { go('goals'); }, String(s.goals.length))
      ])),
      h('div', { class: 'sec' }, h('div', { class: 'list' }, [
        item('arrowIn', 'رسائل البنك', 'يسجّل المصاريف من رسايل البنك لوحده', function () { go('sms'); }, (window.SmsUI && window.SmsUI.available()) ? 'مفعّل' : 'الأندرويد')
      ])),
      h('div', { class: 'sec' }, [
        secHead('المظهر'),
        h('div', { class: 'card pad' }, themeSeg)
      ]),
      h('div', { class: 'sec' }, [
        secHead('النسخ الاحتياطي'),
        h('div', { class: 'list' }, [
          item('download', 'تصدير نسخة', 'ملف فيه كل بياناتك', exportData),
          item('upload', 'استيراد نسخة', 'من ملف صدّرته قبل كده', importData)
        ])
      ]),
      (!isStandalone() && !window.MasareefSms) ? h('div', { class: 'sec' }, h('div', { class: 'list' }, [
        item('phone', 'ثبّت التطبيق على الشاشة', 'أيقونة زي أي تطبيق، ويفتح من غير نت', installSheet)
      ])) : null,
      h('div', { class: 'sec' }, h('div', { class: 'list' }, [
        item('shield', 'الأمان والخصوصية', 'كل حاجة على تليفونك بس', aboutSheet),
        item('info', 'عن التطبيق', 'الإصدار ' + APP_VERSION, aboutSheet)
      ])),
      h('div', { class: 'sec' }, h('button', {
        class: 'btn block danger',
        onclick: function () {
          confirmSheet({
            title: 'مسح كل البيانات؟',
            body: 'هيتمسح كل حاجة: الحركات والمظاريف والمحافظ والأهداف. الخطوة دي مش بترجع. الأحسن تصدّر نسخة الأول.',
            ok: 'امسح',
            danger: true,
            onOk: function () { S.wipe(); state.month = S.currentMonth(); render(); toast('اتمسحت كل البيانات'); }
          });
        }
      }, 'مسح كل البيانات')),
      h('p', { class: 'li-sub', style: { textAlign: 'center', marginTop: '18px' }, text: 'مصاريفي · بياناتك على تليفونك بس، مفيش سيرفر ومفيش حساب.' })
    ]);
  }

  /* ---------- المحافظ ---------- */
  function screenWallets() {
    var list = S.wallets(true);
    var active = S.wallets();

    var rows = list.map(function (w) {
      return h('button', { class: 'list-item', onclick: function () { walletSheet(w); } }, [
        h('span', { class: 'li-ic', text: w.icon || '💳' }),
        h('div', { class: 'li-main' }, [
          h('div', { class: 'li-title', text: w.name }),
          h('div', { class: 'li-sub', text: w.archived ? 'مؤرشفة' : (w.opening ? 'الرصيد الابتدائي ' + money(w.opening) : 'محفظة نشطة') })
        ]),
        h('span', { class: 'li-val', style: { color: S.walletBalance(w.id) < 0 ? 'var(--danger)' : 'var(--text)' }, text: money(S.walletBalance(w.id)) })
      ]);
    });

    return h('div', null, [
      topbar({ back: function () { go('settings'); }, title: 'المحافظ' }),
      h('div', { class: 'card pad', style: { marginBottom: '14px' } }, [
        h('div', { class: 'hero-label', text: 'إجمالي اللي معاك' }),
        h('div', { class: 'hero-amount', style: { margin: '4px 0 0' } }, [
          h('span', { class: 'num', text: fmt(S.totalBalance()) }),
          h('span', { class: 'cur', text: 'ج.م' })
        ]),
        h('p', { class: 'li-sub', style: { marginTop: '6px' }, text: 'الرصيد بيتحسب من الحركات: دخل ناقص مصروف.' })
      ]),
      h('div', { class: 'list' }, rows.length ? rows : h('div', { class: 'empty' }, h('b', { text: 'مفيش محافظ' }))),
      h('div', { class: 'sec' }, h('button', { class: 'btn block ghost', onclick: function () { walletSheet(null); } }, [
        icon('plus'), h('span', { text: 'محفظة جديدة' })
      ])),
      active.length ? null : h('p', { class: 'li-sub', style: { textAlign: 'center', marginTop: '12px' }, text: 'لازم يكون عندك محفظة واحدة على الأقل.' })
    ]);
  }

  /* ---------- المصاريف الثابتة ---------- */
  function screenRecurring() {
    var list = S.get().recurring;
    var rows = list.map(function (r) {
      var cat = r.catId ? S.catById(r.catId) : null;
      var w = r.walletId ? S.walletById(r.walletId) : null;
      return h('div', { class: 'list-item' }, [
        h('span', { class: 'li-ic', text: (cat && cat.icon) || '🔁' }),
        h('button', {
          class: 'li-main', style: { background: 'none', textAlign: 'start' },
          onclick: function () { recurringSheet(r); }
        }, [
          h('div', { class: 'li-title', text: r.name }),
          h('div', { class: 'li-sub', text: 'كل شهر يوم ' + r.day + (w ? ' · ' + w.name : '') + (cat ? ' · ' + cat.name : '') })
        ]),
        h('span', { class: 'li-val', text: money(r.amount) }),
        h('button', {
          class: 'switch' + (r.active ? ' on' : ''),
          'aria-label': r.active ? 'إيقاف' : 'تشغيل',
          onclick: function () {
            S.upsertRecurring({ id: r.id, active: !r.active });
            render();
            toast(r.active ? 'اتوقف' : 'اتشغّل');
          }
        })
      ]);
    });

    return h('div', null, [
      topbar({ back: function () { go('settings'); }, title: 'المصاريف الثابتة' }),
      h('p', { class: 'li-sub', style: { margin: '0 2px 12px', lineHeight: '1.7' }, text: 'أي حاجة هنا بتتسجل لوحدها مرة واحدة كل شهر في اليوم اللي تحدده، وتدخل في حساب المظاريف والمحافظ عادي.' }),
      h('div', { class: 'list' }, rows.length ? rows : h('div', { class: 'empty' }, [
        h('span', { class: 'em-ic', text: '🔁' }),
        h('b', { text: 'مفيش مصاريف ثابتة' }),
        h('p', { text: 'زي الإيجار أو الاشتراك الشهري — ضيفه هنا وانساه.' })
      ])),
      h('div', { class: 'sec' }, h('button', { class: 'btn block ghost', onclick: function () { recurringSheet(null); } }, [
        icon('plus'), h('span', { text: 'مصروف ثابت جديد' })
      ]))
    ]);
  }

  /* ---------- الأهداف ---------- */
  function screenGoals() {
    var goals = S.get().goals;
    var cards = goals.map(function (g) {
      var saved = S.goalSaved(g.id);
      var pct = g.target > 0 ? Math.min(100, (saved / g.target) * 100) : 0;
      return h('div', { class: 'goal' }, [
        h('div', { class: 'goal-top' }, [
          h('span', { class: 'goal-ic', text: g.icon || '🎯' }),
          h('span', { class: 'goal-name', text: g.name }),
          h('span', { class: 'goal-pct num', text: Math.round(pct) + '%' })
        ]),
        h('div', { class: 'bar goal-bar' }, h('i', { style: { width: pct + '%', background: g.color || 'var(--accent)' } })),
        h('div', { class: 'goal-foot' }, [
          h('span', { class: 'num', text: money(saved) + ' من ' + money(g.target) }),
          h('button', { class: 'add-mini', text: '+ ضيف مبلغ', onclick: function () { contributeSheet(g); } })
        ]),
        h('div', { class: 'goal-foot', style: { marginTop: '8px' } }, [
          h('button', { class: 'li-sub', style: { background: 'none' }, text: 'تعديل الهدف', onclick: function () { goalSheet(g); } }),
          saved > 0 ? h('button', { class: 'li-sub', style: { background: 'none' }, text: 'سحب من الهدف', onclick: function () { withdrawSheet(g); } }) : null
        ])
      ]);
    });

    return h('div', null, [
      topbar({ back: function () { go('settings'); }, title: 'أهداف التوفير' }),
      cards.length ? h('div', null, cards) : h('div', { class: 'card' }, emptyBox('🎯', 'مفيش أهداف', 'حدد هدف — تليفون، سفر، أي حاجة — وشوفه بيتحقق.')),
      h('div', { class: 'sec' }, h('button', { class: 'btn block ghost', onclick: function () { goalSheet(null); } }, [
        icon('plus'), h('span', { text: 'هدف جديد' })
      ]))
    ]);
  }

  /* ---------- شاشة الترحيب ---------- */
  function screenWelcome() {
    return h('div', { class: 'welcome' }, [
      h('div', { class: 'w-mark', text: 'م' }),
      h('h1', { text: 'مصاريفي' }),
      h('p', { text: 'برنامجك الخاص لمتابعة فلوسك. كل حاجة على تليفونك، مفيش حساب ومفيش سيرفر ومحدش بيشوف حاجة.' }),
      h('div', { class: 'w-list' }, [
        ['⚡', 'تسجيل المصروف في ثانية: المبلغ والتصنيف وحفظ.'],
        ['🧧', 'مظاريف: تحدد لكل نوع مبلغ الشهر وتشوف الفاضي على طول.'],
        ['🔁', 'المصاريف الثابتة بتتسجل لوحدها كل شهر.'],
        ['📊', 'تقارير بالدايرة ومقارنة الشهر بالشهر.'],
        ['🎯', 'أهداف توفير بتشوفها بتتحقق.'],
        ['💾', 'نسخة احتياطية تتصدّرها وقت ما تحب.']
      ].map(function (r) {
        return h('div', { class: 'w-item' }, [h('i', { text: r[0] }), h('span', { text: r[1] })]);
      })),
      h('button', {
        class: 'btn primary block',
        onclick: function () {
          S.setSetting('onboarded', true);
          state.screen = 'home';
          render();
        }
      }, 'يلا نبدأ')
    ]);
  }

  /* ---------- الشريط السفلي ---------- */
  function navBtn(screen, label, iconName) {
    return h('button', {
      class: 'nav-btn' + (state.screen === screen ? ' on' : ''),
      onclick: function () { go(screen); }
    }, [icon(iconName), h('span', { text: label })]);
  }

  function renderNav() {
    var root = document.getElementById('nav-root');
    clear(root);
    root.appendChild(h('nav', { class: 'nav' }, h('div', { class: 'nav-inner' }, [
      navBtn('home', 'الرئيسية', 'home'),
      navBtn('budget', 'المظاريف', 'wallet'),
      h('button', { class: 'nav-fab', 'aria-label': 'تسجيل حركة جديدة', onclick: function () { entrySheet(); } }, icon('plus')),
      navBtn('reports', 'التقارير', 'chart'),
      navBtn('settings', 'الإعدادات', 'gear')
    ])));
  }

  /* ---------- الرسم ---------- */
  var lastAfter = null;

  function render() {
    var app = document.getElementById('app');
    clear(app);
    var node;
    switch (state.screen) {
      case 'welcome': node = screenWelcome(); break;
      case 'budget': node = screenBudget(); break;
      case 'tx': node = screenTx(); break;
      case 'reports': node = screenReports(); break;
      case 'settings': node = screenSettings(); break;
      case 'wallets': node = screenWallets(); break;
      case 'recurring': node = screenRecurring(); break;
      case 'goals': node = screenGoals(); break;
      case 'sms': node = window.SmsUI ? window.SmsUI.screen() : screenSettings(); break;
      default: node = screenHome();
    }
    app.appendChild(node);
    if (state.screen === 'welcome') clear(document.getElementById('nav-root'));
    else renderNav();
    lastAfter = typeof node.__after === 'function' ? node.__after : null;
    if (lastAfter) requestAnimationFrame(lastAfter);
  }

  var resizeTimer = null;
  window.addEventListener('resize', function () {
    if (!lastAfter) return;
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () { if (lastAfter) lastAfter(); }, 180);
  });

  /* ---------- تسجيل حركة ---------- */
  function entrySheet(opts) {
    opts = opts || {};
    var editing = opts.tx || null;
    var mode = editing ? editing.type : (opts.type || 'expense');
    if (mode === 'unsave') mode = 'save';

    var pf = opts.prefill || {};
    var amt = editing ? String(editing.amount) : (pf.amount ? String(pf.amount) : '');
    var s0 = S.get();
    var catId = editing ? (editing.catId || '') : (pf.catId || s0.settings.lastCat || '');
    var walletId = editing ? (editing.walletId || '') : (s0.settings.lastWallet || '');
    var wl = S.wallets();
    if (!walletId && wl.length) walletId = wl[0].id;
    var toWalletId = editing ? (editing.toWalletId || '') : ((wl[1] || wl[0] || {}).id || '');
    var goalId = editing ? (editing.goalId || '') : ((S.get().goals[0] || {}).id || '');
    var note = editing ? (editing.note || '') : (pf.note || '');
    var date = editing ? editing.date : (pf.date || S.todayStr());
    var detailsOpen = !!(editing && (editing.note || editing.date !== S.todayStr()));

    var amtEl = null, okBtn = null, chipNodes = {}, walletNodes = {}, goalNodes = {};

    function drawAmount() {
      if (amtEl) {
        amtEl.textContent = amt ? fmt(parseFloat(amt)) : '0';
        amtEl.classList.toggle('ph', !amt);
      }
      if (okBtn) okBtn.disabled = !(parseFloat(amt) > 0);
    }

    function press(k) {
      if (k === 'del') amt = amt.slice(0, -1);
      else if (k === '.') { if (amt.indexOf('.') < 0) amt = (amt || '0') + '.'; }
      else {
        if (amt.replace('.', '').length >= 9) return;
        amt = amt === '0' ? k : amt + k;
      }
      drawAmount();
    }

    function save() {
      var v = parseFloat(amt);
      if (!(v > 0)) { toast('اكتب المبلغ الأول'); return; }
      if (mode === 'transfer') {
        if (!walletId || !toWalletId || walletId === toWalletId) { toast('اختار محفظتين مختلفتين'); return; }
      } else if (mode === 'save') {
        if (!goalId) { toast('اعمل هدف توفير الأول'); return; }
      } else if (!catId) { toast('اختار تصنيف'); return; }

      var payload = {
        type: mode,
        amount: v,
        catId: mode === 'transfer' || mode === 'save' ? '' : catId,
        walletId: walletId,
        toWalletId: mode === 'transfer' ? toWalletId : '',
        goalId: mode === 'save' ? goalId : '',
        note: note.trim(),
        date: date
      };

      if (editing) {
        S.updateTx(editing.id, payload);
        toast('اتعدلت ✓');
      } else {
        var made = S.addTx(payload);
        if (opts.onSaved) { try { opts.onSaved(made); } catch (e) {} }
        toast(mode === 'income' ? 'اتسجل الدخل ✓' : (mode === 'transfer' ? 'اتحول ✓' : 'اتسجل ✓'));
      }
      api.close();
      state.month = S.monthOf(date);
      render();
    }

    var api = openSheet(function (api2) {
      var cats = S.cats();
      var wallets = S.wallets();

      var seg = h('div', { class: 'seg' }, [
        ['expense', 'مصروف'], ['income', 'دخل'], ['transfer', 'تحويل']
      ].map(function (p) {
        return h('button', {
          class: 'seg-btn' + (mode === p[0] ? ' on' : ''),
          'data-type': p[0],
          text: p[1],
          onclick: function () {
            if (mode === p[0]) return;
            mode = p[0];
            api.rerender();
          }
        });
      }));

      var amountRow = h('div', { class: 'amount-row' }, [
        h('span', { class: 'amount-val num' + (amt ? '' : ' ph'), text: amt ? fmt(parseFloat(amt)) : '0' }),
        h('span', { class: 'amount-cur', text: 'ج.م' })
      ]);
      amtEl = amountRow.firstChild;

      var catSection = null;
      if (mode !== 'transfer' && mode !== 'save') {
        chipNodes = {};
        catSection = h('div', null, [
          h('span', { class: 'label', text: 'التصنيف' }),
          h('div', { class: 'chips' }, cats.map(function (c) {
            var node = h('button', {
              class: 'chip' + (catId === c.id ? ' on' : ''),
              onclick: function () {
                catId = c.id;
                Object.keys(chipNodes).forEach(function (k) { chipNodes[k].classList.toggle('on', k === catId); });
              }
            }, [h('span', { text: c.icon || '🏷️' }), h('span', { text: c.name })]);
            chipNodes[c.id] = node;
            return node;
          }))
        ]);
      }

      var walletSection;
      var toNodes = {};
      if (mode === 'transfer') {
        walletNodes = {}; goalNodes = {}; toNodes = {};
        walletSection = h('div', null, [
          h('span', { class: 'label', text: 'من محفظة' }),
          h('div', { class: 'chips' }, wallets.map(function (w) {
            var node = h('button', {
              class: 'chip' + (walletId === w.id ? ' on' : ''),
              onclick: function () {
                walletId = w.id;
                Object.keys(walletNodes).forEach(function (k) { walletNodes[k].classList.toggle('on', k === walletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            walletNodes[w.id] = node;
            return node;
          })),
          h('span', { class: 'label', text: 'إلى محفظة' }),
          h('div', { class: 'chips' }, wallets.map(function (w) {
            var node = h('button', {
              class: 'chip' + (toWalletId === w.id ? ' on' : ''),
              onclick: function () {
                toWalletId = w.id;
                Object.keys(toNodes).forEach(function (k) { toNodes[k].classList.toggle('on', k === toWalletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            toNodes[w.id] = node;
            return node;
          }))
        ]);
      } else if (mode === 'save') {
        walletNodes = {}; goalNodes = {};
        var goals = S.get().goals;
        walletSection = h('div', null, [
          h('span', { class: 'label', text: 'الهدف' }),
          goals.length
            ? h('div', { class: 'chips' }, goals.map(function (g) {
                var node = h('button', {
                  class: 'chip' + (goalId === g.id ? ' on' : ''),
                  onclick: function () {
                    goalId = g.id;
                    Object.keys(goalNodes).forEach(function (k) { goalNodes[k].classList.toggle('on', k === goalId); });
                  }
                }, [h('span', { text: g.icon || '🎯' }), h('span', { text: g.name })]);
                goalNodes[g.id] = node;
                return node;
              }))
            : h('p', { class: 'li-sub', text: 'مفيش أهداف. اعمل هدف من الإعدادات → أهداف التوفير.' }),
          h('span', { class: 'label', text: 'من محفظة' }),
          h('div', { class: 'chips' }, wallets.map(function (w) {
            var node = h('button', {
              class: 'chip' + (walletId === w.id ? ' on' : ''),
              onclick: function () {
                walletId = w.id;
                Object.keys(walletNodes).forEach(function (k) { walletNodes[k].classList.toggle('on', k === walletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            walletNodes[w.id] = node;
            return node;
          }))
        ]);
      } else {
        walletNodes = {}; goalNodes = {};
        walletSection = h('div', null, [
          h('span', { class: 'label', text: mode === 'income' ? 'دخل في محفظة' : 'من محفظة' }),
          h('div', { class: 'chips' }, wallets.map(function (w) {
            var node = h('button', {
              class: 'chip' + (walletId === w.id ? ' on' : ''),
              onclick: function () {
                walletId = w.id;
                Object.keys(walletNodes).forEach(function (k) { walletNodes[k].classList.toggle('on', k === walletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            walletNodes[w.id] = node;
            return node;
          }))
        ]);
      }

      var noteInput = h('input', {
        class: 'input', type: 'text', maxlength: '140',
        placeholder: 'مثال: غدا مع الشباب',
        value: note,
        'aria-label': 'ملاحظة',
        oninput: function (e) { note = e.target.value; }
      });
      var dateInput = h('input', {
        class: 'input', type: 'date',
        value: date,
        'aria-label': 'التاريخ',
        onchange: function (e) { date = e.target.value || S.todayStr(); }
      });

      var detailsBox = h('div', { class: detailsOpen ? '' : 'hidden' }, [
        h('label', { class: 'field' }, [h('span', { text: 'ملاحظة (اختياري)' }), noteInput]),
        h('label', { class: 'field' }, [h('span', { text: 'التاريخ' }), dateInput])
      ]);

      var detailsToggle = h('button', {
        class: 'more', style: { padding: '10px 0', display: 'block' },
        text: detailsOpen ? 'إخفاء التفاصيل' : '+ ملاحظة وتاريخ',
        onclick: function (e) {
          detailsOpen = !detailsOpen;
          detailsBox.classList.toggle('hidden', !detailsOpen);
          e.target.textContent = detailsOpen ? 'إخفاء التفاصيل' : '+ ملاحظة وتاريخ';
        }
      });

      var keys = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '.', '0'];
      var keypad = h('div', { class: 'keypad' }, keys.map(function (k) {
        return h('button', { class: 'key', text: k, onclick: function () { press(k); } });
      }).concat([
        h('button', { class: 'key', 'aria-label': 'مسح', onclick: function () { press('del'); } }, icon('del'))
      ]));

      okBtn = h('button', {
        class: 'btn primary block',
        disabled: !(parseFloat(amt) > 0),
        onclick: save
      }, editing ? 'حفظ التعديل' : 'حفظ');

      return {
        title: editing ? 'تعديل حركة' : 'حركة جديدة',
        body: [seg, amountRow, catSection, walletSection, detailsToggle, detailsBox, keypad],
        foot: okBtn
      };
    });

    return api;
  }

  /* ---------- تفاصيل حركة ---------- */
  function txDetailSheet(t) {
    var cat = txCat(t);
    var w = S.walletById(t.walletId);
    var w2 = S.walletById(t.toWalletId);
    openSheet(function (api) {
      return {
        title: 'تفاصيل الحركة',
        body: [
          h('div', { class: 'amount-row', style: { paddingTop: '4px' } }, [
            h('span', {
              class: 'amount-val num',
              style: { color: t.type === 'income' || t.type === 'unsave' ? 'var(--income)' : 'var(--text)' },
              text: txAmountText(t).replace(' ج.م', '')
            }),
            h('span', { class: 'amount-cur', text: 'ج.م' })
          ]),
          h('div', { class: 'list', style: { marginTop: '10px' } }, [
            rowLine('النوع', TYPE_LABEL[t.type] || 'حركة'),
            rowLine('التصنيف', cat.name + ' ' + (cat.icon || '')),
            rowLine(t.type === 'transfer' ? 'من' : 'المحفظة', w ? w.name : '—'),
            t.type === 'transfer' ? rowLine('إلى', w2 ? w2.name : '—') : null,
            rowLine('التاريخ', dayLabel(t.date)),
            t.note ? rowLine('ملاحظة', t.note) : null,
            t.auto ? rowLine('المصدر', 'مصروف ثابت (اتسجل لوحده)') : null
          ])
        ],
        foot: h('div', { class: 'row2' }, [
          h('button', {
            class: 'btn danger',
            onclick: function () {
              confirmSheet({
                title: 'حذف الحركة؟',
                body: 'هتتشال من المظاريف والمحافظ.',
                ok: 'احذف', danger: true,
                onOk: function () { S.deleteTx(t.id); api.close(); render(); toast('اتحذفت'); }
              });
            }
          }, 'حذف'),
          h('button', { class: 'btn primary', onclick: function () { api.close(); entrySheet({ tx: t }); } }, 'تعديل')
        ])
      };
    });
  }

  function rowLine(label, value) {
    return h('div', { class: 'list-item', style: { padding: '11px 14px' } }, [
      h('span', { class: 'li-sub', style: { width: '90px', flex: '0 0 90px' }, text: label }),
      h('span', { class: 'li-title', style: { textAlign: 'end', flex: '1' }, text: value })
    ]);
  }

  /* ---------- محددات صغيرة ---------- */
  var EMOJIS = ['🍔', '🍽️', '☕', '🛒', '🚌', '⛽', '🚕', '💼', '🏠', '💡', '💧', '📱', '🌐', '💊', '🩺', '👕', '👟', '🎁', '🎓', '✈️', '🏖️', '🐖', '💰', '🧾', '✨', '🎬', '🎮', '🔧', '💵', '💳', '📲', '🏦'];
  var COLORS = ['#f97316', '#38bdf8', '#a78bfa', '#f43f5e', '#22d3ee', '#facc15', '#fb7185', '#34d399', '#94a3b8', '#60a5fa', '#c084fc', '#fbbf24'];

  function emojiPicker(current, onPick) {
    return h('div', { class: 'cat-grid', style: { marginTop: '8px' } }, EMOJIS.map(function (e) {
      return h('button', {
        class: 'cat-cell' + (current === e ? ' on' : ''),
        onclick: function (ev) {
          var parent = ev.target.closest('.cat-grid');
          Array.prototype.forEach.call(parent.children, function (c) { c.classList.remove('on'); });
          ev.currentTarget.classList.add('on');
          onPick(e);
        }
      }, h('span', { class: 'ci', text: e }));
    }));
  }

  function colorPicker(current, onPick) {
    return h('div', { class: 'chips', style: { marginTop: '8px', flexWrap: 'wrap' } }, COLORS.map(function (c) {
      var node = h('button', {
        class: 'chip' + (current === c ? ' on' : ''),
        style: { padding: '0', width: '38px', height: '38px', borderRadius: '12px', background: c, border: '2px solid transparent' },
        'aria-label': 'لون',
        onclick: function (ev) {
          var parent = ev.currentTarget.parentNode;
          Array.prototype.forEach.call(parent.children, function (x) { x.style.borderColor = 'transparent'; });
          ev.currentTarget.style.borderColor = 'var(--text)';
          onPick(c);
        }
      });
      if (current === c) node.style.borderColor = 'var(--text)';
      return node;
    }));
  }

  /* ---------- تصنيف ---------- */
  function catSheet(cat) {
    var isNew = !cat;
    var draft = {
      id: cat ? cat.id : '',
      name: cat ? cat.name : '',
      icon: cat ? cat.icon : '🏷️',
      color: cat ? cat.color : COLORS[0],
      budget: cat ? cat.budget : 0
    };

    openSheet(function (api) {
      var nameInput = h('input', {
        class: 'input', type: 'text', maxlength: '40', value: draft.name,
        placeholder: 'اسم التصنيف', 'aria-label': 'اسم التصنيف',
        oninput: function (e) { draft.name = e.target.value; }
      });
      var budgetInput = h('input', {
        class: 'input', type: 'number', inputmode: 'decimal', min: '0', step: '50',
        value: draft.budget || '', placeholder: '0',
        'aria-label': 'الميزانية الشهرية',
        oninput: function (e) { draft.budget = Number(e.target.value) || 0; }
      });

      return {
        title: isNew ? 'تصنيف جديد' : 'تعديل تصنيف',
        body: [
          h('label', { class: 'field' }, [h('span', { text: 'الاسم' }), nameInput]),
          h('label', { class: 'field' }, [h('span', { text: 'الميزانية الشهرية (ج.م)' }), budgetInput]),
          h('span', { class: 'label', text: 'الأيقونة' }),
          emojiPicker(draft.icon, function (e) { draft.icon = e; }),
          h('span', { class: 'label', text: 'اللون' }),
          colorPicker(draft.color, function (c) { draft.color = c; }),
          !isNew ? h('div', { class: 'sec' }, h('button', {
            class: 'btn block danger',
            onclick: function () {
              confirmSheet({
                title: 'حذف التصنيف؟',
                body: 'لو فيه حركات مسجلة عليه، التصنيف هيتأرشف بدل ما يتمسح عشان الحركات تفضل زي ما هي.',
                ok: 'احذف', danger: true,
                onOk: function () {
                  var gone = S.deleteCat(draft.id);
                  api.close(); render();
                  toast(gone ? 'اتحذف' : 'التصنيف اتأرشف');
                }
              });
            }
          }, 'حذف التصنيف')) : null
        ],
        foot: h('button', {
          class: 'btn primary block',
          onclick: function () {
            if (!draft.name.trim()) { toast('اكتب اسم التصنيف'); return; }
            S.upsertCat({
              id: draft.id || undefined,
              name: draft.name.trim(),
              icon: draft.icon,
              color: draft.color,
              budget: Number(draft.budget) || 0
            });
            api.close(); render();
            toast(isNew ? 'التصنيف اتضاف' : 'اتحفظ');
          }
        }, isNew ? 'إضافة' : 'حفظ')
      };
    });
  }

  /* ---------- محفظة ---------- */
  function walletSheet(w) {
    var isNew = !w;
    var draft = {
      id: w ? w.id : '',
      name: w ? w.name : '',
      icon: w ? w.icon : '💵',
      color: w ? w.color : '#2dd4a7',
      opening: w ? w.opening : 0,
      archived: w ? !!w.archived : false
    };
    var WALLET_ICONS = ['💵', '💳', '📲', '🏦', '💰', '🧾'];

    openSheet(function (api) {
      var nameInput = h('input', {
        class: 'input', type: 'text', maxlength: '30', value: draft.name,
        placeholder: 'مثال: كاش، إنستاباي', 'aria-label': 'اسم المحفظة',
        oninput: function (e) { draft.name = e.target.value; }
      });
      var openInput = h('input', {
        class: 'input', type: 'number', inputmode: 'decimal', step: '50', value: draft.opening || '',
        placeholder: '0', 'aria-label': 'الرصيد الابتدائي',
        oninput: function (e) { draft.opening = Number(e.target.value) || 0; }
      });

      return {
        title: isNew ? 'محفظة جديدة' : 'تعديل محفظة',
        body: [
          h('label', { class: 'field' }, [h('span', { text: 'الاسم' }), nameInput]),
          h('span', { class: 'label', text: 'الشكل' }),
          h('div', { class: 'chips' }, WALLET_ICONS.map(function (e) {
            return h('button', {
              class: 'chip' + (draft.icon === e ? ' on' : ''),
              onclick: function (ev) {
                var p = ev.currentTarget.parentNode;
                Array.prototype.forEach.call(p.children, function (x) { x.classList.remove('on'); });
                ev.currentTarget.classList.add('on');
                draft.icon = e;
              }
            }, h('span', { class: 'ci', style: { fontSize: '18px' }, text: e }));
          })),
          h('label', { class: 'field' }, [h('span', { text: 'الرصيد الابتدائي (اللي معاك فيها دلوقتي)' }), openInput]),
          h('p', { class: 'li-sub', style: { marginTop: '8px' }, text: 'الرصيد بيتحسب تلقائي: الرصيد الابتدائي + الدخل − المصروف.' }),
          !isNew ? h('div', { class: 'sec' }, h('button', {
            class: 'btn block danger',
            onclick: function () {
              confirmSheet({
                title: 'حذف المحفظة؟',
                body: 'لو عليها حركات، هتتأرشف بدل ما تتمسح.',
                ok: 'احذف', danger: true,
                onOk: function () {
                  var gone = S.deleteWallet(draft.id);
                  api.close(); render();
                  toast(gone ? 'اتحذفت' : 'المحفظة اتأرشفت');
                }
              });
            }
          }, 'حذف المحفظة')) : null
        ],
        foot: h('button', {
          class: 'btn primary block',
          onclick: function () {
            if (!draft.name.trim()) { toast('اكتب اسم المحفظة'); return; }
            S.upsertWallet({
              id: draft.id || undefined,
              name: draft.name.trim(),
              icon: draft.icon,
              color: draft.color,
              opening: Number(draft.opening) || 0
            });
            api.close(); render();
            toast(isNew ? 'المحفظة اتضافت' : 'اتحفظ');
          }
        }, isNew ? 'إضافة' : 'حفظ')
      };
    });
  }

  /* ---------- مصروف ثابت ---------- */
  function recurringSheet(r) {
    var isNew = !r;
    var draft = {
      id: r ? r.id : '',
      name: r ? r.name : '',
      amount: r ? r.amount : 0,
      catId: r ? r.catId : ((S.cats()[0] || {}).id || ''),
      walletId: r ? r.walletId : ((S.wallets()[0] || {}).id || ''),
      day: r ? r.day : 1,
      active: r ? r.active !== false : true
    };

    openSheet(function (api) {
      var nameInput = h('input', {
        class: 'input', type: 'text', maxlength: '40', value: draft.name,
        placeholder: 'مثال: الإيجار، النت، الاشتراك', 'aria-label': 'اسم المصروف',
        oninput: function (e) { draft.name = e.target.value; }
      });
      var amountInput = h('input', {
        class: 'input', type: 'number', inputmode: 'decimal', step: '10', value: draft.amount || '',
        placeholder: '0', 'aria-label': 'المبلغ',
        oninput: function (e) { draft.amount = Number(e.target.value) || 0; }
      });
      var dayInput = h('input', {
        class: 'input', type: 'number', inputmode: 'numeric', min: '1', max: '28', value: draft.day,
        'aria-label': 'يوم الشهر',
        oninput: function (e) { draft.day = Math.min(28, Math.max(1, parseInt(e.target.value, 10) || 1)); }
      });

      var catChips = {};
      var walletChips = {};

      return {
        title: isNew ? 'مصروف ثابت جديد' : 'تعديل مصروف ثابت',
        body: [
          h('label', { class: 'field' }, [h('span', { text: 'الاسم' }), nameInput]),
          h('div', { class: 'row2' }, [
            h('label', { class: 'field' }, [h('span', { text: 'المبلغ (ج.م)' }), amountInput]),
            h('label', { class: 'field' }, [h('span', { text: 'يوم الشهر (1-28)' }), dayInput])
          ]),
          h('span', { class: 'label', text: 'التصنيف' }),
          h('div', { class: 'chips' }, S.cats().map(function (c) {
            var node = h('button', {
              class: 'chip' + (draft.catId === c.id ? ' on' : ''),
              onclick: function () {
                draft.catId = c.id;
                Object.keys(catChips).forEach(function (k) { catChips[k].classList.toggle('on', k === draft.catId); });
              }
            }, [h('span', { text: c.icon || '🏷️' }), h('span', { text: c.name })]);
            catChips[c.id] = node;
            return node;
          })),
          h('span', { class: 'label', text: 'من محفظة' }),
          h('div', { class: 'chips' }, S.wallets().map(function (w) {
            var node = h('button', {
              class: 'chip' + (draft.walletId === w.id ? ' on' : ''),
              onclick: function () {
                draft.walletId = w.id;
                Object.keys(walletChips).forEach(function (k) { walletChips[k].classList.toggle('on', k === draft.walletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            walletChips[w.id] = node;
            return node;
          })),
          !isNew ? h('div', { class: 'sec' }, h('button', {
            class: 'btn block danger',
            onclick: function () {
              confirmSheet({
                title: 'حذف المصروف الثابت؟',
                body: 'الحركات اللي اتسجلت قبل كده هتفضل زي ما هي.',
                ok: 'احذف', danger: true,
                onOk: function () { S.deleteRecurring(draft.id); api.close(); render(); toast('اتحذف'); }
              });
            }
          }, 'حذف')) : null
        ],
        foot: h('button', {
          class: 'btn primary block',
          onclick: function () {
            if (!draft.name.trim()) { toast('اكتب الاسم'); return; }
            if (!(draft.amount > 0)) { toast('اكتب المبلغ'); return; }
            S.upsertRecurring({
              id: draft.id || undefined,
              name: draft.name.trim(),
              amount: draft.amount,
              catId: draft.catId,
              walletId: draft.walletId,
              day: draft.day,
              active: draft.active
            });
            var made = S.runRecurring();
            api.close(); render();
            toast(made > 0 ? 'اتضاف واتسجل الشهر ده' : 'اتحفظ');
          }
        }, isNew ? 'إضافة' : 'حفظ')
      };
    });
  }

  /* ---------- هدف ---------- */
  function goalSheet(g) {
    var isNew = !g;
    var draft = {
      id: g ? g.id : '',
      name: g ? g.name : '',
      target: g ? g.target : 0,
      icon: g ? g.icon : '🎯',
      color: g ? g.color : '#34d399',
      deadline: g ? (g.deadline || '') : ''
    };
    var GOAL_ICONS = ['🎯', '✈️', '📱', '💻', '🏠', '🚗', '🎓', '💍', '🐖', '🎁'];

    openSheet(function (api) {
      var nameInput = h('input', {
        class: 'input', type: 'text', maxlength: '40', value: draft.name,
        placeholder: 'مثال: تليفون جديد', 'aria-label': 'اسم الهدف',
        oninput: function (e) { draft.name = e.target.value; }
      });
      var targetInput = h('input', {
        class: 'input', type: 'number', inputmode: 'decimal', step: '100', value: draft.target || '',
        placeholder: '0', 'aria-label': 'المبلغ المستهدف',
        oninput: function (e) { draft.target = Number(e.target.value) || 0; }
      });
      var dateInput = h('input', {
        class: 'input', type: 'date', value: draft.deadline,
        'aria-label': 'الموعد',
        onchange: function (e) { draft.deadline = e.target.value; }
      });

      return {
        title: isNew ? 'هدف جديد' : 'تعديل الهدف',
        body: [
          h('label', { class: 'field' }, [h('span', { text: 'الهدف' }), nameInput]),
          h('label', { class: 'field' }, [h('span', { text: 'المبلغ المطلوب (ج.م)' }), targetInput]),
          h('label', { class: 'field' }, [h('span', { text: 'الموعد (اختياري)' }), dateInput]),
          h('span', { class: 'label', text: 'الشكل' }),
          h('div', { class: 'chips' }, GOAL_ICONS.map(function (e) {
            return h('button', {
              class: 'chip' + (draft.icon === e ? ' on' : ''),
              onclick: function (ev) {
                var p = ev.currentTarget.parentNode;
                Array.prototype.forEach.call(p.children, function (x) { x.classList.remove('on'); });
                ev.currentTarget.classList.add('on');
                draft.icon = e;
              }
            }, h('span', { class: 'ci', style: { fontSize: '18px' }, text: e }));
          })),
          !isNew ? h('div', { class: 'sec' }, h('button', {
            class: 'btn block danger',
            onclick: function () {
              confirmSheet({
                title: 'حذف الهدف؟',
                body: 'الحركات المسجلة على الهدف هتفضل في المحافظ.',
                ok: 'احذف', danger: true,
                onOk: function () { S.deleteGoal(draft.id); api.close(); render(); toast('اتحذف'); }
              });
            }
          }, 'حذف الهدف')) : null
        ],
        foot: h('button', {
          class: 'btn primary block',
          onclick: function () {
            if (!draft.name.trim()) { toast('اكتب اسم الهدف'); return; }
            if (!(draft.target > 0)) { toast('اكتب المبلغ المطلوب'); return; }
            S.upsertGoal({
              id: draft.id || undefined,
              name: draft.name.trim(),
              target: draft.target,
              icon: draft.icon,
              color: draft.color,
              deadline: draft.deadline
            });
            api.close(); render();
            toast(isNew ? 'الهدف اتضاف' : 'اتحفظ');
          }
        }, isNew ? 'إضافة' : 'حفظ')
      };
    });
  }

  function contributeSheet(g) {
    var amount = 0;
    var walletId = ((S.wallets()[0] || {}).id || '');
    openSheet(function (api) {
      var input = h('input', {
        class: 'input', type: 'number', inputmode: 'decimal', step: '50', placeholder: '0',
        'aria-label': 'المبلغ',
        oninput: function (e) { amount = Number(e.target.value) || 0; }
      });
      var chips = {};
      return {
        title: 'توفير في «' + g.name + '»',
        body: [
          h('label', { class: 'field' }, [h('span', { text: 'المبلغ (ج.م)' }), input]),
          h('span', { class: 'label', text: 'من محفظة' }),
          h('div', { class: 'chips' }, S.wallets().map(function (w) {
            var node = h('button', {
              class: 'chip' + (walletId === w.id ? ' on' : ''),
              onclick: function () {
                walletId = w.id;
                Object.keys(chips).forEach(function (k) { chips[k].classList.toggle('on', k === walletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            chips[w.id] = node;
            return node;
          })),
          h('p', { class: 'li-sub', style: { marginTop: '10px' }, text: 'المبلغ هيتخصم من المحفظة وهيتحسب في الهدف، ومش هيتحسب مصروف شهري.' })
        ],
        foot: h('button', {
          class: 'btn primary block',
          onclick: function () {
            if (!(amount > 0)) { toast('اكتب المبلغ'); return; }
            S.addTx({ type: 'save', amount: amount, goalId: g.id, walletId: walletId });
            api.close(); render();
            toast('اتحفظ في الهدف ✓');
          }
        }, 'توفير')
      };
    });
  }

  function withdrawSheet(g) {
    var amount = 0;
    var walletId = ((S.wallets()[0] || {}).id || '');
    openSheet(function (api) {
      var input = h('input', {
        class: 'input', type: 'number', inputmode: 'decimal', step: '50', placeholder: '0',
        'aria-label': 'المبلغ',
        oninput: function (e) { amount = Number(e.target.value) || 0; }
      });
      var chips = {};
      return {
        title: 'سحب من «' + g.name + '»',
        body: [
          h('label', { class: 'field' }, [h('span', { text: 'المبلغ (ج.م)' }), input]),
          h('span', { class: 'label', text: 'إلى محفظة' }),
          h('div', { class: 'chips' }, S.wallets().map(function (w) {
            var node = h('button', {
              class: 'chip' + (walletId === w.id ? ' on' : ''),
              onclick: function () {
                walletId = w.id;
                Object.keys(chips).forEach(function (k) { chips[k].classList.toggle('on', k === walletId); });
              }
            }, [h('span', { text: w.icon || '💳' }), h('span', { text: w.name })]);
            chips[w.id] = node;
            return node;
          }))
        ],
        foot: h('button', {
          class: 'btn primary block',
          onclick: function () {
            if (!(amount > 0)) { toast('اكتب المبلغ'); return; }
            S.addTx({ type: 'unsave', amount: amount, goalId: g.id, walletId: walletId });
            api.close(); render();
            toast('اتسحب من الهدف');
          }
        }, 'سحب')
      };
    });
  }

  /* ---------- نسخ احتياطي ---------- */
  function exportData() {
    try {
      var text = S.exportJson();
      if (window.MasareefSms && window.MasareefSms.saveBackup) {
        var name = 'masareef-' + S.todayStr() + '.json';
        var msg = window.MasareefSms.saveBackup(text, name);
        toast(msg || 'النسخة اتحفظت');
        return;
      }
      var blob = new Blob([text], { type: 'application/json' });
      var url = URL.createObjectURL(blob);
      var a = document.createElement('a');
      a.href = url;
      a.download = 'masareef-' + S.todayStr() + '.json';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      setTimeout(function () { URL.revokeObjectURL(url); }, 4000);
      toast('النسخة اتنزلت');
    } catch (e) {
      toast('مقدرتش أعمل النسخة');
    }
  }

  function importData() {
    var input = h('input', {
      type: 'file', accept: 'application/json,.json', style: { display: 'none' },
      onchange: function (e) {
        var file = e.target.files && e.target.files[0];
        if (!file) return;
        var reader = new FileReader();
        reader.onload = function () {
          var text = String(reader.result || '');
          api.close();
          chooseImport(text);
        };
        reader.onerror = function () { toast('مقدرتش أقرا الملف'); };
        reader.readAsText(file);
      }
    });
    var api = openSheet(function (api2) {
      return {
        title: 'استيراد نسخة',
        body: [
          h('p', { class: 'li-sub', style: { lineHeight: '1.7' }, text: 'اختار ملف نسخة احتياطية صدّرته من التطبيق. بعد ما تختار الملف هنسألك: تدمجه مع اللي موجود، ولا تستبدل كل حاجة؟' }),
          h('div', { class: 'sec' }, h('button', { class: 'btn block', onclick: function () { input.click(); } }, [
            icon('upload'), h('span', { text: 'اختار ملف' })
          ]))
        ]
      };
    });
    document.body.appendChild(input);
  }

  function chooseImport(text) {
    openSheet(function (api) {
      return {
        title: 'إزاي نستورد؟',
        body: [
          h('div', { class: 'list' }, [
            h('div', { class: 'list-item' }, [
              h('div', { class: 'li-main' }, [
                h('div', { class: 'li-title', text: 'دمج' }),
                h('div', { class: 'li-sub', text: 'يضيف الحركات الجديدة بس، ويسيب اللي موجود زي ما هو.' })
              ])
            ]),
            h('div', { class: 'list-item' }, [
              h('div', { class: 'li-main' }, [
                h('div', { class: 'li-title', text: 'استبدال' }),
                h('div', { class: 'li-sub', text: 'يمسح كل اللي عندك دلوقتي ويحط محتوى الملف.' })
              ])
            ])
          ])
        ],
        foot: h('div', { class: 'row2' }, [
          h('button', {
            class: 'btn', text: 'دمج',
            onclick: function () {
              var r = S.importJson(text, 'merge');
              api.close(); render();
              toast(r.ok ? 'اتضاف ' + r.txs + ' حركة' : (r.error || 'فشل الاستيراد'));
            }
          }),
          h('button', {
            class: 'btn danger', text: 'استبدال',
            onclick: function () {
              confirmSheet({
                title: 'استبدال كل البيانات؟',
                body: 'كل اللي عندك دلوقتي هيتمسح ويتحل محله محتوى الملف.',
                ok: 'استبدل', danger: true,
                onOk: function () {
                  var r = S.importJson(text, 'replace');
                  render();
                  toast(r.ok ? 'تم الاستبدال' : (r.error || 'فشل الاستيراد'));
                }
              });
            }
          })
        ])
      };
    });
  }

  /* ---------- عن التطبيق ---------- */
  function aboutSheet() {
    openSheet(function (api) {
      return {
        title: 'عن مصاريفي',
        body: [
          h('div', { class: 'welcome', style: { paddingTop: '4px' } }, [
            h('div', { class: 'w-mark', text: 'م' }),
            h('h1', { text: 'مصاريفي', style: { fontSize: '20px' } }),
            h('p', { text: 'الإصدار ' + APP_VERSION + ' · برنامجك الخاص لمتابعة المصاريف.' })
          ]),
          h('div', { class: 'list', style: { marginTop: '14px' } }, [
            rowLine('البيانات', 'محفوظة على تليفونك بس'),
            rowLine('سيرفر', 'مفيش'),
            rowLine('حساب', 'مش مطلوب'),
            rowLine('صلاحيات', 'مفيش أي صلاحية'),
            rowLine('طلبات شبكة', 'مفيش خالص')
          ]),
          h('p', { class: 'li-sub', style: { marginTop: '14px', lineHeight: '1.8' }, text: 'البرنامج ملفات ثابتة بتتحمّل مرة واحدة وبعد كده بيشتغل من غير نت. كل حركة بتتخزن في ذاكرة المتصفح على تليفونك، ومحدش بيشوفها غيرك. اعمل نسخة احتياطية كل فترة من الإعدادات، لأن مسح بيانات المتصفح بيمسح كل حاجة.' })
        ]
      };
    });
  }

  /* ---------- بدء التشغيل ---------- */
  var deferredPrompt = null;
  var isStandalone = function () {
    return (window.matchMedia && window.matchMedia('(display-mode: standalone)').matches) || window.navigator.standalone === true;
  };

  function installSheet() {
    var canPrompt = !!deferredPrompt;
    openSheet(function (api) {
      return {
        title: 'ثبّت التطبيق على الشاشة',
        body: [
          h('p', { class: 'li-sub', style: { lineHeight: '1.8' }, text: 'لو التطبيق مفتوح في كروم على تليفونك، تقدر تحطه أيقونة على الشاشة الرئيسية ويفتح زي أي تطبيق تاني، ومن غير نت.' }),
          h('div', { class: 'list', style: { marginTop: '12px' } }, [
            rowLine('1', 'افتح التطبيق من كروم'),
            rowLine('2', 'دوس على النقط التلاتة (⋮) فوق'),
            rowLine('3', 'اختار «إضافة إلى الشاشة الرئيسية»'),
            rowLine('4', 'دوس «إضافة»')
          ]),
          !canPrompt ? h('p', { class: 'li-sub', style: { marginTop: '12px' }, text: 'لو مش لاقي «إضافة إلى الشاشة الرئيسية»، دوّر على «تثبيت التطبيق» في نفس القائمة.' }) : null
        ],
        foot: canPrompt ? h('button', {
          class: 'btn primary block',
          onclick: function () {
            var pr = deferredPrompt;
            deferredPrompt = null;
            api.close();
            try {
              pr.prompt();
              pr.userChoice.then(function () { render(); }, function () { render(); });
            } catch (e) {
              render();
            }
          }
        }, 'ثبّت التطبيق دلوقتي') : null
      };
    });
  }

  function boot() {
    applyTheme();
    window.addEventListener('beforeinstallprompt', function (e) {
      e.preventDefault();
      deferredPrompt = e;
    });
    S.runRecurring();
    if (!S.get().settings.onboarded) state.screen = 'welcome';
    render();

    var localHost = location.hostname === 'localhost' || location.hostname === '127.0.0.1';
    if ('serviceWorker' in navigator && (location.protocol === 'https:' || localHost)) {
      window.addEventListener('load', function () {
        navigator.serviceWorker.register('sw.js').then(function () { /* اشتغل */ }, function () { /* مفيش مشكلة */ });
      });
    }

    document.addEventListener('visibilitychange', function () {
      if (!document.hidden && S.runRecurring() > 0) {
        render();
        toast('اتسجلت المصاريف الثابتة بتاعة الشهر');
      }
    });

    if (window.matchMedia) {
      var mq = window.matchMedia('(prefers-color-scheme: dark)');
      var onChange = function () { if ((S.get().settings.theme || 'dark') === 'auto') applyTheme(); };
      if (mq.addEventListener) mq.addEventListener('change', onChange);
    }
  }

  window.UIKit = {
    h: h, icon: icon, money: money, fmt: fmt, show: show, toast: toast,
    openSheet: openSheet, confirmSheet: confirmSheet, go: go, render: render,
    topbar: topbar, secHead: secHead, entrySheet: entrySheet
  };

  boot();
})();
