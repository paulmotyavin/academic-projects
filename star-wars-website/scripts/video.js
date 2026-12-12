const videoElement = document.getElementById('video-player1');

    document.addEventListener('keydown', (event) => {
        if (event.key === 'Enter') {
            if (document.fullscreenElement) {
                document.exitFullscreen();
                videoElement.pause();
                videoElement.style.display = 'none';
            }
        }
    });

    function playVideo1(event) {
        event.preventDefault();
        const video = document.getElementById('video-player1');
        const navigationLink = event.target.closest('a');
        const videoSrc = navigationLink.getAttribute('href');
      
        video.src = videoSrc;
        video.style.display = 'block';
        video.play();
      
        if (video.requestFullscreen) {
          video.requestFullscreen();
        } else if (video.webkitRequestFullscreen) {
          video.webkitRequestFullscreen();
        } else if (video.msRequestFullscreen) {
          video.msRequestFullscreen();
        }
      
        video.addEventListener('ended', function() {
          video.pause();
          video.style.display = 'none';
          document.exitFullscreen();
        });
      }