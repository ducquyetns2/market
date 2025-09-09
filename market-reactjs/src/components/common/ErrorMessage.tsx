type Props = {
  children: string;
  className?: string;
};

export default function ErrorMessage({ children, className }: Props) {
  return <h2 className={`text-red-600 ${className}`}>{children}</h2>;
}
