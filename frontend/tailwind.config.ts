import type { Config } from "tailwindcss";
import forms from "@tailwindcss/forms";
import flowbite from "flowbite/plugin";

/**
 * Same configuration as the legacy tailwind.config.js (Tailwind 3.4.17 + forms + Flowbite plugin),
 * so every utility class renders exactly as before. Preline was removed: no `hs-*` class was used.
 */
const config: Config = {
  darkMode: "class",
  content: ["./src/**/*.{ts,tsx}", "./node_modules/flowbite/**/*.js"],
  theme: {
    extend: {
      fontFamily: {
        sans: ["Figtree", "sans-serif"],
      },
    },
  },
  plugins: [forms, flowbite],
};

export default config;
