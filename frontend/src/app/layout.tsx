import type { Metadata, Viewport } from "next";
import { Inter } from "next/font/google";
import "./globals.css";
import { Providers } from "./providers";

const inter = Inter({ subsets: ["latin"], display: "swap" });

export const metadata: Metadata = {
  title: "Labor",
  manifest: "/manifest.webmanifest",
  icons: {
    shortcut: "/img/lb-blue.svg",
    apple: "/img/auth-worker.png",
  },
  appleWebApp: { capable: true, statusBarStyle: "black" },
  other: { "mobile-web-app-capable": "yes" },
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  maximumScale: 1,
  userScalable: false,
  themeColor: "#0ea5e9",
};

/**
 * Applies the saved theme and font size before the first paint.
 * Same localStorage keys and values as the legacy app.js ("theme", "font-level").
 */
const preferencesScript = `(function(){try{
var d=document.documentElement;
if(localStorage.getItem('theme')==='dark'){d.classList.add('dark');}
var s={'0':'14px','1':'16px','2':'18px','3':'20px'}[localStorage.getItem('font-level')||'1'];
d.style.fontSize=s||'16px';
}catch(e){}})();`;

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="pt-br" suppressHydrationWarning>
      <head>
        <script dangerouslySetInnerHTML={{ __html: preferencesScript }} />
      </head>
      <body className={`${inter.className} bg-white dark:bg-gray-900 transition-colors duration-500`}>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
