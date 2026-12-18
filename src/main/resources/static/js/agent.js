/* Agent Workspace Portal — Accessible to TRAVEL_AGENT and ADMIN */
const Agent = (() => {
  let activeTab = 'hotels';
  let cachedDestinations = [];
  let hotelsCache = [];
  let activitiesCache = [];

  async function render(root) {
    if (!Auth.current || (Auth.current.role !== 'TRAVEL_AGENT' && Auth.current.role !== 'ADMIN')) {
      root.innerHTML = `
        <div class="card error-card" style="padding:48px;text-align:center;max-width:540px;margin:40px auto">
          <div style="font-size:48px;margin-bottom:12px">💼</div>
          <h2>Agent Access Required</h2>
          <p class="muted">You must be logged in as a <b>Travel Agent</b> or <b>Administrator</b> to manage hotel listings and local activities.</p>
          <div class="hint" style="margin:16px 0">Agent credentials: <code>agent / agent123</code> or <code>admin / admin123</code></div>
          <button class="btn primary" onclick="Auth.openModal('login')">Sign In</button>
        </div>`;
      return;
    }

    root.innerHTML = `
      <div class="portal-header">
        <div>
          <span class="role-tag agent">AGENT MANAGEMENT HUB</span>
          <h2>Travel Agent Workspace</h2>
          <p class="muted">List new hotel properties, register excursions and experiences, and manage inventory.</p>
        </div>
        <div class="portal-actions">
          <button class="btn outline" onclick="Agent.refreshData()">🔄 Refresh</button>
        </div>
      </div>

      <!-- AGENT STATS METRICS -->
      <div class="metrics-grid" id="agentMetrics">
        ${UI.skeletons(3)}
      </div>

      <!-- WORKSPACE TABS -->
      <div class="agent-tabs-wrap" style="margin-top:28px">
        <div class="tabs agent-tabs">
          <button class="tab active" id="tabBtnHotels" onclick="Agent.switchTab('hotels')">
            🏨 Manage Hotels
          </button>
          <button class="tab" id="tabBtnActivities" onclick="Agent.switchTab('activities')">
            🏄 Manage Activities
          </button>
        </div>
      </div>

      <!-- TAB 1: HOTELS -->
      <div id="tabContentHotels" class="tab-pane">
        <div class="portal-split">
          <!-- ADD HOTEL FORM -->
          <div class="card form-panel">
            <div class="panel-head">
              <span class="panel-icon">🏨</span>
              <div>
                <h3>Add New Hotel Property</h3>
                <p class="muted">Register accommodation in any destination</p>
              </div>
            </div>

            <form id="addHotelForm" class="form" onsubmit="Agent.createHotel(event)">
              <label>Destination Location
                <select name="destinationId" class="destSelectClass" required>
                  <option value="">Select destination…</option>
                </select>
              </label>

              <label>Hotel Name
                <input name="name" placeholder="e.g. Grand Azure Seaside Resort" required />
              </label>

              <div class="row">
                <label>Price Per Night (₹)
                  <input name="pricePerNight" type="number" min="200" step="50" placeholder="e.g. 5200" required />
                </label>
                <label>Star Category
                  <select name="starRating" required>
                    <option value="5">★★★★★ (5 Stars - Luxury)</option>
                    <option value="4" selected>★★★★☆ (4 Stars - Premium)</option>
                    <option value="3">★★★☆☆ (3 Stars - Standard)</option>
                    <option value="2">★★☆☆☆ (2 Stars - Budget)</option>
                    <option value="1">★☆☆☆☆ (1 Star - Basic)</option>
                  </select>
                </label>
				<label>Max Guests per Room
				    <input name="roomCapacity" type="number" min="1" max="10" value="2" required />
				</label>
              </div>

              <div class="row">
                <label>Initial User Rating (1.0 – 5.0)
                  <input name="userRating" type="number" min="1.0" max="5.0" step="0.1" value="4.5" required />
                </label>
              </div>

              <!-- AMENITIES -->
              <div style="margin:10px 0">
                <label style="font-weight:600;margin-bottom:8px;display:block">Included Amenities</label>
                <div class="amenities-check-grid">
                  <label class="check-box-label">
                    <input type="checkbox" name="swimmingPool" value="true" />
                    <span>🏊 Swimming Pool</span>
                  </label>
                  <label class="check-box-label">
                    <input type="checkbox" name="wifi" value="true" checked />
                    <span>📶 High-Speed WiFi</span>
                  </label>
                  <label class="check-box-label">
                    <input type="checkbox" name="breakfast" value="true" checked />
                    <span>🍳 Breakfast Included</span>
                  </label>
                </div>
              </div>

              <button class="btn primary block" type="submit" id="btnSubmitHotel">
                ➕ Register Hotel
              </button>
            </form>
          </div>

          <!-- RECENT HOTELS TABLE -->
          <div class="card list-panel">
            <div class="panel-head between">
              <div>
                <h3>Registered Hotels</h3>
                <p class="muted">Live hotel catalog in MySQL</p>
              </div>
              <input type="text" placeholder="Filter hotels…" 
                     oninput="Agent.filterHotels(this.value)"
                     style="padding:6px 12px;border-radius:8px;border:1px solid var(--border);font-size:13px;width:180px;background:var(--bg-elev);color:var(--text)" />
            </div>

            <div id="hotelsTableWrap" class="table-wrap">
              <p class="muted" style="padding:16px">Loading hotels…</p>
            </div>
          </div>
        </div>
      </div>

      <!-- TAB 2: ACTIVITIES -->
      <div id="tabContentActivities" class="tab-pane hidden">
        <div class="portal-split">
          <!-- ADD ACTIVITY FORM -->
          <div class="card form-panel">
            <div class="panel-head">
              <span class="panel-icon">🏄</span>
              <div>
                <h3>Add New Tour or Activity</h3>
                <p class="muted">Create thrilling excursions and travel experiences</p>
              </div>
            </div>

            <form id="addActivityForm" class="form" onsubmit="Agent.createActivity(event)">
              <label>Destination Location
                <select name="destinationId" class="destSelectClass" required>
                  <option value="">Select destination…</option>
                </select>
              </label>

              <label>Activity Title
                <input name="name" placeholder="e.g. Scuba Diving at Netrani Island" required />
              </label>

              <div class="row">
                <label>Category
                  <select name="category" required>
                    <option value="Water Sports">🌊 Water Sports</option>
                    <option value="Adventure">🧗 Adventure</option>
                    <option value="Sightseeing" selected>🏛️ Sightseeing</option>
                    <option value="Cultural">🎭 Cultural & Heritage</option>
                    <option value="Nature & Wildlife">🌿 Nature & Wildlife</option>
                    <option value="Food & Nightlife">🍲 Food & Nightlife</option>
                    <option value="Wellness & Yoga">🧘 Wellness & Yoga</option>
                  </select>
                </label>
                <label>Duration (Hours)
                  <input name="durationHours" type="number" min="1" max="48" value="3" required />
                </label>
              </div>

              <label>Ticket / Package Price (₹)
                <input name="price" type="number" min="0" step="50" placeholder="e.g. 1800" required />
              </label>

              <button class="btn primary block" type="submit" id="btnSubmitActivity">
                ➕ Add Tour / Activity
              </button>
            </form>
          </div>

          <!-- RECENT ACTIVITIES TABLE -->
          <div class="card list-panel">
            <div class="panel-head between">
              <div>
                <h3>Registered Activities</h3>
                <p class="muted">Experiences available for travelers to book</p>
              </div>
              <input type="text" placeholder="Filter activities…" 
                     oninput="Agent.filterActivities(this.value)"
                     style="padding:6px 12px;border-radius:8px;border:1px solid var(--border);font-size:13px;width:180px;background:var(--bg-elev);color:var(--text)" />
            </div>

            <div id="activitiesTableWrap" class="table-wrap">
              <p class="muted" style="padding:16px">Loading activities…</p>
            </div>
          </div>
        </div>
      </div>
    `;

    await Promise.all([
      loadDestinations(),
      loadStats(),
      loadHotels(),
      loadActivities()
    ]);
  }

  function switchTab(tab) {
    activeTab = tab;
    const isHotels = tab === 'hotels';
    document.getElementById('tabBtnHotels')?.classList.toggle('active', isHotels);
    document.getElementById('tabBtnActivities')?.classList.toggle('active', !isHotels);
    document.getElementById('tabContentHotels')?.classList.toggle('hidden', !isHotels);
    document.getElementById('tabContentActivities')?.classList.toggle('hidden', isHotels);
  }

  async function loadDestinations() {
    try {
      cachedDestinations = await API.public.destinations();
      document.querySelectorAll('.destSelectClass').forEach(sel => {
        sel.innerHTML = '<option value="">Select destination…</option>' +
          cachedDestinations.map(d => `<option value="${d.destinationId}">${d.name} (${d.state || d.region})</option>`).join('');
      });
    } catch (e) {
      console.error('Failed to load destinations', e);
    }
  }

  async function loadStats() {
    const el = document.getElementById('agentMetrics');
    if (!el) return;
    try {
      const stats = await API.agent.stats();
      el.innerHTML = `
        <div class="metric-card">
          <div class="metric-icon">📍</div>
          <div class="metric-info">
            <span class="metric-label">Destinations Covered</span>
            <span class="metric-value">${stats.destinations}</span>
          </div>
        </div>
        <div class="metric-card">
          <div class="metric-icon">🏨</div>
          <div class="metric-info">
            <span class="metric-label">Hotels Listed</span>
            <span class="metric-value">${stats.hotels}</span>
          </div>
        </div>
        <div class="metric-card">
          <div class="metric-icon">🏄</div>
          <div class="metric-info">
            <span class="metric-label">Activities Available</span>
            <span class="metric-value">${stats.activities}</span>
          </div>
        </div>
      `;
    } catch (e) {
      el.innerHTML = `<p class="muted">Stats unavailable: ${e.message}</p>`;
    }
  }

  // ==================== HOTELS ====================
  async function loadHotels() {
    const wrap = document.getElementById('hotelsTableWrap');
    if (!wrap) return;
    try {
      hotelsCache = await API.agent.hotels(60);
      renderHotelsTable(hotelsCache);
    } catch (e) {
      wrap.innerHTML = `<p class="muted">Failed to load hotels: ${e.message}</p>`;
    }
  }

  function renderHotelsTable(list) {
    const wrap = document.getElementById('hotelsTableWrap');
    if (!wrap) return;
    if (!list || !list.length) {
      wrap.innerHTML = `<p class="muted" style="padding:20px;text-align:center">No hotels found.</p>`;
      return;
    }

    wrap.innerHTML = `
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Hotel Name & Location</th>
            <th>Rating</th>
            <th>Amenities</th>
			<th>Capacity</th>
            <th>Price/night</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          ${list.map(h => {
      const pool = h.swimming_pool ? '<span class="amenity-tag" title="Pool">🏊</span>' : '';
      const wifi = h.wifi ? '<span class="amenity-tag" title="Free WiFi">📶</span>' : '';
      const bfast = h.breakfast ? '<span class="amenity-tag" title="Breakfast">🍳</span>' : '';
      return `
              <tr id="hotel-row-${h.hotel_id}">
                <td><span class="id-badge">#${h.hotel_id}</span></td>
                <td>
                  <b>${h.name}</b><br/>
                  <span class="muted small">${h.destination_name || 'Dest #' + h.destination_id}</span>
                </td>
                <td>
                  <span class="star-text">${'★'.repeat(h.star_rating || 3)}</span>
                  <span class="rating-badge">★ ${h.user_rating || '4.0'}</span>
                </td>
                <td><div class="amenities-row">${pool} ${wifi} ${bfast || '<span class="muted small">None</span>'}</div></td>
				<td><span class="rating-badge">👥 ${h.room_capacity || 2}</span></td>
                <td><span class="price-text">${UI.money(h.price_per_night)}</span></td>
                <td>
                  <button class="btn danger-icon" title="Delete hotel" onclick="Agent.deleteHotel(${h.hotel_id})">🗑️</button>
                </td>
              </tr>
            `;
    }).join('')}
        </tbody>
      </table>
    `;
  }

  function filterHotels(query) {
    const q = (query || '').toLowerCase().trim();
    if (!q) {
      renderHotelsTable(hotelsCache);
      return;
    }
    const filtered = hotelsCache.filter(h =>
      (h.name && h.name.toLowerCase().includes(q)) ||
      (h.destination_name && h.destination_name.toLowerCase().includes(q)) ||
      String(h.hotel_id).includes(q)
    );
    renderHotelsTable(filtered);
  }

  async function createHotel(e) {
    e.preventDefault();
    const form = e.target;
    const btn = document.getElementById('btnSubmitHotel');
    const original = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Saving…';

    try {
      const data = {
        destinationId: Number(form.destinationId.value),
        name: form.name.value.trim(),
        pricePerNight: parseFloat(form.pricePerNight.value),
        starRating: parseInt(form.starRating.value, 10),
        userRating: parseFloat(form.userRating.value),
        swimmingPool: form.swimmingPool ? form.swimmingPool.checked : false,
        wifi: form.wifi ? form.wifi.checked : false,
        breakfast: form.breakfast ? form.breakfast.checked : false,
        roomCapacity: parseInt(form.roomCapacity.value, 10) || 2
      };

      const res = await API.agent.createHotel(data);
      UI.toast(res.message || 'Hotel registered successfully!', 'success');
      form.reset();
      await Promise.all([loadStats(), loadHotels()]);
    } catch (err) {
      UI.toast('Failed to register hotel: ' + err.message, 'error');
    } finally {
      btn.disabled = false;
      btn.innerHTML = original;
    }
  }

  async function deleteHotel(id) {
    if (!confirm(`Are you sure you want to delete Hotel #${id}?`)) return;
    try {
      const res = await API.agent.deleteHotel(id);
      UI.toast(res.message || 'Hotel deleted', 'info');
      hotelsCache = hotelsCache.filter(h => h.hotel_id !== id);
      const row = document.getElementById(`hotel-row-${id}`);
      if (row) row.remove();
      loadStats();
    } catch (err) {
      UI.toast('Delete failed: ' + err.message, 'error');
    }
  }

  // ==================== ACTIVITIES ====================
  async function loadActivities() {
    const wrap = document.getElementById('activitiesTableWrap');
    if (!wrap) return;
    try {
      activitiesCache = await API.agent.activities(60);
      renderActivitiesTable(activitiesCache);
    } catch (e) {
      wrap.innerHTML = `<p class="muted">Failed to load activities: ${e.message}</p>`;
    }
  }

  function renderActivitiesTable(list) {
    const wrap = document.getElementById('activitiesTableWrap');
    if (!wrap) return;
    if (!list || !list.length) {
      wrap.innerHTML = `<p class="muted" style="padding:20px;text-align:center">No activities found.</p>`;
      return;
    }

    wrap.innerHTML = `
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Activity Name & Location</th>
            <th>Category</th>
            <th>Duration</th>
            <th>Price</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          ${list.map(a => {
      return `
              <tr id="activity-row-${a.activity_id}">
                <td><span class="id-badge">#${a.activity_id}</span></td>
                <td>
                  <b>${a.name}</b><br/>
                  <span class="muted small">${a.destination_name || 'Dest #' + a.destination_id}</span>
                </td>
                <td><span class="category-pill">${a.category || 'Sightseeing'}</span></td>
                <td><span class="time-text">${a.duration_hours || 2} hrs</span></td>
                <td><span class="price-text">${UI.money(a.price)}</span></td>
                <td>
                  <button class="btn danger-icon" title="Delete activity" onclick="Agent.deleteActivity(${a.activity_id})">🗑️</button>
                </td>
              </tr>
            `;
    }).join('')}
        </tbody>
      </table>
    `;
  }

  function filterActivities(query) {
    const q = (query || '').toLowerCase().trim();
    if (!q) {
      renderActivitiesTable(activitiesCache);
      return;
    }
    const filtered = activitiesCache.filter(a =>
      (a.name && a.name.toLowerCase().includes(q)) ||
      (a.category && a.category.toLowerCase().includes(q)) ||
      (a.destination_name && a.destination_name.toLowerCase().includes(q)) ||
      String(a.activity_id).includes(q)
    );
    renderActivitiesTable(filtered);
  }

  async function createActivity(e) {
    e.preventDefault();
    const form = e.target;
    const btn = document.getElementById('btnSubmitActivity');
    const original = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Saving…';

    try {
      const data = {
        destinationId: Number(form.destinationId.value),
        name: form.name.value.trim(),
        category: form.category.value,
        durationHours: parseInt(form.durationHours.value, 10),
        price: parseFloat(form.price.value)
      };

      const res = await API.agent.createActivity(data);
      UI.toast(res.message || 'Activity registered successfully!', 'success');
      form.reset();
      await Promise.all([loadStats(), loadActivities()]);
    } catch (err) {
      UI.toast('Failed to register activity: ' + err.message, 'error');
    } finally {
      btn.disabled = false;
      btn.innerHTML = original;
    }
  }

  async function deleteActivity(id) {
    if (!confirm(`Are you sure you want to delete Activity #${id}?`)) return;
    try {
      const res = await API.agent.deleteActivity(id);
      UI.toast(res.message || 'Activity deleted', 'info');
      activitiesCache = activitiesCache.filter(a => a.activity_id !== id);
      const row = document.getElementById(`activity-row-${id}`);
      if (row) row.remove();
      loadStats();
    } catch (err) {
      UI.toast('Delete failed: ' + err.message, 'error');
    }
  }

  function refreshData() {
    loadStats();
    loadHotels();
    loadActivities();
    UI.toast('Refreshed data', 'info');
  }

  return {
    render,
    switchTab,
    createHotel,
    deleteHotel,
    filterHotels,
    createActivity,
    deleteActivity,
    filterActivities,
    refreshData
  };
})();
