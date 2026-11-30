/* WorkVault - notes page: list, search, filter, create, edit, delete, share, export */
(async function () {
  var me = await initShell();
  var CATEGORIES = ['Work', 'Meeting', 'Technical', 'Process', 'Other'];

  var state = { notes: [], filter: 'all', q: '' };
  var employees = [];

  var grid = document.getElementById('grid');
  var noteDialog = document.getElementById('noteDialog');
  var viewDialog = document.getElementById('viewDialog');
  var shareDialog = document.getElementById('shareDialog');
  var noteForm = document.getElementById('noteForm');
  var formAlert = document.getElementById('formAlert');

  /* ---------- loading & rendering ---------- */
  async function load() {
    try {
      state.notes = (await api('/api/notes?q=' + encodeURIComponent(state.q))).notes;
      render();
    } catch (e) { toast(e.message, 'error'); }
  }

  function visibleNotes() {
    return state.notes.filter(function (n) {
      if (state.filter === 'mine') return n.owned;
      if (state.filter === 'shared') return n.sharedWithMe && !n.owned;
      if (state.filter === 'company') return n.company;
      return true;
    });
  }

  function badges(n) {
    var html = '';
    if (n.company) html += '<span class="badge company">' + icon('book', 12) + 'Company</span>';
    else if (n.owned && n.sharedWith.length) html += '<span class="badge shared">' + icon('share', 12) + 'Shared</span>';
    else if (n.owned) html += '<span class="badge private">' + icon('lock', 12) + 'Private</span>';
    else html += '<span class="badge shared">' + icon('share', 12) + 'Shared with you</span>';
    var cat = catLabel(n.category);
    if (cat) html += '<span class="badge cat">' + esc(cat) + '</span>';
    return html;
  }

  function tagChips(n) {
    return String(n.tags || '').split(',').map(function (t) { return t.trim(); }).filter(Boolean)
      .map(function (t) { return '<span class="chip">#' + esc(t) + '</span>'; }).join('');
  }

  function render() {
    var list = visibleNotes();
    if (!list.length) {
      grid.className = '';
      grid.innerHTML = '<div class="card empty"><div class="big">' + icon('notes', 30) + '</div>' +
        '<h3>' + (state.q ? 'No matching notes found' : 'No notes here yet') + '</h3>' +
        '<p>' + (state.q ? 'Try a different keyword.' : 'Create a note to start building your knowledge base.') + '</p></div>';
      return;
    }
    grid.className = 'notes-grid';
    grid.innerHTML = list.map(function (n) {
      return '<article class="card note-card" data-id="' + n.id + '" tabindex="0">' +
        '<div class="meta">' + badges(n) + '</div>' +
        '<h3>' + esc(n.title) + '</h3>' +
        '<p class="preview">' + esc(n.content) + '</p>' +
        '<div class="tags">' + tagChips(n) + '</div>' +
        '<div class="foot"><span>' + (n.owned ? 'You' : esc(n.ownerName)) + '</span><span>Note #' + n.id + '</span></div></article>';
    }).join('');
  }

  grid.addEventListener('click', function (ev) {
    var card = ev.target.closest('.note-card');
    if (card) openView(Number(card.dataset.id));
  });
  grid.addEventListener('keydown', function (ev) {
    if (ev.key === 'Enter') {
      var card = ev.target.closest('.note-card');
      if (card) openView(Number(card.dataset.id));
    }
  });

  /* ---------- search & filters ---------- */
  var timer;
  document.getElementById('search').addEventListener('input', function (ev) {
    clearTimeout(timer);
    var value = ev.target.value;
    timer = setTimeout(function () { state.q = value.trim(); load(); }, 250);
  });
  document.getElementById('tabs').addEventListener('click', function (ev) {
    var tab = ev.target.closest('.tab');
    if (!tab) return;
    state.filter = tab.dataset.filter;
    document.querySelectorAll('.tab').forEach(function (t) { t.classList.toggle('active', t === tab); });
    render();
  });

  /* ---------- view dialog ---------- */
  var viewing = null;
  function openView(id) {
    viewing = state.notes.find(function (n) { return n.id === id; });
    if (!viewing) return;
    var n = viewing;
    document.getElementById('viewTitle').textContent = n.title;
    document.getElementById('viewMeta').innerHTML = badges(n);
    document.getElementById('viewContent').textContent = n.content || '(no content)';
    document.getElementById('viewTags').innerHTML = tagChips(n);
    var sharedText = n.sharedWith.length
      ? 'Shared with: ' + n.sharedWith.map(function (s) { return esc(s.name); }).join(', ')
      : (n.company ? 'Visible to every employee' : 'Not shared with anyone');
    document.getElementById('viewShared').innerHTML = 'Owner: ' + (n.owned ? 'You' : esc(n.ownerName)) + ' &middot; ' + sharedText;
    ['editBtn', 'shareBtn', 'deleteBtn'].forEach(function (id) { document.getElementById(id).hidden = !n.owned; });
    viewDialog.showModal();
  }
  document.getElementById('viewClose').addEventListener('click', function () { viewDialog.close(); });

  /* ---------- create / edit dialog ---------- */
  function fillCategories(selected) {
    var select = document.getElementById('category');
    var options = CATEGORIES.slice();
    if (selected && options.indexOf(selected) === -1) options.push(selected);
    select.innerHTML = options.map(function (c) {
      return '<option value="' + esc(c) + '"' + (c === selected ? ' selected' : '') + '>' + esc(c) + '</option>';
    }).join('');
  }

  function openForm(note, company) {
    hideAlert(formAlert);
    noteForm.reset();
    document.getElementById('noteId').value = note ? note.id : '';
    document.getElementById('noteCompany').value = company ? 'true' : 'false';
    document.getElementById('formTitle').textContent = note ? 'Edit note' : (company ? 'Add company knowledge' : 'New note');
    document.getElementById('saveBtn').textContent = note ? 'Save changes' : 'Save note';
    fillCategories(note ? catLabel(note.category) : 'Work');
    if (note) {
      document.getElementById('title').value = note.title;
      document.getElementById('content').value = note.content;
      document.getElementById('tags').value = note.tags;
    }
    noteDialog.showModal();
    document.getElementById('title').focus();
  }

  document.getElementById('newNote').addEventListener('click', function () { openForm(null, false); });
  document.getElementById('newCompany').addEventListener('click', function () { openForm(null, true); });
  document.getElementById('formCancel').addEventListener('click', function () { noteDialog.close(); });
  document.getElementById('formClose').addEventListener('click', function () { noteDialog.close(); });
  document.getElementById('editBtn').addEventListener('click', function () { viewDialog.close(); openForm(viewing, viewing.company); });

  noteForm.addEventListener('submit', async function (ev) {
    ev.preventDefault();
    hideAlert(formAlert);
    var data = Object.fromEntries(new FormData(noteForm));
    var editing = !!data.id;
    try {
      await api(editing ? '/api/notes/update' : '/api/notes', data);
      noteDialog.close();
      toast(editing ? 'Note updated.' : 'Note saved.');
      load();
    } catch (e) { showAlert(formAlert, e.message, 'error'); }
  });

  /* ---------- delete ---------- */
  document.getElementById('deleteBtn').addEventListener('click', async function () {
    if (!viewing || !confirm('Delete "' + viewing.title + '"? This cannot be undone.')) return;
    try {
      await api('/api/notes/delete', { id: viewing.id });
      viewDialog.close();
      toast('Note deleted.');
      load();
    } catch (e) { toast(e.message, 'error'); }
  });

  /* ---------- share ---------- */
  document.getElementById('shareBtn').addEventListener('click', async function () {
    if (!viewing) return;
    var shareAlert = document.getElementById('shareAlert');
    hideAlert(shareAlert);
    try {
      employees = (await api('/api/employees')).employees;
    } catch (e) { toast(e.message, 'error'); return; }
    var already = viewing.sharedWith.map(function (s) { return s.id; });
    var options = employees.filter(function (e) { return e.id !== me.id && already.indexOf(e.id) === -1; });
    var select = document.getElementById('shareTarget');
    select.innerHTML = options.map(function (e) {
      return '<option value="' + e.id + '">' + esc(e.name) + ' (ID ' + e.id + ', ' + esc(e.department) + ')</option>';
    }).join('');
    document.getElementById('shareConfirm').disabled = !options.length;
    if (!options.length) showAlert(shareAlert, 'There is no one left to share this note with.', 'info');
    document.getElementById('shareNoteName').textContent = viewing.title;
    viewDialog.close();
    shareDialog.showModal();
  });
  document.getElementById('shareCancel').addEventListener('click', function () { shareDialog.close(); });
  document.getElementById('shareClose').addEventListener('click', function () { shareDialog.close(); });
  document.getElementById('shareConfirm').addEventListener('click', async function () {
    try {
      var res = await api('/api/notes/share', { id: viewing.id, employeeId: document.getElementById('shareTarget').value });
      shareDialog.close();
      toast('Note shared with ' + res.name + '.');
      load();
    } catch (e) { showAlert(document.getElementById('shareAlert'), e.message, 'error'); }
  });

  /* ---------- start ---------- */
  var startParam = new URLSearchParams(location.search).get('new');
  await load();
  if (startParam === '1') openForm(null, false);
  if (startParam === 'company') openForm(null, true);
})();
