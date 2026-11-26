import "server-only";

import { cache } from "react";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { SECURE_COOKIES } from "@/lib/server/config";
import { apiRequest } from "@/lib/server/api-client";
import { ACCESS_COOKIE, REFRESH_COOKIE, readTokenPayload, sessionCookies, type AuthTokens } from "@/lib/session-cookies";
import { AREA_PATH, type AccountType } from "@/lib/account-type";
import type { Account } from "@/lib/api/types";

/** Data Access Layer for the session (Next.js recommended pattern). */

export async function storeSession(tokens: AuthTokens) {
  const store = await cookies();
  sessionCookies(tokens, SECURE_COOKIES).forEach(({ name, value, options }) => store.set(name, value, options));
}

export async function clearSession() {
  const store = await cookies();
  store.delete(ACCESS_COOKIE);
  store.delete(REFRESH_COOKIE);
}

export async function readRefreshToken() {
  return (await cookies()).get(REFRESH_COOKIE)?.value;
}

/** Returns the logged account (memoized per request) or redirects to the area login. */
export const requireAccount = cache(async (expected: AccountType): Promise<Account> => {
  const payload = readTokenPayload((await cookies()).get(ACCESS_COOKIE)?.value);
  if (!payload || payload.type !== expected) {
    redirect(`${AREA_PATH[expected]}/login`);
  }
  try {
    return await apiRequest<Account>("/api/auth/me");
  } catch {
    redirect(`${AREA_PATH[expected]}/login`);
  }
});
