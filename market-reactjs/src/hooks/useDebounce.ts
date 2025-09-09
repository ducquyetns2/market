import { useState, useEffect } from "react";

export default function useDebounce<T>(value: T, delay = 500): T {
  const [debouncedValue, setDebouncedvalue] = useState(value);
  useEffect(() => {
    const timeout = setTimeout(() => {
      setDebouncedvalue(value);
    }, delay);
    return () => clearTimeout(timeout);
  }, [value, delay]);
  return debouncedValue;
}
