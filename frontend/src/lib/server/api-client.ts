import "server-only";

import { cookies } from "next/headers";
import { API_URL } from "@/lib/server/config";
import { ACCESS_COOKIE } from "@/lib/session-cookies";
import { toApiError } from "@/lib/api/problem";

type RequestOptions = {
  method?: "GET" | "POST" | "PUT" | "PATCH" | "DELETE";
  body?: unknown;
  /** Sends the access token from the session cookie (default true). */
  authenticated?: boolean;
};

/**
 * Typed call from the Next.js server to the Spring API. Used by Server Components (reads) and
 * Server Actions (writes). Throws {@link ApiError} for non-2xx answers.
 */
export async function apiRequest<T>(path: string, { method = "GET", body, authenticated = true }: RequestOptions = {}): Promise<T> {
  const headers: Record<string, string> = { Accept: "application/json" };
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }
  if (authenticated) {
    const token = (await cookies()).get(ACCESS_COOKIE)?.value;
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }
  }

  const response = await fetch(`${API_URL}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
    cache: "no-store",
  });

  if (!response.ok) {
    throw await toApiError(response);
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}
