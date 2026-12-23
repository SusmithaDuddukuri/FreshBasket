// One shared rule for every popup: clicking outside it, or pressing Escape, closes it.
function closeAll(except) {
  document.querySelectorAll('.popup').forEach((popup) => {
    if (popup.parentElement !== except) popup.hidden = true;
  });
}

document.addEventListener('click', (event) => closeAll(event.target.closest('.dropdown')));
document.addEventListener('keydown', (event) => {
  if (event.key === 'Escape') closeAll();
});
