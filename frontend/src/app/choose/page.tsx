import { PageLoader } from "@/components/ui/PageLoader";
import { LogoHeader } from "@/components/ui/LogoHeader";
import { Button } from "@/components/ui/Button";

/** Legacy resources/views/choose.blade.php. */
export default function ChooseAccountTypePage() {
  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between items-center self-center min-h-screen text-center gap-8 px-5 py-5 sm:py-9">
        <div className="w-full">
          <LogoHeader />
        </div>

        <div className="flex flex-col items-center justify-center w-full max-w-2xl gap-8">
          <img src="/img/auth.svg" className="w-[17rem] h-auto" alt="" />
          <div className="text-center mb-8">
            <h2 className="text-3xl font-black text-gray-900 dark:text-white">
              Um clique, <br />
              uma oportunidade.
            </h2>
          </div>
        </div>

        <div className="w-full max-w-2xl">
          <Button href="/workers/auth">Trabalhador</Button>
          <Button href="/enterprises/auth" variant="outline">
            Empresa
          </Button>
        </div>
      </div>
    </>
  );
}
