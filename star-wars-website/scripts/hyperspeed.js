function playVideo(event) {
    event.preventDefault(); 
    const video = document.getElementById("video-player");
    const navigationLink = event.target.closest("a");
    
    video.style.display = "block";
    video.play();
    
    if (video.requestFullscreen) {
      video.requestFullscreen();
    } else if (video.webkitRequestFullscreen) {
      video.webkitRequestFullscreen();
    } else if (video.msRequestFullscreen) {
      video.msRequestFullscreen();
    }
    
    video.addEventListener('ended', function() {

      const newUrl = navigationLink.href;
      

      window.location.href = newUrl;
    });
  }
  

  const navigationLinks = document.querySelectorAll('.navigation a');
  

  navigationLinks.forEach(link => {
    link.addEventListener('click', playVideo);
  });