type Props = {
  src: string;
  className?: string;
};

function Image({ src, className }: Props) {
  return <img src={src} className={`object-cover ${className}`} />;
}

export default Image;
