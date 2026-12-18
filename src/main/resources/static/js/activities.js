const Activities = (() => {
  let destinations = [];

  async function renderActivities(root) {
    root.innerHTML = `
      <div class="section-head"><div><h2>Book activities</h2><p>Tours, adventures & experiences</p></div></div>
      <div class="filters"><label>Destination <select id="acDest"><option value="">Select destination</option></select></label><button class="btn primary" onclick="Activities.load()">Show activities</button></div>
      <div id="actResults" class="hotels-grid"></div>`;

    destinations = await API.public.destinations();
    const sel = document.getElementById('acDest');
    destinations.forEach(d => { const o = document.createElement('option'); o.value = d.destinationId; o.textContent = d.name; sel.appendChild(o); });
  }
  async function load() {
    const destId = document.getElementById('acDest')?.value;
    const box = document.getElementById('actResults');
    if (!destId) { box.innerHTML = ''; return; }
    box.innerHTML = UI.skeletons(3);
    try {
      const list = await API.public.activities(destId);
      if (!list.length) { box.innerHTML = `<div class="card" style="padding:24px;grid-column:1/-1"><p class="muted">No activities for this destination.</p></div>`; return; }
      const destName = destinations.find(d => String(d.destinationId) === String(destId))?.name;

      box.innerHTML = list.map(a => `
        <article class="hotel-card">
          <div class="hotel-body">
            <div class="hotel-name">${a.name}</div>
            <div class="hotel-loc" style="font-size:13px; margin-bottom:6px">${destName || ''}</div>
            <div style="display:flex; gap:8px; font-size:11px; margin-bottom:8px">
              <span class="status CONFIRMED" style="text-transform:uppercase">${a.category}</span>
              <span class="status PENDING">⏱ ${a.durationHours} hours</span>
            </div>
            <div class="hotel-foot">
              <div class="price">${a.price === 0 ? 'Free' : UI.money(a.price)}<small> / person</small></div>
              <button class="btn primary" onclick="Activities.openBook(${a.activityId}, '${(a.name || '').replace(/'/g, '')}', ${a.price})">Book</button>
            </div>
          </div>
        </article>`).join('');
    } catch (err) { box.innerHTML = `<p class="muted" style="grid-column:1/-1">Failed: ${err.message}</p>`; }
  }

  function openBook(activityId, name, price) {
    if (!Auth.current) { UI.toast('Please sign in to book an activity', 'warn'); Auth.openModal('login'); return; }
    const modal = document.createElement('div');
    modal.className = 'modal-backdrop open';
    modal.innerHTML = `
      <div class="modal card" style="max-width:520px">
        <button class="modal-close" onclick="this.closest('.modal-backdrop').remove();document.body.style.overflow=''">✕</button>
        <h2>Book · ${name}</h2>
        <form id="acForm" class="form">
          <label>Activity date <input type="date" name="activityDate" required/></label>
          <label>Quantity (people) <input type="number" name="quantity" value="1" min="1" max="10" required/></label>
          <div class="result-block"><div style="display:flex;justify-content:space-between"><span>Total</span><b id="acTotal">${UI.money(price)}</b></div></div>
          <button class="btn primary block" type="submit" style="margin-top:14px">Confirm & Pay (simulated)</button>
        </form>
      </div>`;
    document.body.appendChild(modal);
    document.body.style.overflow = 'hidden';

    const qty = modal.querySelector('[name=quantity]');
    const update = () => { const n = Math.max(1, parseInt(qty.value) || 1); modal.querySelector('#acTotal').textContent = UI.money(price * n); };
    qty.addEventListener('input', update);

    modal.querySelector('#acForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const btn = e.target.querySelector('button[type=submit]'); btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> Booking…';
      try {
        await API.activityBookings.create({ activityId, activityDate: e.target.activityDate.value, quantity: Number(e.target.quantity.value) });
        modal.remove(); document.body.style.overflow = ''; UI.toast('Activity booked! 🎟️', 'success'); Router.go('/bookings');
      } catch (err) { UI.toast('Activity booking failed: ' + err.message, 'error'); }
      finally { btn.disabled = false; btn.textContent = 'Confirm & Pay (simulated)'; }
    });
  }

  return { renderActivities, load, openBook };
})();