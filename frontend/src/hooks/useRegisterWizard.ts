"use client";

import { useCallback, useState, useTransition } from "react";
import { useRouter } from "next/navigation";
import { useForm, useWatch, type DefaultValues, type FieldValues, type Path, type Resolver } from "react-hook-form";
import { useToast } from "@/components/feedback/ToastProvider";
import { useRemoteFieldValidation, type RemoteField } from "@/hooks/useRemoteFieldValidation";
import { TOTAL_STEPS } from "@/components/auth/register/RegisterWizardLayout";
import type { FieldStatus } from "@/components/ui/TextField";
import type { AccountType } from "@/lib/account-type";
import type { ActionResult } from "@/lib/api/problem";

type WizardConfig<T extends FieldValues> = {
  accountType: AccountType;
  resolver: Resolver<T>;
  defaultValues: DefaultValues<T>;
  /** Fields that must be filled to leave each step (index 0 = step 1). */
  stepFields: Path<T>[][];
  /** Form fields checked against the API on blur. */
  remoteFields: Partial<Record<Path<T>, RemoteField>>;
  submit: (data: T) => Promise<ActionResult<{ redirectTo: string }>>;
};

/** State machine shared by both sign-up wizards (legacy registrationForm / enterpriseForm in app.js). */
export function useRegisterWizard<T extends FieldValues>(config: WizardConfig<T>) {
  const router = useRouter();
  const notify = useToast();
  const [step, setStep] = useState(1);
  const [submitting, startSubmit] = useTransition();

  const form = useForm<T>({ resolver: config.resolver, defaultValues: config.defaultValues, mode: "onBlur" });
  const values = useWatch({ control: form.control }) as Partial<T>;

  const onInvalid = useCallback((message: string) => notify({ type: "danger", title: "Atenção", message }), [notify]);
  const remote = useRemoteFieldValidation(config.accountType, onInvalid);

  const stepFields = config.stepFields[step - 1] ?? [];
  const stepFilled = stepFields.every((field) => Boolean(values[field]));
  const stepHasLocalErrors = stepFields.some((field) => form.getFieldState(field, form.formState).error);
  const canContinue = stepFilled && !stepHasLocalErrors && !remote.isChecking && !remote.hasErrors;

  const statusOf = (field: Path<T>): FieldStatus => {
    const remoteField = config.remoteFields[field];
    if (remoteField && remote.checking[remoteField]) {
      return "checking";
    }
    if ((remoteField && remote.errors[remoteField]) || form.getFieldState(field, form.formState).error) {
      return "error";
    }
    return values[field] ? "valid" : "idle";
  };

  const validateRemote = (field: Path<T>) => {
    const remoteField = config.remoteFields[field];
    if (remoteField) {
      void remote.validate(remoteField, String(form.getValues(field) ?? ""));
    }
  };

  const next = async () => {
    if (await form.trigger(stepFields)) {
      setStep((current) => Math.min(current + 1, TOTAL_STEPS));
    }
  };

  const back = () => setStep((current) => Math.max(current - 1, 1));

  const submit = form.handleSubmit((data) =>
    startSubmit(async () => {
      const result = await config.submit(data);
      if (result.ok) {
        notify({ type: "success", title: "Sucesso", message: "Conta criada com sucesso!" });
        router.replace(result.data.redirectTo);
        router.refresh();
        return;
      }
      // The legacy wizard silently reloaded on server errors; now the message is shown (FIX).
      Object.entries(result.fieldErrors).forEach(([field, message]) => form.setError(field as Path<T>, { message }));
      notify({ type: "danger", title: "Atenção", message: result.message });
    }),
  );

  return { form, step, next, back, submit, submitting, canContinue, statusOf, validateRemote };
}
