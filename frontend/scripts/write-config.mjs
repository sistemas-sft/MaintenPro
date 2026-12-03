// Escribe la URL publica de la API en el build de produccion (variable API_URL).
import { existsSync, writeFileSync } from 'node:fs';

const apiUrl = (process.env.API_URL ?? '').trim().replace(/\/$/, '');
const destino = new URL('../dist/frontend/browser/config.js', import.meta.url);

if (!/^https?:\/\/[^\s'"<>]+\/api$/.test(apiUrl)) {
  console.error('Defina API_URL con el formato https://servidor/api');
  process.exit(1);
}
if (!existsSync(destino)) {
  console.error('No existe el build. Ejecute primero: npm run build');
  process.exit(1);
}

writeFileSync(destino, `window.maintenProConfig = { apiUrl: ${JSON.stringify(apiUrl)} };\n`);
console.log('config.js actualizado.');
