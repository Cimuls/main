/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./app/src/main/assets/index.html"],
  theme: {
    extend: {
      colors: {
        obsidian: "#080B12",
        surface: "#182236",
        eblue: "#0866FF",
        eblueGlow: "#0866FF",
        elime: "#B7FF00",
        fox: "#FF7518",
        foxAlt: "#FF7518",
        danger: "#FF3B5C",
        hudBorder: "#2A3852"
      },
      fontFamily: {
        hud: ["Trebuchet MS", "Arial", "sans-serif"],
        digital: ["Consolas", "Monaco", "monospace"],
        sans: ["Arial", "system-ui", "sans-serif"]
      }
    }
  },
  plugins: []
};
