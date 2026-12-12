import { copyFile } from 'node:fs/promises'

for (const name of ['swagger-ui.css', 'swagger-ui-bundle.js', 'swagger-ui-standalone-preset.js', 'LICENSE', 'NOTICE', 'swagger-ui-bundle.js.LICENSE.txt', 'swagger-ui-standalone-preset.js.LICENSE.txt']) {
  await copyFile('node_modules/swagger-ui-dist/' + name, 'dist/' + name)
}
await copyFile('preview/index.html', 'dist/index.html')
