import "server-only";

/** Base URL of the Spring Boot API, reachable from the Next.js server (never exposed to the browser). */
export const API_URL = (process.env.LABOR_API_URL ?? "http://localhost:8081").replace(/\/+$/, "");

/** Cookies are only marked Secure when the app is served over HTTPS. */
export const SECURE_COOKIES = (process.env.LABOR_SECURE_COOKIES ?? "false") === "true";
