import React, { ReactNode } from "react";

type Props = {
  className?: string;
  children?: ReactNode;
};

function LinkButton({ children, className }: Props) {
  return (
    <button className={`border-b-2 hover:border-blue-600 ${className}`}>
      {children}
    </button>
  );
}

export default LinkButton;
