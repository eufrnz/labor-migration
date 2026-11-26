import { type NextRequest } from "next/server";
import { cookies } from "next/headers";
import { API_URL } from "@/lib/server/config";
import { ACCESS_COOKIE } from "@/lib/session-cookies";

/**
 * Backend-for-frontend proxy for calls made in the browser (TanStack Query, uploads, swipes).
 * Adds the access token from the httpOnly cookie so the token never reaches JavaScript.
 *
 * CSRF: the session cookie is SameSite=Lax and every state-changing request must come from this
 * same origin (Origin header check). Auth endpoints are not proxied: they go through Server Actions.
 */
const BLOCKED_PREFIXES = ["auth/"];
const SAFE_METHODS = new Set(["GET", "HEAD"]);
const FORWARDED_HEADERS = ["content-type", "accept"];

async function forward(request: NextRequest, { params }: { params: Promise<{ path: string[] }> }) {
  const path = (await params).path.join("/");
  if (BLOCKED_PREFIXES.some((prefix) => path.startsWith(prefix)) && path !== "auth/ws-ticket") {
    return Response.json({ status: 404, title: "Recurso não encontrado" }, { status: 404 });
  }
  if (!SAFE_METHODS.has(request.method) && !isSameOrigin(request)) {
    return Response.json({ status: 403, title: "Acesso negado", detail: "Origem não permitida." }, { status: 403 });
  }

  const headers = new Headers();
  FORWARDED_HEADERS.forEach((name) => {
    const value = request.headers.get(name);
    if (value) {
      headers.set(name, value);
    }
  });
  const token = (await cookies()).get(ACCESS_COOKIE)?.value;
  if (token) {
    headers.set("authorization", `Bearer ${token}`);
  }
  const clientIp = request.headers.get("x-forwarded-for")?.split(",")[0]?.trim();
  if (clientIp) {
    headers.set("x-forwarded-for", clientIp);
  }

  const upstream = await fetch(`${API_URL}/api/${path}${request.nextUrl.search}`, {
    method: request.method,
    headers,
    body: SAFE_METHODS.has(request.method) ? undefined : await request.arrayBuffer(),
    cache: "no-store",
  });

  const responseHeaders = new Headers();
  const contentType = upstream.headers.get("content-type");
  if (contentType) {
    responseHeaders.set("content-type", contentType);
  }
  responseHeaders.set("cache-control", "no-store");
  return new Response(upstream.status === 204 ? null : upstream.body, { status: upstream.status, headers: responseHeaders });
}

function isSameOrigin(request: NextRequest) {
  const origin = request.headers.get("origin");
  return origin !== null && origin === request.nextUrl.origin;
}

export { forward as GET, forward as POST, forward as PUT, forward as PATCH, forward as DELETE };
