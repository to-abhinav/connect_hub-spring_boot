(function initTheme() {
  const html = document.documentElement;
  const btn = document.querySelector("#theme-button");
  const iconWrap = document.querySelector("#theme-icon");
  if (!btn || !iconWrap) return;

  const style = document.createElement("style");
  style.textContent = `
    @keyframes theme-pop {
      0%   { transform: scale(1); }
      30%  { transform: scale(1.25); }
      60%  { transform: scale(0.9); }
      100% { transform: scale(1); }
    }
    .theme-pop { animation: theme-pop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1); }
  `;
  document.head.appendChild(style);

  const sunIcon = `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
    <path fill-rule="evenodd" clip-rule="evenodd"
      d="M12 1.25a.75.75 0 01.75.75v1a.75.75 0 01-1.5 0V2a.75.75 0 01.75-.75zM4.399 4.399a.75.75 0 011.06 0l.393.393a.75.75 0 01-1.06 1.06l-.394-.392a.75.75 0 010-1.061zm15.202 0a.75.75 0 010 1.061l-.393.393a.75.75 0 11-1.06-1.061l.392-.393a.75.75 0 011.061 0zM12 6.75A5.25 5.25 0 006.75 12 5.25 5.25 0 0012 17.25 5.25 5.25 0 0017.25 12 5.25 5.25 0 0012 6.75zM5.25 12A6.75 6.75 0 0112 5.25 6.75 6.75 0 0118.75 12 6.75 6.75 0 0112 18.75 6.75 6.75 0 015.25 12zM1.25 12a.75.75 0 01.75-.75h1a.75.75 0 010 1.5H2a.75.75 0 01-.75-.75zm19 0a.75.75 0 01.75-.75h1a.75.75 0 010 1.5h-1a.75.75 0 01-.75-.75zm-2.102 6.148a.75.75 0 011.06 0l.393.393a.75.75 0 01-1.06 1.06l-.393-.392a.75.75 0 010-1.061zm-12.296 0a.75.75 0 010 1.061l-.393.393a.75.75 0 11-1.06-1.061l.392-.393a.75.75 0 011.061 0zM12 20.25a.75.75 0 01.75.75v1a.75.75 0 01-1.5 0v-1a.75.75 0 01.75-.75z"
      fill="currentColor"/>
  </svg>`;

  const moonIcon = `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
    <path d="M21.752 15.002A9.718 9.718 0 0112.478 22C6.951 22 2.478 17.527 2.478 12.001c0-4.554 3.135-8.377 7.364-9.44a.75.75 0 01.814 1.1 7.226 7.226 0 00-1.13 3.89c0 4.012 3.253 7.264 7.265 7.264a7.22 7.22 0 003.818-1.09.75.75 0 011.143.777z"
      fill="#FEFCD7"/>
  </svg>`;

  function isDark() {
    return html.classList.contains("dark");
  }

  function setIcon(animate) {
    if (animate) {
      iconWrap.style.transform = "rotate(-90deg) scale(0)";
      iconWrap.style.opacity = "0";
      setTimeout(function () {
        iconWrap.innerHTML = isDark() ? moonIcon : sunIcon;
        iconWrap.style.transform = "rotate(0deg) scale(1)";
        iconWrap.style.opacity = "1";
      }, 250);
    } else {
      iconWrap.innerHTML = isDark() ? moonIcon : sunIcon;
    }
  }

  setIcon(false);

  btn.addEventListener("click", function () {
    html.classList.toggle("dark");
    localStorage.setItem("theme", isDark() ? "dark" : "light");

    btn.classList.remove("theme-pop");
    void btn.offsetWidth;
    btn.classList.add("theme-pop");

    setIcon(true);
  });

  btn.addEventListener("animationend", function () {
    btn.classList.remove("theme-pop");
  });
})();
