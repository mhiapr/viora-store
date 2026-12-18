export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      fontFamily: {
        sans: ["Vazirmatn", "system-ui", "sans-serif"],
      },
      colors: {
        brand: {
          50: "#fdf2f4",
          100: "#fbe2e7",
          200: "#f7c9d3",
          500: "#c9486b",
          600: "#b23a5b",
          700: "#8f2e49",
        },
        accent: {
          100: "#fbeccb",
          500: "#d99a2b",
          600: "#c2821f",
        },
      },
      keyframes: {
        aurora: {
          "0%,100%": { transform: "translate3d(0,0,0) scale(1)", opacity: "0.75" },
          "33%": { transform: "translate3d(6%,-8%,0) scale(1.15)", opacity: "0.95" },
          "66%": { transform: "translate3d(-6%,6%,0) scale(1.05)", opacity: "0.8" },
        },
        marquee: {
          "0%": { transform: "translateX(0)" },
          "100%": { transform: "translateX(-50%)" },
        },
        shine: {
          "0%": { backgroundPosition: "0% 50%" },
          "100%": { backgroundPosition: "200% 50%" },
        },
        "spin-slow": {
          "0%": { transform: "rotateY(0deg)" },
          "100%": { transform: "rotateY(360deg)" },
        },
        "tilt-in": {
          "0%": { opacity: "0", transform: "perspective(900px) rotateX(12deg) translateY(30px)" },
          "100%": { opacity: "1", transform: "perspective(900px) rotateX(0deg) translateY(0)" },
        },
        "pulse-ring": {
          "0%": { boxShadow: "0 0 0 0 rgba(201,72,107,0.45)" },
          "70%": { boxShadow: "0 0 0 12px rgba(201,72,107,0)" },
          "100%": { boxShadow: "0 0 0 0 rgba(201,72,107,0)" },
        },
        "fade-up": {
          "0%": { opacity: "0", transform: "translateY(24px)" },
          "100%": { opacity: "1", transform: "translateY(0)" },
        },
        float: {
          "0%,100%": { transform: "translateY(0)" },
          "50%": { transform: "translateY(-8px)" },
        },
        shimmer: {
          "0%": { backgroundPosition: "200% 0" },
          "100%": { backgroundPosition: "-200% 0" },
        },
      },
      animation: {
        aurora: "aurora 18s ease-in-out infinite",
        "aurora-slow": "aurora 26s ease-in-out infinite reverse",
        marquee: "marquee 28s linear infinite",
        shine: "shine 6s linear infinite",
        "spin-slow": "spin-slow 26s linear infinite",
        "tilt-in": "tilt-in 0.8s cubic-bezier(0.2,0.7,0.2,1) both",
        "pulse-ring": "pulse-ring 1.6s infinite",
        "fade-up": "fade-up 0.6s ease-out both",
        float: "float 4s ease-in-out infinite",
        shimmer: "shimmer 3s linear infinite",
      },
    },
  },
  plugins: [],
};
