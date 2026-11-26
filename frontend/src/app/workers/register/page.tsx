import type { Metadata } from "next";
import { WorkerRegisterForm } from "@/components/auth/register/WorkerRegisterForm";

export const metadata: Metadata = { title: "Labor for workers" };

export default function WorkerRegisterPage() {
  return <WorkerRegisterForm />;
}
