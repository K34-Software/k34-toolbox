# Privacidad

*Última actualización: versión 1.0.0.*

K34 Toolbox es una aplicación de escritorio que **funciona sin conexión**.
K34 Software no recibe, almacena ni trata ningún dato que introduzcas en la
aplicación.

## Dónde se guardan tus datos

- **Calendario, notas, presupuestos, clientes, gastos y ajustes:** en una base
  de datos SQLite en tu equipo, en `~/.k34toolbox/` (macOS) o
  `%APPDATA%\.k34toolbox\` (Windows).
- **Adjuntos copiados:** en la subcarpeta `attachments/` de esa misma carpeta.
  Si eliges *enlazar* un adjunto en lugar de copiarlo, la app solo guarda la
  ruta al archivo original.
- **PDF de presupuestos y logo de empresa:** en la carpeta que elijas como
  "Carpeta para PDF y copias de seguridad".
- **Copias de seguridad:** archivos `.zip` que se guardan donde tú indiques.
  **No van cifradas**: guárdalas en un lugar seguro.

## Conexiones

La app no se conecta a internet: no envía datos, no tiene telemetría ni
analítica, no muestra publicidad y no busca actualizaciones. Solo abre tu
navegador si pulsas un enlace en *Ajustes → Acerca de*, y abre con las
aplicaciones de tu sistema los PDF y las carpetas que tú pidas.

## Borrar tus datos

Desinstalar la app no borra tus datos. Para eliminarlos, borra la carpeta
`.k34toolbox` indicada arriba, la carpeta de PDF y copias de seguridad, y
cualquier copia `.zip` que hayas hecho.

---

**English.** K34 Toolbox works offline. K34 Software does not receive, store
or process any data you enter. Everything is kept on your computer, in
`~/.k34toolbox/` (macOS) or `%APPDATA%\.k34toolbox\` (Windows); PDFs, the
company logo and backups go to the folder you choose. Backups are unencrypted
`.zip` files. The app makes no network connections, has no telemetry,
analytics or ads, and does not check for updates; it only opens your browser
when you click a link in *Settings → About*. Uninstalling does not remove your
data: delete the `.k34toolbox` folder, your PDF/backup folder and any backup
files to erase it.
