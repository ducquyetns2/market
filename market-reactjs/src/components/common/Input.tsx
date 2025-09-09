import { ChangeEvent, FormEvent } from "react";

type Props = {
  type?: string;
  placeholder?: string;
  value?: string | number;
  onChange?: (event: ChangeEvent<HTMLInputElement>) => void;
  className?: string;
};

function Input({
  type = "text",
  placeholder = "",
  value,
  className,
  onChange,
}: Props) {
  return (
    <input
      type={type}
      value={value}
      onChange={onChange}
      placeholder={placeholder}
      className={`flex-1 rounded-lg border-slate-300 bg-transparent px-4 py-2 outline-none ${className}`}
    />
  );
}

export default Input;
