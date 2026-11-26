import type { Metadata } from "next";
import { Suspense } from "react";
import { LoginForm } from "@/components/auth/LoginForm";

export const metadata: Metadata = { title: "Labor for enterprises" };

export default function CompanyLoginPage() {
  return (
    <Suspense>
      <LoginForm accountType="COMPANY" />
    </Suspense>
  );
}
