import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'app.cascade.media',
  appName: 'Cascade',
  webDir: 'dist',
  backgroundColor: '#0b0b10',
  android: {
    backgroundColor: '#0b0b10',
  },
  plugins: {
    SystemBars: {
      insetsHandling: 'native',
    },
  },
};

export default config;
