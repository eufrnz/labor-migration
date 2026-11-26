import Link from "next/link";
import type { ButtonHTMLAttributes, ReactNode } from "react";

/**
 * Port of the legacy Blade components x-btn-primary, x-btn-outline, x-btn-outline-account and x-btn-red.
 * Each variant keeps the exact class list of the original (the anchor and button versions differ slightly,
 * as they did in Blade). The wrapping <div> is kept because it affects the layout.
 */
export type ButtonVariant = "primary" | "outline" | "outlineAccount" | "danger";

const anchorClasses: Record<ButtonVariant, string> = {
  primary:
    "flex items-center gap-2 justify-center text-white bg-sky-600/85 backdrop-blur-md hover:bg-sky-800/85 focus:ring-2 focus:ring-sky-300/55 font-medium rounded-full text-base px-6 py-3.5 me-2 mb-2 dark:bg-sky-600/85 dark:hover:bg-sky-700/85 focus:outline-none dark:focus:ring-sky-800/55 w-full disabled:opacity-50 disabled:cursor-not-allowed",
  outline:
    "flex gap-3 items-center justify-center text-sky-600 bg-white/75 border border-gray-300 focus:outline-none hover:bg-gray-100 focus:ring-4 focus:ring-gray-100 font-medium rounded-full text-base px-6 py-3.5 me-2 mb-2 dark:bg-gray-800/75 dark:text-white dark:border-gray-600 dark:hover:bg-gray-700 dark:hover:border-gray-600 dark:focus:ring-gray-700 w-full disabled:opacity-50 disabled:cursor-not-allowed",
  outlineAccount:
    "flex gap-3 text-gray-900 bg-white/75 border border-gray-300 focus:outline-none hover:bg-gray-100 focus:ring-4 focus:ring-gray-100 font-medium items-center justify-center rounded-full text-base px-6 py-3.5 me-2 mb-2 dark:bg-gray-800/75 dark:text-white dark:border-gray-600 dark:hover:bg-gray-700 dark:hover:border-gray-600 dark:focus:ring-gray-700 w-full",
  danger:
    "flex gap-3 text-white bg-red-500/85 backdrop-blur-md hover:bg-red-800/85 focus:ring-2 focus:ring-red-300/55 font-medium justify-center items-center rounded-full text-base px-6 py-3.5 me-2 mb-2 dark:bg-red-600/85 dark:hover:bg-red-700/85 focus:outline-none dark:focus:ring-red-800/55 w-full",
};

const buttonClasses: Record<ButtonVariant, string> = {
  primary:
    "text-white gap-2 flex items-center justify-center bg-sky-600/85 backdrop-blur-md hover:bg-sky-800/85 focus:ring-2 focus:ring-sky-300/55 font-medium rounded-full text-base px-6 py-3.5 me-2 mb-2 dark:bg-sky-600/85 dark:hover:bg-sky-700/85 focus:outline-none dark:focus:ring-sky-800/55 w-full disabled:opacity-50 disabled:cursor-not-allowed",
  outline: anchorClasses.outline,
  outlineAccount:
    "flex gap-3 text-gray-900 bg-white/75 border border-gray-300 focus:outline-none hover:bg-gray-100 focus:ring-4 items-center justify-center focus:ring-gray-100 font-medium rounded-full text-base px-6 py-3.5 me-2 mb-2 dark:bg-gray-800/75 dark:text-white dark:border-gray-600 dark:hover:bg-gray-700 dark:hover:border-gray-600 dark:focus:ring-gray-700 w-full",
  danger: `${anchorClasses.danger} disabled:bg-red-400 disabled:dark:bg-red-400 disabled:cursor-not-allowed`,
};

type CommonProps = { variant?: ButtonVariant; className?: string; children: ReactNode };

type LinkButtonProps = CommonProps & { href: string };

type NativeButtonProps = CommonProps & ButtonHTMLAttributes<HTMLButtonElement> & { href?: undefined };

export function Button(props: LinkButtonProps | NativeButtonProps) {
  const variant = props.variant ?? "primary";
  if (props.href !== undefined) {
    const { href, className, children } = props;
    return (
      <div>
        <Link href={href} className={join(anchorClasses[variant], className)}>
          {children}
        </Link>
      </div>
    );
  }
  const { className, children, variant: _variant, type = "button", ...rest } = props;
  void _variant;
  return (
    <div>
      <button type={type} className={join(buttonClasses[variant], className)} {...rest}>
        {children}
      </button>
    </div>
  );
}

function join(base: string, extra?: string) {
  return extra ? `${base} ${extra}` : base;
}
