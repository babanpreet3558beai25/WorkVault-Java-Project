/* WorkVault - login and registration pages */
window.WV_PUBLIC = true;

(async function () {
  var loginForm = document.getElementById('loginForm');
  var registerForm = document.getElementById('registerForm');
  var alertBox = document.getElementById('alert');

  // Already logged in? Go straight to the dashboard.
  try { await api('/api/me'); location.replace('dashboard.html'); return; } catch (e) { /* not logged in */ }

  if (loginForm) {
    var params = new URLSearchParams(location.search);
    if (params.get('registered')) {
      showAlert(alertBox, 'Registration successful. Your Employee ID is ' + params.get('registered') +
        ' and your role is ' + params.get('role') + '. You can log in now.', 'success');
    }
    loginForm.addEventListener('submit', async function (ev) {
      ev.preventDefault();
      hideAlert(alertBox);
      var btn = loginForm.querySelector('button[type=submit]');
      btn.disabled = true;
      try {
        await api('/api/login', Object.fromEntries(new FormData(loginForm)));
        location.href = 'dashboard.html';
      } catch (err) {
        if (err.data && err.data.needsPassword) {
          // Older account without a password: ask the user to create one (same as the console flow).
          document.getElementById('newPasswordFields').hidden = false;
          document.getElementById('passwordField').hidden = true;
          document.getElementById('password').required = false;
          document.getElementById('newPassword').required = true;
          document.getElementById('confirm').required = true;
          showAlert(alertBox, err.message, 'info');
        } else {
          showAlert(alertBox, err.message, 'error');
        }
      } finally {
        btn.disabled = false;
      }
    });
  }

  if (registerForm) {
    registerForm.addEventListener('submit', async function (ev) {
      ev.preventDefault();
      hideAlert(alertBox);
      var btn = registerForm.querySelector('button[type=submit]');
      btn.disabled = true;
      try {
        var res = await api('/api/register', Object.fromEntries(new FormData(registerForm)));
        location.href = 'index.html?registered=' + res.id + '&role=' + encodeURIComponent(res.role);
      } catch (err) {
        showAlert(alertBox, err.message, 'error');
        btn.disabled = false;
      }
    });
  }
})();
