// ffmpeg.js loader for browser
// This file loads ffmpeg.js from CDN and exposes a ready-to-use FFmpeg instance

const FFmpegLoader = {
  scriptUrl: 'https://unpkg.com/@ffmpeg/ffmpeg@0.12.4/dist/ffmpeg.min.js',
  ffmpeg: null,
  isLoaded: false,
  loadFFmpeg: function(callback) {
    if (this.isLoaded) {
      callback(window.FFmpeg);
      return;
    }
    const script = document.createElement('script');
    script.src = this.scriptUrl;
    script.onload = () => {
      this.isLoaded = true;
      this.ffmpeg = window.FFmpeg;
      callback(window.FFmpeg);
    };
    document.head.appendChild(script);
  }
};

window.FFmpegLoader = FFmpegLoader;
