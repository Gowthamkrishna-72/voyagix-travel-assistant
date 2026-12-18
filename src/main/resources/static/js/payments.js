const Payments = (() => {
  async function renderPayments(root) {
    if (!Auth.current) {
      root.innerHTML = `<div class="card" style="padding:40px;text-align:center"><h2>Sign in to view payments</h2><button class="btn primary" onclick="Auth.openModal('login')">Sign in</button></div>`;
      return;
    }

    root.innerHTML = `<div class="section-head"><div><h2>Payments</h2><p>All transactions on your account — charges and refunds</p></div></div><div id="payList">${UI.skeletons(3)}</div>`;

    try {
      const list = await API.payments.list();
      const box = document.getElementById('payList');

      if (!list || !list.length) {
        box.innerHTML = `<div class="card" style="padding:32px;text-align:center"><h3>No payments yet</h3></div>`;
        return;
      }

      // Sort by newest first
      const sorted = [...list].sort((a, b) => (b.paymentId || 0) - (a.paymentId || 0));

      // ★ Determine labels based on role
      const isAdmin = Auth.current?.role === 'ADMIN';
      const totalLabel = isAdmin ? 'Platform Total Charged' : 'Your Total Charged';
      const refundLabel = isAdmin ? 'Platform Total Refunded' : 'Your Total Refunded';
      const netLabel = isAdmin ? 'Platform Net Paid' : 'Your Net Paid';

      // Compute summary stats
      const totalCharged = sorted
        .filter(p => p.status === 'PAID')
        .reduce((sum, p) => sum + Number(p.amount || 0), 0);
      const totalRefunded = sorted
        .filter(p => p.status === 'REFUNDED')
        .reduce((sum, p) => sum + Number(p.amount || 0), 0);
      const netPaid = totalCharged - totalRefunded;

      box.innerHTML = `
        <!-- Summary Cards -->
        <div class="hotels-grid" style="margin-bottom:22px">
          <div class="card" style="padding:18px">
            <div class="muted" style="font-size:12px;text-transform:uppercase;letter-spacing:.05em">${totalLabel}</div>
            <div style="font-size:26px;font-weight:800;color:var(--text)">${UI.money(totalCharged)}</div>
          </div>
          <div class="card" style="padding:18px">
            <div class="muted" style="font-size:12px;text-transform:uppercase;letter-spacing:.05em">${refundLabel}</div>
            <div style="font-size:26px;font-weight:800;color:var(--danger)">-${UI.money(totalRefunded)}</div>
          </div>
          <div class="card" style="padding:18px;border-color:var(--primary)">
            <div class="muted" style="font-size:12px;text-transform:uppercase;letter-spacing:.05em">${netLabel}</div>
            <div style="font-size:26px;font-weight:800;color:var(--primary)">${UI.money(netPaid)}</div>
          </div>
        </div>

        <!-- Transaction Table -->
        <div class="card" style="padding:0;overflow:hidden">
          <table style="width:100%;border-collapse:collapse;font-size:14px">
            <thead>
              <tr style="background:var(--surface-2)">
                <th style="text-align:left;padding:12px">ID</th>
                <th style="text-align:left;padding:12px">Booking</th>
                <th style="text-align:left;padding:12px">Method</th>
				<th style="text-align:left;padding:12px">Card (Last 4)</th>
                <th style="text-align:left;padding:12px">Amount</th>
                <th style="text-align:left;padding:12px">Status</th>
                <th style="text-align:left;padding:12px">Date</th>
              </tr>
            </thead>
            <tbody>
              ${sorted.map(p => {
        const isRefund = p.status === 'REFUNDED';
        const amountColor = isRefund ? 'var(--danger)' : 'var(--text)';
        const amountPrefix = isRefund ? '-' : '';
        const statusClass = isRefund ? 'CANCELLED' : (p.status === 'PAID' ? 'CONFIRMED' : 'PENDING');

        // Format the reference (either booking_id or reference_type + reference_id)
		let bookingRef = '—';
		if (p.bookingId) {
		    bookingRef = `<span style="font-weight:600;">${UI.escapeHtml(p.referenceType)} #${p.bookingId}</span>`;
		} else if (p.flightBookingId) {
		    bookingRef = `<span style="font-weight:600;">FLIGHT #${p.flightBookingId}</span>`;
		} else if (p.activityBookingId) {
		    bookingRef = `<span style="font-weight:600;">ACTIVITY #${p.activityBookingId}</span>`;
		}

        return `<tr style="border-top:1px solid var(--border)">
                  <td style="padding:12px">#${p.paymentId}</td>
                  <td style="padding:12px">${bookingRef}</td>
                  <td style="padding:12px">
                    <span style="font-weight:600; color:${isRefund ? 'var(--danger)' : 'var(--text)'}">
                      ${isRefund ? '↩ ' : ''}${UI.escapeHtml(p.method ?? '—')}
                    </span>
                  </td>
				  <td style="padding:12px; font-family:monospace;">${UI.escapeHtml(p.cardLastFourDigitsEncrypted || '—')}</td>
                  <td style="padding:12px; color:${amountColor}; font-weight:700">
                    ${amountPrefix}${UI.money(p.amount)}
                  </td>
                  <td style="padding:12px">
                    <span class="status ${statusClass}">${UI.escapeHtml(p.status)}</span>
                  </td>
                  <td style="padding:12px; color:var(--text-muted); font-size:13px">
                    ${p.paidAt ? new Date(p.paidAt).toLocaleString() : '—'}
                  </td>
                </tr>`;
      }).join('')}
            </tbody>
          </table>
        </div>`;
    } catch (err) {
      document.getElementById('payList').innerHTML = `<p class="muted">Failed: ${UI.escapeHtml(err.message)}</p>`;
    }
  }
  return { renderPayments };
})();