const UI = (() => {
  function toast(message, type = 'info', ms = 3200) {
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    el.textContent = message;
    document.getElementById('toasts').appendChild(el);
    setTimeout(() => { el.style.opacity = '0'; el.style.transform = 'translateX(20px)'; }, ms - 300);
    setTimeout(() => el.remove(), ms);
  }

  function openModal(id) {
    document.getElementById(id).classList.add('open');
    document.getElementById(id).setAttribute('aria-hidden', 'false');
    document.body.style.overflow = 'hidden';
  }
  function closeModal(id) {
    document.getElementById(id).classList.remove('open');
    document.getElementById(id).setAttribute('aria-hidden', 'true');
    document.body.style.overflow = '';
  }

  function money(n) {
    if (n == null) return '—';
    return '₹' + Number(n).toLocaleString('en-IN', { maximumFractionDigits: 0 });
  }

  function hotelImage(hotel, idx = 0) {
    const gradients = [
      'linear-gradient(135deg,#6366f1,#8b5cf6)',
      'linear-gradient(135deg,#0ea5e9,#22d3ee)',
      'linear-gradient(135deg,#f97316,#ec4899)',
      'linear-gradient(135deg,#10b981,#059669)',
      'linear-gradient(135deg,#f59e0b,#ef4444)',
      'linear-gradient(135deg,#8b5cf6,#ec4899)',
      'linear-gradient(135deg,#06b6d4,#6366f1)',
      'linear-gradient(135deg,#84cc16,#059669)'
    ];

    const key = (hotel.hotelId || idx) % gradients.length;
    return gradients[key];
  }

  function destImage(dest) {
    const map = {
      Goa: 'linear-gradient(135deg,#06b6d4,#0ea5e9)',
      Manali: 'linear-gradient(135deg,#6366f1,#8b5cf6)',
      Jaipur: 'linear-gradient(135deg,#f59e0b,#ef4444)',
      Kerala: 'linear-gradient(135deg,#10b981,#059669)'
    };
    return map[dest.name] || 'linear-gradient(135deg,#8b5cf6,#ec4899)';
  }


  function skeletons(n = 6) {
    return Array.from({ length: n }).map(() =>
      `<div class="skel skel-card"></div>`).join('');
  }

  function escapeHtml(str) {
    if (str == null) return '';
    return String(str).replace(/[&<>"']/g, c => ({
      '&': '&amp;',
      '<': '&lt;',
      '>': '&gt;',
      '"': '&quot;',
      "'": '&#39;'
    }[c]));
  }

  return { toast, openModal, closeModal, money, hotelImage, destImage, skeletons, escapeHtml };
})();
