/**
 * plugins/index.ts
 *
 * Automatically included in `./src/main.ts`
 */

// Types
import type { App } from 'vue'

import router from '@/router/router.ts'
// Plugins
import vuetify from './vuetify'
export function registerPlugins (app: App) {
  app.use(vuetify).use(router)
}
