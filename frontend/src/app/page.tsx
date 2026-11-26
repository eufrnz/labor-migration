import { PageLoader } from "@/components/ui/PageLoader";
import { LogoHeader } from "@/components/ui/LogoHeader";
import { Button } from "@/components/ui/Button";
import { WelcomeCarousel } from "@/components/welcome/WelcomeCarousel";

/** Legacy resources/views/index.blade.php (route "/"). */
export default function WelcomePage() {
  return (
    <>
      <PageLoader />
      <div className="flex flex-col justify-between items-center self-center min-h-screen text-center gap-8 px-5 py-5 sm:py-9">
        <div className="w-full">
          <LogoHeader />
        </div>

        <WelcomeCarousel />

        <div className="w-full max-w-2xl">
          <Button href="/choose">Começar</Button>
        </div>
      </div>
    </>
  );
}
