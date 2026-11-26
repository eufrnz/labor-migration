"use client";

import { createContext, useCallback, useContext, useMemo, useRef, useState, type ReactNode } from "react";

/**
 * Single notification system (port of x-flash-manager). The legacy app rendered two toasts for the same
 * "notify" event (flash-manager + a second one built with innerHTML in app.js); this keeps only the
 * flash-manager look and renders text safely (FIX S19).
 */
export type ToastType = "success" | "danger" | "warning" | "info";

export type ToastInput = { type?: ToastType; title?: string; message: string };

type Toast = Required<ToastInput> & { id: number; visible: boolean };

const AUTO_CLOSE_MS = 5000;
const LEAVE_MS = 100;

const borderByType: Record<ToastType, string> = {
  success: "border-green-500",
  danger: "border-red-500",
  warning: "border-yellow-500",
  info: "border-blue-500",
};

const ToastContext = createContext<(toast: ToastInput) => void>(() => undefined);

export function useToast() {
  return useContext(ToastContext);
}

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);
  const nextId = useRef(0);

  const dismiss = useCallback((id: number) => {
    setToasts((current) => current.map((toast) => (toast.id === id ? { ...toast, visible: false } : toast)));
    setTimeout(() => setToasts((current) => current.filter((toast) => toast.id !== id)), LEAVE_MS);
  }, []);

  const notify = useCallback(
    ({ type = "info", title = "", message }: ToastInput) => {
      const id = nextId.current++;
      setToasts((current) => [...current, { id, type, title, message, visible: true }]);
      setTimeout(() => dismiss(id), AUTO_CLOSE_MS);
    },
    [dismiss],
  );

  const value = useMemo(() => notify, [notify]);

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div className="fixed inset-0 flex flex-col items-center sm:items-end px-4 py-6 pointer-events-none z-[100] space-y-4">
        {toasts.map((toast) => (
          <div
            key={toast.id}
            role="status"
            className={`pointer-events-auto w-full max-w-sm bg-white dark:bg-gray-800 rounded-lg shadow-lg border-l-4 overflow-hidden transform transition ${
              toast.visible ? "ease-out duration-300 translate-y-0 opacity-100" : "ease-in duration-100 -translate-y-2 opacity-0"
            } ${borderByType[toast.type]}`}
          >
            <div className="p-4">
              <div className="flex items-start">
                <div className="flex-shrink-0">
                  <ToastIcon type={toast.type} />
                </div>
                <div className="ml-3 w-0 flex-1 pt-0.5">
                  <p className="text-sm font-bold text-gray-900 dark:text-white">{toast.title}</p>
                  <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">{toast.message}</p>
                </div>
                <div className="ml-4 flex flex-shrink-0">
                  <button
                    type="button"
                    onClick={() => dismiss(toast.id)}
                    className="inline-flex text-gray-400 hover:text-gray-500 focus:outline-none"
                  >
                    <span className="sr-only">Fechar</span>
                    <svg className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                      <path
                        fillRule="evenodd"
                        d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z"
                        clipRule="evenodd"
                      />
                    </svg>
                  </button>
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

function ToastIcon({ type }: { type: ToastType }) {
  if (type === "danger") {
    return (
      <svg className="h-6 w-6 text-red-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z" />
      </svg>
    );
  }
  if (type === "success") {
    return (
      <svg className="h-6 w-6 text-green-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
      </svg>
    );
  }
  return null;
}
