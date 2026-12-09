(function () {
  const LATEST_RELEASE_API = "https://api.github.com/repos/instodia/PixelBoard-Pro/releases/latest";

  // Automatically upgrade the 1-click download links when a newer GitHub release is published,
  // while keeping v1.0.0 ready immediately on first paint.
  fetch(LATEST_RELEASE_API, { headers: { Accept: "application/vnd.github+json" } })
    .then((res) => (res.ok ? res.json() : null))
    .then((data) => {
      if (!data || !data.tag_name) return;
      const tag = data.tag_name;
      const assets = Array.isArray(data.assets) ? data.assets : [];
      const apkAsset = assets.find((a) => a.name && a.name.toLowerCase().endsWith(".apk"));
      const mppAsset = assets.find((a) => a.name && a.name.toLowerCase().endsWith(".mpp"));

      const versionBadge = document.getElementById("version-badge");
      if (versionBadge) versionBadge.textContent = "Latest: " + tag;

      if (apkAsset && apkAsset.browser_download_url) {
        const apkBtn = document.getElementById("apk-download-btn");
        const apkVer = document.getElementById("apk-version-text");
        const apkMeta = document.getElementById("apk-meta-text");
        if (apkBtn) apkBtn.href = apkAsset.browser_download_url;
        if (apkVer) apkVer.textContent = tag;
        if (apkMeta && apkAsset.size) {
          const mb = (apkAsset.size / (1024 * 1024)).toFixed(1);
          apkMeta.textContent = "Direct 1-Click Install • " + mb + " MB";
        }
      }

      if (mppAsset && mppAsset.browser_download_url) {
        const mppBtn = document.getElementById("mpp-download-btn");
        const mppVer = document.getElementById("mpp-version-text");
        if (mppBtn) mppBtn.href = mppAsset.browser_download_url;
        if (mppVer) mppVer.textContent = tag;
      }

      const releaseLink = document.getElementById("release-page-link");
      if (releaseLink && data.html_url) {
        releaseLink.href = data.html_url;
      }
    })
    .catch(() => {
      // Keep default v1.0.0 direct download URLs on offline or rate-limited requests.
    });

  // Copy ADB command button
  const copyBtn = document.getElementById("copy-adb-btn");
  const adbCmd = document.getElementById("adb-cmd");
  if (copyBtn && adbCmd) {
    copyBtn.addEventListener("click", () => {
      navigator.clipboard.writeText(adbCmd.textContent.trim()).then(() => {
        copyBtn.textContent = "Copied!";
        setTimeout(() => {
          copyBtn.textContent = "Copy";
        }, 1800);
      });
    });
  }

  // Screenshot lightbox
  const lightbox = document.getElementById("lightbox");
  const lightboxImg = document.getElementById("lightbox-img");
  const lightboxCap = document.getElementById("lightbox-caption");
  const lightboxClose = document.getElementById("lightbox-close");

  document.querySelectorAll(".shot-card").forEach((card) => {
    card.addEventListener("click", () => {
      if (!lightbox || !lightboxImg || !lightboxCap) return;
      lightboxImg.src = card.dataset.src || "";
      lightboxImg.alt = card.dataset.caption || "";
      lightboxCap.textContent = card.dataset.caption || "";
      lightbox.classList.add("open");
      lightbox.setAttribute("aria-hidden", "false");
    });
  });

  function closeLightbox() {
    if (!lightbox) return;
    lightbox.classList.remove("open");
    lightbox.setAttribute("aria-hidden", "true");
  }

  if (lightboxClose) lightboxClose.addEventListener("click", closeLightbox);
  if (lightbox) {
    lightbox.addEventListener("click", (e) => {
      if (e.target === lightbox) closeLightbox();
    });
  }
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") closeLightbox();
  });
})();
