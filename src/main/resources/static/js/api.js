const API = (() => {
  function getCookie(name) {
    const match = document.cookie.match(new RegExp('(?:^|; )' + name + '=([^;]*)'));
    return match ? decodeURIComponent(match[1]) : null;
  }

  async function request(path, { method = 'GET', body, headers = {} } = {}) {
    const opts = { method, credentials: 'same-origin', headers: { ...headers } };
    if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method.toUpperCase())) {
      const xsrf = getCookie('XSRF-TOKEN');
      if (xsrf) opts.headers['X-XSRF-TOKEN'] = xsrf;
    }
    if (body !== undefined) {
      opts.headers['Content-Type'] = 'application/json';
      opts.body = typeof body === 'string' ? body : JSON.stringify(body);
    }
    const res = await fetch(path, opts);
    const ct = res.headers.get('content-type') || '';
    let payload;
    if (ct.includes('application/json')) payload = await res.json().catch(() => null);
    else payload = await res.text();

    if (!res.ok) {
      const msg = (payload && (payload.message || payload.error)) || payload || `HTTP ${res.status}`;
      const err = new Error(typeof msg === 'string' ? msg : JSON.stringify(msg));
      err.status = res.status;
      throw err;
    }
    return payload;
  }

  return {
    get: (p) => request(p),
    post: (p, b) => request(p, { method: 'POST', body: b }),
    put: (p, b) => request(p, { method: 'PUT', body: b }),
    delete: (p) => request(p, { method: 'DELETE' }),

    auth: {
      login: (b) => request('/api/auth/login', { method: 'POST', body: b }),
      register: (b) => request('/api/auth/register', { method: 'POST', body: b }),
      me: () => request('/api/auth/me'),
      update: (b) => request('/api/auth/me', { method: 'PUT', body: b }),
      logout: () => request('/api/auth/logout', { method: 'POST' })
    },
    public: {
      destinations: () => request('/api/public/destinations'),
      hotels: (qs = '') => request('/api/public/hotels' + (qs ? '?' + qs : '')),
      activities: (id) => request(`/api/public/activities/${id}`),
      flights: (id) => request(`/api/public/flights/${id}`),
      stats: () => request('/api/public/stats')
    },
    bookings: {
      list: () => request('/api/bookings'),
      create: (b) => request('/api/bookings', { method: 'POST', body: b }),
      cancel: (id) => request(`/api/bookings/${id}/cancel`, { method: 'PATCH' })
    },
    flightBookings: {
      create: (b) => request('/api/flight-bookings', { method: 'POST', body: b }),
      list: () => request('/api/flight-bookings'),
      cancel: (id) => request(`/api/flight-bookings/${id}/cancel`, { method: 'PATCH' })
    },
    activityBookings: {
      create: (b) => request('/api/activity-bookings', { method: 'POST', body: b }),
      list: () => request('/api/activity-bookings'),
      cancel: (id) => request(`/api/activity-bookings/${id}/cancel`, { method: 'PATCH' })
    },
    ai: {
      query: (message) => request('/api/ai/query', { method: 'POST', body: { message } })
    },
    analytics: {
      destinationStats: () => request('/api/analytics/destination-stats'),
      premiumHotels: () => request('/api/analytics/premium-hotels'),
      aboveAvg: () => request('/api/analytics/above-destination-average'),
      fiveStar: () => request('/api/analytics/destinations-with-5star'),
      userSpend: () => request('/api/analytics/user-spend'),
      hotelsWithDest: (qs = '') => request('/api/analytics/hotels-with-destination' + (qs ? '?' + qs : ''))
    },
    payments: {
      list: () => request('/api/payments'),
      forBooking: (id) => request('/api/payments/booking/' + id)
    },
    admin: {
      stats: () => request('/api/admin/stats'),
      flights: (limit = 100) => request(`/api/admin/flights?limit=${limit}`),
      createFlight: (b) => request('/api/admin/flights', { method: 'POST', body: b }),
      deleteFlight: (id) => request(`/api/admin/flights/${id}`, { method: 'DELETE' })
    },
    agent: {
      stats: () => request('/api/agent/stats'),
      hotels: (limit = 100) => request(`/api/agent/hotels?limit=${limit}`),
      createHotel: (b) => request('/api/agent/hotels', { method: 'POST', body: b }),
      deleteHotel: (id) => request(`/api/agent/hotels/${id}`, { method: 'DELETE' }),
      activities: (limit = 100) => request(`/api/agent/activities?limit=${limit}`),
      createActivity: (b) => request('/api/agent/activities', { method: 'POST', body: b }),
      deleteActivity: (id) => request(`/api/agent/activities/${id}`, { method: 'DELETE' })
    }
  };
})();