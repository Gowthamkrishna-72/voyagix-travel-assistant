const Flights = (() => {
  let destinations = [];
  async function renderFlights(root) {
    root.innerHTML = `
      <div class="section-head"><div><h2>Book a flight</h2><p>Domestic flights to your destination</p></div></div>
      <div class="filters"><label>Destination <select id="flDest"><option value="">Select destination</option></select></label><button class="btn primary" onclick="Flights.load()">Search flights</button></div>
      <div id="flightResults" class="hotels-grid"></div>`;
    destinations = await API.public.destinations();
    const sel = document.getElementById('flDest');
    destinations.forEach(d => { const o = document.createElement('option'); o.value = d.destinationId; o.textContent = d.name; sel.appendChild(o); });
  }
  async function load() {
    const destId = document.getElementById('flDest')?.value;
    const box = document.getElementById('flightResults');
    if (!destId) { box.innerHTML = ''; return; }
    box.innerHTML = UI.skeletons(3);
    try {
      const flights = await API.public.flights(destId);
      if (!flights.length) { box.innerHTML = `<div class="card" style="padding:24px;grid-column:1/-1"><p class="muted">No flights to this destination yet.</p></div>`; return; }
      const destName = destinations.find(d => String(d.destinationId) === String(destId))?.name;
      box.innerHTML = flights.map(f => {
        const dep = f.departureTime ? new Date(f.departureTime) : null;
        const formattedDep = dep ? `${dep.toLocaleDateString()} at ${dep.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}` : '—';
        return `<article class="hotel-card"><div class="hotel-body"><div class="hotel-name">✈️ ${f.airline} · ${f.departureCity} → ${destName || ''}</div><div class="hotel-loc">Departs: ${formattedDep}</div><div class="hotel-foot"><div class="price">${UI.money(f.price)}<small> / person</small></div><button class="btn primary" onclick="Flights.openBook(${f.flightId}, '${(f.airline || '').replace(/'/g, '')}', ${f.price})">Book</button></div></div></article>`;
      }).join('');
    } catch (err) { box.innerHTML = `<p class="muted" style="grid-column:1/-1">Failed: ${err.message}</p>`; }
  }
  function openBook(flightId, airline, price) {
    if (!Auth.current) { UI.toast('Sign in to book', 'warn'); Auth.openModal('login'); return; }
    const modal = document.createElement('div');
    modal.className = 'modal-backdrop open';
    modal.innerHTML = `
      <div class="modal card" style="max-width:520px">
        <button class="modal-close" onclick="this.closest('.modal-backdrop').remove();document.body.style.overflow=''">✕</button>
        <h2>Book flight · ${airline}</h2>
        <form id="flForm" class="form">
          <label>Passengers <input type="number" name="passengers" value="1" min="1" max="9" required/></label>
          <div class="result-block"><div style="display:flex;justify-content:space-between"><span>Total</span><b id="flTotal">${UI.money(price)}</b></div></div>
          <button class="btn primary block" type="submit" style="margin-top:14px">Confirm & Pay</button>
        </form>
      </div>`;
    document.body.appendChild(modal);
    document.body.style.overflow = 'hidden';

    const paxInput = modal.querySelector('[name=passengers]');
    paxInput.addEventListener('input', () => { modal.querySelector('#flTotal').textContent = UI.money(price * Math.max(1, parseInt(paxInput.value) || 1)); });

    modal.querySelector('#flForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const btn = e.target.querySelector('button[type=submit]'); btn.disabled = true; btn.innerHTML = '<span class="spinner"></span>';
      try {
        await API.flightBookings.create({ flightId: flightId, passengers: Number(e.target.passengers.value) });
        modal.remove(); document.body.style.overflow = ''; UI.toast('Flight booked! ✈️', 'success'); Router.go('/bookings');
      } catch (err) { UI.toast('Failed: ' + err.message, 'error'); } finally { btn.disabled = false; btn.textContent = 'Confirm & Pay'; }
    });
  }
  return { renderFlights, load, openBook };
})();