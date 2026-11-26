import { forwardRef, type InputHTMLAttributes, type ReactNode } from "react";
import { Spinner } from "@/components/ui/Spinner";

/**
 * Port of x-input: label + input with the async-validation status icon on the right
 * (spinner while checking, blue check when valid, red exclamation on error).
 */
export type FieldStatus = "idle" | "checking" | "valid" | "error";

export const INPUT_CLASSES =
  "bg-gray-50/85 backdrop-blur-md border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-blue-500 focus:border-blue-500 block w-full p-2.5 pr-10 dark:bg-gray-700/85 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-blue-500 dark:focus:border-blue-500 placeholder:text-neutral-400 disabled:opacity-50 disabled:bg-gray-200 dark:disabled:bg-gray-800 dark:disabled:text-gray-500";

type TextFieldProps = InputHTMLAttributes<HTMLInputElement> & {
  name: string;
  label: ReactNode;
  status?: FieldStatus;
};

export const TextField = forwardRef<HTMLInputElement, TextFieldProps>(function TextField(
  { name, label, status = "idle", className, ...inputProps },
  ref,
) {
  return (
    <div>
      <label htmlFor={name} className="block mb-2 text-sm font-medium text-gray-900 dark:text-white">
        {label}
      </label>
      <div className="relative">
        <input
          ref={ref}
          id={name}
          name={name}
          aria-invalid={status === "error"}
          className={className ? `${INPUT_CLASSES} ${className}` : INPUT_CLASSES}
          {...inputProps}
        />
        <StatusIcon status={status} />
      </div>
    </div>
  );
});

function StatusIcon({ status }: { status: FieldStatus }) {
  if (status === "checking") {
    return (
      <div className="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none">
        <Spinner />
      </div>
    );
  }
  if (status === "valid") {
    return (
      <div className="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none transition-opacity duration-300">
        <svg className="w-5 h-5 text-blue-500" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth="2">
          <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
        </svg>
      </div>
    );
  }
  if (status === "error") {
    return (
      <div className="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none text-red-500">
        <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth="2">
          <path strokeLinecap="round" strokeLinejoin="round" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      </div>
    );
  }
  return null;
}
