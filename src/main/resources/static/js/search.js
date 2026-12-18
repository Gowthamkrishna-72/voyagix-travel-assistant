const Search = (() => {
  let destinations = [];
  let lastQuery = '';
  let currentContext = { checkIn: null, guests: null };

  async function loadDestinations() {
    if (destinations.length) return destinations;
    destinations = await API.public.destinations();
    return destinations;
  }

  async function renderExplore(root) {
    root.innerHTML = `
      <div class="section-head">
        <div><h2>Explore stays</h2><p>Handpicked hotels and resorts across India</p></div>
        <div id="searchChips" style="display:flex; gap:6px; flex-wrap:wrap; align-items:center;"></div>
      </div>
      <div class="filters" id="filters">
        <label>Destination <select id="fDest"><option value="">All</option></select></label>
        <label>Max price (₹) <input id="fMax" type="number" placeholder="e.g. 5000"/></label>
        <label>Min stars <select id="fStars"><option value="">Any</option><option>3</option><option>4</option><option>5</option></select></label>
        <label class="check"><input type="checkbox" id="fPool"/> Pool</label>
        <label class="check"><input type="checkbox" id="fWifi"/> WiFi</label>
        <label class="check"><input type="checkbox" id="fBreakfast"/> Breakfast</label>
        <button class="btn primary" onclick="Search.apply()">Apply filters</button>
        <button class="btn ghost" onclick="Search.reset()">Reset</button>
      </div>
      <div id="hotelResults" class="hotels-grid">${UI.skeletons(6)}</div>
    `;

    const dests = await loadDestinations();
    const sel = document.getElementById('fDest');
    dests.forEach(d => {
      const opt = document.createElement('option');
      opt.value = d.destinationId; opt.textContent = d.name;
      sel.appendChild(opt);
    });

    const params = new URLSearchParams(location.hash.split('?')[1] || '');
    if (params.get('destinationId')) sel.value = params.get('destinationId');
    if (params.get('maxPrice')) document.getElementById('fMax').value = params.get('maxPrice');

    currentContext = {
      checkIn: params.get('checkIn') || null,
      guests: params.get('guests') ? parseInt(params.get('guests'), 10) : null
    };

    const chips = [];
    if (currentContext.checkIn) {
      const d = new Date(currentContext.checkIn);
      chips.push(`📅 ${d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })}`);
    }
    if (currentContext.guests) {
      chips.push(`👥 ${currentContext.guests} guest${currentContext.guests > 1 ? 's' : ''}`);
    }
    if (chips.length) {
      document.getElementById('searchChips').innerHTML =
        chips.map(c => `<span style="background:var(--primary-100); color:var(--primary); padding:6px 12px; border-radius:999px; font-size:12.5px; font-weight:700;">${c}</span>`).join('');
    }

    apply();
  }

  async function apply() {
    const params = new URLSearchParams();
    const dest = document.getElementById('fDest')?.value;
    const max = document.getElementById('fMax')?.value;
    const stars = document.getElementById('fStars')?.value;

    if (dest) params.set('destinationId', dest);
    if (max) params.set('maxPrice', max);
    if (stars) params.set('minStars', stars);
    if (currentContext.checkIn) params.set('checkIn', currentContext.checkIn);
    if (currentContext.guests) params.set('guests', currentContext.guests);
    if (document.getElementById('fPool')?.checked) params.set('pool', 'true');
    if (document.getElementById('fWifi')?.checked) params.set('wifi', 'true');
    if (document.getElementById('fBreakfast')?.checked) params.set('breakfast', 'true');

    lastQuery = params.toString();
    const results = document.getElementById('hotelResults');
    if (!results) return;
    results.innerHTML = UI.skeletons(6);

    try {
      const hotels = await API.public.hotels(lastQuery);
      if (!hotels.length) {
        results.innerHTML = `<div class="card" style="padding:32px;grid-column:1/-1;text-align:center">
          <h3>No hotels found</h3>
          <p class="muted">Try widening your filters.</p></div>`;
        return;
      }
      const destMap = Object.fromEntries(destinations.map(d => [d.destinationId, d.name]));
      results.innerHTML = hotels.map((h, i) => hotelCard(h, destMap[h.destinationId], i)).join('');
    } catch (err) {
      results.innerHTML = `<p class="muted" style="grid-column:1/-1">Failed to load: ${err.message}</p>`;
    }
  }

  function reset() {
    ['fDest', 'fMax', 'fStars'].forEach(id => { const el = document.getElementById(id); if (el) el.value = ''; });
    ['fPool', 'fWifi', 'fBreakfast'].forEach(id => { const el = document.getElementById(id); if (el) el.checked = false; });
    apply();
  }

  function hotelCard(h, destinationName, idx) {
    const amenities = [
      h.swimmingPool && '🏊 Pool',
      h.wifi && '📶 WiFi',
      h.breakfast && '🍳 Breakfast',
	  h.roomCapacity && `👥 Max ${h.roomCapacity}`
    ].filter(Boolean).map(a => `<span>${a}</span>`).join('');

    return `
      <article class="hotel-card">
        <div class="hotel-img" style="background:${UI.hotelImage(h, idx)}">
          <span class="badge">${h.starRating || '?'}★ ${destinationName || ''}</span>
          <span class="hotel-img-emoji">🏨</span>
        </div>
        <div class="hotel-body">
          <div class="hotel-name">${h.name}</div>
          <div class="hotel-loc">📍 ${destinationName || 'India'}</div>
          <div class="hotel-rating">
            <span class="score">★ ${h.userRating || '4.0'}</span> 
            <span class="muted" style="font-size:12.5px;font-weight:600">${h.starRating}-Star Stay</span>
          </div>
          <div class="amenities">${amenities}</div>
          <div class="hotel-foot">
            <div class="price">${UI.money(h.pricePerNight)}<small> / night</small></div>
            <button class="btn primary" onclick="Bookings.start(${h.hotelId}, ${h.destinationId}, '${currentContext.checkIn || ''}', ${currentContext.guests || 1})">Book Now</button>
          </div>
        </div>
      </article>`;
  }

  return { renderExplore, apply, reset, loadDestinations, hotelCard, get currentContext() { return currentContext; }, get destinations() { return destinations; } };
})();