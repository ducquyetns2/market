import { ReactNode } from "react";

type Props = {
  className?: string;
  children?: ReactNode;
  disabled?: boolean;
  type?: "button" | "submit" | "reset";
  onClick?: (e: React.MouseEvent<HTMLButtonElement>) => void;
};

function Button({ className, type, onClick, disabled, children }: Props) {
  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={`whitespace-nowrap rounded-md p-2 hover:opacity-85 ${className}`}
    >
      {children}
    </button>
  );
}

export default Button;
