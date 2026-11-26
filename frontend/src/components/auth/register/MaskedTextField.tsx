"use client";

import { useCallback, type FocusEvent } from "react";
import type { FieldValues, Path, UseFormReturn } from "react-hook-form";
import { TextField, type FieldStatus } from "@/components/ui/TextField";
import { MASKS, useInputMask } from "@/hooks/useInputMask";
import { mergeRefs } from "@/lib/merge-refs";

type MaskedTextFieldProps<T extends FieldValues> = {
  form: UseFormReturn<T>;
  name: Path<T>;
  label: string;
  mask: (typeof MASKS)[keyof typeof MASKS];
  status: FieldStatus;
  type?: string;
  placeholder?: string;
  inputMode?: "numeric" | "tel" | "text" | "email";
  onBlur?: () => void;
  extraRef?: React.Ref<HTMLInputElement>;
};

/** TextField bound to React Hook Form with an IMask attached (CPF, CNPJ, phone, dates). */
export function MaskedTextField<T extends FieldValues>({
  form,
  name,
  label,
  mask,
  status,
  type = "text",
  placeholder,
  inputMode,
  onBlur,
  extraRef,
}: MaskedTextFieldProps<T>) {
  const setMaskedValue = useCallback(
    (value: string) => form.setValue(name, value as never, { shouldDirty: true }),
    [form, name],
  );
  const maskRef = useInputMask(mask, setMaskedValue);
  const registration = form.register(name);

  return (
    <TextField
      {...registration}
      ref={mergeRefs(registration.ref, maskRef, extraRef)}
      label={label}
      type={type}
      placeholder={placeholder}
      inputMode={inputMode}
      status={status}
      onBlur={(event: FocusEvent<HTMLInputElement>) => {
        void registration.onBlur(event);
        onBlur?.();
      }}
    />
  );
}
