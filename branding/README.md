# Marca e iconos

## Logo e icono de la aplicación

El logo de K34 Toolbox es una "K" geométrica en cian sobre un cuadrado
redondeado oscuro.

| Archivo | Uso |
|---|---|
| `branding/k34-toolbox.png` | Logo, 512 × 512 px |
| `desktopApp/icons/icon.icns` | Icono de la app en macOS (`iconFile` del bloque `macOS` de `desktopApp/build.gradle.kts`) |
| `desktopApp/icons/icon.ico` | Icono de la app en Windows, de 16 a 256 px (`iconFile` del bloque `windows`) |
| `desktopApp/icons/icon-mac-1024.png`, `icon-win-1024.png` | Originales a 1024 × 1024 px de los iconos de macOS y Windows (`k34-toolbox.png` de esa carpeta es una copia del de Windows) |

**Autoría:** el logo y los iconos de la aplicación son obra de K34 Software,
© 2026 K34 Software. Todos los derechos reservados.

## No están cubiertos por Apache-2.0

La licencia Apache-2.0 cubre el **código** de este repositorio. **No** cubre:

- los nombres "K34", "K34 Toolbox" y "K34 Software";
- el logo de K34 Toolbox y los iconos de la aplicación de la tabla de arriba.

Que estos archivos estén en el repositorio no te da permiso para usarlos: son
marcas de K34 Software (la sección 6 de la licencia Apache-2.0 tampoco concede
derechos sobre marcas).

## Condiciones de uso de la marca

Puedes:

- usar, modificar y redistribuir el código según la licencia Apache-2.0;
- redistribuir las versiones oficiales sin modificar, con su nombre y su icono;
- mencionar el nombre para referirte al proyecto, por ejemplo "basado en
  K34 Toolbox", siempre que no dé a entender que es la versión oficial.

No puedes:

- publicar una versión modificada con el nombre "K34 Toolbox" ni con el logo
  o los iconos de la aplicación: usa otro nombre y otro icono;
- dar a entender que K34 Software respalda, revisa o mantiene tu versión;
- usar el logo o el nombre en otros productos o servicios.

Para cualquier otro uso, pide permiso a K34 Software a través de
[k34.es](https://k34.es).

## Iconos de la interfaz

Están en `shared/src/commonMain/composeResources/drawable/` y, a diferencia
del logo, **sí** se distribuyen bajo licencia libre:

| Iconos | Origen | Licencia |
|---|---|---|
| `ic_budgets`, `ic_calendar`, `ic_expenses`, `ic_folder`, `ic_menu_dots`, `ic_note_folio`, `ic_notes`, `ic_pin`, `ic_save_document`, `ic_today` | Originales de K34 Toolbox, creados con asistencia de Claude (Anthropic) | Apache-2.0 (como el resto del proyecto) |
| Todos los demás (`ic_ajustes`, `ic_arrow_left`, `ic_arrow_right`, `ic_attachment`, `ic_check`, `ic_clipboard`, `ic_close`, `ic_delete`, `ic_edit`, `ic_link`, `ic_mail`, `ic_minus`, `ic_note`, `ic_people`, `ic_person`, `ic_plus`, `ic_print`, `ic_repeat`, `ic_search`, `ic_send`, `ic_settings`, `ic_tag`, `ic_view`, `ic_warning`) | [Feather Icons](https://feathericons.com) | MIT, © 2013-2023 Cole Bemis (`licenses/feather-MIT.txt`) |

Si añades un icono, anota su origen en esta tabla y, si no es original ni de
Feather, añade su licencia a `licenses/` y a `NOTICE`.
