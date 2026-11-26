/** Port of x-spinner. */
export function Spinner({ color = "text-sky-600", className = "" }: { color?: string; className?: string }) {
  return (
    <div
      className={`animate-spin inline-block w-5 h-5 border-[3px] border-current border-t-transparent ${color} rounded-full ${className}`.trim()}
      role="status"
      aria-label="loading"
    >
      <span className="sr-only">Carregando...</span>
    </div>
  );
}
