import { $, el } from './ui.js';
import { productCard } from './views.js';

const TASTES = [
  [
    '🍯',
    'Sweet',
    'Juicy treats for after a meal',
    ['Mango', 'Banana', 'Grapes', 'Watermelon', 'Papaya', 'Muskmelon'],
  ],
  ['🍋', 'Tangy', 'Bright and sour', ['Lemon', 'Orange', 'Tomato', 'Gongura', 'Pineapple', 'Kiwi']],
  ['🌶️', 'Spicy', 'Heat for your curry', ['Chilli', 'Ginger', 'Garlic', 'Onion', 'Radish']],
  [
    '🌿',
    'Fragrant',
    'Finish a dish with aroma',
    ['Coriander', 'Mint', 'Curry Leaves', 'Basil', 'Lemongrass'],
  ],
  [
    '🥔',
    'Earthy',
    'Hearty and filling',
    ['Potato', 'Sweet Potato', 'Beetroot', 'Mushroom', 'Carrot', 'Pumpkin'],
  ],
];

export function renderFinder(products) {
  const buttons = TASTES.map(([icon, taste, note, items]) => {
    const button = el(
      'button',
      { className: 'taste' },
      el('span', {}, icon),
      el('strong', {}, taste),
      el('small', {}, note),
    );
    button.onclick = () => {
      buttons.forEach((other) => other.classList.toggle('active', other === button));
      const matches = items.map((item) => products.find((p) => p.name === `Local ${item}`)).filter(Boolean);
      $('#found').textContent = `${taste} picks`;
      $('#list').replaceChildren(...matches.map(productCard));
    };
    return button;
  });
  $('#tastes').replaceChildren(...buttons);
  buttons[0].click();
}
