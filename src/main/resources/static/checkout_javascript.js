/* =====================================================================
   checkout.js — Spring Boot REST edition
   Pairs with OrderCheckoutPage1.html
   Contract: sessionStorage 'agriCartItems' = [{cropId, sellerId, quantity, unitPrice}]
   POST /api/orders/place?deliveryAddress=...   body = List<OrderItemDTO>
   ===================================================================== */

const APP_CTX = (() => {
  const p = window.location.pathname;
  const i = p.indexOf('/Resources/');
  if (i >= 0) return p.substring(0, i);
  const parts = p.split('/').filter(Boolean);
  return parts.length ? '/' + parts[0] : '';
})();

const CART_KEY = 'agriCartItems';

/* Business rules (align with your Spring service side) */
const PLATFORM_FEE_RATE = 0.01;   // 1% of subtotal
const GST_RATE          = 0.18;   // 18% on product subtotal
const SHIPPING_COST     = 500;    // flat logistics fee

let checkoutCart = [];            // List<OrderItemDTO>
let totals       = { subtotal: 0, platformFee: 0, gst: 0, shipping: SHIPPING_COST, total: 0 };

/* ---------------- Bootstrap ---------------- */
document.addEventListener('DOMContentLoaded', () => {
  loadCheckoutCart();
  loadBuyerDeliveryAddress();
});

/* ---------------- Utilities ---------------- */
function formatCurrency(n) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency', currency: 'INR', minimumFractionDigits: 2
  }).format(Number(n) || 0);
}
function escapeHtml(s) {
  return String(s == null ? '' : s).replace(/[&<>"']/g, c => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
  ));
}
function safeParseJSON(raw, fallback) {
  if (raw == null) return fallback;
  if (typeof raw === 'object') return raw;
  try { return JSON.parse(raw); } catch (e) { return fallback; }
}
function showMessage(text, isError = false, duration = 3000) {
  const box  = document.getElementById('message-box');
  const span = document.getElementById('message-text');
  if (!box || !span) { isError ? alert(text) : null; return; }
  span.textContent = text;
  box.classList.remove('hidden',
    'bg-green-100','border-green-400','text-green-700',
    'bg-red-100','border-red-400','text-red-700');
  box.classList.add(
    ...(isError
      ? ['bg-red-100','border-red-400','text-red-700']
      : ['bg-green-100','border-green-400','text-green-700']));
  box.style.opacity = '1';
  if (duration > 0) {
    setTimeout(() => {
      box.style.opacity = '0';
      setTimeout(() => box.classList.add('hidden'), 300);
    }, duration);
  }
}

/* ---------------- Totals ---------------- */
function calculateTotals(items) {
  let subtotal = 0;
  (items || []).forEach(it => {
    const q = Number(it.quantity || 0);
    const p = Number(it.unitPrice || 0);
    subtotal += q * p;
  });
  const platformFee = subtotal * PLATFORM_FEE_RATE;
  const gst         = subtotal * GST_RATE;
  const total       = subtotal + platformFee + gst + SHIPPING_COST;
  return { subtotal, platformFee, gst, shipping: SHIPPING_COST, total };
}

/* ---------------- Cart render ---------------- */
function loadCheckoutCart() {
  try {
    checkoutCart = safeParseJSON(sessionStorage.getItem(CART_KEY), []) || [];
  } catch (e) {
    checkoutCart = [];
  }
  if (!Array.isArray(checkoutCart)) checkoutCart = [];

  const container  = document.getElementById('seller-product-details');
  const header     = document.getElementById('products-header');
  const placeBtn   = document.getElementById('place-order-btn');
  if (!container) return;

  container.innerHTML = '';

  if (!checkoutCart.length) {
    if (header) header.textContent = 'Products in your order (0 items)';
    container.innerHTML =
      '<p class="text-center text-gray-500 py-4">Your cart is empty.</p>';
    if (placeBtn) { placeBtn.disabled = true; placeBtn.textContent = 'Place Order & Pay'; }
    document.getElementById('total-payable-value').textContent = formatCurrency(0);
    renderPriceBreakdown();
    return;
  }

  const html = checkoutCart.map((it, idx) => {
    const qty = Number(it.quantity || 0);
    const price = Number(it.unitPrice || 0);
    const lineTotal = qty * price;
    const title = it.product || it.cropId || `Item ${idx + 1}`;
    const seller = it.sellerName || it.sellerId || '';
    return `
      <div class="product-item flex justify-between items-center text-sm">
        <div class="flex-1 pr-3">
          <p class="font-medium text-gray-800">${escapeHtml(title)}</p>
          <p class="text-gray-500">Seller: ${escapeHtml(seller)} · Qty: ${qty} kg × ${formatCurrency(price)}</p>
        </div>
        <span class="font-semibold text-gray-900">${formatCurrency(lineTotal)}</span>
      </div>`;
  }).join('');

  if (header) header.textContent = `Products in your order (${checkoutCart.length} item${checkoutCart.length === 1 ? '' : 's'})`;
  container.insertAdjacentHTML('beforeend', html);

  totals = calculateTotals(checkoutCart);
  renderPriceBreakdown();

  const tp = document.getElementById('total-payable-value');
  if (tp) tp.textContent = formatCurrency(totals.total);

  if (placeBtn) {
    placeBtn.disabled = false;
    placeBtn.textContent = 'Place Order & Pay';
  }
}

function renderPriceBreakdown() {
  const container = document.getElementById('price-breakdown');
  if (!container) return;
  if (!checkoutCart.length) {
    container.innerHTML = '<p class="text-center text-gray-500">Cart is empty. No totals to show.</p>';
    return;
  }
  container.innerHTML = `
    <div class="flex justify-between"><p>Subtotal (Products):</p><span>${formatCurrency(totals.subtotal)}</span></div>
    <div class="flex justify-between"><p>Shipping / Logistics:</p><span>${formatCurrency(totals.shipping)}</span></div>
    <div class="flex justify-between text-sm text-red-600"><p>Platform Fee (1%):</p><span>+ ${formatCurrency(totals.platformFee)}</span></div>
    <div class="flex justify-between text-sm text-blue-600"><p>GST (18% on Products):</p><span>+ ${formatCurrency(totals.gst)}</span></div>`;
}

/* ---------------- Buyer address ---------------- */
async function loadBuyerDeliveryAddress() {
  try {
    const res = await fetch(`${APP_CTX}/api/user/current`, { method: 'GET' });
    if (!res.ok) return;
    const user = await res.json();
    if (user && user.userId) {
      const nameEl = document.getElementById('contact-name');
      if (nameEl && !nameEl.value) {
        nameEl.value = user.contactpersonname || '';
      }
      // Optional: pre-fill phone / address if the API returns them
      const phoneEl = document.getElementById('contact-phone');
      if (phoneEl && !phoneEl.value && user.phone)
        phoneEl.value = user.phoneno;
    }
  } catch (e) {
    /* silently ignore — guest checkout */
  }
}

/* Global — called from inline onchange handlers in the HTML */
function handleAddressChange() {
  const feedback = document.getElementById('address-feedback');
  if (!feedback) return;
  feedback.textContent = 'Address details updated.';
  feedback.classList.remove('text-gray-500');
  feedback.classList.add('text-blue-600');
  setTimeout(() => {
    feedback.textContent = 'Address is currently active.';
    feedback.classList.remove('text-blue-600');
    feedback.classList.add('text-gray-500');
  }, 1500);
}

/* ---------------- Order submission ---------------- */
function composeDeliveryAddress() {
  const get = id => (document.getElementById(id)?.value || '').trim();
  const name    = get('contact-name');
  const phone   = get('contact-phone');
  const street  = get('address-street');
  const city    = get('address-city');
  const state   = get('address-state');
  const pincode = get('address-pincode');

  if (!street || !city || !state || !pincode) {
    return { ok: false, message: 'Please fill in Street, City, State and Pincode.' };
  }
  const parts = [name, phone, street, city, state, pincode].filter(Boolean);
  return { ok: true, address: parts.join(', ') };
}

/* Global — called from inline onclick in the HTML */
async function placeOrder() {
  if (!checkoutCart.length) {
    showMessage('Cannot place order: cart is empty.', true);
    return;
  }

  const composed = composeDeliveryAddress();
  if (!composed.ok) {
    showMessage(composed.message, true);
    return;
  }

  const payload = checkoutCart.map(it => ({
    cropId: String(it.cropId || it.productId || it.product || ''),
    sellerId: String(it.sellerId || ''),
    quantity: Number(it.quantity || 0),
    unitPrice: Number(it.unitPrice || 0)
  })).filter(x => x.cropId && x.quantity > 0);

  if (!payload.length) {
    showMessage('Cart contains no valid items.', true);
    return;
  }

  const btn = document.getElementById('place-order-btn');
  const prevText = btn ? btn.textContent : '';
  if (btn) { btn.disabled = true; btn.textContent = 'Processing…'; }

  try {
    const url = `${APP_CTX}/api/orders/place?deliveryAddress=${encodeURIComponent(composed.address)}`;
    console.log(payload);
    console.log(JSON.stringify(payload));
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (res.status === 401) {
      showMessage('Session expired. Please log in again.', true, 4000);
      if (btn) { btn.disabled = false; btn.textContent = prevText || 'Place Order & Pay'; }
      return;
    }

    if (!res.ok) {
      // 🛑 Smoothly intercept the trigger rejection block
      const data = await res.json();
      if (data.error === "OUT_OF_STOCK") {
        alert(`⚠️ Checkout Failed: ${data.message}`);
        return window.location.href = "/ExistingProductsPage.html";
      }
      throw new Error(data.message || "Server error occurred");
    }

    const data = await res.json().catch(() => ({}));
    const orderId = data.orderId || data.orderID || 'N/A';

    showMessage(`🎉 Order placed successfully! Order ID: ${orderId}`, false, 4000);
    try { sessionStorage.removeItem(CART_KEY); } catch (e) {}
    if (btn) { btn.textContent = 'Order Placed'; }

    setTimeout(() => {
      window.location.href = 'OrderTrackingPage_Buyer.html';
    }, 1500);
  } catch (err) {
    console.error('Order Error:', err);
    showMessage('Failed to place order. Please try again.', true, 4000);
    if (btn) { btn.disabled = false; btn.textContent = prevText || 'Place Order & Pay'; }
  }
}