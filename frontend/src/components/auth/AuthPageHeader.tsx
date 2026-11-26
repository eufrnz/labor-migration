import { BackButton } from "@/components/ui/BackButton";

/** Back button + thin progress bar used on top of the login, sign-up and password pages. */
export function AuthPageHeader({ progress = 0 }: { progress?: number }) {
  return (
    <div className="flex flex-col my-1 sm:gap-5 sm:pt-5">
      <div className="flex justify-between mx-1 items-center gap-12">
        <BackButton />
      </div>
      <div className="mt-1 w-full bg-gray-200 h-1 dark:bg-gray-700 transition-all duration-300">
        <div className="bg-sky-600 h-1 transition-all duration-300" style={progress ? { width: `${progress}%` } : undefined} />
      </div>
    </div>
  );
}
