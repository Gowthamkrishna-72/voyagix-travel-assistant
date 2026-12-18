const Router = (() => {
  const routes = {};

  function register(path, viewFn) { routes[path] = viewFn; }
  function go(path) { window.location.hash = '#' + path; }

  async function render() {
    const path = (location.hash.replace(/^#/, '') || '/').split('?')[0];
    const view = document.getElementById('view');
    const fn = routes[path] || routes['/'];
    document.querySelectorAll('.nav-links a').forEach(a =>
      a.classList.toggle('active', a.dataset.route === path));

    view.innerHTML = `<div class="view-enter"></div>`;
    const container = view.firstElementChild;
    try {
      await fn(container);
    } catch (err) {
      container.innerHTML = `<div class="card" style="padding:28px">
        <h2>Something went wrong</h2>
        <p class="muted">${UI.escapeHtml(err.message || err)}</p></div>`;
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function refresh() { render(); }

  window.addEventListener('hashchange', render);
  return { register, go, render, refresh };
})();
