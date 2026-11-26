"use client";

import { useCallback, useState } from "react";
import { api } from "@/lib/api/browser-client";
import type { AccountType } from "@/lib/account-type";
import type { FieldValidationResponse } from "@/lib/api/types";

export type RemoteField = "EMAIL" | "USERNAME" | "CPF" | "CNPJ" | "PHONE";

/**
 * Checks format + availability of a sign-up field on blur (legacy validateField → /api/validate-field).
 * Keeps per-field "checking" flags and error messages for the status icons.
 */
export function useRemoteFieldValidation(accountType: AccountType, onInvalid: (message: string) => void) {
  const [checking, setChecking] = useState<Partial<Record<RemoteField, boolean>>>({});
  const [errors, setErrors] = useState<Partial<Record<RemoteField, string>>>({});

  const validate = useCallback(
    async (field: RemoteField, value: string) => {
      setErrors((current) => ({ ...current, [field]: undefined }));
      if (!value) {
        return;
      }
      setChecking((current) => ({ ...current, [field]: true }));
      try {
        const result = await api<FieldValidationResponse>("/validation/field", {
          method: "POST",
          body: { field, value, accountType },
        });
        if (!result.valid) {
          const message = result.message ?? "Dado inválido.";
          setErrors((current) => ({ ...current, [field]: message }));
          onInvalid(message);
        }
      } catch {
        // Network failures do not block the wizard; the backend validates again on submit.
      } finally {
        setChecking((current) => ({ ...current, [field]: false }));
      }
    },
    [accountType, onInvalid],
  );

  const isChecking = Object.values(checking).some(Boolean);
  const hasErrors = Object.values(errors).some(Boolean);

  return { validate, checking, errors, isChecking, hasErrors };
}
