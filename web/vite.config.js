import { illustrations } from './illustrations.js'
import {defineConfig} from 'vite'
import react from '@vitejs/plugin-react'
export default defineConfig({
 base:'./',plugins:[react(), illustrations()],
 define:{__APP_VERSION__:JSON.stringify('1.4.7'),__SEASON_CLOCK__:'false','import.meta.env.VITE_DEMO':JSON.stringify('1')},
 build:{chunkSizeWarningLimit:1800}
})
