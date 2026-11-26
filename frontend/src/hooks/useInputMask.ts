"use client";

import { useEffect, useRef } from "react";
import IMask from "imask";

type MaskInstance = ReturnType<typeof IMask>;

/** Masks used by the legacy app.js (the CNPJ mask had 15 digits — fixed, see FIXES.md). */
export const MASKS = {
  cpf: "000.000.000-00",
  cnpj: "00.000.000/0000-00",
  date: "00/00/0000",
  phone: [{ mask: "(00) 0000-0000" }, { mask: "(00) 00000-0000" }],
  zipCode: "00000-000",
  username: /^@?[A-Za-z0-9._]{0,49}$/,
  time: "00:00",
} as const;

type MaskDefinition = (typeof MASKS)[keyof typeof MASKS];

/**
 * Attaches an IMask to an input and reports the masked value through `onAccept`
 * (so React Hook Form receives the formatted text, as the legacy form did).
 */
export function useInputMask(mask: MaskDefinition, onAccept: (value: string) => void) {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const maskRef = useRef<MaskInstance | null>(null);
  const acceptRef = useRef(onAccept);

  useEffect(() => {
    acceptRef.current = onAccept;
  }, [onAccept]);

  useEffect(() => {
    if (!inputRef.current) {
      return;
    }
    const options = Array.isArray(mask)
      ? { mask: mask.map((item) => ({ ...item })) }
      : { mask: mask as string | RegExp };
    const instance = IMask(inputRef.current, options as Parameters<typeof IMask>[1]);
    instance.on("accept", () => acceptRef.current(instance.value));
    maskRef.current = instance;
    return () => instance.destroy();
  }, [mask]);

  return inputRef;
}
