/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,ts}'],
  theme: {
    extend: {
      colors: {
        pixel: {
          bg: 'var(--pixel-bg)',
          surface: 'var(--pixel-surface)',
          text: 'var(--pixel-text)',
          primary: 'var(--pixel-primary)',
          accent: 'var(--pixel-accent)',
          border: 'var(--pixel-border)',
          muted: 'var(--pixel-muted)',
          success: 'var(--pixel-success)',
          shadow: 'var(--pixel-shadow)',
        },
      },
      fontFamily: {
        display: ['Georgia', '"Times New Roman"', '"Noto Serif SC"', '"Songti SC"', 'STSong', 'serif'],
        body: ['"PingFang SC"', '"Microsoft YaHei"', '"Hiragino Sans GB"', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        pixel: '0 6px 18px -6px rgba(0, 0, 0, 0.25)',
        'pixel-sm': '0 2px 8px rgba(0, 0, 0, 0.12)',
      },
    },
  },
  plugins: [],
}
