$(function() {
  FastClick.attach(document.body);

  let lightsaberHandle = $('.lightsaber__handle');
  let lightsaber = $('.lightsaber');
  let mask = $('.mask');
  let tooltip = $('.tooltip');

  lightsaberHandle.on('click', function() {
    lightsaber.toggleClass('lightsaber--on');
    mask.toggleClass('mask--on');
    tooltip.toggleClass('puff-left');
  });

  setTimeout(function() {
    tooltip.addClass('show');
  }, 1000);
});



let active = false;

function activateToggle() {
  const blade = document.getElementById("blade");
  const arrow = document.getElementById("arrow");

  arrow.style.display = "none";

  active = !active;
  blade.style.width = active ? "43rem" : 0;
}

function selectCrystal(crystal) {
  let use = crystal.className.replace("crystal ", "");

  if (active === true) {
    activateToggle();
    setTimeout(function () {
      document.getElementById("body").className = use;
      activateToggle();
    }, 1000);
  } else {
    document.getElementById("body").className = use;
    activateToggle();
  }
}