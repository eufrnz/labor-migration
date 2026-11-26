"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useEffect, useState, useTransition } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { login } from "@/app/actions/auth";
import { AuthPageHeader } from "@/components/auth/AuthPageHeader";
import { Button } from "@/components/ui/Button";
import { PageLoader } from "@/components/ui/PageLoader";
import { TextField } from "@/components/ui/TextField";
import { Warn } from "@/components/ui/Warn";
import { useToast } from "@/components/feedback/ToastProvider";
import { AREA_PATH, type AccountType } from "@/lib/account-type";
import { loginSchema, type LoginInput } from "@/lib/validation/auth-schemas";

/** Legacy workers/login.blade.php and enterprises/login.blade.php. */
export function LoginForm({ accountType }: { accountType: AccountType }) {
  const router = useRouter();
  const notify = useToast();
  const searchParams = useSearchParams();
  const [pending, startTransition] = useTransition();
  const [serverError, setServerError] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginInput>({ resolver: zodResolver(loginSchema), defaultValues: { email: "", password: "", rememberMe: false } });

  useEffect(() => {
    if (searchParams.get("reset") === "1") {
      notify({ type: "success", title: "Sucesso", message: "Sua senha foi redefinida!" });
    }
  }, [searchParams, notify]);

  const onSubmit = (data: LoginInput) =>
    startTransition(async () => {
      setServerError(null);
      const result = await login(accountType, data);
      if (result.ok) {
        router.replace(result.data.redirectTo);
        router.refresh();
      } else {
        setServerError(result.fieldErrors.email ?? result.message);
      }
    });

  const emailError = serverError ?? errors.email?.message;

  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between mx-auto items-center self-center min-h-screen text-center">
        <div className="w-full">
          <AuthPageHeader />

          <form
            id="loginForm"
            noValidate
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col justify-between mx-auto w-full max-w-2xl px-5 py-5 sm:py-9"
          >
            <div className="flex flex-col gap-3 text-left">
              <div className="text-left mb-6">
                <h3 className="text-2xl font-bold text-gray-900 dark:text-white">Bem-vindo(a) de volta!</h3>
                <p className="text-sm text-gray-700 dark:text-gray-400">Que bom te ver novamente. Faça o login para acessar.</p>
              </div>

              {emailError && <Warn>{emailError}</Warn>}

              <TextField label="E-mail" type="email" placeholder="seu@email.com" autoComplete="email" {...register("email")} />
              <TextField label="Senha" type="password" placeholder="*******" autoComplete="current-password" {...register("password")} />

              {errors.password && <Warn>{errors.password.message}</Warn>}
            </div>

            <div className="flex items-center my-5">
              <input
                id="remember"
                type="checkbox"
                className="w-4 h-4 text-sky-600 bg-gray-100 border-gray-300 rounded-sm focus:ring-sky-500 dark:focus:ring-sky-600 dark:ring-offset-gray-800 focus:ring-2 dark:bg-gray-700 dark:border-gray-600"
                {...register("rememberMe")}
              />
              <label htmlFor="remember" className="ms-2 text-sm font-medium text-gray-900 dark:text-gray-300">
                <span className="block text-gray-600 dark:text-gray-400">Lembrar de mim</span>
              </label>
            </div>

            <div className="text-sm text-right">
              <Link
                href={`${AREA_PATH[accountType]}/forgot-password`}
                className="font-semibold text-sky-600 hover:underline hover:text-sky-500 dark:text-sky-500 dark:hover:text-sky-400"
              >
                Esqueceu sua senha?
              </Link>
            </div>
          </form>
        </div>

        <div className="navigation-area mx-auto w-full max-w-2xl px-5 py-5 sm:py-9">
          <Button type="submit" form="loginForm" disabled={pending}>
            Entrar
          </Button>
        </div>
      </div>
    </>
  );
}
