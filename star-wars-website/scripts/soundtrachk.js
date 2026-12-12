var textElements = document.querySelectorAll(".text");

textElements.forEach(function(textElement) {
  var currentSoundtrack = 0;
  
  textElement.addEventListener("mouseover", function() {
    var audioSrc;
    
    if (this.hasAttribute("soundtrack2")) {
      audioSrc = this.getAttribute("soundtrack1");
      
      var temp1 = this.getAttribute("soundtrack1");
      var temp2 = this.getAttribute("soundtrack2");
      this.setAttribute("soundtrack1", temp2);
      this.setAttribute("soundtrack2", this.getAttribute("soundtrack"));
      this.setAttribute("soundtrack", temp1);
      
      currentSoundtrack++; // increment the current soundtrack order
      if (currentSoundtrack > 2) {
        currentSoundtrack = 0; // reset the order to 0
      }
    } else if (this.hasAttribute("soundtrack1")) {
      audioSrc = this.getAttribute("soundtrack");
      
      var temp = this.getAttribute("soundtrack");
      this.setAttribute("soundtrack", this.getAttribute("soundtrack1"));
      this.setAttribute("soundtrack1", temp);
      
      currentSoundtrack++;
      if (currentSoundtrack > 2) {
        currentSoundtrack = 0;
      }
    } else if (this.hasAttribute("soundtrack")) { // add this condition for the case when only one attribute exists
      audioSrc = this.getAttribute("soundtrack");
    }
    
    playAudio(audioSrc);
  });
  
  textElement.addEventListener("mouseout", function() {
    pauseAudio();
  });
});

function playAudio(audioSrc) {
  if (window.currentAudio) {
    window.currentAudio.currentTime = 0;
    window.currentAudio.pause();
  }
  
  var a = new Audio(audioSrc);
  a.play();
  
  window.currentAudio = a;
}

function pauseAudio() {
  if (window.currentAudio) {
    window.currentAudio.currentTime = 0;
    window.currentAudio.pause();
  }
}