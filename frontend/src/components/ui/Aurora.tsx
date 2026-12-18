export default function Aurora({ className = "" }: { className?: string }) {
  return (
    <div className={`pointer-events-none absolute inset-0 -z-10 overflow-hidden ${className}`} aria-hidden="true">
      <div className="absolute -top-32 right-[-10%] h-[28rem] w-[28rem] rounded-full bg-brand-200/60 blur-[90px] animate-aurora" />
      <div className="absolute top-24 left-[-12%] h-[24rem] w-[24rem] rounded-full bg-accent-100/80 blur-[100px] animate-aurora-slow" />
      <div className="absolute bottom-[-18%] left-1/3 h-[26rem] w-[26rem] rounded-full bg-brand-100/70 blur-[110px] animate-aurora" />
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_top,rgba(255,255,255,0.9),transparent_60%)]" />
    </div>
  );
}
