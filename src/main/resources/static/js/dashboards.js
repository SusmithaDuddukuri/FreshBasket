import { api } from './api.js';
import { $, el, toast } from './ui.js';

function table(headings, rows) {
  const row = (cells, tag) => el('tr', {}, ...cells.map((cell) => el(tag, {}, cell)));
  return el(
    'div',
    { className: 'table' },
    el('table', {}, row(headings, 'th'), ...rows.map((r) => row(r, 'td'))),
  );
}

const stats = (...items) => $('#stats').replaceChildren(...items.map((text) => el('div', {}, text)));

const attempt = (action) => () => action().catch((error) => toast(error.message));

const STEPS = ['PLACED', 'ASSIGNED', 'OUT_FOR_DELIVERY', 'DELIVERED'];
const label = (status) => status.replaceAll('_', ' ').toLowerCase();

function tracker(status) {
  const reached = STEPS.indexOf(status);
  return el(
    'ol',
    { className: 'tracker' },
    ...STEPS.map((step, i) => el('li', { className: i <= reached ? 'done' : '' }, label(step))),
  );
}

async function account(user) {
  const orders = await api('orders');
  stats(`Signed in as ${user.name}`, `${orders.length} orders`);
  const cards = orders.map((o) =>
    el(
      'div',
      { className: 'order' },
      el('h3', {}, `Order #${o.id} · ₹${o.total}`),
      el('p', {}, o.items),
      tracker(o.status),
    ),
  );
  const shop = el('a', { href: 'shop.html', className: 'btn' }, 'Start shopping');
  $('#board').replaceChildren(...(cards.length ? cards : [el('p', {}, 'No orders yet.'), shop]));
}

async function seller() {
  const [products, orders, couriers] = await Promise.all(
    ['products', 'seller/orders', 'seller/couriers'].map((path) => api(path)),
  );
  stats(`${orders.filter((o) => o.status === 'PLACED').length} new orders`, `${products.length} products`);
  const orderRows = orders.map((o) => {
    let action = o.courier || '';
    if (o.status === 'PLACED') {
      const select = el(
        'select',
        { ariaLabel: `Delivery person for order ${o.id}` },
        ...couriers.map((c) => el('option', { value: c.email }, c.name)),
      );
      const assign = attempt(async () => {
        await api(`seller/orders/${o.id}`, { courier: select.value });
        await seller();
      });
      action = el('div', { className: 'assign' }, select, el('button', { onclick: assign }, 'Assign'));
    }
    return [`#${o.id}`, o.items, o.address, label(o.status), action];
  });
  const priceRows = products.map((p) => {
    const input = el('input', { type: 'number', min: 1, value: p.price, ariaLabel: `Price of ${p.name}` });
    const save = attempt(async () => {
      await api(`seller/products/${p.id}`, { price: Number(input.value) });
      toast('Price saved');
    });
    return [p.name, p.place, input, el('button', { onclick: save }, 'Save')];
  });
  $('#board').replaceChildren(
    el('h2', {}, 'Orders'),
    table(['Order', 'Items', 'Deliver to', 'Status', 'Delivery person'], orderRows),
    el('h2', {}, 'Prices'),
    table(['Product', 'Town', '₹ per kg', ''], priceRows),
  );
}

async function delivery() {
  const orders = await api('delivery/orders');
  stats(`${orders.filter((o) => o.status !== 'DELIVERED').length} to deliver`);
  const next = { ASSIGNED: 'Start delivery', OUT_FOR_DELIVERY: 'Mark delivered' };
  const rows = orders.map((o) => {
    const advance = attempt(async () => {
      await api(`delivery/orders/${o.id}`, {});
      await delivery();
    });
    const action = next[o.status] ? el('button', { onclick: advance }, next[o.status]) : '';
    return [`#${o.id}`, o.address, o.items, label(o.status), action];
  });
  $('#board').replaceChildren(table(['Order', 'Deliver to', 'Items', 'Status', ''], rows));
}

async function admin(user) {
  const data = await api('admin/summary');
  stats(`${data.orders} orders`, `₹${data.revenue} order value`, `${data.products} products`);
  const rows = data.users.map((person) => {
    const select = el('select', {
      ariaLabel: `Role of ${person.name}`,
      disabled: person.email === user.email,
    });
    select.append(...['CUSTOMER', 'SELLER', 'DELIVERY', 'ADMIN'].map((role) => el('option', {}, role)));
    select.value = person.role;
    select.onchange = attempt(async () => {
      await api('admin/role', { email: person.email, role: select.value });
      toast('Role updated');
    });
    return [person.name, person.email, select];
  });
  const orders = await api('seller/orders');
  const tracking = orders.map((o) => [`#${o.id}`, o.items, label(o.status), o.courier || 'Not assigned']);
  $('#board').replaceChildren(
    el('h2', {}, 'Order tracking'),
    table(['Order', 'Items', 'Status', 'Delivery person'], tracking),
    el('h2', {}, 'Users'),
    table(['Name', 'Email', 'Role'], rows),
  );
}

/** Pages and the roles allowed to open them. The server checks these again. */
export const GUARDED = {
  account: { roles: ['CUSTOMER', 'SELLER', 'DELIVERY', 'ADMIN'], render: account },
  seller: { roles: ['SELLER', 'ADMIN'], render: seller },
  delivery: { roles: ['DELIVERY'], render: delivery },
  admin: { roles: ['ADMIN'], render: admin },
};
