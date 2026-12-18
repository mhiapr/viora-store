interface MarqueeProps {
  items: string[];
  className?: string;
}

export default function Marquee({ items, className = "" }: MarqueeProps) {
  const doubled = [...items, ...items];
  return (
    <div className={`relative overflow-hidden ${className}`}>
      <div className="flex w-max animate-marquee gap-10 whitespace-nowrap py-3">
        {doubled.map((item, index) => (
          <span key={`${item}-${index}`} className="flex items-center gap-3 text-sm text-slate-500">
            <span className="h-1.5 w-1.5 rounded-full bg-accent-500" />
            {item}
          </span>
        ))}
      </div>
      <div className="pointer-events-none absolute inset-y-0 right-0 w-16 bg-gradient-to-l from-[#fdf8f6] to-transparent" />
      <div className="pointer-events-none absolute inset-y-0 left-0 w-16 bg-gradient-to-r from-[#fdf8f6] to-transparent" />
    </div>
  );
}
