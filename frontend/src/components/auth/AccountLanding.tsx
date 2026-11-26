import type { ReactNode } from "react";
import { PageLoader } from "@/components/ui/PageLoader";
import { LogoHeader } from "@/components/ui/LogoHeader";
import { Button } from "@/components/ui/Button";
import { AREA_PATH, type AccountType } from "@/lib/account-type";

const CONTENT: Record<AccountType, { image: string; title: ReactNode }> = {
  WORKER: {
    image: "/img/auth-worker.png",
    title: (
      <>
        Labor para você <br />
        Trabalhador
      </>
    ),
  },
  COMPANY: {
    image: "/img/auth-enterprise.png",
    title: (
      <>
        Labor para
        <br /> empresas
      </>
    ),
  },
};

/** Legacy workers/auth.blade.php and enterprises/auth.blade.php (one component, two configurations). */
export function AccountLanding({ accountType }: { accountType: AccountType }) {
  const { image, title } = CONTENT[accountType];
  const area = AREA_PATH[accountType];

  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between items-center self-center min-h-screen text-center gap-8 px-5 py-5 sm:py-9">
        <div className="w-full">
          <LogoHeader />
        </div>

        <div className="flex flex-col items-center justify-center w-full max-w-2xl gap-8">
          <img src={image} className="w-[17rem] h-auto" alt="" />
          <h2 className="text-3xl font-black text-gray-900 dark:text-white">{title}</h2>
        </div>

        <div className="navigation-area mx-auto w-full max-w-2xl">
          <Button href={`${area}/login`}>Entrar</Button>
          <Button href={`${area}/register`} variant="outline">
            Criar conta
          </Button>
        </div>
      </div>
    </>
  );
}
