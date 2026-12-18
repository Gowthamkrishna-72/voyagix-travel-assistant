/* Admin dashboard — visible only to ADMIN role */
const Admin = (() => {
	let cachedDestinations = [];
	let flightsCache = [];
	async function render(root) {
		if (!Auth.current || Auth.current.role !== 'ADMIN') {
			root.innerHTML = `
	    <div class="card error-card" style="padding:48px;text-align:center;max-width:540px;margin:40px auto">
	      <div style="font-size:48px;margin-bottom:12px">🔒</div>
		  <h2>Admin Access Required</h2>
		  <p class="muted">You must be signed in with an Administrator account to view this control panel.</p>
		  <div class="hint" style="margin:16px 0">Login credentials: <code>admin / admin123</code></div>
          <button class="btn primary" onclick="Auth.openModal('login')">Sign In as Admin</button>
        </div>`;
			return;
		}
		root.innerHTML = `
	      <div class="portal-header">
	        <div>
	          <span class="role-tag admin">ADMIN CONTROL CENTER</span>
	          <h2>Flight Operations & System Dashboard</h2>
	          <p class="muted">Manage flight routes, monitor database statistics, and analyze platform revenue.</p>
	        </div>
	        <div class="portal-actions">
	          <button class="btn outline" onclick="Admin.refreshStats()">🔄 Refresh</button>
	          <button class="btn primary" onclick="Router.go('/agent')">Go to Agent Workspace →</button>
	        </div>
	      </div>

	      <!-- KEY METRICS GRID -->
	      <div class="metrics-grid" id="adminMetrics">
	        ${UI.skeletons(4)}
	      </div>

	      <!-- INSERT FLIGHT FORM + RECENT FLIGHTS -->
	      <div class="portal-split" style="margin-top:28px">
	        <!-- ADD FLIGHT FORM -->
	        <div class="card form-panel">
	          <div class="panel-head">
	            <span class="panel-icon">✈️</span>
	            <div>
	              <h3>Insert New Flight</h3>
	              <p class="muted">Add a new domestic or regional flight route</p>
	            </div>
	          </div>

	          <form id="addFlightForm" class="form" onsubmit="Admin.createFlight(event)">
	            <label>Destination City
	              <select name="destinationId" id="flightDestSelect" required>
	                <option value="">Select destination…</option>
	              </select>
	            </label>

	            <div class="row">
	              <label>Airline
	                <input name="airline" list="airlinePresets" placeholder="e.g. IndiGo" required />
	                <datalist id="airlinePresets">
	                  <option value="IndiGo"></option>
	                  <option value="Air India"></option>
	                  <option value="Vistara"></option>
	                  <option value="SpiceJet"></option>
	                  <option value="Akasa Air"></option>
	                </datalist>
	              </label>
	              <label>Departure City
	                <input name="departureCity" placeholder="e.g. Mumbai, Delhi, Bangalore" required />
	              </label>
	            </div>

	            <div class="row">
	              <label>Fare Price (₹)
	                <input name="price" type="number" min="100" step="50" placeholder="e.g. 4500" required />
	              </label>
	              <label>Departure Date & Time
	                <input name="departureTime" type="datetime-local" id="flightDateTime" required />
	              </label>
	            </div>

	            <button class="btn primary block" type="submit" id="btnSubmitFlight" style="margin-top:8px">
	              ➕ Add Flight Route
	            </button>
	          </form>
	        </div>

	        <!-- RECENT FLIGHTS LIST -->
	        <div class="card list-panel">
	          <div class="panel-head between">
	            <div>
	              <h3>Active Flight Routes</h3>
	              <p class="muted">Live routes registered in MySQL database</p>
	            </div>
	            <input type="text" id="flightSearchInput" placeholder="Filter flights…" 
	                   oninput="Admin.filterFlights(this.value)" 
	                   style="padding:6px 12px;border-radius:8px;border:1px solid var(--border);font-size:13px;width:180px;background:var(--bg-elev);color:var(--text)" />
	          </div>

	          <div id="flightsTableWrap" class="table-wrap">
	            <p class="muted" style="padding:16px">Loading flights…</p>
	          </div>
	        </div>
	      </div>

	      <!-- SPEND REPORT -->
	      <div class="section-head" style="margin-top:36px">
	        <div>
	          <h3>User Spend & Booking Audit</h3>
	          <p class="muted">Cross-table aggregate of bookings and expenditures per user</p>
	        </div>
	      </div>
	      <div id="adminSpend" class="card" style="padding:20px;overflow-x:auto">
	        <p class="muted">Loading report…</p>
		  </div>  
	`;
		// Set default departure time to tomorrow 10:00 AM
		const tomorrow = new Date();
		tomorrow.setDate(tomorrow.getDate() + 1);
		tomorrow.setHours(10, 0, 0, 0);
		const dateStr = tomorrow.toISOString().slice(0, 16);
		const dtInput = document.getElementById('flightDateTime');
		if (dtInput) dtInput.value = dateStr;

		await Promise.all([
			loadDestinations(),
			loadStats(),
			loadFlights(),
			loadSpend()
		]);
	}

	async function loadDestinations() {
		try {
			cachedDestinations = await API.public.destinations();
			const sel = document.getElementById('flightDestSelect');
			if (!sel) return;
			sel.innerHTML = '<option value="">Select destination…</option>' +
				cachedDestinations.map(d => `<option value="${d.destinationId}">${d.name} (${d.state || d.region})</option>`).join('');
		} catch (e) {
			console.error('Failed to load destinations', e);
		}
	}

	async function loadStats() {
		const el = document.getElementById('adminMetrics');
		if (!el) return;
		try {
			const stats = await API.admin.stats();
			el.innerHTML = `
	        <div class="metric-card">
	          <div class="metric-icon">👥</div>
	          <div class="metric-info">
	            <span class="metric-label">Users</span>
	            <span class="metric-value">${stats.users}</span>
	          </div>
	        </div>
	        <div class="metric-card">
	          <div class="metric-icon">📦</div>
	          <div class="metric-info">
	            <span class="metric-label">Total Bookings</span>
	            <span class="metric-value">${stats.bookings}</span>
	          </div>
	        </div>
	        <div class="metric-card">
	          <div class="metric-icon">✈️</div>
	          <div class="metric-info">
	            <span class="metric-label">Flight Routes</span>
	            <span class="metric-value">${stats.flights}</span>
	          </div>
	        </div>
	        <div class="metric-card">
	          <div class="metric-icon">🏨</div>
	          <div class="metric-info">
	            <span class="metric-label">Hotels</span>
	            <span class="metric-value">${stats.hotels}</span>
	          </div>
	        </div>
	        <div class="metric-card highlight">
	          <div class="metric-icon">💰</div>
	          <div class="metric-info">
	            <span class="metric-label">Gross Revenue</span>
	            <span class="metric-value">${UI.money(stats.revenue || 0)}</span>
	          </div>
	        </div>
	      `;
		} catch (e) {
			el.innerHTML = `<p class="muted">Stats unavailable: ${e.message}</p>`;
		}
	}

	async function loadFlights() {
		const wrap = document.getElementById('flightsTableWrap');
		if (!wrap) return;
		try {
			flightsCache = await API.admin.flights(60);
			renderFlightsTable(flightsCache);
		} catch (e) {
			wrap.innerHTML = `<p class="muted">Failed to load flights: ${e.message}</p>`;
		}
	}

	function renderFlightsTable(list) {
		const wrap = document.getElementById('flightsTableWrap');
		if (!wrap) return;
		if (!list || !list.length) {
			wrap.innerHTML = `<p class="muted" style="padding:20px;text-align:center">No flights found.</p>`;
			return;
		}

		wrap.innerHTML = `
	      <table class="data-table">
	        <thead>
	          <tr>
	            <th>ID</th>
	            <th>Airline</th>
	            <th>Route</th>
	            <th>Departure</th>
	            <th>Price</th>
	            <th>Action</th>
	          </tr>
	        </thead>
	        <tbody>
	          ${list.map(f => {
			const dep = f.departure_time ? f.departure_time.replace('T', ' ').slice(0, 16) : '—';
			return `
	              <tr id="flight-row-${f.flight_id}">
	                <td><span class="id-badge">#${f.flight_id}</span></td>
	                <td><span class="airline-badge">${f.airline}</span></td>
	                <td><b>${f.departure_city}</b> → ${f.destination_name || 'Dest #' + f.destination_id}</td>
	                <td><span class="time-text">${dep}</span></td>
	                <td><span class="price-text">${UI.money(f.price)}</span></td>
	                <td>
	                  <button class="btn danger-icon" title="Delete flight" onclick="Admin.deleteFlight(${f.flight_id})">🗑️</button>
	                </td>
	              </tr>
	            `;
		}).join('')}
	        </tbody>
	      </table>
	    `;
	}

	function filterFlights(query) {
		const q = (query || '').toLowerCase().trim();
		if (!q) {
			renderFlightsTable(flightsCache);
			return;
		}
		const filtered = flightsCache.filter(f =>
			(f.airline && f.airline.toLowerCase().includes(q)) ||
			(f.departure_city && f.departure_city.toLowerCase().includes(q)) ||
			(f.destination_name && f.destination_name.toLowerCase().includes(q)) ||
			String(f.flight_id).includes(q)
		);
		renderFlightsTable(filtered);
	}

	async function createFlight(e) {
		e.preventDefault();
		const form = e.target;
		const btn = document.getElementById('btnSubmitFlight');
		const original = btn.innerHTML;
		btn.disabled = true;
		btn.innerHTML = '<span class="spinner"></span> Adding…';

		try {
			const data = Object.fromEntries(new FormData(form));
			data.destinationId = Number(data.destinationId);
			data.price = parseFloat(data.price);
			if (data.departureTime) {
				data.departureTime = data.departureTime.replace('T', ' ') + ':00';
			}

			const res = await API.admin.createFlight(data);
			UI.toast(res.message || 'Flight route added to database!', 'success');
			form.reset();
			// restore default date
			const tomorrow = new Date();
			tomorrow.setDate(tomorrow.getDate() + 1);
			tomorrow.setHours(10, 0, 0, 0);
			document.getElementById('flightDateTime').value = tomorrow.toISOString().slice(0, 16);

			await Promise.all([loadStats(), loadFlights()]);
		} catch (err) {
			UI.toast('Failed to add flight: ' + err.message, 'error');
		} finally {
			btn.disabled = false;
			btn.innerHTML = original;
		}
	}

	async function deleteFlight(id) {
		if (!confirm(`Are you sure you want to delete Flight #${id}?`)) return;
		try {
			const res = await API.admin.deleteFlight(id);
			UI.toast(res.message || 'Flight deleted', 'info');
			flightsCache = flightsCache.filter(f => f.flight_id !== id);
			const row = document.getElementById(`flight-row-${id}`);
			if (row) row.remove();
			loadStats();
		} catch (err) {
			UI.toast('Delete failed: ' + err.message, 'error');
		}
	}

	async function loadSpend() {
		const el = document.getElementById('adminSpend');
		if (!el) return;
		try {
			const spend = await API.analytics.userSpend();
			if (!spend || !spend.length) {
				el.innerHTML = '<p class="muted">No spend records found.</p>';
				return;
			}
			el.innerHTML = `
	        <table class="data-table">
	          <thead>
	            <tr>
	              <th>User ID</th>
	              <th>Username</th>
	              <th>Role</th>
	              <th>Bookings</th>
	              <th>Total Spent</th>
	            </tr>
	          </thead>
	          <tbody>
	            ${spend.map(r => `
	              <tr>
	                <td><span class="id-badge">#${r.userId}</span></td>
	                <td><b>${r.username}</b></td>
	                <td><span class="role-badge ${r.role}">${r.role}</span></td>
	                <td>${r.bookings}</td>
	                <td><b>${UI.money(r.totalSpent)}</b></td>
	              </tr>
	            `).join('')}
	          </tbody>
	        </table>
	      `;
		} catch (e) {
			el.innerHTML = `<p class="muted">Failed: ${e.message}</p>`;
		}
	}

	function refreshStats() {
		loadStats();
		loadFlights();
		loadSpend();
		UI.toast('Refreshed data', 'info');
	}

	return {
		render,
		createFlight,
		deleteFlight,
		filterFlights,
		refreshStats
	};
})();
