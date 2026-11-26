"use client";

import type { ReactNode } from "react";
import { AuthPageHeader } from "@/components/auth/AuthPageHeader";
import { Button } from "@/components/ui/Button";
import { PageLoader } from "@/components/ui/PageLoader";

export const TOTAL_STEPS = 5;

type RegisterWizardLayoutProps = {
  step: number;
  canContinue: boolean;
  submitting: boolean;
  submitLabel: string;
  navigationClassName: string;
  onBack: () => void;
  onNext: () => void;
  onSubmit: () => void;
  children: ReactNode;
};

/** Shell shared by the worker and company 5-step sign-up (progress bar + Voltar/Continuar/Criar). */
export function RegisterWizardLayout({
  step,
  canContinue,
  submitting,
  submitLabel,
  navigationClassName,
  onBack,
  onNext,
  onSubmit,
  children,
}: RegisterWizardLayoutProps) {
  const isLastStep = step === TOTAL_STEPS;
  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between mx-auto items-center self-center min-h-screen text-center">
        <div className="w-full">
          <AuthPageHeader progress={(step / TOTAL_STEPS) * 100} />
          <form
            id="registrationForm"
            noValidate
            onSubmit={(event) => {
              event.preventDefault();
              if (isLastStep) {
                onSubmit();
              }
            }}
            className="flex flex-col justify-between mx-auto w-full max-w-2xl px-5 py-5 sm:py-9"
          >
            {children}
          </form>
        </div>

        <div className={`${navigationClassName} mx-auto w-full max-w-2xl px-5 py-5 sm:py-9 flex flex-col gap-1`}>
          {step > 1 && (
            <div>
              <Button variant="outline" onClick={onBack} className="w-full">
                Voltar
              </Button>
            </div>
          )}
          {isLastStep ? (
            <Button
              type="submit"
              form="registrationForm"
              disabled={!canContinue || submitting}
              className="w-full bg-sky-600 hover:bg-sky-700"
            >
              {submitLabel}
            </Button>
          ) : (
            <Button onClick={onNext} disabled={!canContinue} className="w-full">
              Continuar
            </Button>
          )}
        </div>
      </div>
    </>
  );
}

export function StepHeader({ title, description }: { title: string; description: string }) {
  return (
    <div className="text-left mb-6">
      <h3 className="text-2xl font-bold text-gray-900 dark:text-white">{title}</h3>
      <p className="text-sm text-gray-700 dark:text-gray-400">{description}</p>
    </div>
  );
}

export function StepBody({ visible, children }: { visible: boolean; children: ReactNode }) {
  return <div className={`flex flex-col gap-3 text-left ${visible ? "" : "hidden"}`}>{children}</div>;
}

export function InlineError({ message }: { message?: string }) {
  return message ? <p className="text-xs text-red-500 mt-1">{message}</p> : null;
}
