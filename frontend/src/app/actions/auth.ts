"use server";

import { redirect } from "next/navigation";
import { apiRequest } from "@/lib/server/api-client";
import { clearSession, readRefreshToken, storeSession } from "@/lib/server/session";
import { failure, type ActionResult } from "@/lib/api/problem";
import { AREA_PATH, DASHBOARD_PATH, type AccountType } from "@/lib/account-type";
import type { AuthResponse, MessageResponse } from "@/lib/api/types";
import {
  companyRegisterSchema,
  forgotPasswordSchema,
  loginSchema,
  resetPasswordSchema,
  workerRegisterSchema,
  type CompanyRegisterInput,
  type ForgotPasswordInput,
  type LoginInput,
  type ResetPasswordInput,
  type WorkerRegisterInput,
} from "@/lib/validation/auth-schemas";

const API_AREA: Record<AccountType, string> = { WORKER: "workers", COMPANY: "companies" };

type Redirect = { redirectTo: string };

export async function login(accountType: AccountType, input: LoginInput): Promise<ActionResult<Redirect>> {
  const data = loginSchema.parse(input);
  try {
    const tokens = await apiRequest<AuthResponse>(`/api/auth/${API_AREA[accountType]}/login`, {
      method: "POST",
      body: data,
      authenticated: false,
    });
    await storeSession(tokens);
    return { ok: true, data: { redirectTo: DASHBOARD_PATH[accountType] } };
  } catch (error) {
    return failure(error);
  }
}

export async function registerWorker(input: WorkerRegisterInput): Promise<ActionResult<Redirect>> {
  return register("WORKER", workerRegisterSchema.parse(input));
}

export async function registerCompany(input: CompanyRegisterInput): Promise<ActionResult<Redirect>> {
  return register("COMPANY", companyRegisterSchema.parse(input));
}

async function register(accountType: AccountType, body: unknown): Promise<ActionResult<Redirect>> {
  try {
    const tokens = await apiRequest<AuthResponse>(`/api/auth/${API_AREA[accountType]}/register`, {
      method: "POST",
      body,
      authenticated: false,
    });
    await storeSession(tokens);
    return { ok: true, data: { redirectTo: DASHBOARD_PATH[accountType] } };
  } catch (error) {
    return failure(error);
  }
}

/** Legacy logout redirected to "/". */
export async function logout(): Promise<void> {
  const refreshToken = await readRefreshToken();
  if (refreshToken) {
    await apiRequest("/api/auth/logout", { method: "POST", body: { refreshToken }, authenticated: false }).catch(() => undefined);
  }
  await clearSession();
  redirect("/");
}

export async function requestPasswordReset(accountType: AccountType, input: ForgotPasswordInput): Promise<ActionResult<string>> {
  const { email } = forgotPasswordSchema.parse(input);
  try {
    const response = await apiRequest<MessageResponse>("/api/auth/password/forgot", {
      method: "POST",
      body: { email, accountType },
      authenticated: false,
    });
    return { ok: true, data: response.message };
  } catch (error) {
    return failure(error);
  }
}

export async function resetPassword(accountType: AccountType, input: ResetPasswordInput): Promise<ActionResult<Redirect>> {
  const data = resetPasswordSchema.parse(input);
  try {
    await apiRequest<MessageResponse>("/api/auth/password/reset", { method: "POST", body: data, authenticated: false });
    return { ok: true, data: { redirectTo: `${AREA_PATH[accountType]}/login?reset=1` } };
  } catch (error) {
    return failure(error);
  }
}
