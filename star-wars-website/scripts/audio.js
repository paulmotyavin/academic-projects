const myDiv = document.querySelector(".intro");
const myAudio = document.getElementById("audioo");

myDiv.addEventListener("animationend", function() {
  setTimeout(function() {
    myAudio.play();
  }, 1500);
  setTimeout(function() {

    window.location.replace("main.html");
  }, 65000);
});
