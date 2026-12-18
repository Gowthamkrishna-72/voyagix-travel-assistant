const Bookings = (() => {
  async function start(hotelId, destinationId, presetCheckIn, presetGuests) {
    if (!Auth.current) { UI.toast('Please sign in to book', 'warn'); Auth.openModal('login'); return; }
    
    const [hotels, activities, flights, destinations] = await Promise.all([
      API.public.hotels('destinationId=' + destinationId),
      API.public.activities(destinationId),
      API.public.flights(destinationId),
      API.public.destinations()
    ]);
    const hotel = hotels.find(h => h.hotelId === hotelId);
    const destName = destinations.find(d => d.destinationId === destinationId)?.name || 'Destination';

    let flightRowsHtml = '';
    if (flights.length > 0) {
      flightRowsHtml = flights.map(f => {
        const dep = f.departureTime ? new Date(f.departureTime) : null;
        const dateStr = dep ? dep.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : 'TBD';
        const timeStr = dep ? dep.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' }) : '—';
        return `
          <label class="flight-row" data-id="${f.flightId}" data-price="${f.price}" style="display:grid; grid-template-columns: 40px 2fr 2fr 1.5fr 1fr 1fr; padding:12px 10px; border-bottom:1px solid var(--border); cursor:pointer; align-items:center; transition: background 0.15s; margin:0;">
            <div><input type="checkbox" class="flight-checkbox" value="${f.flightId}" style="width:16px; height:16px; accent-color:var(--primary); cursor:pointer;"/></div>
            <div style="font-weight:600; color:var(--primary); font-size:13px;">${f.airline}</div>
            <div style="font-size:13px;">${f.departureCity} → ${destName}</div>
            <div style="font-size:13px;">${dateStr}</div>
            <div style="font-size:13px;">${timeStr}</div>
            <div style="font-weight:700; text-align:right; font-size:13px;">${UI.money(f.price)}</div>
          </label>
        `;
      }).join('');
    } else {
      flightRowsHtml = `<div style="padding:16px; text-align:center; color:var(--text-muted); font-size:13px;">No flights available.</div>`;
    }

    const modal = document.createElement('div');
    modal.className = 'modal-backdrop open';
    modal.innerHTML = `
      <div class="modal card" style="max-width:750px;max-height:90vh;display:flex;flex-direction:column;">
        <button class="modal-close" onclick="this.closest('.modal-backdrop').remove();document.body.style.overflow=''">✕</button>
        
        <div style="padding:16px;border-bottom:1px solid var(--border);">
          <h2 style="margin:0;">Book ${hotel ? hotel.name : 'your stay'}</h2>
        </div>

        <div style="overflow-y:auto;padding:16px;flex:1;">
          <form id="bookingForm" class="form">
            
            <div style="background:var(--primary-100); border:1px solid var(--primary); padding:14px; border-radius:10px; margin-bottom:16px; display:flex; justify-content:space-between; align-items:center; gap:12px; flex-wrap:wrap;">
              <div>
                <div style="font-size:14px; font-weight:700; color:var(--primary); margin-bottom:4px;">👥 Who's staying?</div>
                <div style="font-size:12px; color:var(--text-muted);">Max ${hotel?.roomCapacity || 2} guests per room</div>
              </div>
              <div style="display:flex; align-items:center; gap:8px;">
                <label style="margin:0; font-size:12px; font-weight:600; color:var(--text-muted);">Guests</label>
                <input type="number" name="guests" id="guestsInput" min="1" max="20" value="${presetGuests || 1}" style="width:70px; padding:8px; border:1px solid var(--border); border-radius:8px; font-weight:700; text-align:center; background:var(--surface); color:var(--text);"/>
                <div style="font-size:13px; font-weight:700; color:var(--primary);">= <span id="roomPreview">1</span> room(s)</div>
              </div>
            </div>

            <div class="row" style="margin-bottom:16px;">
              <label style="margin-bottom:0;">Check-in <input type="date" name="checkIn" required/></label>
              <label style="margin-bottom:0;">Check-out <input type="date" name="checkOut" required/></label>
            </div>

            <label style="margin-top:8px; font-size:14px; margin-bottom:8px;">Add a Flight (Optional)</label>
            <div style="border:1px solid var(--border); border-radius:8px; overflow:hidden; margin-bottom:16px; background:var(--surface);">
              <div style="display:grid; grid-template-columns: 40px 2fr 2fr 1.5fr 1fr 1fr; padding:10px; background:var(--surface-2); border-bottom:1px solid var(--border); font-size:11px; font-weight:700; color:var(--text-muted); text-transform:uppercase;">
                <div></div><div>Airline</div><div>Route</div><div>Date</div><div>Time</div><div style="text-align:right;">Price</div>
              </div>
              <div id="flightRowsContainer" style="max-height:220px; overflow-y:auto; display:flex; flex-direction:column;">
                ${flightRowsHtml}
              </div>
            </div>
            
            <div id="flightOptions" class="row hidden" style="margin-bottom:16px;">
              <label style="margin-bottom:0;">Flight Passengers <input type="number" name="flightPassengers" id="flightPassengers" min="1" max="9" value="1"/></label>
            </div>

            <label style="margin-top:8px; font-size:14px; margin-bottom:8px;">Add activities (optional)</label>
            <div style="background:var(--surface-2); border:1px solid var(--border); border-radius:8px; max-height:200px; overflow-y:auto; margin-bottom:16px;">
              ${activities.length ? activities.map(a => `
                <div style="display:flex; gap:8px; align-items:center; padding:8px 10px; border-bottom:1px solid var(--border);">
                  <input type="checkbox" name="activities" value="${a.activityId}" data-id="${a.activityId}" data-price="${a.price}" style="margin:0; width:16px; height:16px; accent-color:var(--primary);"/>
                  <div style="flex:1;">
                    <div style="font-size:14px; color:var(--text); font-weight:500;">${a.name}</div>
                    <div style="font-size:12px; color:var(--text-muted);">${UI.money(a.price)} / person</div>
                  </div>
                  <div style="display:flex; flex-direction:column; gap:4px;">
                    <input type="date" class="act-date" data-id="${a.activityId}" disabled style="padding:4px; font-size:12px; border-radius:4px; border:1px solid var(--border); background:var(--bg-elev); color:var(--text)"/>
                    <input type="number" class="act-qty" data-id="${a.activityId}" min="1" max="10" value="1" disabled style="width:100%; padding:4px; font-size:12px; border-radius:4px; border:1px solid var(--border); background:var(--bg-elev); color:var(--text)"/>
                  </div>
                </div>
              `).join('') : '<div style="padding:12px; color:var(--text-muted); text-align:center; font-size:14px;">No activities available.</div>'}
            </div>

            <div style="background:var(--surface-2); padding:12px; border-radius:8px; border:1px solid var(--border); margin-bottom:16px;">
              <div style="display:flex; justify-content:space-between; margin-bottom:6px;"><span style="font-size:14px; color:var(--text-muted);">Hotel total</span><b id="lblHotel" style="font-size:14px;">₹0</b></div>
              <div style="display:flex; justify-content:space-between; margin-bottom:6px;"><span style="font-size:14px; color:var(--text-muted);">Flight total</span><b id="lblFlight" style="font-size:14px;">₹0</b></div>
              <div style="display:flex; justify-content:space-between; margin-bottom:8px;"><span style="font-size:14px; color:var(--text-muted);">Activities</span><b id="lblAct" style="font-size:14px;">₹0</b></div>
              <div style="display:flex; justify-content:space-between; border-top:1px solid var(--border); padding-top:8px;">
                <span style="font-size:16px; font-weight:700;">Total</span><b id="lblTotal" style="font-size:16px; color:var(--primary);">₹0</b>
              </div>
            </div>

            <button class="btn primary block" type="submit">Confirm & Pay</button>
          </form>
        </div>
      </div>`;
      
    document.body.appendChild(modal);
    document.body.style.overflow = 'hidden';

    const today = new Date().toISOString().slice(0, 10);
    const ciInput = modal.querySelector('[name=checkIn]');
    const coInput = modal.querySelector('[name=checkOut]');
    const guestsInput = modal.querySelector('#guestsInput');
    const roomPreview = modal.querySelector('#roomPreview');
    
    ciInput.min = today; coInput.min = today; 
    if (presetCheckIn) { ciInput.value = presetCheckIn; coInput.min = presetCheckIn; }
    else ciInput.value = today;

    let selectedFlightId = null, selectedFlightPrice = 0, roomsNeeded = 1;

    const updateRooms = () => {
      const guests = parseInt(guestsInput.value) || 1;
      const capacity = hotel?.roomCapacity || 2;
      roomsNeeded = Math.ceil(guests / capacity);
      roomPreview.textContent = roomsNeeded;
      updateTotal();
    };
    guestsInput.addEventListener('input', updateRooms);

    modal.querySelectorAll('.flight-checkbox').forEach(cb => {
      cb.addEventListener('change', (e) => {
        if (e.target.checked) modal.querySelectorAll('.flight-checkbox').forEach(o => { if (o !== e.target) o.checked = false; });
        const row = e.target.closest('.flight-row');
        row.style.background = e.target.checked ? 'var(--primary-100)' : 'transparent';
        selectedFlightId = e.target.checked ? Number(row.dataset.id) : null;
        selectedFlightPrice = e.target.checked ? Number(row.dataset.price) : 0;
        modal.querySelector('#flightOptions').classList.toggle('hidden', !selectedFlightId);
        updateTotal();
      });
    });

    const updateDates = () => {
      if (ciInput.value) coInput.min = ciInput.value;
      modal.querySelectorAll('.act-date').forEach(el => {
        if (ciInput.value) el.min = ciInput.value;
        if (coInput.value) el.max = coInput.value;
      });
    };
    ciInput.addEventListener('change', updateDates);
    coInput.addEventListener('change', updateDates);

    modal.querySelectorAll('[name=activities]').forEach(cb => {
      cb.addEventListener('change', () => {
        const aid = cb.dataset.id;
        const dateEl = modal.querySelector(`.act-date[data-id="${aid}"]`);
        const qtyEl = modal.querySelector(`.act-qty[data-id="${aid}"]`);
        dateEl.disabled = !cb.checked; qtyEl.disabled = !cb.checked;
        if (cb.checked && !dateEl.value) dateEl.value = ciInput.value || today;
        updateTotal();
      });
    });

    const updateTotal = () => {
      let nights = 0;
      if (ciInput.value && coInput.value) nights = Math.max(0, (new Date(coInput.value) - new Date(ciInput.value)) / 86400000);
      
      const hotelTotal = (hotel?.pricePerNight || 0) * nights * roomsNeeded;
      let flightTotal = 0;
      if (selectedFlightId) flightTotal = selectedFlightPrice * (Number(modal.querySelector('#flightPassengers').value) || 1);
      
      let actTotal = 0;
      modal.querySelectorAll('[name=activities]:checked').forEach(cb => {
        const qty = Number(modal.querySelector(`.act-qty[data-id="${cb.dataset.id}"]`).value) || 1;
        actTotal += Number(cb.dataset.price) * qty;
      });

      modal.querySelector('#lblHotel').textContent = UI.money(hotelTotal);
      modal.querySelector('#lblFlight').textContent = UI.money(flightTotal);
      modal.querySelector('#lblAct').textContent = UI.money(actTotal);
      modal.querySelector('#lblTotal').textContent = UI.money(hotelTotal + flightTotal + actTotal);
      return { nights };
    };
    
    modal.querySelector('#flightPassengers').addEventListener('input', updateTotal);
    modal.querySelectorAll('input[type=checkbox], input[type=date], input[type=number]').forEach(el => el.addEventListener('change', updateTotal));
    updateRooms();

    modal.querySelector('#bookingForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const btn = e.target.querySelector('button[type=submit]');
      const { nights } = updateTotal();
      if (nights <= 0) { UI.toast('Check-out must be after check-in', 'error'); return; }

      const activityIds = [], activityDates = [], activityQuantities = [];
      modal.querySelectorAll('[name=activities]:checked').forEach(cb => {
        activityIds.push(Number(cb.value));
        activityDates.push(modal.querySelector(`.act-date[data-id="${cb.dataset.id}"]`).value);
        activityQuantities.push(Number(modal.querySelector(`.act-qty[data-id="${cb.dataset.id}"]`).value));
      });

      btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> Booking…';
      try {
        await API.bookings.create({ 
            destinationId, hotelId, flightId: selectedFlightId, 
            flightPassengers: selectedFlightId ? Number(modal.querySelector('#flightPassengers').value) : null,
            checkIn: ciInput.value, checkOut: coInput.value, 
            activityIds, activityDates, activityQuantities,
            guests: parseInt(guestsInput.value) || 1
        });
        modal.remove(); document.body.style.overflow = ''; 
        UI.toast('Combined trip booked! 🎉', 'success'); Router.go('/bookings');
      } catch (err) { UI.toast('Booking failed: ' + err.message, 'error'); } 
      finally { btn.disabled = false; btn.textContent = 'Confirm & Pay'; }
    });
  }

  async function renderBookings(root) {
    if (!Auth.current) { 
      root.innerHTML = `<div class="card" style="padding:40px;text-align:center"><h2>Sign in to view your trips</h2><button class="btn primary" onclick="Auth.openModal('login')">Sign in</button></div>`; 
      return; 
    }
    
    root.innerHTML = `
      <div class="section-head"><div><h2>My trips</h2><p>Hotels, flights and activities</p></div></div>
      <div style="margin-bottom:16px;display:flex;gap:8px">
        <button class="btn outline" onclick="Bookings.viewXml()">Export latest XML</button>
        <label class="btn primary" style="cursor:pointer;display:inline-flex;align-items:center">Import XML trip<input type="file" accept=".xml" style="display:none" onchange="Bookings.importXml(event)"/></label>
      </div>
      <div id="trips">${UI.skeletons(3)}</div>`;

    try {
      const [hotelBookings, flightBookings, activityBookings, destinations] = await Promise.all([
        API.bookings.list().catch(() => []), API.flightBookings.list().catch(() => []), 
        API.activityBookings.list().catch(() => []), API.public.destinations().catch(() => [])
      ]);

      const destMap = Object.fromEntries(destinations.map(d => [d.destinationId, d.name]));
      
      // 1. Combine all bookings into one array
      const all = [
        ...hotelBookings.map(b => ({ kind: 'HOTEL', data: b })),
        ...flightBookings.map(b => ({ kind: 'FLIGHT', data: b })),
        ...activityBookings.map(b => ({ kind: 'ACTIVITY', data: b }))
      ];

      // 2. Sort by createdAt in descending order (newest first)
      all.sort((a, b) => {
        const dateA = a.data.createdAt ? new Date(a.data.createdAt).getTime() : 0;
        const dateB = b.data.createdAt ? new Date(b.data.createdAt).getTime() : 0;
        return dateB - dateA; // Descending
      });
      
      const box = document.getElementById('trips');
      if (!all.length) { 
        box.innerHTML = `<div class="card" style="padding:32px;text-align:center"><h3>No trips yet</h3><button class="btn primary" onclick="Router.go('/search')">Find a stay</button></div>`; 
        return; 
      }
      
      box.innerHTML = all.map(({ kind, data }) => tripCard(kind, data, destMap)).join('');
    } catch (err) { 
      document.getElementById('trips').innerHTML = `<p class="muted">Failed: ${err.message}</p>`; 
    }
  }

  function tripCard(kind, b, destMap) {
    const destName = b.destinationId ? (destMap[b.destinationId] || `Dest #${b.destinationId}`) : null;

    if (kind === 'HOTEL') {
      const can = b.status !== 'CANCELLED';
      const hasFlight = b.flights && b.flights.length > 0;
      const hasActivities = b.activities && b.activities.length > 0;
      const subParts = ['Hotel'];
      if (hasFlight) subParts.push('Flight');
      if (hasActivities) subParts.push('Activity');
      const heading = (hasFlight || hasActivities) ? 'Combo Booking' : 'Hotel Booking';
      const sub = (hasFlight || hasActivities) ? ` (${subParts.join(' + ')})` : '';
      const hotelName = b.hotelName || 'N/A';

      return `<article class="booking-card">
        <div class="booking-icon">🏨</div>
        <div class="booking-meta">
          <h3>Serial #${b.bookingId} · ${heading}${sub}</h3>
          <p><b>Hotel:</b> ${hotelName}</p>
          <p><b>Destination:</b> ${destName || 'N/A'}</p>
          <p>${b.checkIn} → ${b.checkOut}</p>
          <p>👥 ${b.guests || 1} guests · 🛏 ${b.rooms || 1} room(s)</p>
          <p>Total: ${UI.money(b.totalAmount)}</p>
          <span class="status ${b.status}">${b.status}</span>
        </div>
        <div style="display:flex;gap:6px;flex-direction:column">
          <button class="btn outline" onclick="Bookings.viewXml(${b.bookingId})">Export XML</button>
          ${can ? `<button class="btn danger" onclick="Bookings.cancel(${b.bookingId})">Cancel</button>` : ''}
        </div>
      </article>`;
    }
    
    if (kind === 'FLIGHT') {
      const can = b.status !== 'CANCELLED';
      const depTime = b.flightDepartureTime ? new Date(b.flightDepartureTime).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) : '—';
      const destination = b.flightDestinationName || '—';
      const departureCity = b.flightDepartureCity || '—';
      const airline = b.flightAirline || '—';
      
      return `<article class="booking-card">
        <div class="booking-icon">✈️</div>
        <div class="booking-meta">
          <h3>Serial #${b.flightBookingId} · Flight Booking</h3>
          <p><b>Airline:</b> ${airline}</p>
          <p><b>Route:</b> ${departureCity} → ${destination}</p>
          <p><b>Departure:</b> ${b.departureDate} at ${depTime}</p>
          <p><b>Passengers:</b> ${b.passengers}</p>
          <p>Total: ${UI.money(b.totalAmount)}</p>
          <span class="status ${b.status}">${b.status}</span>
        </div>
        <div>${can ? `<button class="btn danger" onclick="Bookings.cancelFlight(${b.flightBookingId})">Cancel</button>` : ''}</div>
      </article>`;
    }
    
    const can = b.status !== 'CANCELLED';
    const actName = b.activityName || '—';
    const destNameAct = b.destinationName || '—';
    const category = b.activityCategory || '—';
    const duration = b.activityDurationHours ? `${b.activityDurationHours}h` : '—';

    return `<article class="booking-card">
      <div class="booking-icon">🎟️</div>
      <div class="booking-meta">
        <h3>Serial #${b.activityBookingId} · Activity Booking</h3>
        <p><b>Activity:</b> ${actName}</p>
        <p><b>Destination:</b> ${destNameAct}</p>
        <p><b>Category:</b> ${category} · <b>Duration:</b> ${duration}</p>
        <p>Date: ${b.activityDate} · ${b.quantity} person(s)</p>
        <p>Total: ${UI.money(b.totalAmount)}</p>
        <span class="status ${b.status}">${b.status}</span>
      </div>
      <div>${can ? `<button class="btn danger" onclick="Bookings.cancelActivity(${b.activityBookingId})">Cancel</button>` : ''}</div>
    </article>`;
  }

  async function cancel(id) { if (!confirm('Cancel this booking?')) return; try { await API.bookings.cancel(id); UI.toast('Booking cancelled', 'info'); renderBookings(document.getElementById('view').firstElementChild); } catch (err) { UI.toast('Cancel failed: ' + err.message, 'error'); } }
  async function cancelFlight(id) { if (!confirm('Cancel this flight?')) return; try { await API.flightBookings.cancel(id); UI.toast('Flight cancelled', 'info'); renderBookings(document.getElementById('view').firstElementChild); } catch (err) { UI.toast('Cancel failed: ' + err.message, 'error'); } }
  async function cancelActivity(id) { if (!confirm('Cancel this activity?')) return; try { await API.activityBookings.cancel(id); UI.toast('Activity cancelled', 'info'); renderBookings(document.getElementById('view').firstElementChild); } catch (err) { UI.toast('Cancel failed: ' + err.message, 'error'); } }

  async function viewXml(bookingId) {
    try {
      const url = '/api/xml/export' + (bookingId ? `?bookingId=${bookingId}` : '');
      const res = await fetch(url, { credentials: 'same-origin' });
      const text = await res.text();
      const w = window.open('', '_blank');
      w.document.write(`<pre style="font-family:ui-monospace;padding:24px">${text.replace(/</g,'&lt;')}</pre>`);
    } catch (e) { UI.toast('Failed to export XML', 'error'); }
  }

  async function importXml(evt) {
    const file = evt.target.files[0]; 
	if (!file) {
		UI.toast('No file selected', 'warn');
		return;
	}
    try {
      const text = await file.text();
	  
	  console.log('[Import] File size:', file.size, 'bytes');
	          console.log('[Import] First 100 chars:', text.substring(0, 100));
	          
	  if (!text.trim().startsWith('<')) {
	          UI.toast('File does not look like XML', 'error');
	          return;
	  }
	  
      const res = await fetch('/api/xml/import', { method: 'POST', credentials: 'same-origin', headers: { 'Content-Type': 'application/xml' }, body: text });
      if (!res.ok) throw new Error(await res.text());
      UI.toast('Trip imported', 'success');
      renderBookings(document.getElementById('view').firstElementChild);
    } catch (err) { UI.toast('Import failed: ' + err.message, 'error'); }
  }

  return { start, renderBookings, viewXml, importXml, cancel, cancelFlight, cancelActivity };
})();