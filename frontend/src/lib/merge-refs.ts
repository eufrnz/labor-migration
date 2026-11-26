import type { Ref, RefCallback } from "react";

/** Combines several refs (e.g. React Hook Form's register ref and an input-mask ref). */
export function mergeRefs<T>(...refs: (Ref<T> | undefined)[]): RefCallback<T> {
  return (value) => {
    refs.forEach((ref) => {
      if (typeof ref === "function") {
        ref(value);
      } else if (ref) {
        (ref as { current: T | null }).current = value;
      }
    });
  };
}
