/* WorkVault - file records page */
(async function () {
  await initShell();
  var body = document.getElementById('fileRows');
  var dialog = document.getElementById('fileDialog');
  var form = document.getElementById('fileForm');
  var formAlert = document.getElementById('formAlert');

  async function load() {
    try {
      var files = (await api('/api/files')).files;
      document.getElementById('emptyState').hidden = files.length > 0;
      document.getElementById('tableCard').hidden = files.length === 0;
      if (!files.length) return;
      body.innerHTML = files.map(function (f) {
        return '<tr><td><b>' + esc(f.fileName) + '</b></td>' +
          '<td><span class="badge cat">' + esc(f.fileType || '-') + '</span></td>' +
          '<td>' + esc(f.category || '-') + '</td>' +
          '<td class="path">' + esc(f.filePath || '-') + '</td>' +
          '<td>' + (f.owned ? 'You' : esc(f.ownerName)) + '</td>' +
          '<td>' + (f.sharedWith.length ? '<span class="badge shared">Shared</span>' : '<span class="badge private">Private</span>') + '</td></tr>';
      }).join('');
    } catch (e) { toast(e.message, 'error'); }
  }

  function openForm() {
    hideAlert(formAlert);
    form.reset();
    dialog.showModal();
    document.getElementById('fileName').focus();
  }
  document.getElementById('newFile').addEventListener('click', openForm);
  document.getElementById('cancel').addEventListener('click', function () { dialog.close(); });
  document.getElementById('close').addEventListener('click', function () { dialog.close(); });

  form.addEventListener('submit', async function (ev) {
    ev.preventDefault();
    hideAlert(formAlert);
    try {
      await api('/api/files', Object.fromEntries(new FormData(form)));
      dialog.close();
      toast('File record saved.');
      load();
    } catch (e) { showAlert(formAlert, e.message, 'error'); }
  });

  await load();
  if (new URLSearchParams(location.search).get('new')) openForm();
})();
