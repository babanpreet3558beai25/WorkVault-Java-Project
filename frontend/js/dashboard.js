/* WorkVault - dashboard */
(async function () {
  var me = await initShell();
  var hour = new Date().getHours();
  var greeting = hour < 12 ? 'Good morning' : hour < 18 ? 'Good afternoon' : 'Good evening';

  var results = await Promise.all([api('/api/notes'), api('/api/files'), api('/api/employees')]);
  var notes = results[0].notes, files = results[1].files, employees = results[2].employees;

  var mine = notes.filter(function (n) { return n.owned; }).length;
  var shared = notes.filter(function (n) { return n.sharedWithMe && !n.owned; }).length;
  var company = notes.filter(function (n) { return n.company; }).length;

  var recent = notes.slice().sort(function (a, b) { return b.id - a.id; }).slice(0, 5);
  var recentHtml = recent.length ? recent.map(function (n) {
    return '<div class="list-item"><div><b>' + esc(n.title) + '</b><small>' + esc(catLabel(n.category) || 'Uncategorised') +
      ' &middot; by ' + esc(n.ownerName) + '</small></div>' +
      (n.company ? '<span class="badge company">Company</span>' : n.owned ? '<span class="badge private">Mine</span>' : '<span class="badge shared">Shared</span>') +
      '</div>';
  }).join('') : '<div class="empty" style="padding:30px 10px"><p>No notes yet. Create your first note to get started.</p></div>';

  document.getElementById('page').innerHTML =
    '<div class="hero"><h1>' + greeting + ', ' + esc(me.name.split(' ')[0]) + '</h1>' +
    '<p>' + esc(me.department) + ' &middot; ' + esc(me.role) + '. Here is what is in your vault today.</p></div>' +
    '<div class="stats">' +
      stat('notes', 'My notes', mine, '') +
      stat('share', 'Shared with me', shared, 'teal') +
      stat('book', 'Company knowledge', company, 'amber') +
      stat('folder', 'File records', files.length, '') +
      stat('users', 'Employees', employees.length, 'teal') +
    '</div>' +
    '<div class="two-col">' +
      '<div class="card card-pad"><h2>Recent notes</h2>' + recentHtml + '</div>' +
      '<div class="card card-pad"><h2>Quick actions</h2><div class="quick">' +
        '<a class="btn" href="notes.html?new=1">' + icon('plus') + 'New note</a>' +
        '<a class="btn teal" href="notes.html?new=company">' + icon('book') + 'Add company knowledge</a>' +
        '<a class="btn ghost" href="files.html?new=1">' + icon('folder') + 'Add file record</a>' +
        '<a class="btn ghost" href="/api/export">' + icon('download') + 'Export notes to CSV</a>' +
      '</div></div>' +
    '</div>';

  function stat(ico, label, num, tone) {
    return '<div class="card stat"><div class="ico ' + tone + '">' + icon(ico, 22) + '</div><div><div class="num">' +
      num + '</div><div class="lbl">' + label + '</div></div></div>';
  }
})();
