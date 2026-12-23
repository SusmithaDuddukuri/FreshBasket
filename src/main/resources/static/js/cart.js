let KEY = 'freshbasket-cart';

export const setCartOwner = (email) => {
  KEY = `freshbasket-cart:${email}`;
};

export const getCart = () => JSON.parse(localStorage.getItem(KEY) || '[]');

export const clearCart = () => localStorage.removeItem(KEY);

export function changeQuantity(id, delta) {
  const cart = getCart();
  const line = cart.find((item) => item.id === id);
  if (line) {
    line.qty += delta;
  } else {
    cart.push({ id, qty: delta });
  }
  localStorage.setItem(KEY, JSON.stringify(cart.filter((item) => item.qty > 0)));
}
