/** Account kinds and the URL prefix of each area (kept from the legacy app: /workers and /enterprises). */
export type AccountType = "WORKER" | "COMPANY";

export const AREA_PATH: Record<AccountType, string> = {
  WORKER: "/workers",
  COMPANY: "/enterprises",
};

export const DASHBOARD_PATH: Record<AccountType, string> = {
  WORKER: "/workers/dashboard",
  COMPANY: "/enterprises/dashboard",
};

export function accountTypeFromPath(pathname: string): AccountType | null {
  if (pathname.startsWith(AREA_PATH.WORKER)) {
    return "WORKER";
  }
  if (pathname.startsWith(AREA_PATH.COMPANY)) {
    return "COMPANY";
  }
  return null;
}
