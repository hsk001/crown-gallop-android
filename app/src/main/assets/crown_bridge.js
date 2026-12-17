/*
 * Crown & Gallop: Android WebView bridge.
 * Injected before the page runs. It does not change the game's code.
 *  1. Blob downloads: the game saves PNG/SVG/WebM by clicking a blob <a download>.
 *     WebView ignores that, so the bytes are sent to the native side to be saved.
 *  2. Back button: lets the native side close an open dialog first.
 *  3. Anti-flicker: keeps animated layers and canvases on the GPU compositor (WebView only).
 */
(function () {
  if (window.__cgBridge) return;
  window.__cgBridge = true;

  // Anti-flicker (Android WebView only): keep animated layers on their own GPU layer
  // so the background and the canvases are not repainted every frame.
  var css =
    "body::after,#bgPieces span{backface-visibility:hidden;-webkit-backface-visibility:hidden;will-change:transform}" +
    "#bgPieces{transform:translateZ(0);-webkit-transform:translateZ(0)}" +
    "#fx,#glCv,#popCv{transform:translateZ(0);-webkit-transform:translateZ(0);will-change:transform}" +
    ".cell .nm{backface-visibility:hidden;-webkit-backface-visibility:hidden}";
  // Inside the app only: WebView draws backdrop blur slowly, which causes flicker during animation.
  css += ".android-app *{-webkit-backdrop-filter:none!important;backdrop-filter:none!important}";
  document.documentElement.classList.add("android-app");
  var style = document.createElement("style");
  style.textContent = css;
  (document.head || document.documentElement).appendChild(style);

  // 1. Track blobs so their bytes can be read when the game clicks a download link.
  var blobs = new Map();
  var nativeCreate = URL.createObjectURL;
  var nativeRevoke = URL.revokeObjectURL;
  URL.createObjectURL = function (obj) {
    var url = nativeCreate.call(URL, obj);
    if (typeof Blob !== "undefined" && obj instanceof Blob) blobs.set(url, obj);
    return url;
  };
  URL.revokeObjectURL = function (url) {
    blobs.delete(url);
    return nativeRevoke.call(URL, url);
  };

  document.addEventListener("click", function (e) {
    var t = e.target;
    var a = t && t.closest ? t.closest("a[download]") : null;
    if (!a) return;
    var blob = blobs.get(a.href);
    if (!blob) return;
    e.preventDefault();
    e.stopImmediatePropagation();
    var name = a.download || "download";
    var reader = new FileReader();
    reader.onload = function () {
      var s = String(reader.result);
      var comma = s.indexOf(",");
      try {
        window.CrownBridge.saveFile(name, blob.type || "application/octet-stream", s.slice(comma + 1));
      } catch (err) {
        console.error("Save failed", err);
      }
    };
    reader.readAsDataURL(blob);
  }, true);

  // 2. Back button support: returns true if a dialog was open and got closed.
  window.__cgBack = function () {
    var open = document.querySelectorAll(".modal.on");
    if (!open.length) return false;
    for (var i = 0; i < open.length; i++) open[i].classList.remove("on");
    return true;
  };
})();
