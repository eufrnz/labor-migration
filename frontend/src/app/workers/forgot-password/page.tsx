import type { Metadata } from "next";
import { ForgotPasswordForm } from "@/components/auth/ForgotPasswordForm";

export const metadata: Metadata = { title: "Labor for workers" };

export default function ForgotPasswordPage() {
  return <ForgotPasswordForm accountType="WORKER" />;
}
