/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./index.html", "./src/**/*.{vue,js}"],
  darkMode: "class",
  theme: {
    extend: {
      colors: {
        primary: "#49b1f5",
        sidebar: "#172a36",
      },
      fontFamily: {
        sans: [
          "Helvetica Neue",
          "Helvetica",
          "PingFang SC",
          "Microsoft YaHei",
          "Arial",
          "sans-serif",
        ],
      },
    },
  },
  plugins: [],
};
