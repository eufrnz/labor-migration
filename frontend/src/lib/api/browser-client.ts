import { toApiError } from "@/lib/api/problem";

/**
 * Browser-side calls go through the same-origin BFF proxy (/api/...), which attaches the
 * access token from the httpOnly cookie. Throws ApiError for non-2xx answers.
 */
export async function api<T>(path: string, init: { method?: string; body?: unknown; form?: FormData } = {}): Promise<T> {
  const { method = "GET", body, form } = init;
  const headers: Record<string, string> = { Accept: "application/json" };
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }
  const response = await fetch(`/api${path}`, {
    method,
    headers,
    body: form ?? (body === undefined ? undefined : JSON.stringify(body)),
    credentials: "same-origin",
  });
  if (response.status === 401) {
    // Session ended (refresh failed): reload so proxy.ts sends the user to the login page.
    window.location.reload();
  }
  if (!response.ok) {
    throw await toApiError(response);
  }
  return response.status === 204 ? (undefined as T) : ((await response.json()) as T);
}
