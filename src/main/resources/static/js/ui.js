import { getCart } from './cart.js';

export const $ = (selector) => document.querySelector(selector);

/** Builds an element; text is set safely, never parsed as HTML. */
export function el(tag, props = {}, ...children) {
  const node = Object.assign(document.createElement(tag), props);
  node.append(...children);
  return node;
}

export function toast(message) {
  $('#toast').textContent = message;
  $('#toast').classList.add('on');
  setTimeout(() => $('#toast').classList.remove('on'), 2200);
}

export function updateCount() {
  $('#count').textContent = getCart().reduce((sum, item) => sum + item.qty, 0);
}

export const DASHBOARDS = {
  CUSTOMER: 'account.html',
  SELLER: 'seller.html',
  DELIVERY: 'delivery.html',
  ADMIN: 'admin.html',
};

export function renderHeader(user, onSignOut) {
  const link = (href, text) =>
    el('a', { href, ariaCurrent: location.href.endsWith(href) ? 'page' : null }, text);
  const links = [
    link('index.html', 'Home'),
    link('shop.html?cat=v', 'Vegetables'),
    link('shop.html?cat=f', 'Fruits'),
    link('shop.html?cat=l', 'Greens'),
    link('shop.html?cat=h', 'Herbs'),
    link('about.html', 'About'),
    link('contact.html', 'Help'),
    el('a', { href: 'cart.html' }, 'Cart ', el('b', { id: 'count' })),
  ];
  links.splice(5, 0, link('finder.html', 'Flavour Finder'));
  if (user) {
    const menu = el(
      'div',
      { className: 'popup', hidden: true },
      el('p', {}, el('strong', {}, user.name), el('small', {}, `${user.email} · ${user.role.toLowerCase()}`)),
      el('a', { href: DASHBOARDS[user.role] }, 'My dashboard'),
      el('button', { id: 'signout', onclick: onSignOut }, 'Sign out'),
    );
    const avatar = el('button', { id: 'profile', ariaLabel: 'Profile' }, user.name.charAt(0).toUpperCase());
    avatar.onclick = () => {
      menu.hidden = !menu.hidden;
    };
    links.push(el('span', { className: 'dropdown profile' }, avatar, menu));
  } else {
    links.push(link('signin.html', 'Sign in'), link('signup.html', 'Sign up'));
  }
  $('header').replaceChildren(
    el('a', { href: 'index.html', className: 'logo' }, '🧺 FreshBasket'),
    el('nav', {}, ...links),
  );
  const search = el('input', {
    name: 'q',
    type: 'search',
    placeholder: 'Search for tomato, mango, mint…',
    ariaLabel: 'Search the store',
  });
  const form = el(
    'form',
    { className: 'site-search', action: 'shop.html' },
    search,
    el('button', {}, 'Search'),
  );
  $('header').insertBefore(form, $('header nav'));
  updateCount();
}
