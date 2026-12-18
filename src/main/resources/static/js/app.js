/* ==================== HOME VIEW ==================== */
function destEmoji(name) {
  const map = {
    'Goa': '🏖️',
    'Manali': '🏔️',
    'Jaipur': '🏰',
    'Kerala': '🌴',
    'Udaipur': '⛵',
    'Rishikesh': '🧘',
    'Varanasi': '🪔',
    'Darjeeling': '🍵',
    'Andaman': '🏝️',
    'Shimla': '🚂',
    'Agra': '🕌',
    'Munnar': '🍃',
    'Pondicherry': '🏛️',
    'Leh Ladakh': '🏍️',
    'Mumbai': '🌆',
    'Ooty': '⛰️',
    'Amritsar': '🛕',
    'Kolkata': '🌉',
    'Coorg': '☕',
    'Jodhpur': '🏙️',
    'Khajuraho': '🗿',
    'Gokarna': '🐚',
    'Hampi': '🪨',
    'Pushkar': '🐪',
    'Alleppey': '🛶'
  };
  return map[name] || '✈️'; // Default emoji for any missing destination
}
async function renderHome(root) {
  root.innerHTML = `
    <section class="hero">
	      <div class="hero-badge">
	        <span>✦</span> Voyagix — Intelligent Travel OS
	      </div>
	      <h1>Explore The World In Style. <br/><span class="gradient-text">Intelligently Planned.</span></h1>
		  <p>Discover handpicked luxury resorts, book domestic flights, reserve local adventures, and let Voyagix AI copilot design your perfect journey.</p>

      <form class="hero-search" onsubmit="event.preventDefault(); App.heroSearch();">
        <div class="field">
          <label>📍 Destination</label>
          <select id="heroDest"><option value="">Where would you like to go?</option></select>
        </div>
        <div class="field"><label>📅 Check-in</label><input type="date" id="heroIn"/></div>
        <div class="field"><label>👥 Guests</label>
          <select id="heroGuests"><option>1 guest</option><option selected>2 guests</option><option>3 guests</option><option>4 guests</option></select>
        </div>
        <button class="btn primary" type="submit">Search Stays ➔</button>
      </form>
	  <div class="hero-tags">
	          <span class="hero-tag" onclick="Router.go('/search?destinationId=1')">🏖️ Goa Beaches</span>
	          <span class="hero-tag" onclick="Router.go('/search?destinationId=2')">🏔️ Manali Hills</span>
	          <span class="hero-tag" onclick="Router.go('/search?destinationId=3')">🏰 Jaipur Palaces</span>
	          <span class="hero-tag" onclick="Router.go('/search?destinationId=4')">🛶 Kerala Backwaters</span>
	          <span class="hero-tag" onclick="Router.go('/search?destinationId=6')">🧘 Rishikesh Yoga</span>
	          <span class="hero-tag" onclick="Router.go('/search?destinationId=9')">🏝️ Andaman Scuba</span>
	  </div>
	  <div class="hero-stats">
	    <div><strong id="statDestinations">—</strong><span>Curated Destinations</span></div>
	    <div><strong id="statHotels">—</strong><span>Verified Hotels</span></div>
	    <div><strong id="statFlights">—</strong><span>Flight Routes</span></div>
	    <div><strong id="statActivities">—</strong><span>Local Adventures</span></div>
	  </div>
    </section>

    <section class="section">
      <div class="section-head">
        <div><h2>Popular destinations</h2><p>Explore handpicked regions across India</p></div>
        <button class="btn outline" onclick="Router.go('/search')">See all stays →</button>
      </div>
      <div class="dest-grid" id="destGrid">${UI.skeletons(4)}</div>
    </section>

    <section class="section">
      <div class="section-head">
        <div><h2>Top-rated stays</h2><p>Highest rated hotels chosen by our community</p></div>
        <button class="btn outline" onclick="Router.go('/search')">Explore more →</button>
      </div>
      <div class="hotels-grid" id="topHotels">${UI.skeletons(3)}</div>
    </section>`;

  try {
    const [dests, hotels] = await Promise.all([
      Search.loadDestinations(),
      API.public.hotels()
    ]);
    // Fetch and populate live stats
    try {
      const stats = await API.public.stats();
      document.getElementById('statDestinations').textContent = stats.destinations + '+';
      document.getElementById('statHotels').textContent = stats.hotels + '+';
      document.getElementById('statFlights').textContent = stats.flights + '+';
      document.getElementById('statActivities').textContent = stats.activities + '+';
    } catch (e) {
      console.warn('Could not load live stats', e);
    }
    // Fill hero select
    const heroSel = document.getElementById('heroDest');
    dests.forEach(d => {
      const o = document.createElement('option');
      o.value = d.destinationId; o.textContent = d.name;
      heroSel.appendChild(o);
    });

    document.getElementById('destGrid').innerHTML = dests.map(d => `
	  <article class="dest-card" style="background:${UI.destImage(d)}" onclick="Router.go('/search?destinationId=${d.destinationId}')">
	    <span class="pill">${d.region}</span>
	    <span class="dest-card-emoji">${destEmoji(d.name)}</span>
	    <div class="overlay">
	      <h3>${d.name}</h3>
	      <div class="meta" style="margin-bottom: 6px;">${d.state}, ${d.country} · avg ${UI.money(d.averageBudget)}</div>
	      <div class="meta" style="font-size: 11px; opacity: 0.85; font-style: italic; margin-bottom: 4px;">"${d.description || 'Explore the beauty.'}"</div>
		  <div style="display:flex; gap:6px; font-size:10px; font-weight:700; text-transform:uppercase; margin-top: 8px;">
		    <span style="background:#ffffff; color:#0f172a; padding:4px 8px; border-radius:6px; box-shadow: 0 2px 4px rgba(0,0,0,0.2);">🗓 ${d.bestSeason}</span>
		    ${d.hasBeaches ? `<span style="background:#ffffff; color:#0f172a; padding:4px 8px; border-radius:6px; box-shadow: 0 2px 4px rgba(0,0,0,0.2);">🏖 Beaches</span>` : ''}
		  </div>
	    </div>
	  </article>
	`).join('');

    const top = [...hotels].sort((a, b) => (b.userRating || 0) - (a.userRating || 0)).slice(0, 3);
    const destMap = Object.fromEntries(dests.map(d => [d.destinationId, d.name]));
    document.getElementById('topHotels').innerHTML =
      top.map((h, i) => Search.hotelCard(h, destMap[h.destinationId], i)).join('');

  } catch (err) {
    UI.toast('Failed to load home content: ' + err.message, 'error');
  }
}

/* ==================== ANALYTICS VIEW ==================== */
async function renderAnalytics(root) {
  root.innerHTML = `
  <div class="section-head">
        <div><h2>Insights</h2><p>Live analytics powered by native SQL joins & subqueries</p></div>
      </div>
      <div class="filters" style="margin-bottom:22px">
        <!-- Added class="analytic-btn" and data-key to each button -->
        <button class="btn primary analytic-btn" data-key="destStats" onclick="App.loadAnalytic('destStats', this)">Destination stats</button>
        <button class="btn outline analytic-btn" data-key="premium" onclick="App.loadAnalytic('premium', this)">Premium hotels</button>
        <button class="btn outline analytic-btn" data-key="aboveAvg" onclick="App.loadAnalytic('aboveAvg', this)">Above avg per destination</button>
        <button class="btn outline analytic-btn" data-key="fiveStar" onclick="App.loadAnalytic('fiveStar', this)">5★ destinations</button>
        <button class="btn outline analytic-btn" data-key="userSpend" onclick="App.loadAnalytic('userSpend', this)">User spend (admin)</button>
		</div>
    <div id="analyticsOut" class="card" style="padding:22px">
      
    </div>`;

  App.loadAnalytic('destStats', document.querySelector('[data-key="destStats"]'));
}

/* ==================== ASSISTANT VIEW ==================== */
function renderAssistant(root) {
  root.innerHTML = `
    <div class="section-head">
      <div><h2>AI Assistant</h2><p>Ask anything — the same engine that powers the chat bubble</p></div>
    </div>
    <div class="card" style="padding:28px">
      <div id="inlineChatBody" style="min-height:320px;max-height:420px;overflow:auto;display:flex;flex-direction:column;gap:12px">
        <div class="msg bot"><div class="bubble">Hi! Try: "Find 4-star hotels in Goa under 5000 with a pool" or "Recommend a beach trip for 4 days".</div></div>
      </div>
      <form onsubmit="App.inlineSend(event)" style="display:flex;gap:8px;margin-top:16px">
        <input id="inlineInput" placeholder="Ask Voyagix AI…" style="flex:1;padding:12px 14px;border-radius:10px;border:1px solid var(--border);background:var(--bg-elev);color:var(--text)" autocomplete="off"/>
        <button class="btn primary" type="submit">Send</button>
      </form>
    </div>`;
}

/* ==================== APP BOOTSTRAP ==================== */
const App = (() => {
  async function heroSearch() {
    const destId = document.getElementById('heroDest')?.value;
    const checkIn = document.getElementById('heroIn')?.value;
    const guests = document.getElementById('heroGuests')?.value;

    const params = new URLSearchParams();
    if (destId) params.set('destinationId', destId);
    if (checkIn) params.set('checkIn', checkIn);
    if (guests) {
      // "2 guests" → "2"
      const n = parseInt(guests, 10);
      if (n) params.set('guests', n);
    }

    Router.go('/search' + (params.toString() ? '?' + params.toString() : ''));
  }

  async function loadAnalytic(kind, btn) {
    if (btn) {
      // Remove primary/outline classes from all buttons
      document.querySelectorAll('.analytic-btn').forEach(b => {
        b.classList.remove('primary');
        b.classList.add('outline');
      });
      // Add active style to the clicked button
      btn.classList.remove('outline');
      btn.classList.add('primary');
    }
    const box = document.getElementById('analyticsOut');
    if (!box) return;
    box.innerHTML = UI.skeletons(2);
    try {
      let data, title;
      switch (kind) {
        case 'destStats': data = await API.analytics.destinationStats(); title = 'Destination stats (JOIN + GROUP BY)'; break;
        case 'premium': data = await API.analytics.premiumHotels(); title = 'Premium hotels (scalar subquery)'; break;
        case 'aboveAvg': data = await API.analytics.aboveAvg(); title = 'Above avg per destination (correlated subquery)'; break;
        case 'fiveStar': data = await API.analytics.fiveStar(); title = 'Destinations with 5★ (EXISTS)'; break;
        case 'userSpend': data = await API.analytics.userSpend(); title = 'User spend (LEFT JOIN + GROUP BY)'; break;
      }
      box.innerHTML = `<h3>${title}</h3>` + renderDataTable(data);
    } catch (err) {
      box.innerHTML = `<p class="muted">Failed: ${err.message}</p>`;
    }
  }

  function renderDataTable(data) {
    if (!Array.isArray(data) || !data.length) return '<p class="muted">No data.</p>';
    const cols = [...new Set(data.flatMap(o => Object.keys(o)))];
    return `<div style="overflow:auto">
      <table style="width:100%;border-collapse:collapse;font-size:14px">
        <thead><tr>${cols.map(c => `<th style="text-align:left;padding:10px;border-bottom:2px solid var(--border);text-transform:capitalize">${c.replace(/([A-Z])/g, ' $1')}</th>`).join('')}</tr></thead>
        <tbody>${data.map(row => `<tr>${cols.map(c => {
      let v = row[c];
      if (typeof v === 'number' && /price|amount|budget|cheapest/i.test(c)) v = UI.money(v);
      if (typeof v === 'object') v = JSON.stringify(v);
      return `<td style="padding:10px;border-bottom:1px solid var(--border)">${v ?? '—'}</td>`;
    }).join('')}</tr>`).join('')}</tbody>
      </table></div>`;
  }

  async function inlineSend(e) {
    e.preventDefault();
    if (!Auth.current) {
      UI.toast('Sign in first', 'warn');
      return;
    }
    const input = document.getElementById('inlineInput');
    const text = input.value.trim();
    if (!text) return;
    input.value = '';

    const body = document.getElementById('inlineChatBody');
    body.insertAdjacentHTML('beforeend', `<div class="msg user"><div class="bubble">${UI.escapeHtml(text)}</div></div>`);
    body.insertAdjacentHTML('beforeend', `<div class="msg bot" id="typingInline"><div class="bubble"><span class="typing-dots"><span></span><span></span><span></span></span></div></div>`);
    body.scrollTop = body.scrollHeight;

    try {
      const res = await API.ai.query(text);
      document.getElementById('typingInline')?.remove();
      const cls = res.denied ? 'deny' : 'bot';
      body.insertAdjacentHTML('beforeend', `<div class="msg ${cls}"><div class="bubble">${UI.escapeHtml(res.reply || '—')}</div></div>`);
      if (Array.isArray(res.data) && res.data.length) {
        const html = res.data.slice(0, 5).map(d => d.hotelName
          ? `<div><b>${UI.escapeHtml(d.hotelName)}</b> · ${UI.escapeHtml(d.destinationName)} · ${UI.money(d.pricePerNight)}</div>`
          : `<div>${UI.escapeHtml(JSON.stringify(d).slice(0, 120))}</div>`).join('');
        body.insertAdjacentHTML('beforeend', `<div class="msg bot"><div class="bubble result-block">${html}</div></div>`);
      }
    } catch (err) {
      document.getElementById('typingInline')?.remove();
      body.insertAdjacentHTML('beforeend', `<div class="msg deny"><div class="bubble">${UI.escapeHtml(err.message)}</div></div>`);
    }
    body.scrollTop = body.scrollHeight;
  }

  async function init() {
    const today = new Date().toISOString().slice(0, 10);
    const heroInEl = document.getElementById('heroIn');
    if (heroInEl) heroInEl.min = today;
    const savedTheme = localStorage.getItem('theme') || 'light';
    document.documentElement.setAttribute('data-theme', savedTheme);
    document.getElementById('btnTheme').textContent = savedTheme === 'dark' ? '☀️' : '🌙';
    document.getElementById('btnTheme').addEventListener('click', () => {
      const cur = document.documentElement.getAttribute('data-theme');
      const next = cur === 'dark' ? 'light' : 'dark';
      document.documentElement.setAttribute('data-theme', next);
      localStorage.setItem('theme', next);
      document.getElementById('btnTheme').textContent = next === 'dark' ? '☀️' : '🌙';
    });
    Router.register('/', renderHome);
    Router.register('/search', Search.renderExplore);
    Router.register('/flights', Flights.renderFlights);           // ★ NEW
    Router.register('/activities', Activities.renderActivities);   // ★ NEW
    Router.register('/bookings', Bookings.renderBookings);
    Router.register('/payments', Payments.renderPayments);         // ★ NEW
    Router.register('/analytics', renderAnalytics);
    Router.register('/assistant', renderAssistant);
    Router.register('/agent', Agent.render);
    Router.register('/admin', Admin.render);
    await Auth.refresh();
    Chat.bindSuggestions();

    // Render
    Router.render();
  }

  document.addEventListener('DOMContentLoaded', init);
  return { heroSearch, loadAnalytic, inlineSend };
})();	
