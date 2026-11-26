"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { Carousel } from "@/components/ui/Carousel";

const SLIDES = ["/img/cellphone.svg", "/img/like.svg", "/img/message.svg"];

const TITLES = ["A oportunidade na sua mão.", "Gostou da vaga? O trampo é seu.", "As vagas que vem até você."];

const FADE_MS = 300;

/** Carousel with the title that fades and changes along with the active slide (legacy app.js module). */
export function WelcomeCarousel() {
  const [title, setTitle] = useState("");
  const [fading, setFading] = useState(false);
  const fadeTimer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);

  const handleChange = useCallback((index: number) => {
    setFading(true);
    clearTimeout(fadeTimer.current);
    fadeTimer.current = setTimeout(() => {
      setTitle(TITLES[index] ?? "");
      setFading(false);
    }, FADE_MS);
  }, []);

  useEffect(() => () => clearTimeout(fadeTimer.current), []);

  return (
    <div className="w-full flex flex-col items-center gap-2">
      <Carousel images={SLIDES} onChange={handleChange} />
      <h1
        id="carousel-title"
        className={`text-3xl font-black text-gray-900 dark:text-white h-24 flex items-center justify-center transition-opacity duration-300 ${
          fading ? "opacity-0" : ""
        }`}
      >
        {title}
      </h1>
    </div>
  );
}
