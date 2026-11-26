"use client";

import { useEffect, useState } from "react";

/**
 * React port of the Flowbite carousel used on the welcome page (data-carousel="slide").
 * Reproduces Flowbite's rotation classes, its 3 s interval and the indicator classes;
 * the active indicator colour comes from globals.css (button[data-carousel-slide-to][aria-current="true"]).
 */
const INTERVAL_MS = 3000;
const ITEM_BASE = "duration-700 ease-in-out absolute inset-0 transition-transform transform";
const INDICATOR_BASE = "size-3 border bg-transparent border-gray-400 rounded-full transition-all duration-200";
const INDICATOR_ACTIVE = "bg-white dark:bg-gray-800";
const INDICATOR_INACTIVE = "bg-white/50 dark:bg-gray-800/50 hover:bg-white dark:hover:bg-gray-800";

type CarouselProps = {
  images: string[];
  onChange?: (index: number) => void;
};

export function Carousel({ images, onChange }: CarouselProps) {
  const [active, setActive] = useState(0);

  useEffect(() => {
    const timer = setInterval(() => setActive((current) => (current + 1) % images.length), INTERVAL_MS);
    return () => clearInterval(timer);
  }, [images.length, active]);

  useEffect(() => {
    onChange?.(active);
  }, [active, onChange]);

  return (
    <div id="default-carousel" className="relative w-full" data-carousel="slide">
      <div className=" relative overflow-hidden w-full min-h-96 rounded-lg">
        {images.map((src, index) => (
          <div key={src} className={`${ITEM_BASE} ${positionClasses(index, active, images.length)}`} data-carousel-item="">
            <img
              src={src}
              className="absolute block max-h-full max-w-full -translate-x-1/2 -translate-y-1/2 top-1/2 left-1/2"
              alt="..."
            />
          </div>
        ))}
      </div>

      <div className="flex flex-col items-center justify-center">
        <div className="flex space-x-3">
          {images.map((src, index) => (
            <button
              key={src}
              type="button"
              className={`${INDICATOR_BASE} ${index === active ? INDICATOR_ACTIVE : INDICATOR_INACTIVE}`}
              aria-current={index === active}
              aria-label={`Slide ${index + 1}`}
              data-carousel-slide-to={index}
              onClick={() => setActive(index)}
            />
          ))}
        </div>
      </div>
    </div>
  );
}

function positionClasses(index: number, active: number, total: number) {
  if (index === active) {
    return "translate-x-0 z-30";
  }
  if (index === (active - 1 + total) % total) {
    return "-translate-x-full z-10";
  }
  if (index === (active + 1) % total) {
    return "translate-x-full z-20";
  }
  return "hidden";
}
