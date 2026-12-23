import { photo } from './photos.js';
import { el } from './ui.js';

/** Quick view of one product. A click on the dimmed area closes it. */
export function preview(product, onAdd) {
  const dialog = el('dialog', { className: 'preview' });
  const close = el('button', { className: 'close', ariaLabel: 'Close', onclick: () => dialog.close() }, '×');
  dialog.append(
    el(
      'div',
      {},
      close,
      photo(product.name, product.emoji),
      el('h2', {}, product.name),
      el('p', {}, `Grown in ${product.place}. ₹${product.price} per kg.`),
      el('button', { onclick: onAdd }, 'Add 1 kg'),
    ),
  );
  dialog.onclick = (event) => {
    if (event.target === dialog) dialog.close();
  };
  dialog.onclose = () => dialog.remove();
  document.body.append(dialog);
  dialog.showModal();
}
