/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./index.html", "./src/**/*.{vue,js}"],
  darkMode: "class",
  theme: {
    extend: {
      colors: {
        primary: "#49b1f5",
        "primary-soft": "#5cbfef",
        ink: "#4b4948",
        night: "#282828",
        panel: "#303030",
      },
      boxShadow: {
        card: "0 8px 24px rgba(7, 17, 27, 0.07)",
        "card-hover": "0 14px 36px rgba(7, 17, 27, 0.14)",
      },
      borderRadius: {
        card: "10px",
      },
      fontFamily: {
        sans: [
          "Helvetica Neue",
          "Helvetica",
          "PingFang SC",
          "Hiragino Sans GB",
          "Microsoft YaHei",
          "Arial",
          "sans-serif",
        ],
      },
    },
  },
  corePlugins: {
    preflight: true,
  },
  plugins: [],
};
