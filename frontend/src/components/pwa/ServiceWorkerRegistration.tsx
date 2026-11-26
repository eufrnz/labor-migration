"use client";

import { useEffect } from "react";

const UPDATE_CHECK_MS = 60 * 60 * 1000;

/** Registers /sw.js and checks for updates every hour (same behaviour as the legacy app.js). */
export function ServiceWorkerRegistration() {
  useEffect(() => {
    if (!("serviceWorker" in navigator) || process.env.NODE_ENV !== "production") {
      return;
    }
    let timer: ReturnType<typeof setInterval> | undefined;
    navigator.serviceWorker
      .register("/sw.js", { scope: "/" })
      .then((registration) => {
        timer = setInterval(() => registration.update(), UPDATE_CHECK_MS);
      })
      .catch(() => undefined);
    return () => clearInterval(timer);
  }, []);

  return null;
}
