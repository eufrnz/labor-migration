"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { useTransition } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { resetPassword } from "@/app/actions/auth";
import { AuthPageHeader } from "@/components/auth/AuthPageHeader";
import { InlineError } from "@/components/auth/register/RegisterWizardLayout";
import { Button } from "@/components/ui/Button";
import { PageLoader } from "@/components/ui/PageLoader";
import { TextField } from "@/components/ui/TextField";
import { Warn } from "@/components/ui/Warn";
import type { AccountType } from "@/lib/account-type";
import { resetPasswordSchema, type ResetPasswordInput } from "@/lib/validation/auth-schemas";

/** Opened from the e-mail link (?token=...). */
export function ResetPasswordForm({ accountType }: { accountType: AccountType }) {
  const router = useRouter();
  const token = useSearchParams().get("token") ?? "";
  const [pending, startTransition] = useTransition();
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors },
  } = useForm<ResetPasswordInput>({
    resolver: zodResolver(resetPasswordSchema),
    defaultValues: { token, password: "", passwordConfirmation: "" },
  });

  const onSubmit = (data: ResetPasswordInput) =>
    startTransition(async () => {
      const result = await resetPassword(accountType, data);
      if (result.ok) {
        router.replace(result.data.redirectTo);
        return;
      }
      setError("token", { message: result.fieldErrors.token ?? result.message });
    });

  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between mx-auto items-center self-center min-h-screen text-center">
        <div className="w-full">
          <AuthPageHeader />
          <form
            id="resetPasswordForm"
            noValidate
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col justify-between mx-auto w-full max-w-2xl px-5 py-5 sm:py-9"
          >
            <div className="flex flex-col gap-3 text-left">
              <div className="text-left mb-6">
                <h3 className="text-2xl font-bold text-gray-900 dark:text-white">Crie uma nova senha</h3>
                <p className="text-sm text-gray-700 dark:text-gray-400">
                  Escolha uma senha forte com letras, números e símbolos.
                </p>
              </div>
              {(errors.token || !token) && <Warn>{errors.token?.message ?? "Esse código de redefinição de senha é inválido."}</Warn>}
              <div>
                <TextField label="Nova senha" type="password" placeholder="*******" autoComplete="new-password" {...register("password")} />
                <InlineError message={errors.password?.message} />
              </div>
              <div>
                <TextField
                  label="Confirme sua senha"
                  type="password"
                  placeholder="*******"
                  autoComplete="new-password"
                  {...register("passwordConfirmation")}
                />
                <InlineError message={errors.passwordConfirmation?.message} />
              </div>
            </div>
          </form>
        </div>
        <div className="navigation-area mx-auto w-full max-w-2xl px-5 py-5 sm:py-9">
          <Button type="submit" form="resetPasswordForm" disabled={pending || !token}>
            Redefinir senha
          </Button>
        </div>
      </div>
    </>
  );
}
