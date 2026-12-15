/*
 * AFK Manager bridge for HighSix Client / Eaglercraft 26.2.
 * Apache-2.0; original AFK Manager integration code.
 *
 * This bridge accepts Start / Stop only from the AFK Manager GitHub Pages origin.
 * It does not bypass login, anti-cheat, bans, or server rules.
 */
(function () {
  "use strict";

  var MANAGER_ORIGIN = "https://rediacted.github.io";
  var managerWindow = window.parent;
  var running = false;
  var timer = null;
  var releaseTimer = null;
  var keyHeld = false;

  // Allows the dashboard to confirm that this is the bridge-enabled client build.
  window.__AFK_MANAGER_CLIENT__ = true;

  if (managerWindow === window) return;

  function send(type, extra) {
    try {
      managerWindow.postMessage(Object.assign({ type: type }, extra || {}), MANAGER_ORIGIN);
    } catch (e) {
      // The page may be closing.
    }
  }

  function keyEvent(type) {
    var event = new KeyboardEvent(type, {
      key: " ",
      code: "Space",
      bubbles: true,
      cancelable: true
    });

    try {
      Object.defineProperty(event, "keyCode", { get: function () { return 32; } });
      Object.defineProperty(event, "which", { get: function () { return 32; } });
    } catch (e) {
      // Some browsers expose these values as read-only properties.
    }

    // Eaglercraft listens for keyboard events on the document/window.
    document.dispatchEvent(event);
  }

  function tapJump() {
    if (!running || keyHeld) return;
    keyHeld = true;
    keyEvent("keydown");
    releaseTimer = window.setTimeout(function () {
      keyEvent("keyup");
      keyHeld = false;
      releaseTimer = null;
    }, 120);
  }

  function stop(notify) {
    if (timer !== null) {
      window.clearInterval(timer);
      timer = null;
    }
    if (releaseTimer !== null) {
      window.clearTimeout(releaseTimer);
      releaseTimer = null;
    }
    if (keyHeld) {
      keyEvent("keyup");
      keyHeld = false;
    }

    var wasRunning = running;
    running = false;
    if (notify !== false && wasRunning) send("AFK_MANAGER_STATE", { running: false });
  }

  function start(intervalMs) {
    stop(false);
    var interval = Number(intervalMs);
    if (!Number.isFinite(interval)) interval = 30000;
    interval = Math.max(10000, Math.min(interval, 120000));

    running = true;
    tapJump();
    timer = window.setInterval(tapJump, interval);
    send("AFK_MANAGER_STATE", { running: true, intervalMs: interval });
  }

  window.addEventListener("message", function (event) {
    if (event.source !== managerWindow || event.origin !== MANAGER_ORIGIN) return;

    var data = event.data || {};
    if (data.type === "AFK_MANAGER_PING") {
      send("AFK_MANAGER_READY", { client: "HighSix 26.2", bridgeVersion: 1 });
    } else if (data.type === "AFK_MANAGER_START") {
      start(data.intervalMs);
    } else if (data.type === "AFK_MANAGER_STOP") {
      stop(true);
    }
  });

  window.addEventListener("pagehide", function () {
    stop(false);
  });

  // Parent can also send AFK_MANAGER_PING after the iframe's load event.
  send("AFK_MANAGER_READY", { client: "HighSix 26.2", bridgeVersion: 1 });
})();
