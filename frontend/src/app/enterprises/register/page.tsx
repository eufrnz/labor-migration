import type { Metadata } from "next";
import { CompanyRegisterForm } from "@/components/auth/register/CompanyRegisterForm";

export const metadata: Metadata = { title: "Labor for enterprises" };

export default function CompanyRegisterPage() {
  return <CompanyRegisterForm />;
}
