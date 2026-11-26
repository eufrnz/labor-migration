import { NextResponse, type NextRequest } from "next/server";
import { AREA_PATH, DASHBOARD_PATH, accountTypeFromPath } from "@/lib/account-type";
import {
  ACCESS_COOKIE,
  REFRESH_COOKIE,
  isExpiringSoon,
  readTokenPayload,
  sessionCookies,
  type AuthTokens,
  type TokenPayload,
} from "@/lib/session-cookies";

/**
 * Next.js 16 "proxy" (formerly middleware.ts):
 *  1. Renews the access token with the refresh token before the page renders.
 *  2. Optimistic route protection, equivalent to the legacy auth:web / auth:empresa / guest middlewares.
 * Real authorization always happens in the API.
 */
const API_URL = (process.env.LABOR_API_URL ?? "http://localhost:8081").replace(/\/+$/, "");
const SECURE = (process.env.LABOR_SECURE_COOKIES ?? "false") === "true";

/** Pages only for visitors (logged users are sent to their dashboard, like the legacy "guest" middleware). */
const GUEST_PAGES = ["/auth", "/login", "/register", "/forgot-password", "/reset-password"];

export async function proxy(request: NextRequest) {
  const session = await resolveSession(request);
  const response = routeDecision(request, session.payload) ?? NextResponse.next({ request: { headers: session.requestHeaders } });
  session.apply(response);
  return response;
}

function routeDecision(request: NextRequest, payload: TokenPayload | null): NextResponse | null {
  const { pathname } = request.nextUrl;
  const area = accountTypeFromPath(pathname);
  if (!area) {
    return null;
  }
  const isGuestPage = GUEST_PAGES.some((page) => pathname === `${AREA_PATH[area]}${page}`);
  if (isGuestPage) {
    return payload ? NextResponse.redirect(new URL(DASHBOARD_PATH[payload.type], request.url)) : null;
  }
  if (!payload || payload.type !== area) {
    return NextResponse.redirect(new URL(`${AREA_PATH[area]}/login`, request.url));
  }
  return null;
}

type ResolvedSession = {
  payload: TokenPayload | null;
  requestHeaders: Headers;
  apply: (response: NextResponse) => void;
};

async function resolveSession(request: NextRequest): Promise<ResolvedSession> {
  const requestHeaders = new Headers(request.headers);
  const accessPayload = readTokenPayload(request.cookies.get(ACCESS_COOKIE)?.value);
  const refreshToken = request.cookies.get(REFRESH_COOKIE)?.value;

  if (accessPayload && !isExpiringSoon(accessPayload)) {
    return { payload: accessPayload, requestHeaders, apply: () => undefined };
  }
  if (!refreshToken) {
    return { payload: null, requestHeaders, apply: () => undefined };
  }

  const tokens = await refresh(refreshToken);
  if (!tokens) {
    return {
      payload: null,
      requestHeaders,
      apply: (response) => {
        response.cookies.delete(ACCESS_COOKIE);
        response.cookies.delete(REFRESH_COOKIE);
      },
    };
  }

  const cookies = sessionCookies(tokens, SECURE);
  // Server Components of this same request must already see the new access token.
  request.cookies.set(ACCESS_COOKIE, tokens.accessToken);
  request.cookies.set(REFRESH_COOKIE, tokens.refreshToken);
  requestHeaders.set("cookie", request.cookies.toString());
  return {
    payload: readTokenPayload(tokens.accessToken),
    requestHeaders,
    apply: (response) => cookies.forEach(({ name, value, options }) => response.cookies.set(name, value, options)),
  };
}

async function refresh(refreshToken: string): Promise<AuthTokens | null> {
  try {
    const response = await fetch(`${API_URL}/api/auth/refresh`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ refreshToken }),
      cache: "no-store",
    });
    return response.ok ? ((await response.json()) as AuthTokens) : null;
  } catch {
    return null;
  }
}

export const config = {
  // Every page and the BFF API, except static files.
  matcher: ["/((?!_next/static|_next/image|img/|favicon.ico|manifest.webmanifest|sw.js|offline.html|robots.txt).*)"],
};
