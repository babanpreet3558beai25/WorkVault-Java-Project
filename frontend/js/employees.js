/* WorkVault - employee directory */
(async function () {
  var me = await initShell();
  var all = [];
  var rows = document.getElementById('rows');

  function render(filter) {
    var key = (filter || '').toLowerCase();
    var list = all.filter(function (e) {
      return (e.name + ' ' + e.email + ' ' + e.department + ' ' + e.role).toLowerCase().indexOf(key) !== -1;
    });
    rows.innerHTML = list.length ? list.map(function (e) {
      return '<tr><td><div class="person"><div class="avatar">' + esc(initials(e.name)) + '</div><div><b>' + esc(e.name) +
        (e.id === me.id ? ' <span class="badge private">You</span>' : '') + '</b><small>' + esc(e.email) + '</small></div></div></td>' +
        '<td>' + e.id + '</td><td>' + esc(e.department) + '</td>' +
        '<td><span class="badge ' + (e.role === 'ADMIN' ? 'admin' : '') + '">' + esc(e.role) + '</span></td></tr>';
    }).join('') : '<tr><td colspan="4" style="text-align:center;color:var(--muted);padding:40px">No employees match your search.</td></tr>';
  }

  try {
    all = (await api('/api/employees')).employees;
    render('');
  } catch (e) { toast(e.message, 'error'); }
  document.getElementById('search').addEventListener('input', function (ev) { render(ev.target.value); });
})();
