/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        cricket: {
          dark: '#0f172a',
          green: '#15803d',
          gold: '#ca8a04',
        },
      },
    },
  },
  plugins: [],
}
