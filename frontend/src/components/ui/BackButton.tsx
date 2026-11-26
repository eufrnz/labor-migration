"use client";

import { useRouter } from "next/navigation";

const classes =
  "p-3 rounded-full text-gray-700 dark:text-gray-200 hover:bg-gray-200 dark:hover:bg-gray-700 transition";

function ChevronLeft() {
  return (
    <svg className="h-6 w-6" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" strokeWidth="2" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" d="M15.75 19.5 8.25 12l7.5-7.5" />
    </svg>
  );
}

/**
 * Port of x-btn-back (history.back()) and x-btn-account (goes to a fixed page).
 * Pass `href` for the second behaviour.
 */
export function BackButton({ href }: { href?: string }) {
  const router = useRouter();
  return (
    <button
      type="button"
      onClick={() => (href ? router.push(href) : router.back())}
      aria-label="Voltar"
      className={classes}
    >
      <ChevronLeft />
    </button>
  );
}
