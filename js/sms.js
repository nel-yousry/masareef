/* مصاريفي — قراءة رسائل البنك
   بيشتغل جوه تطبيق الأندرويد بس (الويب مش بيقدر يقرا رسايل).
   كل حاجة على التليفون: مفيش أي طلب شبكة، ومفيش رسالة بتطلع من الجهاز. */
(function () {
  'use strict';

  var DEFAULT_SENDERS = [
    'CIB', 'CIBANK', 'BANQUE MISR', 'BANK MISR', 'BMISR', 'BANKMISR',
    'NBE', 'BANK AHLI', 'BANKAHLI', 'AHLI', 'AAIB', 'QNB', 'QNBA',
    'HSBC', 'ALEXBANK', 'ADIB', 'FAB', 'MASHREQ', 'EGBANK', 'SAIB',
    'MIDBANK', 'ALBARAKA', 'KUVEYT', 'ATTIJARI', 'NBK', 'BDC',
    'VALU', 'INSTAPAY', 'FAWRY', 'EASY CASH', 'VODAFONE CASH', 'MEEZA',
    'BANK', 'BANQUE', 'بنك', 'مصرف', 'فاليو', 'انستاباي'
  ];

  var CREDIT_WORDS = ['ايداع', 'إيداع', 'اضافه', 'إضافة', 'راتب', 'دخل', 'دائن', 'استرداد',
    'حوالة واردة', 'ورد لنا', 'credit', 'deposit', 'salary', 'received', 'refund', 'credited', 'addition'];
  var DEBIT_WORDS = ['خصم', 'سحب', 'مدين', 'شراء', 'مشتريات', 'دفع', 'مسحوب', 'سداد', 'تحويل من',
    'debit', 'purchase', 'withdraw', 'pos', 'payment', 'spent', 'charge', 'paid'];

  var CUR = '(?:EGP|L\\.?E|ج\\.?م|جنيه|جنية|ج\\.)';
  var NUM = '([0-9][0-9,]*(?:\\.[0-9]{1,2})?)';

  function has(list, text) {
    for (var i = 0; i < list.length; i++) if (text.indexOf(list[i]) >= 0) return true;
    return false;
  }

  function toNum(s) { return parseFloat(String(s).replace(/,/g, '')); }

  function normalize(s) { return String(s || '').toUpperCase().replace(/\s+/g, ' ').trim(); }

  /* كل الأرقام اللي في الرسالة — بنستخدمها لو المحلّل ما لقاش المبلغ */
  function numbersIn(body) {
    var out = [];
    var re = /([0-9][0-9,]*(?:\.[0-9]{1,2})?)/g, m;
    while ((m = re.exec(String(body))) !== null) {
      var v = toNum(m[1]);
      if (!(v > 0)) continue;
      out.push({ raw: m[1], value: v, at: m.index });
    }
    return out;
  }

  function cleanName(s) {
    return String(s).replace(/[\s\.،,;:\-]+$/, '').trim();
  }

  function merchantOf(body) {
    var b = String(body);
    var m;
    m = b.match(/["«]([^"»]{3,40})["»]/);
    if (m) return cleanName(m[1]);
    m = b.match(/(?:لدى|عند|من متجر|في متجر|اسم التاجر|التاجر)\s*:?\s*([^\n,،\.\d]{3,40})/);
    if (m) return m[1].trim();
    m = b.match(/(?:merchant|at|to)\s*:?\s*([A-Za-z][A-Za-z0-9 &'\-\.]{2,40})/i);
    if (m) return cleanName(m[1]);
    m = b.match(/(?:في|من|لدى|عند)\s+([A-Za-z][A-Za-z0-9 &'\-\.]{2,40})/);
    if (m) return cleanName(m[1]);
    return '';
  }

  function cardTail(body) {
    var m = String(body).match(/(?:بطاقة|كارت|card)[^\d]{0,24}(\d{4})/i);
    return m ? m[1] : '';
  }

  function directionOf(body) {
    var low = String(body).toLowerCase();
    if (has(CREDIT_WORDS, low)) return 'income';
    if (has(DEBIT_WORDS, low)) return 'expense';
    return '';
  }

  function amountByRule(body, rule) {
    var nums = numbersIn(body);
    if (!nums.length) return 0;
    if (rule && rule.pick === 'last') return nums[nums.length - 1].value;
    if (rule && rule.pick === 'first') return nums[0].value;
    if (rule && typeof rule.index === 'number' && nums[rule.index]) return nums[rule.index].value;
    return 0;
  }

  var BALANCE_WORDS = ['رصيد', 'المتاح', 'balance', 'الرصيد'];
  var NUMRE = '([0-9][0-9,]*(?:\\.[0-9]{1,2})?)';
  var CURRE = '(?:EGP|L\\.?E|ج\\.?م|جنيه|جنية|ج\\.)';

  /* كل المبالغ المرشّحة في الرسالة، مع وزن لكل شكل */
  function amountCandidates(body) {
    var out = [], m;
    function scan(re, weight, kind) {
      re.lastIndex = 0;
      while ((m = re.exec(body)) !== null) {
        var v = toNum(m[1]);
        if (v > 0) out.push({ value: v, at: m.index, weight: weight, kind: kind });
      }
    }
    scan(new RegExp(CURRE + '\\s*' + NUMRE, 'gi'), 3, 'cur-before');
    scan(new RegExp(NUMRE + '\\s*' + CURRE, 'gi'), 2, 'cur-after');
    scan(new RegExp('(?:مبلغ|بمبلغ|قيمة|amount|amt)\\s*:?\\s*' + NUMRE, 'gi'), 4, 'label');

    out.forEach(function (c) {
      var ctx = body.slice(Math.max(0, c.at - 26), c.at).toLowerCase();
      for (var i = 0; i < BALANCE_WORDS.length; i++) {
        if (ctx.indexOf(BALANCE_WORDS[i].toLowerCase()) >= 0) { c.weight -= 6; c.balance = true; break; }
      }
    });
    return out;
  }

  function bestAmount(body) {
    var list = amountCandidates(body);
    if (!list.length) return null;
    var best = list[0];
    for (var i = 1; i < list.length; i++) {
      if (list[i].weight > best.weight) best = list[i];
      else if (list[i].weight === best.weight && list[i].at < best.at) best = list[i];
    }
    return best;
  }

  /* المحلّل: قاعدة عامة لكل رسالة بنك، وبتتقدر تتظبط لكل مرسل */
  function parse(body, sender, rules) {
    body = String(body || '');
    var low = body.toLowerCase();
    var rule = (rules || {})[normalize(sender)] || null;
    var amount = 0, how = '';

    var best = bestAmount(body);
    if (best) { amount = best.value; how = best.kind; }
    if (!amount) { amount = amountByRule(body, rule); if (amount) how = 'rule'; }

    var type = directionOf(body);
    if (!type && rule && rule.type) type = rule.type;

    var conf = 'none';
    if (amount && type) conf = 'ok';
    else if (amount) conf = 'amountOnly';

    return {
      amount: amount,
      type: type || '',
      conf: conf,
      how: how,
      merchant: merchantOf(body),
      card: cardTail(body),
      credit: has(CREDIT_WORDS, low),
      debit: has(DEBIT_WORDS, low)
    };
  }

  /* ---------- حالة الرسائل ---------- */
  function smsState() {
    var s = window.Store.get();
    if (!s.sms || typeof s.sms !== 'object') s.sms = {};
    if (!Array.isArray(s.sms.senders) || !s.sms.senders.length) s.sms.senders = DEFAULT_SENDERS.slice();
    if (!s.sms.rules || typeof s.sms.rules !== 'object') s.sms.rules = {};
    if (!s.sms.seen || typeof s.sms.seen !== 'object') s.sms.seen = {};
    return s.sms;
  }

  function bridge() { return (typeof window.MasareefSms !== 'undefined') ? window.MasareefSms : null; }
  function available() { return !!bridge(); }

  /* نسخة الجسر: 2 = القائمة محفوظة جوه التطبيق، والقراءة بتحصل من غير ما الصفحة تبعت حاجة */
  function apiVersion() {
    var b = bridge();
    if (!b) return 0;
    try { return Number(b.apiVersion ? b.apiVersion() : 1) || 1; } catch (e) { return 1; }
  }

  /* قائمة المرسلين: جوه التطبيق بتبقى هي المصدر، وفي المتصفح بتبقى في بيانات التطبيق */
  function senders() {
    var b = bridge();
    if (b && apiVersion() >= 2) {
      try {
        var j = JSON.parse(b.getSenders() || '[]');
        if (Array.isArray(j) && j.length) return j;
      } catch (e) {}
    }
    return smsState().senders;
  }

  function saveSenders(list) {
    var clean = [];
    list.forEach(function (x) {
      var v = normalize(x).replace(/%/g, '').replace(/_/g, '');
      if (v.length >= 2 && clean.indexOf(v) < 0) clean.push(v);
    });
    clean = clean.slice(0, 40);
    var b = bridge();
    if (b && apiVersion() >= 2 && b.setSenders) {
      try { b.setSenders(JSON.stringify(clean)); } catch (e) {}
    }
    var st = smsState();
    st.senders = clean;
    window.Store.commit();
  }
  function permitted() {
    var b = bridge();
    if (!b) return false;
    try { return b.hasSmsPermission() === true; } catch (e) { return false; }
  }

  var cache = { msgs: null, at: 0, err: '' };

  function fetchNow() {
    var b = bridge();
    if (!b) return;
    try {
      var raw = (apiVersion() >= 2) ? b.fetchMessages(0) : b.fetchMessages(JSON.stringify(smsState().senders), 0);
      var arr = JSON.parse(raw || '[]');
      cache.msgs = arr;
      cache.at = Date.now();
      cache.err = '';
    } catch (e) {
      cache.err = 'مقدرتش أقرا الرسائل';
    }
  }

  function senderKey(s) { return normalize(s); }

  /* ---------- الواجهة ---------- */
  function U() { return window.UIKit; }

  function pending() {
    var st = smsState();
    return (cache.msgs || []).filter(function (m) { return !st.seen[m.id]; });
  }

  function fmtTime(ms) {
    var d = new Date(ms);
    var p = function (n) { return n < 10 ? '0' + n : '' + n; };
    return p(d.getDate()) + '/' + p(d.getMonth() + 1) + ' · ' + p(d.getHours()) + ':' + p(d.getMinutes());
  }

  function card(children) {
    var u = U();
    return u.h('div', { class: 'card pad', style: { marginBottom: '12px' } }, children);
  }

  function intro() {
    var u = U();
    return card([
      u.h('div', { style: { display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '8px' } }, [
        u.h('span', { text: '🏦', style: { fontSize: '22px' } }),
        u.h('b', { text: 'تسجيل المصاريف من رسايل البنك' })
      ]),
      u.h('p', { class: 'li-sub', style: { lineHeight: '1.75' }, text: 'التطبيق بيقرا الرسائل اللي جاية من البنوك والمحافظ بس، وبيحوّلها لمصروف جاهز تراجعه قبل ما يتسجل. مفيش رسالة بتطلع من تليفونك.' })
    ]);
  }

  function noBridgeCard() {
    var u = U();
    return card([
      u.h('b', { text: 'القراءة دي في تطبيق الأندرويد' }),
      u.h('p', { class: 'li-sub', style: { lineHeight: '1.75', marginTop: '6px' }, text: 'المتصفح مش بيقدر يقرا الرسائل. نزّل تطبيق مصاريفي للأندرويد من نفس حساب جيت هب، وسجّل دخول بنفس النسخة الاحتياطية، وهتلاقي الشاشة دي شغالة جواه.' }),
      u.h('a', {
        class: 'btn block', href: 'https://github.com/nel-yousry/masareef/releases/latest', target: '_blank', rel: 'noreferrer',
        style: { marginTop: '12px', textDecoration: 'none', textAlign: 'center' }, text: 'افتح صفحة التنزيل'
      })
    ]);
  }

  function permissionCard() {
    var u = U();
    return card([
      u.h('b', { text: 'محتاج إذنك قبل ما يقرا أي رسالة' }),
      u.h('p', { class: 'li-sub', style: { lineHeight: '1.8', marginTop: '8px' }, text: 'لما تدوس «اسمح»، أندرويد هيسألك على قراءة الرسائل. اللي بيحصل بعد كده بالظبط:' }),
      u.h('ul', { class: 'li-sub', style: { lineHeight: '1.9', margin: '8px 0 0', paddingInlineStart: '18px' } }, [
        u.h('li', { text: 'بيقرا الرسائل اللي جاية من مرسلين البنوك والمحافظ بس — قائمة المرسلين تحت، وتقدر تعدّلها.' }),
        u.h('li', { text: 'مش بيقرا رسايل أي حد تاني، ولا بيدور في الرسائل القديمة كلها.' }),
        u.h('li', { text: 'الرسالة بتفضل على تليفونك. مفيش أي حاجة بتتبعت لأي سيرفر.' }),
        u.h('li', { text: 'تقدر تسحب الإذن في أي وقت من إعدادات الأندرويد.' })
      ]),
      u.h('button', {
        class: 'btn block primary', style: { marginTop: '14px' },
        onclick: function () { askPermission(); }, text: 'اسمح بقراءة رسايل البنك'
      })
    ]);
  }

  function askPermission() {
    var b = bridge();
    if (!b) return;
    window.__smsPermResult = function (ok) {
      window.__smsPermResult = null;
      var u = U();
      if (ok) { fetchNow(); u.go('sms'); }
      else u.toast('من غير الإذن مش هقدر أقرا الرسائل');
    };
    try { b.requestSmsPermission(); } catch (e) { window.__smsPermResult = null; }
  }

  function sendersCard() {
    var u = U();
    var chips = senders().map(function (name) {
      return u.h('span', {
        class: 'chip', style: { display: 'inline-flex', alignItems: 'center', gap: '6px', margin: '0 0 6px 6px' }
      }, [
        u.h('span', { text: name }),
        u.h('button', {
          class: 'icon-btn', style: { padding: '2px', opacity: '.7' }, 'aria-label': 'امسح',
          onclick: function () {
            saveSenders(senders().filter(function (x) { return x !== name; }));
            u.go('sms');
          }
        }, u.icon('close'))
      ]);
    });
    return u.h('div', { class: 'sec' }, [
      u.secHead('المرسلين اللي بيتقرا منهم', 'زوّد', function () { addSenderSheet(); }),
      u.h('div', { class: 'card pad' }, [
        u.h('div', { style: { display: 'flex', flexWrap: 'wrap' } }, chips.length ? chips : u.h('p', { class: 'li-sub', text: 'مفيش مرسلين' })),
        u.h('p', { class: 'li-sub', style: { marginTop: '8px', lineHeight: '1.7' }, text: 'لما تعرف اسم البنك بتاعك، زوّده هنا (مثلاً CIB أو BANQUE MISR).' })
      ])
    ]);
  }

  function addSenderSheet() {
    var u = U();
    var val = '';
    u.openSheet(function (api) {
      return {
        title: 'زوّد مرسل',
        body: [
          u.h('p', { class: 'li-sub', text: 'اكتب اسم المرسل زي ما بيظهر في الرسالة بالظبط (حروف إنجليزي أو عربي).' }),
          u.h('input', {
            class: 'input', type: 'text', placeholder: 'مثلاً CIB',
            oninput: function (e) { val = e.target.value; }
          })
        ],
        foot: u.h('button', {
          class: 'btn block primary', text: 'زوّد',
          onclick: function () {
            var v = normalize(val);
            if (!v) { u.toast('اكتب الاسم'); return; }
            var cur = senders();
            if (cur.indexOf(v) < 0) cur.push(v);
            saveSenders(cur);
            api.close();
            u.go('sms');
          }
        })
      };
    });
  }

  function msgCard(msg) {
    var u = U(), st = smsState();
    var p = parse(msg.body, msg.address, st.rules);
    var isUnknown = p.conf !== 'ok';

    var head = u.h('div', { style: { display: 'flex', justifyContent: 'space-between', alignItems: 'baseline', gap: '8px' } }, [
      u.h('b', { style: { fontSize: '13px' }, text: msg.address }),
      u.h('span', { class: 'li-sub num', style: { fontSize: '11.5px' }, text: fmtTime(msg.date) })
    ]);

    var body = u.h('p', {
      class: 'li-sub',
      style: { lineHeight: '1.7', marginTop: '6px', fontSize: '12.5px', direction: 'rtl', whiteSpace: 'pre-wrap', opacity: '.85' },
      text: msg.body.length > 220 ? msg.body.slice(0, 220) + '…' : msg.body
    });

    var kids = [head, body];

    if (!isUnknown) {
      kids.push(u.h('div', { style: { display: 'flex', alignItems: 'center', gap: '8px', marginTop: '10px' } }, [
        u.h('span', {
          style: { fontSize: '17px', fontWeight: '700' },
          class: 'num',
          text: (p.type === 'income' ? '+' : '−') + u.fmt(p.amount) + ' ج.م'
        }),
        u.h('span', { class: 'li-sub', style: { fontSize: '11.5px' }, text: p.type === 'income' ? 'دخل' : 'مصروف' })
      ]));
      if (p.merchant) kids.push(u.h('div', { class: 'li-sub', style: { fontSize: '12px', marginTop: '2px' }, text: p.merchant + (p.card ? ' · بطاقة ••' + p.card : '') }));
      kids.push(u.h('div', { class: 'row2', style: { marginTop: '12px', gap: '8px', display: 'flex' } }, [
        u.h('button', {
          class: 'btn primary', style: { flex: '1' }, text: 'سجّلها',
          onclick: function () { confirmMsg(msg, p); }
        }),
        u.h('button', {
          class: 'btn ghost', style: { flex: '0 0 auto' }, text: 'تجاهل',
          onclick: function () {
            var s2 = smsState(); s2.seen[msg.id] = { status: 'ignored', at: Date.now() };
            window.Store.commit(); u.go('sms');
          }
        })
      ]));
    } else {
      kids.push(u.h('p', { class: 'li-sub', style: { marginTop: '10px', color: 'var(--warn, #fbbf24)', fontSize: '12.5px' }, text: 'مش عارف أطلّع منها مبلغ ونوع بشكل أكيد.' }));
      kids.push(u.h('div', { class: 'row2', style: { marginTop: '10px', gap: '8px', display: 'flex' } }, [
        u.h('button', { class: 'btn', style: { flex: '1' }, text: 'علّمني أقراها', onclick: function () { learnSheet(msg, p); } }),
        u.h('button', {
          class: 'btn ghost', style: { flex: '0 0 auto' }, text: 'تجاهل',
          onclick: function () {
            var s2 = smsState(); s2.seen[msg.id] = { status: 'ignored', at: Date.now() };
            window.Store.commit(); u.go('sms');
          }
        })
      ]));
    }

    return u.h('div', { class: 'card pad', style: { marginBottom: '12px' } }, kids);
  }

  function confirmMsg(msg, p) {
    var u = U();
    u.entrySheet({
      type: p.type === 'income' ? 'income' : 'expense',
      prefill: {
        amount: p.amount,
        note: (p.merchant || msg.address) + (p.card ? ' ••' + p.card : ''),
        date: window.Store.todayStr(new Date(msg.date))
      },
      onSaved: function (tx) {
        var st = smsState();
        st.seen[msg.id] = { status: 'added', txId: tx ? tx.id : '', at: Date.now() };
        window.Store.commit();
        u.toast('اتسجلت ✓');
        u.go('sms');
      }
    });
  }

  function learnSheet(msg, p) {
    var u = U();
    var nums = numbersIn(msg.body);
    var picked = p.amount || (nums[0] ? nums[0].value : 0);
    var type = p.type || 'expense';
    var catId = window.Store.get().settings.lastCat || '';

    u.openSheet(function (api) {
      var numChips = nums.slice(0, 6).map(function (n) {
        return u.h('button', {
          class: 'chip' + (n.value === picked ? ' on' : ''), style: { margin: '0 0 6px 6px' },
          text: u.fmt(n.value),
          onclick: function () { picked = n.value; api.rerender(); }
        });
      });

      return {
        title: 'علّمني أقرا الرسالة دي',
        body: [
          u.h('p', { class: 'li-sub', style: { lineHeight: '1.7' }, text: 'دوس على الرقم اللي هو المبلغ، واختار نوعه. هحفظ القاعدة للمرسل ده، وبعدها بيقرا رسايله لوحده.' }),
          u.h('div', { class: 'card pad', style: { margin: '10px 0' } }, u.h('p', { class: 'li-sub', style: { fontSize: '12.5px', whiteSpace: 'pre-wrap' }, text: msg.body })),
          u.h('b', { style: { fontSize: '13px' }, text: 'المبلغ' }),
          u.h('div', { style: { display: 'flex', flexWrap: 'wrap', marginTop: '8px' } }, numChips.length ? numChips : u.h('p', { class: 'li-sub', text: 'مفيش أرقام في الرسالة' })),
          u.h('b', { style: { fontSize: '13px', marginTop: '14px', display: 'block' }, text: 'النوع' }),
          u.h('div', { class: 'seg', style: { marginTop: '8px' } }, [
            ['expense', 'مصروف'], ['income', 'دخل']
          ].map(function (t) {
            return u.h('button', {
              class: 'seg-btn' + (type === t[0] ? ' on' : ''), text: t[1],
              onclick: function () { type = t[0]; api.rerender(); }
            });
          })),
          u.h('b', { style: { fontSize: '13px', marginTop: '14px', display: 'block' }, text: 'التصنيف' }),
          u.h('div', { style: { display: 'flex', flexWrap: 'wrap', marginTop: '8px' } }, window.Store.cats().map(function (c) {
            return u.h('button', {
              class: 'chip' + (catId === c.id ? ' on' : ''), style: { margin: '0 0 6px 6px' },
              text: (c.icon || '') + ' ' + c.name,
              onclick: function () { catId = c.id; api.rerender(); }
            });
          }))
        ],
        foot: u.h('button', {
          class: 'btn block primary', text: 'احفظ وسجّل',
          onclick: function () {
            if (!(picked > 0)) { u.toast('اختار المبلغ'); return; }
            var st = smsState();
            var idx = -1;
            for (var i = 0; i < nums.length; i++) if (nums[i].value === picked) { idx = i; break; }
            st.rules[senderKey(msg.address)] = { pick: idx >= 0 ? 'index' : 'first', index: idx, type: type };
            window.Store.commit();
            var tx = window.Store.addTx({
              type: type, amount: picked, catId: catId,
              note: msg.address + (msg.merchant ? ' ' + msg.merchant : ''),
              date: window.Store.todayStr(new Date(msg.date))
            });
            st.seen[msg.id] = { status: 'added', txId: tx ? tx.id : '', at: Date.now() };
            window.Store.commit();
            api.close();
            u.toast('اتحفظت القاعدة واتسجلت ✓');
            u.go('sms');
          }
        })
      };
    });
  }

  function screen() {
    var u = U(), S = window.Store;
    var head = u.topbar({ back: function () { u.go('settings'); }, title: 'رسائل البنك' });
    var parts = [head];

    if (!available()) {
      parts.push(u.h('div', { class: 'sec' }, [intro(), noBridgeCard()]));
      return u.h('div', null, parts);
    }

    if (!permitted()) {
      parts.push(u.h('div', { class: 'sec' }, [intro(), permissionCard(), sendersCard()]));
      return u.h('div', null, parts);
    }

    if (cache.msgs === null) { fetchNow(); }

    var list = pending();
    var st = smsState();
    var addedCount = Object.keys(st.seen).filter(function (k) { return st.seen[k].status === 'added'; }).length;

    parts.push(u.h('div', { class: 'sec' }, card([
      u.h('div', { style: { display: 'flex', justifyContent: 'space-between', alignItems: 'center' } }, [
        u.h('div', null, [
          u.h('div', { class: 'hero-label', text: 'رسايل محتاجة مراجعة' }),
          u.h('div', { class: 'hero-amount num', style: { fontSize: '26px', marginTop: '2px' }, text: String(list.length) })
        ]),
        u.h('button', {
          class: 'btn ghost', text: 'حدّث',
          onclick: function () { fetchNow(); u.go('sms'); }
        })
      ]),
      u.h('p', { class: 'li-sub', style: { marginTop: '8px' }, text: 'اتسجل منها قبل كده ' + addedCount + ' رسالة.' }),
      cache.err ? u.h('p', { class: 'li-sub', style: { color: 'var(--danger, #f43f5e)' }, text: cache.err }) : null
    ])));

    parts.push(u.h('div', { class: 'sec' }, list.length
      ? list.map(msgCard)
      : u.h('div', { class: 'empty' }, [u.h('b', { text: 'مفيش رسائل جديدة' }), u.h('p', { text: 'أي رسالة جديدة من البنك هتظهر هنا لوحدها.' })])));

    parts.push(sendersCard());

    parts.push(u.h('p', {
      class: 'li-sub',
      style: { textAlign: 'center', margin: '16px 0 8px', fontSize: '12px' },
      text: 'القراءة والتحليل بيحصلوا على تليفونك بس.'
    }));

    return u.h('div', null, parts);
  }

  window.SmsParse = { parse: parse, numbersIn: numbersIn, DEFAULT_SENDERS: DEFAULT_SENDERS };
  window.SmsUI = { screen: screen, available: available, permitted: permitted, fetch: fetchNow };
})();
