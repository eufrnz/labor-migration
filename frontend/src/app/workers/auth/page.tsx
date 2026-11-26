import type { Metadata } from "next";
import { AccountLanding } from "@/components/auth/AccountLanding";

export const metadata: Metadata = { title: "Labor for workers" };

export default function WorkerAuthPage() {
  return <AccountLanding accountType="WORKER" />;
}
