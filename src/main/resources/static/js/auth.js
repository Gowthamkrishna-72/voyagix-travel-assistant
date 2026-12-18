const Auth = (() => {
  let current = null;

  function openModal(tab = 'login') {
    switchTab(tab);
    UI.openModal('authModal');
  }
  function closeModal() { UI.closeModal('authModal'); }

  function switchTab(tab) {
    document.querySelectorAll('#authModal .tab').forEach(t =>
      t.classList.toggle('active', t.dataset.tab === tab));
    document.getElementById('loginForm').classList.toggle('hidden', tab !== 'login');
    document.getElementById('registerForm').classList.toggle('hidden', tab !== 'register');
  }

  async function login(e) {
    e.preventDefault();
    const form = e.target;
    const btn = form.querySelector('button[type=submit]');
    const original = btn.textContent;
    btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> Signing in…';
    try {
      const data = Object.fromEntries(new FormData(form));
      const res = await API.auth.login(data);
      current = res;
      renderUser();
      closeModal();
      UI.toast(`Welcome back, ${res.username}!`, 'success');
      Router.refresh();
    } catch (err) {
      UI.toast('Sign in failed: ' + err.message, 'error');
    } finally {
      btn.disabled = false; btn.textContent = original;
    }
  }

  async function register(e) {
    e.preventDefault();
    const form = e.target;
    const btn = form.querySelector('button[type=submit]');
    const original = btn.textContent;
    btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> Creating…';
    try {
      const data = Object.fromEntries(new FormData(form));
      const res = await API.auth.register(data);
      current = res;
      renderUser();
      closeModal();
      UI.toast(`Account created. Welcome, ${res.username}!`, 'success');
      Router.refresh();
    } catch (err) {
      UI.toast('Registration failed: ' + err.message, 'error');
    } finally {
      btn.disabled = false; btn.textContent = original;
    }
  }

  async function logout() {
    try { await API.auth.logout(); } catch (_) { }
    current = null;
    renderUser();
    UI.toast('Signed out', 'info');
    Router.go('/');
  }

  function renderUser() {
    const authArea = document.getElementById('authArea');
    const userArea = document.getElementById('userArea');
    const btnLogout = document.getElementById('btnLogout');
    const navAgent = document.getElementById('navAgent');
    const navAdmin = document.getElementById('navAdmin');

    if (current) {
      authArea.classList.add('hidden');
      userArea.classList.remove('hidden');
      btnLogout.classList.remove('hidden');
      document.getElementById('userName').textContent = current.username;
      document.getElementById('userRole').textContent = current.role;
      document.getElementById('userAvatar').textContent = current.username[0].toUpperCase();
      if (navAgent) navAgent.classList.toggle('hidden', current.role !== 'TRAVEL_AGENT' && current.role !== 'ADMIN');
      if (navAdmin) navAdmin.classList.toggle('hidden', current.role !== 'ADMIN');
    } else {
      authArea.classList.remove('hidden');
      userArea.classList.add('hidden');
      btnLogout.classList.add('hidden');
      if (navAgent) navAgent.classList.add('hidden');
      if (navAdmin) navAdmin.classList.add('hidden');
    }
  }

  async function refresh() {
    try { current = await API.auth.me(); }
    catch (_) { current = null; }
    renderUser();
  }
  async function openProfile() {
    if (!current) { openModal('login'); return; }

    let profileData = {};
    try { profileData = await API.auth.me(); } catch (e) { console.error("Could not load profile", e); }

    const modal = document.createElement('div');
    modal.className = 'modal-backdrop open';
    modal.innerHTML = `
      <div class="modal card">
        <button class="modal-close" onclick="this.closest('.modal-backdrop').remove();document.body.style.overflow=''">✕</button>
        <h2>Edit Profile</h2>
        
        <!-- Read-Only Info -->
        <div style="display:flex; gap:12px; margin-bottom:20px; background:var(--surface-2); padding:12px; border-radius:10px">
          <div style="flex:1"><span class="muted" style="font-size:12px">Username</span><div style="font-weight:600">${UI.escapeHtml(profileData.username)}</div></div>
          <div style="flex:1"><span class="muted" style="font-size:12px">Role</span><div style="font-weight:600">${UI.escapeHtml(profileData.role)}</div></div>
        </div>

        <form id="profileForm" class="form">
          <label>Full name <input name="fullName" value="${UI.escapeHtml(profileData.fullName || '')}" placeholder="Jane Doe"/></label>
          <label>Email <input name="email" type="email" value="${UI.escapeHtml(profileData.email || '')}" placeholder="jane@mail.com"/></label>
          <label>Phone (10 digits) <input name="phone" pattern="\\d{10}" value="${UI.escapeHtml(profileData.phone || '')}" placeholder="9876543210"/></label>
          <label>Address <input name="address" value="${UI.escapeHtml(profileData.address || '')}" placeholder="221B Baker Street"/></label>
          <button class="btn primary block" type="submit">Save changes</button>
        </form>
      </div>`;
    document.body.appendChild(modal);
    document.body.style.overflow = 'hidden';

    modal.querySelector('#profileForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = e.target;
      const btn = form.querySelector('button[type=submit]');
      btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> Saving…';
      try {
        const data = Object.fromEntries(new FormData(form));
        Object.keys(data).forEach(k => { if (!data[k]) delete data[k]; });
        await API.auth.update(data);
        modal.remove();
        document.body.style.overflow = '';
        UI.toast('Profile updated', 'success');
      } catch (err) {
        UI.toast('Update failed: ' + err.message, 'error');
      } finally {
        btn.disabled = false; btn.textContent = 'Save changes';
      }
    });
  }
  return { openModal, closeModal, switchTab, login, register, logout, refresh, openProfile, get current() { return current; } };
})();
