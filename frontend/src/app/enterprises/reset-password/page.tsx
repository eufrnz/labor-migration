import type { Metadata } from "next";
import { Suspense } from "react";
import { ResetPasswordForm } from "@/components/auth/ResetPasswordForm";

export const metadata: Metadata = { title: "Labor for enterprises" };

export default function ResetPasswordPage() {
  return (
    <Suspense>
      <ResetPasswordForm accountType="COMPANY" />
    </Suspense>
  );
}
