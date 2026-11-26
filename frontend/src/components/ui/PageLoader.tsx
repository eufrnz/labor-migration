"use client";

import { useEffect, useState } from "react";

/**
 * Port of x-loading: full-screen spinner that fades out once the page is interactive
 * (legacy: opacity 0 on DOMContentLoaded, display none 500 ms later).
 */
export function PageLoader() {
  const [phase, setPhase] = useState<"visible" | "fading" | "hidden">("visible");

  useEffect(() => {
    const fade = requestAnimationFrame(() => setPhase("fading"));
    const hide = setTimeout(() => setPhase("hidden"), 500);
    return () => {
      cancelAnimationFrame(fade);
      clearTimeout(hide);
    };
  }, []);

  if (phase === "hidden") {
    return null;
  }

  return (
    <div
      id="page-loader"
      style={{ opacity: phase === "fading" ? 0 : 1 }}
      className="fixed top-0 left-0 w-full h-full bg-gray-100 dark:bg-gray-900 flex justify-center items-center z-[9999]"
    >
      <div
        className="animate-spin inline-block size-6 border-[3px] border-current border-t-transparent text-sky-600 rounded-full"
        role="status"
        aria-label="loading"
      >
        <span className="sr-only">Carregando...</span>
      </div>
    </div>
  );
}
