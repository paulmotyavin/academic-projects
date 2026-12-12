var images = document.getElementsByClassName("image");

for (var i = 0; i < images.length; i++) {
  images[i].addEventListener("mouseover", function() {
    var audioSrc = this.getAttribute("soundtrack");
    playAudio(audioSrc);
  });
  
  images[i].addEventListener("mouseout", function() {
    pauseAudio();
  });
}

function playAudio(audioSrc) {

  if (window.currentAudio) {
    window.currentAudio.currentTime = 0;
    window.currentAudio.pause();
  }
  
  var audio = new Audio(audioSrc);
  audio.play();
  
  window.currentAudio = audio;
}

function pauseAudio() {
  if (window.currentAudio) {
    window.currentAudio.currentTime = 0;
    window.currentAudio.pause();
  }
}