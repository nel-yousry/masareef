/* مصاريفي — store.js
   كل البيانات على التليفون: localStorage بس. مفيش أي طلب شبكة. */
(function () {
  'use strict';

  var KEY = 'masareef.v1';
  var SCHEMA = 2;

  /* ميزانيات كانت بتتحط تلقائي في أول نسخة. بنشيلها مرة واحدة بس من أي تصنيف
     ما زال على نفس الرقم الافتراضي، ونسيب أي رقم المستخدم غيّره بنفسه. */
  var SEED_BUDGETS = {
    'أكل وشرب': 2500, 'مواصلات': 800, 'شغل': 600, 'بيت وفواتير': 1500,
    'صحة': 500, 'تليفون ونت': 400, 'هدوم': 500, 'توفير': 1000, 'تاني': 500
  };

  function uid(p) {
    return (p || 'id') + '-' + Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
  }

  function pad(n) { return n < 10 ? '0' + n : '' + n; }

  function todayStr(d) {
    d = d || new Date();
    return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
  }

  function monthOf(dateStr) { return String(dateStr).slice(0, 7); }

  function currentMonth() { return todayStr().slice(0, 7); }

  function monthLabel(mk) {
    var names = ['يناير', 'فبراير', 'مارس', 'أبريل', 'مايو', 'يونيو', 'يوليو', 'أغسطس', 'سبتمبر', 'أكتوبر', 'نوفمبر', 'ديسمبر'];
    var p = String(mk).split('-');
    var y = parseInt(p[0], 10), m = parseInt(p[1], 10);
    return names[m - 1] + ' ' + y;
  }

  function addMonths(mk, n) {
    var p = String(mk).split('-');
    var y = parseInt(p[0], 10), m = parseInt(p[1], 10) - 1 + n;
    y += Math.floor(m / 12);
    m = ((m % 12) + 12) % 12;
    return y + '-' + pad(m + 1);
  }

  function defaultState() {
    var now = new Date();
    return {
      v: SCHEMA,
      createdAt: new Date().toISOString(),
      settings: { theme: 'dark', lastCat: '', lastWallet: '', hide: false, onboarded: false },
      wallets: [
        { id: uid('w'), name: 'كاش', icon: '💵', color: '#2dd4a7', opening: 0, archived: false },
        { id: uid('w'), name: 'محفظة إلكترونية', icon: '📲', color: '#38bdf8', opening: 0, archived: false }
      ],
      cats: [
        { id: uid('c'), name: 'أكل وشرب', icon: '🍔', color: '#f97316', budget: 0, archived: false },
        { id: uid('c'), name: 'مواصلات', icon: '🚌', color: '#38bdf8', budget: 0, archived: false },
        { id: uid('c'), name: 'شغل', icon: '💼', color: '#a78bfa', budget: 0, archived: false },
        { id: uid('c'), name: 'بيت وفواتير', icon: '🏠', color: '#f43f5e', budget: 0, archived: false },
        { id: uid('c'), name: 'صحة', icon: '💊', color: '#22d3ee', budget: 0, archived: false },
        { id: uid('c'), name: 'تليفون ونت', icon: '📱', color: '#facc15', budget: 0, archived: false },
        { id: uid('c'), name: 'هدوم', icon: '👕', color: '#fb7185', budget: 0, archived: false },
        { id: uid('c'), name: 'توفير', icon: '🐖', color: '#34d399', budget: 0, archived: false },
        { id: uid('c'), name: 'تاني', icon: '✨', color: '#94a3b8', budget: 0, archived: false }
      ],
      txs: [],
      recurring: [],
      goals: [],
      meta: { seededAt: now.toISOString() }
    };
  }

  var listeners = [];
  var state = null;

  function sanitize(s) {
    if (!s || typeof s !== 'object') return null;
    var wasVersion = Number(s.v) || 1;
    if (!Array.isArray(s.wallets) || !Array.isArray(s.cats) || !Array.isArray(s.txs)) return null;
    s.settings = s.settings || {};
    s.recurring = Array.isArray(s.recurring) ? s.recurring : [];
    s.goals = Array.isArray(s.goals) ? s.goals : [];
    s.meta = s.meta || {};
    s.v = SCHEMA;
    if (wasVersion < 2) {
      s.cats.forEach(function (c) {
        var seed = SEED_BUDGETS[c.name];
        if (seed !== undefined && Number(c.budget) === seed) c.budget = 0;
      });
    }
    s.wallets.forEach(function (w) { w.opening = Number(w.opening) || 0; w.archived = !!w.archived; });
    s.cats.forEach(function (c) { c.budget = Number(c.budget) || 0; c.archived = !!c.archived; });
    s.txs = s.txs.filter(function (t) { return t && t.id && typeof t.date === 'string'; }).map(function (t) {
      t.amount = Math.abs(Number(t.amount) || 0);
      if (['expense', 'income', 'transfer', 'save', 'unsave'].indexOf(t.type) < 0) t.type = 'expense';
      return t;
    });
    return s;
  }

  function load() {
    var raw = null;
    try { raw = localStorage.getItem(KEY); } catch (e) { raw = null; }
    if (!raw) { state = defaultState(); save(); return state; }
    var parsed = null;
    try { parsed = JSON.parse(raw); } catch (e) { parsed = null; }
    var ok = sanitize(parsed);
    if (!ok) {
      // بيانات تالفة: نحتفظ بنسخة منها بدل ما نمسحها
      try { localStorage.setItem(KEY + '.broken.' + Date.now(), raw); } catch (e) {}
      state = defaultState();
      save();
      return state;
    }
    state = ok;
    return state;
  }

  function save() {
    try {
      localStorage.setItem(KEY, JSON.stringify(state));
    } catch (e) {
      if (window.console) console.warn('تعذر الحفظ', e);
      return false;
    }
    return true;
  }

  function get() {
    if (!state) load();
    return state;
  }

  function commit() {
    save();
    listeners.forEach(function (fn) { try { fn(state); } catch (e) {} });
  }

  function subscribe(fn) { listeners.push(fn); }

  /* ---------- selectors ---------- */

  function cats(includeArchived) {
    return get().cats.filter(function (c) { return includeArchived || !c.archived; });
  }

  function wallets(includeArchived) {
    return get().wallets.filter(function (w) { return includeArchived || !w.archived; });
  }

  function catById(id) {
    var list = get().cats;
    for (var i = 0; i < list.length; i++) if (list[i].id === id) return list[i];
    return null;
  }

  function walletById(id) {
    var list = get().wallets;
    for (var i = 0; i < list.length; i++) if (list[i].id === id) return list[i];
    return null;
  }

  function goalById(id) {
    var list = get().goals;
    for (var i = 0; i < list.length; i++) if (list[i].id === id) return list[i];
    return null;
  }

  function txsInMonth(mk) {
    return get().txs.filter(function (t) { return monthOf(t.date) === mk; });
  }

  function txsOnDate(dateStr) {
    return get().txs.filter(function (t) { return t.date === dateStr; });
  }

  function spentByCat(mk) {
    var map = {};
    txsInMonth(mk).forEach(function (t) {
      if (t.type !== 'expense' || !t.catId) return;
      map[t.catId] = (map[t.catId] || 0) + t.amount;
    });
    return map;
  }

  function monthTotals(mk) {
    var out = { expense: 0, income: 0, save: 0, unsave: 0, transfer: 0, count: 0 };
    txsInMonth(mk).forEach(function (t) {
      out[t.type] = (out[t.type] || 0) + t.amount;
      if (t.type !== 'transfer') out.count++;
    });
    return out;
  }

  function walletBalance(id) {
    var w = walletById(id);
    var bal = w ? (Number(w.opening) || 0) : 0;
    get().txs.forEach(function (t) {
      if (t.type === 'expense' || t.type === 'save') {
        if (t.walletId === id) bal -= t.amount;
      } else if (t.type === 'income' || t.type === 'unsave') {
        if (t.walletId === id) bal += t.amount;
      } else if (t.type === 'transfer') {
        if (t.walletId === id) bal -= t.amount;
        if (t.toWalletId === id) bal += t.amount;
      }
    });
    return bal;
  }

  function totalBalance() {
    return wallets().reduce(function (s, w) { return s + walletBalance(w.id); }, 0);
  }

  function goalSaved(id) {
    var sum = 0;
    get().txs.forEach(function (t) {
      if (t.goalId !== id) return;
      if (t.type === 'save') sum += t.amount;
      else if (t.type === 'unsave') sum -= t.amount;
    });
    return sum;
  }

  function budgetTotals(mk) {
    var spent = spentByCat(mk);
    var budget = 0, used = 0;
    cats().forEach(function (c) {
      budget += Number(c.budget) || 0;
      used += spent[c.id] || 0;
    });
    return { budget: budget, used: used };
  }

  function lastMonths(n, endMk) {
    var out = [];
    var base = endMk || currentMonth();
    for (var i = n - 1; i >= 0; i--) out.push(addMonths(base, -i));
    return out;
  }

  /* ---------- mutations ---------- */

  function addTx(tx) {
    var s = get();
    var t = {
      id: uid('t'),
      type: tx.type || 'expense',
      amount: Math.abs(Number(tx.amount) || 0),
      catId: tx.catId || '',
      walletId: tx.walletId || '',
      toWalletId: tx.toWalletId || '',
      goalId: tx.goalId || '',
      note: (tx.note || '').slice(0, 140),
      date: tx.date || todayStr(),
      createdAt: new Date().toISOString(),
      recurringId: tx.recurringId || '',
      auto: !!tx.auto
    };
    if (t.amount <= 0) return null;
    s.txs.push(t);
    s.settings.lastCat = t.catId || s.settings.lastCat;
    s.settings.lastWallet = t.walletId || s.settings.lastWallet;
    commit();
    return t;
  }

  function updateTx(id, patch) {
    var s = get();
    for (var i = 0; i < s.txs.length; i++) {
      if (s.txs[i].id !== id) continue;
      var t = s.txs[i];
      if (patch.amount !== undefined) t.amount = Math.abs(Number(patch.amount) || 0);
      ['type', 'catId', 'walletId', 'toWalletId', 'goalId', 'note', 'date'].forEach(function (k) {
        if (patch[k] !== undefined) t[k] = patch[k];
      });
      commit();
      return t;
    }
    return null;
  }

  function deleteTx(id) {
    var s = get();
    var before = s.txs.length;
    s.txs = s.txs.filter(function (t) { return t.id !== id; });
    if (s.txs.length !== before) commit();
  }

  function upsertWallet(w) {
    var s = get();
    if (w.id) {
      for (var i = 0; i < s.wallets.length; i++) {
        if (s.wallets[i].id === w.id) {
          s.wallets[i] = Object.assign({}, s.wallets[i], w);
          commit();
          return s.wallets[i];
        }
      }
    }
    var item = {
      id: w.id || uid('w'),
      name: w.name || 'محفظة',
      icon: w.icon || '💳',
      color: w.color || '#2dd4a7',
      opening: Number(w.opening) || 0,
      archived: !!w.archived
    };
    s.wallets.push(item);
    commit();
    return item;
  }

  function deleteWallet(id) {
    var s = get();
    var used = s.txs.some(function (t) { return t.walletId === id || t.toWalletId === id; });
    if (used) { upsertWallet({ id: id, archived: true }); return false; }
    s.wallets = s.wallets.filter(function (w) { return w.id !== id; });
    commit();
    return true;
  }

  function upsertCat(c) {
    var s = get();
    if (c.id) {
      for (var i = 0; i < s.cats.length; i++) {
        if (s.cats[i].id === c.id) {
          s.cats[i] = Object.assign({}, s.cats[i], c);
          if (c.budget !== undefined) s.cats[i].budget = Number(c.budget) || 0;
          commit();
          return s.cats[i];
        }
      }
    }
    var item = {
      id: c.id || uid('c'),
      name: c.name || 'تصنيف',
      icon: c.icon || '🏷️',
      color: c.color || '#94a3b8',
      budget: Number(c.budget) || 0,
      archived: !!c.archived
    };
    s.cats.push(item);
    commit();
    return item;
  }

  function deleteCat(id) {
    var s = get();
    var used = s.txs.some(function (t) { return t.catId === id; });
    if (used) { upsertCat({ id: id, archived: true }); return false; }
    s.cats = s.cats.filter(function (c) { return c.id !== id; });
    commit();
    return true;
  }

  function upsertRecurring(r) {
    var s = get();
    if (r.id) {
      for (var i = 0; i < s.recurring.length; i++) {
        if (s.recurring[i].id === r.id) {
          s.recurring[i] = Object.assign({}, s.recurring[i], r);
          commit();
          return s.recurring[i];
        }
      }
    }
    var item = {
      id: r.id || uid('r'),
      name: r.name || 'مصروف ثابت',
      amount: Math.abs(Number(r.amount) || 0),
      catId: r.catId || '',
      walletId: r.walletId || '',
      day: Math.min(28, Math.max(1, parseInt(r.day, 10) || 1)),
      active: r.active !== false,
      lastMonth: ''
    };
    s.recurring.push(item);
    commit();
    return item;
  }

  function deleteRecurring(id) {
    var s = get();
    s.recurring = s.recurring.filter(function (r) { return r.id !== id; });
    commit();
  }

  function upsertGoal(g) {
    var s = get();
    if (g.id) {
      for (var i = 0; i < s.goals.length; i++) {
        if (s.goals[i].id === g.id) {
          s.goals[i] = Object.assign({}, s.goals[i], g);
          if (g.target !== undefined) s.goals[i].target = Math.abs(Number(g.target) || 0);
          commit();
          return s.goals[i];
        }
      }
    }
    var item = {
      id: g.id || uid('g'),
      name: g.name || 'هدف توفير',
      target: Math.abs(Number(g.target) || 0),
      icon: g.icon || '🎯',
      color: g.color || '#34d399',
      deadline: g.deadline || '',
      archived: false
    };
    s.goals.push(item);
    commit();
    return item;
  }

  function deleteGoal(id) {
    var s = get();
    s.goals = s.goals.filter(function (g) { return g.id !== id; });
    commit();
  }

  /* المصاريف الثابتة: تتسجل لوحدها مرة واحدة كل شهر */
  function runRecurring() {
    var s = get();
    var now = new Date();
    var mk = currentMonth();
    var day = now.getDate();
    var created = 0;
    s.recurring.forEach(function (r) {
      if (!r.active) return;
      if (r.lastMonth === mk) return;
      if (day < (r.day || 1)) return;
      if (!(r.amount > 0)) return;
      var d = new Date(now.getFullYear(), now.getMonth(), Math.min(r.day || 1, 28));
      s.txs.push({
        id: uid('t'),
        type: 'expense',
        amount: Math.abs(Number(r.amount) || 0),
        catId: r.catId || '',
        walletId: r.walletId || (wallets()[0] || {}).id || '',
        toWalletId: '',
        goalId: '',
        note: r.name,
        date: todayStr(d),
        createdAt: new Date().toISOString(),
        recurringId: r.id,
        auto: true
      });
      r.lastMonth = mk;
      created++;
    });
    if (created) commit();
    return created;
  }

  /* ---------- backup ---------- */

  function exportJson() {
    return JSON.stringify({ app: 'masareef', v: SCHEMA, exportedAt: new Date().toISOString(), data: get() }, null, 2);
  }

  function importJson(text, mode) {
    var parsed;
    try { parsed = JSON.parse(text); } catch (e) { return { ok: false, error: 'الملف مش JSON صالح.' }; }
    var data = parsed && parsed.data ? parsed.data : parsed;
    var clean = sanitize(data);
    if (!clean) return { ok: false, error: 'الملف مش نسخة احتياطية من مصاريفي.' };
    if (mode === 'replace') {
      state = clean;
      commit();
      return { ok: true, mode: 'replace', txs: state.txs.length };
    }
    // merge: نضيف اللي مش موجود بالـ id
    var s = get();
    var have = {};
    s.txs.forEach(function (t) { have[t.id] = 1; });
    var added = 0;
    clean.txs.forEach(function (t) { if (!have[t.id]) { s.txs.push(t); added++; } });
    var haveC = {}; s.cats.forEach(function (c) { haveC[c.id] = 1; });
    clean.cats.forEach(function (c) { if (!haveC[c.id]) s.cats.push(c); });
    var haveW = {}; s.wallets.forEach(function (w) { haveW[w.id] = 1; });
    clean.wallets.forEach(function (w) { if (!haveW[w.id]) s.wallets.push(w); });
    var haveG = {}; s.goals.forEach(function (g) { haveG[g.id] = 1; });
    clean.goals.forEach(function (g) { if (!haveG[g.id]) s.goals.push(g); });
    var haveR = {}; s.recurring.forEach(function (r) { haveR[r.id] = 1; });
    clean.recurring.forEach(function (r) { if (!haveR[r.id]) s.recurring.push(r); });
    commit();
    return { ok: true, mode: 'merge', txs: added };
  }

  function wipe() {
    state = defaultState();
    commit();
  }

  function setSetting(k, v) {
    var s = get();
    s.settings[k] = v;
    commit();
  }

  window.Store = {
    SCHEMA: SCHEMA,
    uid: uid,
    todayStr: todayStr,
    monthOf: monthOf,
    currentMonth: currentMonth,
    monthLabel: monthLabel,
    addMonths: addMonths,
    get: get,
    commit: commit,
    subscribe: subscribe,
    cats: cats,
    wallets: wallets,
    catById: catById,
    walletById: walletById,
    goalById: goalById,
    txsInMonth: txsInMonth,
    txsOnDate: txsOnDate,
    spentByCat: spentByCat,
    monthTotals: monthTotals,
    walletBalance: walletBalance,
    totalBalance: totalBalance,
    goalSaved: goalSaved,
    budgetTotals: budgetTotals,
    lastMonths: lastMonths,
    addTx: addTx,
    updateTx: updateTx,
    deleteTx: deleteTx,
    upsertWallet: upsertWallet,
    deleteWallet: deleteWallet,
    upsertCat: upsertCat,
    deleteCat: deleteCat,
    upsertRecurring: upsertRecurring,
    deleteRecurring: deleteRecurring,
    upsertGoal: upsertGoal,
    deleteGoal: deleteGoal,
    runRecurring: runRecurring,
    exportJson: exportJson,
    importJson: importJson,
    wipe: wipe,
    setSetting: setSetting
  };
})();
