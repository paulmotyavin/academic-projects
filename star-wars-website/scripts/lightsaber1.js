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
var audio1 = new Audio("https://assets.codepen.io/605876/lightsaber-on.mp3");
var audio2 = new Audio("https://assets.codepen.io/605876/lightsaber-off.mp3");
var currentAudio = null;

function activateToggle() {
  const blade = document.getElementById("blade");
  const arrow = document.getElementById("arrow");

  arrow.style.display = "none";

  active = !active;
  blade.style.width = active ? "43rem" : 0;

  if (currentAudio) {
    currentAudio.pause();
    currentAudio.currentTime = 0;
    currentAudio = currentAudio === audio1 ? audio2 : audio1;
  } else {
    currentAudio = audio1;
  }

  currentAudio.play();
}