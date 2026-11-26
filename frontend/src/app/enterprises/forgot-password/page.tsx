import type { Metadata } from "next";
import { ForgotPasswordForm } from "@/components/auth/ForgotPasswordForm";

export const metadata: Metadata = { title: "Labor for enterprises" };

export default function ForgotPasswordPage() {
  return <ForgotPasswordForm accountType="COMPANY" />;
}
