import type { Metadata } from "next";
import { AccountLanding } from "@/components/auth/AccountLanding";

/** The legacy page title was "Labor for workers" here too (copy-paste); fixed to the enterprise title. */
export const metadata: Metadata = { title: "Labor for enterprises" };

export default function CompanyAuthPage() {
  return <AccountLanding accountType="COMPANY" />;
}
