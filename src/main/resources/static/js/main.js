import { api } from './api.js';
import { clearCart, getCart, setCartOwner } from './cart.js';
import { DASHBOARDS, $, el, renderHeader, toast } from './ui.js';
import { GUARDED } from './dashboards.js';
import { startNotifications } from './notifications.js';
import { photo } from './photos.js';
import { renderFinder } from './finder.js';
import './popups.js';
import { productCard, renderCart, renderShop, renderSummary } from './views.js';

const page = document.body.dataset.page;

async function signOut() {
  await api('logout', {});
  location.href = 'signedout.html';
}

function onSubmit(selector, action) {
  const form = $(selector);
  if (!form) return;
  form.onsubmit = async (event) => {
    event.preventDefault();
    try {
      await action(Object.fromEntries(new FormData(form)));
    } catch (error) {
      toast(error.message);
    }
  };
}

async function authenticate(path, data) {
  const user = await api(path, data);
  location.href = DASHBOARDS[user.role];
}

async function placeOrder(details) {
  await api('orders', { ...details, lines: getCart() });
  clearCart();
  location.href = 'account.html';
}

async function renderCatalogue() {
  const products = await api('products');
  if (page === 'index') $('#list').replaceChildren(...products.slice(0, 8).map(productCard));
  if (page === 'shop') renderShop(products);
  if (page === 'cart') renderCart(products);
  if (page === 'finder') renderFinder(products);
  if (page === 'checkout') renderSummary(products);
  if (page === 'product') {
    const id = Number(new URLSearchParams(location.search).get('id'));
    const product = products.find((p) => p.id === id);
    $('#detail').replaceChildren(product ? productCard(product) : el('p', {}, 'Product not found.'));
  }
}

async function start() {
  const { user } = await api('me');
  if (user) setCartOwner(user.email);
  renderHeader(user, signOut);
  const guard = GUARDED[page];
  if (!user && (guard || page === 'checkout')) {
    location.replace('signin.html');
    return;
  }
  if (guard && !guard.roles.includes(user.role)) {
    location.replace(DASHBOARDS[user.role]);
    return;
  }
  if (user) startNotifications(() => guard?.render(user));
  if (guard) await guard.render(user);
  if (['index', 'shop', 'cart', 'product', 'checkout', 'finder'].includes(page)) await renderCatalogue();
}

document.querySelectorAll('[data-role]').forEach((button) => {
  const data = { email: `${button.dataset.role}@freshbasket.in`, password: 'Fresh@123' };
  button.onclick = () => authenticate('login', data).catch((error) => toast(error.message));
});

document.querySelectorAll('.reveal').forEach((box) => {
  box.onchange = () => {
    box.form.elements.password.type = box.checked ? 'text' : 'password';
  };
});
document.querySelectorAll('[data-photo]').forEach((slot) => slot.replaceWith(photo(slot.dataset.photo)));
onSubmit('#login', (data) => authenticate('login', data));
onSubmit('#register', (data) => authenticate('register', data));
onSubmit('#order', placeOrder);
start().catch((error) => toast(error.message));
