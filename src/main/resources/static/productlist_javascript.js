/* =====================================================================
   productlist.js — Spring Boot REST edition
   Pairs with guestproductlist2.html
   ===================================================================== */

const APP_CTX = (() => {
  const p = window.location.pathname;
  const i = p.indexOf('/Resources/');
  if (i > 0) return p.substring(0, i);
  const parts = p.split('/').filter(Boolean);
  return parts.length ? '/' + parts[0] : '';
})();

const CART_KEY = 'agriCartItems';

let isGuestUser = true;
let PRODUCTS = [];
let CART = [];          // [{ cropId, sellerId, farmerName, quantity, unitPrice, unit, img }]
let HIDE_ZERO = false;

/* ---------------- Bootstrap ---------------- */
document.addEventListener('DOMContentLoaded', async () => {
  await checkUserSession();
  await loadCatalogProducts();
  bindEvents();
  restoreCart();
  render();
  renderCart();
});

async function checkUserSession() {
  isGuestUser = true;
  try {
    const res = await fetch('/api/user/current', {
      method: 'GET',
      credentials: 'same-origin',
      headers: {'Accept': 'application/json'}
    });

    if (!res.ok) {
      // 401 is the expected case for a real guest — log quietly.
      console.warn('[session] /api/user/current →', res.status);
      updateSessionIndicator(null);
      return;
    }

    const contentType = res.headers.get('content-type') || '';
    if (!contentType.includes('application/json')) {
      console.warn('[session] unexpected content-type:', contentType);
      updateSessionIndicator(null);
      return;
    }

    const user = await res.json();
    if (user != null && user.userid) {
      alert("active user: "+user.userid);
      isGuestUser = false;
      updateSessionIndicator(user);
      console.info('[session] signed in as', user.userId, 'role=' + (user.role || '?'));
    } else {
      console.warn('[session] 200 but no userId in payload:', user);
      updateSessionIndicator(null);
    }
  } catch (e) {
    console.error('[session] fetch threw:', e);
    updateSessionIndicator(null);
    isGuestUser = true;
  }
}

function updateSessionIndicator(user) {
  const bar = document.querySelector('.appbar-inner');
  if (!bar) return;
  let sessionindicator = document.getElementById('session-indicator');
  if (!sessionindicator) {
    sessionindicator = document.createElement('div');
    sessionindicator.id = 'session-indicator';
    sessionindicator.style.cssText = 'font-size:.85rem;color:#b7c3d6;margin-left:12px;';
    bar.appendChild(sessionindicator);
  }
  if (!user) {
    sessionindicator.textContent = 'Guest';
    return;
  }
  sessionindicator.textContent = `Signed in: ${user.currentusername || user.userId} (${user.role || ''})`;
}

/* ---------------- 2. Catalog fetch ---------------- */
async function loadCatalogProducts() {
  try {
    const res = await fetch("/api/products/catalog", { method: 'GET' });
    if (!res.ok){
      throw new Error('HTTP ' + res.status);
    } else{
      const contentType = res.headers.get("content-type");
      console.log("response arrived");
      console.log(contentType);
    }
    const data = await res.json();
    console.log(data);
    console.log("is array: "+Array.isArray(data))
    PRODUCTS = Array.isArray(data) ? data : [];
    populateRegionFilter();
  } catch (err) {
    console.error('Error fetching catalog:', err);
    PRODUCTS = [];
  }
}

function populateRegionFilter() {
  const sel = document.getElementById('region');
  if (!sel) return;
  fetch('/api/products/regions').then(res => res.json()).then(regions => {
    const opts = ['<option value="">All regions</option>'];
    (regions || []).forEach(r => { if (r) opts.push(`<option value="${escapeHtml(r)}">${escapeHtml(r)}</option>`); });
    sel.innerHTML = opts.join(''); }).catch(err => console.error('Failed to load regions:', err));
}

/* ---------------- Helpers ---------------- */
function inr(n) { return '₹' + Number(n || 0).toLocaleString('en-IN'); }
function escapeHtml(s) {
  return String(s == null ? '' : s).replace(/[&<>"']/g, c => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
  ));
}
function productImageUrl(cropId) {
  return `/api/products/image/${encodeURIComponent(cropId)}`;
}

/* ---------------- 3. Filters + toolbar ---------------- */
function bindEvents() {
  ['search', 'category', 'region', 'availability', 'sort'].forEach(id => {
    const el = document.getElementById(id);
    if (el) el.addEventListener('input', render);
  });

  const resetBtn = document.getElementById('reset');
  if (resetBtn) resetBtn.addEventListener('click', () => {
    ['search', 'category', 'region', 'availability'].forEach(id => {
      const el = document.getElementById(id); if (el) el.value = '';
    });
    const sortEl = document.getElementById('sort'); if (sortEl) sortEl.value = 'price-asc';
    HIDE_ZERO = false;
    updateToggleZeroBtn();
    render();
  });

  const tz = document.getElementById('toggle-zero');
  if (tz) tz.addEventListener('click', () => {
    HIDE_ZERO = !HIDE_ZERO;
    updateToggleZeroBtn();
    render();
  });

  const openCartBtn = document.getElementById('open-cart');
  if (openCartBtn) openCartBtn.addEventListener('click', () => {
    document.getElementById('cart')?.classList.add('open');
  });
  const closeCartBtn = document.getElementById('close-cart');
  if (closeCartBtn) closeCartBtn.addEventListener('click', () => {
    document.getElementById('cart')?.classList.remove('open');
  });
  const checkoutBtn = document.getElementById('checkout');
  if (checkoutBtn) checkoutBtn.addEventListener('click', proceedToCheckout);
  const clearBtn = document.getElementById('clear-cart');
  if (clearBtn) clearBtn.addEventListener('click', () => {
    CART = [];
    persistCart();
    renderCart();
    render();
  });
}

function updateToggleZeroBtn() {
  const tz = document.getElementById('toggle-zero');
  if (!tz) return;
  tz.classList.toggle('primary', HIDE_ZERO);
  tz.textContent = HIDE_ZERO ? 'Show zero-stock' : 'Hide zero-stock';
}

/* ---------------- 4. Grid render ---------------- */
function render() {
  const grid = document.getElementById('grid');
  const empty = document.getElementById('empty');
  const countEl = document.getElementById('count');
  const summary = document.getElementById('summary');
  if (!grid) return;

  const q= (document.getElementById('search')?.value || '').trim().toLowerCase();
  const cat   = document.getElementById('category')?.value || '';
  const region= document.getElementById('region')?.value || '';
  const avail = document.getElementById('availability')?.value || '';
  const sort  = document.getElementById('sort')?.value || 'price-asc';

  let list = PRODUCTS.slice();
  if (q)    list = list.filter(p => String(p.cropId || '').toLowerCase().includes(q));//currently the crop id used as the crop name label
  if (cat)  list = list.filter(p => String(p.categoryId || '').toLowerCase() === cat.toLowerCase());
  if (HIDE_ZERO || avail === 'in')  list = list.filter(p => Number(p.unitsAvailable || 0) > 0);
  if (avail === 'out') list = list.filter(p => Number(p.unitsAvailable || 0) === 0);
  if (region) {
    list = list.filter(p =>
      (p.region && String(p.region).toLowerCase() === region.toLowerCase()) ||
      (p.farmerdetails || []).some(f => String(f.location || '').toLowerCase() === region.toLowerCase())
    );
  }

  list.sort((a, b) => {
    switch (sort) {
      case 'price-asc':  return (a.minPricePerUnit || 0) - (b.minPricePerUnit || 0);
      case 'price-desc': return (b.minPricePerUnit || 0) - (a.minPricePerUnit || 0);
      case 'name-asc':   return String(a.cropId || '').localeCompare(String(b.cropId || ''));
      case 'name-desc':  return String(b.cropId || '').localeCompare(String(a.cropId || ''));
      case 'qty-asc':    return (a.unitsAvailable || 0) - (b.unitsAvailable || 0);
      case 'qty-desc':   return (b.unitsAvailable || 0) - (a.unitsAvailable || 0);
      case 'cat-asc':    return String(a.categoryId || '').localeCompare(String(b.categoryId || ''));
      default: return 0;
    }
  });

  if (countEl) countEl.textContent = `${list.length} product${list.length === 1 ? '' : 's'}`;

  if (summary) {
    const chips = [];
    if (q)      chips.push(`<span class="chip">Search: ${escapeHtml(q)}</span>`);
    if (cat)    chips.push(`<span class="chip">Category: ${escapeHtml(cat)}</span>`);
    if (region) chips.push(`<span class="chip">Region: ${escapeHtml(region)}</span>`);
    if (avail)  chips.push(`<span class="chip">${avail === 'in' ? 'In stock' : 'Out of stock'}</span>`);
    if (HIDE_ZERO) chips.push('<span class="chip">Zero-stock hidden</span>');
    summary.innerHTML = chips.join('');
  }

  grid.innerHTML = '';
  if (!list.length) {
    if (empty) empty.style.display = '';
    return;
  }
  if (empty) empty.style.display = 'none';

  list.forEach(p => grid.appendChild(buildCard(p)));
}

function buildCard(p) {
  const out     = Number(p.unitsAvailable || 0) <= 0;
  const unit    = p.unitType || 'kg';
  const minP    = Number(p.minPricePerUnit || 0);
  const maxP    = Number(p.maxPricePerUnit || 0);
  const priceTxt = (minP && maxP) ? `${inr(minP)} - ${inr(maxP)}` : (minP ? `${inr(minP)}+` : 'Ask price');
  //const priceTxt = p.priceperunit;

  const card = document.createElement('div');
  card.className = 'card';
  card.innerHTML = `
    <div class="image-wrap">
      <img alt="${escapeHtml(p.cropId)}"
           src="${escapeHtml(productImageUrl(p.cropId))}"
           onerror="this.src='https://placehold.co/300x200?text=Agricultural+Waste'">
    </div>
    <div class="card-head">
      <span class="tag">${escapeHtml(p.categoryId || 'General')}</span>
      <span class="availability ${out ? 'out' : ''}">
        ${escapeHtml(String(p.unitsAvailable ?? 0))} ${escapeHtml(unit)}
      </span>
    </div>
    <div class="title">${escapeHtml(p.cropId)}</div>
    <div class="meta">
      <span class="unit">Unit: ${escapeHtml(unit)}</span>
      <span class="price">${escapeHtml(priceTxt)}</span>
    </div>
    <div class="actions">
      <button class="btn primary" data-suppliers="${escapeHtml(p.cropId)}"
              ${out ? 'disabled' : ''}>View Suppliers &amp; Buy</button>
    </div>`;

  card.querySelector('[data-suppliers]').addEventListener('click', () => {
    openSupplierModal(p.cropId);
  });
  return card;
}

/* ---------------- 5. Supplier modal ---------------- */
function openSupplierModal(cropId) {
  let backdrop = document.querySelector('.modal-backdrop');
  if (!backdrop) {
    backdrop = document.createElement('div');
    backdrop.className = 'modal-backdrop';
    document.body.appendChild(backdrop);
  }

  const modal = document.createElement('div');
  modal.className = 'modal';
  modal.innerHTML = `
    <div class="mhead">
      <strong style="text-transform:capitalize;">${escapeHtml(cropId)} — Suppliers</strong>
      <button class="close-x" aria-label="Close">×</button>
    </div>
    <div class="mbody">
      <div id="farmer-list" class="farmer-list">
        <div class="farmer-row" style="font-weight:700;color:#2a3952;">
          <div>Farmer</div><div>Region</div><div>Price</div><div>Available</div><div>Action</div>
        </div>
        <div class="farmer-row"><div colspan="5" style="color:#6b7785;">Loading suppliers…</div></div>
      </div>
    </div>
    <div class="mfooter">
      <div style="color:#5d6a7f;">Contact details are hidden until you log in.</div>
      <div><button class="btn" type="button" id="modal-close-btn">Close</button></div>
    </div>`;
  backdrop.innerHTML = '';
  backdrop.appendChild(modal);
  backdrop.classList.add('show');

  const close = () => backdrop.classList.remove('show');
  modal.querySelector('.close-x').addEventListener('click', close);
  modal.querySelector('#modal-close-btn').addEventListener('click', close);
  backdrop.addEventListener('click', e => { if (e.target === backdrop) close(); });

  fetch(`/api/products/farmers/${cropId}`, { method: 'GET' })
    .then(res => {
      if (!res.ok) throw new Error('HTTP ' + res.status);
      return res.json();
    })
    .then(farmers => renderFarmerRows(cropId, Array.isArray(farmers) ? farmers : []))
    .catch(err => {
      console.error('Error fetching farmers:', err);
      const fl = document.getElementById('farmer-list');
      if (fl) fl.insertAdjacentHTML('beforeend',
        '<div class="farmer-row"><div style="color:#b3261e;">Failed to load suppliers.</div></div>');
    });
}

function renderFarmerRows(cropId, farmers) {
  const fl = document.getElementById('farmer-list');
  if (!fl) return;
  if (farmers.length === 0) {
    fl.insertAdjacentHTML('beforeend',
      '<div class="farmer-row"><div style="color:#6b7785;">No suppliers available.</div></div>');
    return;
  }

  farmers.forEach(f => {
    const phoneDisplay = isGuestUser ? '🔒 Login to view contact': (f.contactNumber || '—');
    const row = document.createElement('div');
    row.className = 'farmer-row';
    row.innerHTML = `
      <div>
        <strong>${escapeHtml(f.farmerName)}</strong><br>
        <small>${escapeHtml(phoneDisplay)}</small>
      </div>
      <div>${escapeHtml(f.location || '')}</div>
      <div><span class="pill price-pill">${inr(f.pricePerUnit)} / unit</span></div>
      <div><span class="pill minq">${escapeHtml(String(f.noOfUnitsAvailable ?? 0))} units</span></div>
      <div>
        <button class="btn primary" data-add>Add to Cart</button>
      </div>`;
    row.querySelector('[data-add]').addEventListener('click', () => {
      handleAddToCart(cropId, f);
    });
    fl.appendChild(row);
  });
}

/* ---------------- 6. Add to cart ---------------- */
function handleAddToCart(cropId, farmer) {
  if (isGuestUser) {
    alert('🔒 You must be logged in as an Industrial Buyer to place orders. Redirecting to Login Page…');
    window.location.href = 'loginpage.html';
    return;
  }

  const maxQty = Number(farmer.noOfUnitsAvailable || 0);
  const input  = prompt(`Enter quantity for ${farmer.farmerName} (max ${maxQty}):`, '100');
  if (input == null) return;
  const qty = parseInt(input, 10);
  if (isNaN(qty) || qty <= 0 || qty > maxQty) {
    alert('Invalid quantity entered!');
    return;
  }

  // Merge with existing line for same crop + seller
  const existing = CART.find(i =>
    String(i.cropId) === String(cropId) && String(i.sellerId) === String(farmer.farmerId));
  if (existing) {
    existing.quantity += qty;
  } else {
    CART.push({
      cropId: String(cropId),
      sellerId: String(farmer.farmerId),
      farmerName: farmer.farmerName,
      quantity: qty,
      unitPrice: Number(farmer.pricePerUnit || 0),
      unit: 'kg',
      img: productImageUrl(cropId)
    });
  }

  persistCart();
  renderCart();
  alert(`Added ${qty} kg of ${cropId} to cart.`);
}

/* ---------------- 7. Cart persistence + UI ---------------- */
function persistCart() {
  try { sessionStorage.setItem(CART_KEY, JSON.stringify(CART)); } catch (e) {}
}
function restoreCart() {
  try {
    const raw = sessionStorage.getItem(CART_KEY);
    const parsed = raw ? JSON.parse(raw) : [];
    CART = Array.isArray(parsed) ? parsed : [];
  } catch (e) { CART = []; }
}

function renderCart() {
  const body      = document.getElementById('cart-body');
  const countBadge= document.getElementById('cart-count');
  const subtotalEl= document.getElementById('subtotal');

  const count = CART.reduce((a, b) => a + Number(b.quantity || 0), 0);
  const sub   = CART.reduce((a, b) => a + Number(b.quantity || 0) * Number(b.unitPrice || 0), 0);

  if (countBadge) {
    countBadge.style.display = count > 0 ? '' : 'none';
    countBadge.textContent = String(count);
  }
  if (subtotalEl) subtotalEl.textContent = inr(sub);

  if (!body) return;
  if (!CART.length) {
    body.innerHTML = '<div style="color:#6b7785;">Cart is empty.</div>';
    return;
  }

  body.innerHTML = CART.map((it, idx) => `
    <div class="cart-item">
      <img src="${escapeHtml(it.img || '')}" alt="${escapeHtml(it.cropId)}">
      <div>
        <div class="ci-title">${escapeHtml(it.cropId)}</div>
        <div class="ci-meta">Seller: ${escapeHtml(it.farmerName || it.sellerId)}</div>
        <div class="ci-meta">${it.quantity} ${escapeHtml(it.unit || 'kg')} × ${inr(it.unitPrice)}</div>
        <button class="btn" data-remove="${idx}" style="margin-top:6px;">Remove</button>
      </div>
      <div style="font-weight:700;">${inr(it.quantity * it.unitPrice)}</div>
    </div>`).join('');

  body.querySelectorAll('[data-remove]').forEach(btn => {
    btn.addEventListener('click', () => {
      const i = parseInt(btn.getAttribute('data-remove'), 10);
      if (!isNaN(i)) {
        CART.splice(i, 1);
        persistCart();
        renderCart();
        render();
      }
    });
  });
}

/* ---------------- 8. Checkout hand-off ---------------- */
function proceedToCheckout() {
  if (!CART.length) { alert('Your cart is empty.'); return; }
  if (isGuestUser) {
    alert('🔒 Please log in as an Industrial Buyer to proceed to checkout.');
    window.location.href = 'loginpage.html';
    return;
  }
  // Normalize into the exact List<OrderItemDTO> shape Spring Boot expects
  const payload = CART.map(it => ({
    cropId: String(it.cropId),
    sellerId: String(it.sellerId),
    quantity: Number(it.quantity || 0),
    unitPrice: Number(it.unitPrice || 0)
  }));
  try { sessionStorage.setItem(CART_KEY, JSON.stringify(payload)); } catch (e) {}
  window.location.href = 'OrderCheckoutPage1.html';
}