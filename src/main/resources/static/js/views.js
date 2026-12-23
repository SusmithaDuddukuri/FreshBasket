import { changeQuantity, getCart } from './cart.js';
import { photo } from './photos.js';
import { preview } from './preview.js';
import { $, el, toast, updateCount } from './ui.js';

export function productCard(product) {
  const onclick = () => {
    changeQuantity(product.id, 1);
    updateCount();
    toast('Added to cart');
  };
  const image = photo(product.name, product.emoji);
  image.classList.add('clickable');
  image.onclick = () => preview(product, onclick);
  return el(
    'div',
    { className: 'card' },
    image,
    el('h3', {}, el('a', { href: `product.html?id=${product.id}` }, product.name)),
    el('p', {}, `${product.place}: ₹${product.price} per kg`),
    el('button', { className: 'add', onclick }, 'Add 1 kg'),
  );
}

export function renderShop(products) {
  const search = $('#search');
  const category = $('#category');
  let shown = 24;
  search.value = new URLSearchParams(location.search).get('q') || '';
  category.value = new URLSearchParams(location.search).get('cat') || '';
  const draw = () => {
    const text = search.value.toLowerCase();
    const matches = products.filter(
      (p) =>
        (!category.value || p.category === category.value) &&
        `${p.name} ${p.place}`.toLowerCase().includes(text),
    );
    $('#list').replaceChildren(...matches.slice(0, shown).map(productCard));
    $('#more').hidden = matches.length <= shown;
  };
  $('#more').onclick = () => {
    shown += 24;
    draw();
  };
  search.oninput = draw;
  category.oninput = draw;
  draw();
}

const cartLines = (products) =>
  getCart().map((item) => ({ ...products.find((p) => p.id === item.id), qty: item.qty }));

function summary(lines, action) {
  const total = lines.reduce((sum, line) => sum + line.price * line.qty, 0);
  const rows = lines.map((l) => el('p', {}, el('span', {}, `${l.name} × ${l.qty}`), `₹${l.price * l.qty}`));
  return el(
    'aside',
    { className: 'summary' },
    el('h2', {}, 'Order summary'),
    ...rows,
    el('p', { className: 'total' }, el('span', {}, 'Total'), `₹${total}`),
    action,
  );
}

export function renderCart(products) {
  const lines = cartLines(products);
  if (!lines.length) {
    const shop = el('a', { href: 'shop.html', className: 'btn' }, 'Browse the shop');
    $('#cart').replaceChildren(el('div', { className: 'panel' }, el('p', {}, 'Your cart is empty.'), shop));
    return;
  }
  const step = (id, delta, label) => {
    const onclick = () => {
      changeQuantity(id, delta);
      updateCount();
      renderCart(products);
    };
    return el('button', { onclick, ariaLabel: delta > 0 ? 'Add 1 kg' : 'Remove 1 kg' }, label);
  };
  const rows = lines.map((l) =>
    el(
      'div',
      { className: 'line' },
      photo(l.name, l.emoji),
      el('div', {}, el('h3', {}, l.name), el('p', {}, `₹${l.price} per kg, ${l.place}`)),
      el('div', { className: 'stepper' }, step(l.id, -1, '−'), `${l.qty} kg`, step(l.id, 1, '+')),
      el('strong', {}, `₹${l.price * l.qty}`),
    ),
  );
  const checkout = el('a', { href: 'checkout.html', className: 'btn' }, 'Proceed to checkout');
  $('#cart').replaceChildren(
    el('div', { className: 'split' }, el('div', {}, ...rows), summary(lines, checkout)),
  );
}

export function renderSummary(products) {
  $('#summary').replaceChildren(summary(cartLines(products), el('p', {}, 'Pay cash on delivery.')));
}
