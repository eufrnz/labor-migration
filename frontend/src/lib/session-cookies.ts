/**
 * Session cookie names and helpers shared by proxy.ts (edge-compatible) and server code.
 * Tokens live only in httpOnly cookies; JavaScript in the browser never sees them.
 */
import type { AccountType } from "@/lib/account-type";

export const ACCESS_COOKIE = "labor_access";
export const REFRESH_COOKIE = "labor_refresh";

/** Refresh the access token when it expires within this window. */
export const REFRESH_MARGIN_SECONDS = 30;

export type TokenPayload = { type: AccountType; aid: string; exp: number };

export type AuthTokens = {
  accessToken: string;
  accessTokenExpiresIn: number;
  refreshToken: string;
  refreshTokenExpiresAt: string;
  rememberMe: boolean;
};

export type CookieSpec = {
  name: string;
  value: string;
  options: { httpOnly: true; sameSite: "lax"; secure: boolean; path: "/"; maxAge?: number; expires?: Date };
};

/**
 * Cookies for a fresh pair of tokens. Without "lembrar de mim" the refresh token is a session cookie
 * (dies with the browser); with it, the cookie lives until the token expires (legacy remember-me).
 */
export function sessionCookies(tokens: AuthTokens, secure: boolean): CookieSpec[] {
  const base = { httpOnly: true as const, sameSite: "lax" as const, secure, path: "/" as const };
  return [
    { name: ACCESS_COOKIE, value: tokens.accessToken, options: { ...base, maxAge: tokens.accessTokenExpiresIn } },
    {
      name: REFRESH_COOKIE,
      value: tokens.refreshToken,
      options: tokens.rememberMe ? { ...base, expires: new Date(tokens.refreshTokenExpiresAt) } : base,
    },
  ];
}

/**
 * Reads the JWT payload WITHOUT verifying the signature. Only for optimistic routing decisions;
 * every API call is authorized by the backend, which verifies the token.
 */
export function readTokenPayload(token: string | undefined): TokenPayload | null {
  if (!token) {
    return null;
  }
  try {
    const payload = token.split(".")[1];
    const json = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
    const parsed = JSON.parse(json) as Partial<TokenPayload>;
    if ((parsed.type !== "WORKER" && parsed.type !== "COMPANY") || typeof parsed.exp !== "number") {
      return null;
    }
    return { type: parsed.type, aid: String(parsed.aid), exp: parsed.exp };
  } catch {
    return null;
  }
}

export function isExpiringSoon(payload: TokenPayload, nowSeconds = Date.now() / 1000): boolean {
  return payload.exp - nowSeconds <= REFRESH_MARGIN_SECONDS;
}
