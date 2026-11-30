/* WorkVault - shared helpers: API calls, icons, toasts, sidebar. No business logic lives here;
   every rule is enforced by the Java backend. */
(function () {
  var ICONS = {
    lock: '<rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>',
    home: '<path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>',
    notes: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/>',
    folder: '<path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>',
    users: '<path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>',
    key: '<path d="M21 2l-2 2m-7.61 7.61a5.5 5.5 0 1 1-7.778 7.778 5.5 5.5 0 0 1 7.777-7.777zm0 0L15.5 7.5m0 0l3 3L22 7l-3-3m-3.5 3.5L19 4"/>',
    logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/>',
    search: '<circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>',
    plus: '<line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>',
    trash: '<polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/>',
    edit: '<path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z"/>',
    share: '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/>',
    download: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>',
    book: '<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>',
    x: '<line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>',
    menu: '<line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="18" x2="21" y2="18"/>',
    info: '<circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/>'
  };

  window.icon = function (name, size) {
    size = size || 18;
    return '<svg width="' + size + '" height="' + size + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" ' +
      'stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + (ICONS[name] || '') + '</svg>';
  };

  window.esc = function (s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  };

  window.initials = function (name) {
    var parts = String(name || '?').trim().split(/\s+/);
    return ((parts[0] || '?')[0] + (parts.length > 1 ? parts[parts.length - 1][0] : '')).toUpperCase();
  };

  /* api('/api/notes')            -> GET
     api('/api/notes', {a: 1})    -> POST (form encoded) */
  window.api = async function (path, data) {
    var options = { credentials: 'same-origin' };
    if (data !== undefined) {
      options.method = 'POST';
      options.headers = { 'Content-Type': 'application/x-www-form-urlencoded' };
      options.body = new URLSearchParams(data).toString();
    }
    var res;
    try {
      res = await fetch(path, options);
    } catch (e) {
      throw new Error('Cannot reach the WorkVault server. Is it still running?');
    }
    var json = {};
    try { json = await res.json(); } catch (e) { /* empty body */ }
    if (res.status === 401 && !window.WV_PUBLIC) {
      location.href = 'index.html';
      return new Promise(function () { /* page is navigating to the login screen */ });
    }
    if (!res.ok) {
      var err = new Error(json.error || 'Something went wrong.');
      err.data = json;
      err.status = res.status;
      throw err;
    }
    return json;
  };

  window.toast = function (message, type) {
    var box = document.getElementById('toasts');
    if (!box) {
      box = document.createElement('div');
      box.id = 'toasts';
      document.body.appendChild(box);
    }
    var t = document.createElement('div');
    t.className = 'toast ' + (type || 'ok');
    t.textContent = message;
    box.appendChild(t);
    setTimeout(function () { t.classList.add('out'); }, 3200);
    setTimeout(function () { t.remove(); }, 3700);
  };

  window.showAlert = function (el, message, kind) {
    el.className = 'alert show ' + (kind || 'error');
    el.textContent = message;
  };
  window.hideAlert = function (el) { el.className = 'alert'; };

  /* Category helpers: the backend marks company knowledge with a "COMPANY-" prefix. */
  window.catLabel = function (category) {
    return String(category || '').replace(/^COMPANY-/, '');
  };

  /* Builds the sidebar + mobile top bar and returns the logged-in employee. */
  window.initShell = async function () {
    var me = await api('/api/me');
    var active = document.body.dataset.page;
    var items = [
      ['dashboard', 'dashboard.html', 'home', 'Dashboard'],
      ['notes', 'notes.html', 'notes', 'Notes'],
      ['files', 'files.html', 'folder', 'File records'],
      ['employees', 'employees.html', 'users', 'Directory'],
      ['account', 'account.html', 'key', 'Account']
    ];
    var logo = '<span class="brand-logo">' + icon('lock', 22) + '</span>';
    var nav = items.map(function (i) {
      return '<a href="' + i[1] + '" class="' + (i[0] === active ? 'active' : '') + '">' + icon(i[2]) + i[3] + '</a>';
    }).join('');

    document.getElementById('sidebar').innerHTML =
      '<div class="brand-mark">' + logo + 'WorkVault</div>' +
      '<nav class="nav">' + nav + '</nav>' +
      '<div class="user-box"><div class="avatar">' + esc(initials(me.name)) + '</div>' +
      '<div class="who"><b>' + esc(me.name) + '</b><span>' + esc(me.role) + ' &middot; ID ' + me.id + '</span></div>' +
      '<button id="logoutBtn" title="Log out" aria-label="Log out">' + icon('logout') + '</button></div>';

    var top = document.getElementById('topbar');
    if (top) {
      top.innerHTML = '<button class="icon-btn" id="menuBtn" aria-label="Open menu">' + icon('menu', 22) + '</button>' +
        '<span>WorkVault</span>';
      document.getElementById('menuBtn').addEventListener('click', function () { document.body.classList.add('nav-open'); });
    }
    var scrim = document.getElementById('scrim');
    if (scrim) scrim.addEventListener('click', function () { document.body.classList.remove('nav-open'); });

    document.getElementById('logoutBtn').addEventListener('click', async function () {
      try { await api('/api/logout', {}); } catch (e) { /* ignore */ }
      location.href = 'index.html';
    });

    document.body.classList.add('ready');
    return me;
  };
})();
