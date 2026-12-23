import { el } from './ui.js';

// To use your own picture, put it in static/images and list it here, e.g. Tomato: 'images/tomato.jpg'.
const OWN_PHOTOS = {};

// Exact Wikipedia article used for each item.
const ARTICLES = {
  Amaranth: 'Amaranthus_tricolor',
  Apple: 'Apple',
  Banana: 'Banana',
  Basil: 'Basil',
  Beans: 'Green_bean',
  Beetroot: 'Beetroot',
  Brinjal: 'Eggplant',
  Broccoli: 'Broccoli',
  Cabbage: 'Cabbage',
  Capsicum: 'Bell_pepper',
  Carrot: 'Carrot',
  Cauliflower: 'Cauliflower',
  Cherry: 'Cherry',
  Chilli: 'Chili_pepper',
  Coconut: 'Coconut',
  Coriander: 'Coriander',
  Corn: 'Sweet_corn',
  Cucumber: 'Cucumber',
  'Curry Leaves': 'Curry_tree',
  Fenugreek: 'Fenugreek',
  Garlic: 'Garlic',
  Ginger: 'Ginger',
  Gongura: 'Roselle_(plant)',
  Grapes: 'Grape',
  'Green Gram Sprouts': 'Sprouting',
  Guava: 'Guava',
  Kiwi: 'Kiwifruit',
  Lemon: 'Lemon',
  Lemongrass: 'Cymbopogon',
  Lettuce: 'Lettuce',
  Mango: 'Mango',
  Mint: 'Mentha',
  Mushroom: 'Edible_mushroom',
  Muskmelon: 'Muskmelon',
  Okra: 'Okra',
  Onion: 'Onion',
  Orange: 'Orange_(fruit)',
  Papaya: 'Papaya',
  Parsley: 'Parsley',
  Peach: 'Peach',
  Pear: 'Pear',
  Peas: 'Pea',
  Pineapple: 'Pineapple',
  Pomegranate: 'Pomegranate',
  Potato: 'Potato',
  Pumpkin: 'Pumpkin',
  Radish: 'Radish',
  Spinach: 'Spinach',
  'Spring Onion': 'Scallion',
  Strawberry: 'Strawberry',
  'Sweet Potato': 'Sweet_potato',
  Tomato: 'Tomato',
  Turmeric: 'Turmeric',
  Watermelon: 'Watermelon',
};
const KINDS = /^(Local|Organic|Farm Fresh|Premium|Hill Grown|Value) /;
const cache = new Map();

function lookup(title) {
  if (!cache.has(title)) {
    const url = `https://en.wikipedia.org/api/rest_v1/page/summary/${encodeURIComponent(title)}`;
    const request = fetch(url)
      .then((r) => r.json())
      .then((data) => data.thumbnail?.source);
    cache.set(
      title,
      request.catch(() => undefined),
    );
  }
  return cache.get(title);
}

/** Returns a box that shows the emoji until the real photo has loaded. */
export function photo(name, emoji = '') {
  const item = name.replace(KINDS, '');
  const box = el('div', { className: 'photo' }, emoji);
  const source = OWN_PHOTOS[item] ? Promise.resolve(OWN_PHOTOS[item]) : lookup(ARTICLES[item] || item);
  source.then((src) => {
    if (src) box.replaceChildren(el('img', { src, alt: item, loading: 'lazy' }));
  });
  return box;
}
