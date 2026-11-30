/* WorkVault - account page: profile + change password */
(async function () {
  var me = await initShell();
  document.getElementById('profile').innerHTML =
    '<div class="profile-top"><div class="avatar">' + esc(initials(me.name)) + '</div><div><h2 style="margin:0">' + esc(me.name) +
    '</h2><span class="badge ' + (me.role === 'ADMIN' ? 'admin' : '') + '">' + esc(me.role) + '</span></div></div>' +
    '<dl class="kv"><dt>Employee ID</dt><dd>' + me.id + '</dd><dt>Email</dt><dd>' + esc(me.email) +
    '</dd><dt>Department</dt><dd>' + esc(me.department) + '</dd></dl>';

  var form = document.getElementById('pwForm');
  var alertBox = document.getElementById('alert');
  form.addEventListener('submit', async function (ev) {
    ev.preventDefault();
    hideAlert(alertBox);
    try {
      await api('/api/password', Object.fromEntries(new FormData(form)));
      form.reset();
      showAlert(alertBox, 'Password changed successfully.', 'success');
      toast('Password changed successfully.');
    } catch (e) { showAlert(alertBox, e.message, 'error'); }
  });
})();
