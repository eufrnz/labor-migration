"use client";

import { useEffect, type RefObject } from "react";

const PT_BR = {
  days: ["Domingo", "Segunda", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado"],
  daysShort: ["Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"],
  daysMin: ["Do", "Se", "Te", "Qa", "Qi", "Sx", "Sa"],
  months: ["Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"],
  monthsShort: ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"],
  today: "Hoje",
  clear: "Limpar",
  weekStart: 0,
  format: "dd/mm/yyyy",
};

type DatepickerOptions = { maxDate?: Date; minDate?: Date };

/**
 * Flowbite datepicker with the legacy configuration (pt-BR, dd/mm/yyyy, autohide, clear/today buttons).
 * `onPick` receives the formatted date when the user picks a day.
 */
export function useDatepicker(
  inputRef: RefObject<HTMLInputElement | null>,
  onPick: (value: string) => void,
  { maxDate, minDate }: DatepickerOptions = {},
) {
  const maxTime = maxDate?.getTime();
  const minTime = minDate?.getTime();

  useEffect(() => {
    const input = inputRef.current;
    if (!input) {
      return;
    }
    let picker: { destroy: () => void } | undefined;
    let cancelled = false;
    const handleChange = () => onPick(input.value);

    import("flowbite-datepicker").then(({ Datepicker }) => {
      if (cancelled) {
        return;
      }
      const locales = Datepicker.locales as Record<string, unknown>;
      locales["pt-BR"] = PT_BR;
      picker = new Datepicker(input, {
        language: "pt-BR",
        autohide: true,
        format: "dd/mm/yyyy",
        maxDate: maxTime === undefined ? undefined : new Date(maxTime),
        minDate: minTime === undefined ? undefined : new Date(minTime),
        clearBtn: true,
        todayBtn: true,
        todayBtnMode: 1,
      });
      input.addEventListener("changeDate", handleChange);
    });

    return () => {
      cancelled = true;
      input.removeEventListener("changeDate", handleChange);
      picker?.destroy();
    };
  }, [inputRef, onPick, maxTime, minTime]);
}
