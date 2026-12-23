import { api } from './api.js';
import { $, el, toast } from './ui.js';

let newest = null;

/** Adds the bell to the header and checks for new messages every 8 seconds. */
export function startNotifications(onNew) {
  const count = el('b', {});
  const list = el('div', { className: 'popup inbox', hidden: true });
  const bell = el('button', { id: 'bell', ariaLabel: 'Notifications' }, '🔔 ', count);
  bell.onclick = async () => {
    list.hidden = !list.hidden;
    if (!list.hidden) {
      await api('notifications/read', {});
      count.textContent = '';
    }
  };
  $('nav').insertBefore(el('span', { className: 'dropdown bell' }, bell, list), $('.profile'));

  const check = async () => {
    const items = await api('notifications');
    count.textContent = items.filter((n) => !n.seen).length || '';
    const messages = items.map((n) =>
      el('p', {}, n.message, el('small', {}, new Date(n.created).toLocaleString('en-IN'))),
    );
    list.replaceChildren(...(messages.length ? messages : [el('p', {}, 'No notifications yet.')]));
    const latest = items[0]?.id ?? 0;
    if (newest !== null && latest > newest) {
      toast(items[0].message);
      onNew();
    }
    newest = latest;
  };
  const safeCheck = () => check().catch(() => {});
  safeCheck();
  setInterval(safeCheck, 8000);
}
