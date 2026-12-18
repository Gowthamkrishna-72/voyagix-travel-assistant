const Chat = (() => {
  let open = false;
  let busy = false;

  function toggle() {
    open = !open;
    const panel = document.getElementById('chatPanel');
    panel.classList.toggle('open', open);
    panel.setAttribute('aria-hidden', String(!open));
    if (open) setTimeout(() => document.getElementById('chatInput').focus(), 250);
  }

  function bubble(role, html) {
    const div = document.createElement('div');
    div.className = 'msg ' + role;
    div.innerHTML = `<div class="bubble">${html}</div>`;
    const body = document.getElementById('chatBody');
    body.appendChild(div);
    body.scrollTo({ top: body.scrollHeight, behavior: 'smooth' });
    return div;
  }

  function typing() {
    return bubble('bot', `<span class="typing-dots"><span></span><span></span><span></span></span>`);
  }

  async function send(e) {
    if (e) e.preventDefault();
    if (busy) return;

    const input = document.getElementById('chatInput');
    const text = input.value.trim();
    if (!text) return;

    if (!Auth.current) {
      bubble('bot', 'Please sign in first — I only answer authenticated users for security reasons. <button class="btn primary" style="margin-top:8px" onclick="Auth.openModal(\'login\')">Sign in</button>');
      return;
    }

    input.value = '';
    bubble('user', escapeHtml(text));
    busy = true;
    const loader = typing();

    try {
      const res = await API.ai.query(text);
      loader.remove();

      if (res.denied) {
        bubble('deny', `🚫 ${escapeHtml(res.reply || 'Access denied by security policy.')}`);
      } else {
        bubble('bot', formatReply(res));
      }
    } catch (err) {
      loader.remove();
      bubble('deny', '⚠️ ' + escapeHtml(err.message));
    } finally {
      busy = false;
      document.getElementById('chatInput').focus();
    }
  }

  function formatReply(res) {
    const textHtml = escapeHtml(res.reply || 'Here you go.').replace(/\n/g, '<br>');
    const parts = [`<div>${textHtml}</div>`];
    if (res.intent) parts.push(`<div style="font-size:11px;color:var(--text-muted);margin-top:4px">intent: ${escapeHtml(res.intent)}</div>`);

    if (Array.isArray(res.data) && res.data.length) {
      const items = res.data.slice(0, 5).map(d => {
        if (d.hotelName) {
          const stars = d.starRating ? '⭐'.repeat(d.starRating) : '';
          const pool = d.swimmingPool ? '🏊 Pool' : '';
          const wifi = d.wifi ? '📶 WiFi' : '';
          const extras = [stars, pool, wifi].filter(Boolean).join(' · ');
          return `<div style="margin-bottom:6px"><b>${escapeHtml(d.hotelName)}</b> · ${escapeHtml(d.destinationName || '')} · <b>${UI.money(d.pricePerNight)}</b>${extras ? '<br><small style="color:var(--text-muted)">' + extras + '</small>' : ''}</div>`;
        }
        if (d.destination) {
          const why = Array.isArray(d.why) ? d.why.join(' · ') : '';
          return `<div style="margin-bottom:6px"><b>🌴 ${escapeHtml(d.destination)}</b> · est. <b>${UI.money(d.estimatedCost)}</b>${why ? '<br><small style="color:var(--text-muted)">' + escapeHtml(why) + '</small>' : ''}</div>`;
        }
        if (d.airline) {
          const dep = d.departure_city || d.departureCity || 'City';
          const dest = d.destination_name || d.destinationName || 'Destination';
          return `<div style="margin-bottom:6px"><b>✈️ ${escapeHtml(d.airline)}</b> (${escapeHtml(dep)} ➔ ${escapeHtml(dest)}) · <b>${UI.money(d.price)}</b></div>`;
        }
        if (d.category && (d.name || d.activityName)) {
          const actName = d.name || d.activityName;
          const dest = d.destination_name || d.destinationName || '';
          return `<div style="margin-bottom:6px"><b>🎯 ${escapeHtml(actName)}</b> (${escapeHtml(d.category)}) ${dest ? '· ' + escapeHtml(dest) : ''} · <b>${UI.money(d.price)}</b></div>`;
        }
        if (d.paymentId !== undefined) {
          const ref = d.referenceType || (d.bookingId ? 'Hotel/Combo #' + d.bookingId : d.flightBookingId ? 'Flight #' + d.flightBookingId : 'Activity #' + d.activityBookingId);
          return `<div style="margin-bottom:6px"><b>💳 Payment #${d.paymentId}</b> · ${escapeHtml(ref)} · <b>${UI.money(d.amount)}</b> · <span class="badge ${d.status === 'COMPLETED' ? 'badge-success' : ''}">${escapeHtml(d.status || 'PAID')}</span></div>`;
        }
        if (d.username) {
          return `<div style="margin-bottom:6px"><b>👤 ${escapeHtml(d.username)}</b> · spent <b>${UI.money(d.totalSpent)}</b> (${d.bookings} bookings)</div>`;
        }
        return `<div>${escapeHtml(JSON.stringify(d)).slice(0, 140)}</div>`;
      }).join('');
      parts.push(`<div class="result-block" style="margin-top:8px">${items}</div>`);
    }

    return parts.join('');
  }

  function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function bindSuggestions() {
    document.querySelectorAll('#chatSuggest button').forEach(btn => {
      btn.addEventListener('click', () => {
        document.getElementById('chatInput').value = btn.dataset.prompt;
        send();
      });
    });
  }

  return { toggle, send, bindSuggestions };
})();
