"use client";

import { useState, useTransition } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { requestPasswordReset } from "@/app/actions/auth";
import { AuthPageHeader } from "@/components/auth/AuthPageHeader";
import { Button } from "@/components/ui/Button";
import { PageLoader } from "@/components/ui/PageLoader";
import { TextField } from "@/components/ui/TextField";
import { Warn } from "@/components/ui/Warn";
import { useToast } from "@/components/feedback/ToastProvider";
import type { AccountType } from "@/lib/account-type";
import { forgotPasswordSchema, type ForgotPasswordInput } from "@/lib/validation/auth-schemas";

/** New screen (the legacy "Esqueceu sua senha?" link pointed to "#"), built with the login page layout. */
export function ForgotPasswordForm({ accountType }: { accountType: AccountType }) {
  const notify = useToast();
  const [pending, startTransition] = useTransition();
  const [sent, setSent] = useState(false);
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<ForgotPasswordInput>({ resolver: zodResolver(forgotPasswordSchema), defaultValues: { email: "" } });

  const onSubmit = (data: ForgotPasswordInput) =>
    startTransition(async () => {
      const result = await requestPasswordReset(accountType, data);
      if (result.ok) {
        setSent(true);
        notify({ type: "success", title: "Sucesso", message: result.data });
      } else {
        notify({ type: "danger", title: "Erro", message: result.message });
      }
    });

  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between mx-auto items-center self-center min-h-screen text-center">
        <div className="w-full">
          <AuthPageHeader />
          <form
            id="forgotPasswordForm"
            noValidate
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col justify-between mx-auto w-full max-w-2xl px-5 py-5 sm:py-9"
          >
            <div className="flex flex-col gap-3 text-left">
              <div className="text-left mb-6">
                <h3 className="text-2xl font-bold text-gray-900 dark:text-white">Esqueceu sua senha?</h3>
                <p className="text-sm text-gray-700 dark:text-gray-400">
                  Informe o e-mail da sua conta e enviaremos um link para você criar uma nova senha.
                </p>
              </div>
              {errors.email && <Warn>{errors.email.message}</Warn>}
              <TextField label="E-mail" type="email" placeholder="seu@email.com" autoComplete="email" {...register("email")} />
              {sent && (
                <p className="text-sm text-gray-600 dark:text-gray-400">Confira sua caixa de entrada. O link vale por 60 minutos.</p>
              )}
            </div>
          </form>
        </div>
        <div className="navigation-area mx-auto w-full max-w-2xl px-5 py-5 sm:py-9">
          <Button type="submit" form="forgotPasswordForm" disabled={pending}>
            Enviar link
          </Button>
        </div>
      </div>
    </>
  );
}
