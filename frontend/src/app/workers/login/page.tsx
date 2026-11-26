import type { Metadata } from "next";
import { Suspense } from "react";
import { LoginForm } from "@/components/auth/LoginForm";

export const metadata: Metadata = { title: "Labor for workers" };

export default function WorkerLoginPage() {
  return (
    <Suspense>
      <LoginForm accountType="WORKER" />
    </Suspense>
  );
}
