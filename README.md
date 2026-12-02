<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="branding/k34-toolbox-horizontal-fondo-oscuro.svg">
    <img alt="K34 Toolbox" src="branding/k34-toolbox-horizontal-fondo-claro.svg" width="480">
  </picture>
</p>
<p align="center">
  <img src="branding/k34-toolbox.png" alt="Logo de K34 Toolbox" width="140">
</p>

# K34 Toolbox

Calendario, notas, presupuestos y gastos en una sola app de escritorio,
gratis y sin conexión.

[![Licencia: Apache-2.0](https://img.shields.io/badge/licencia-Apache--2.0-blue)](LICENSE)
![Plataformas: macOS y Windows](https://img.shields.io/badge/plataformas-macOS%20%7C%20Windows-lightgrey)
![100 % local · sin telemetría](https://img.shields.io/badge/100%20%25%20local%20%C2%B7%20sin%20telemetr%C3%ADa-2ea44f)

![Calendario de diciembre con un evento abierto y su nota vinculada (tema oscuro)](docs/screenshots/calendario-evento-nota-oscuro.png)

## Qué es y para quién

K34 Toolbox reúne un **calendario**, **notas en Markdown**, **presupuestos** y
**gastos e ingresos** en un único programa para macOS y Windows. Está pensado
para autónomos y pequeños negocios que quieren llevar todo eso sin cuentas,
sin suscripciones y sin subir nada a la nube: es gratuito, de código abierto
y funciona sin conexión.

## Funciones

- **Calendario:** vista mensual, categorías con color, primer día de la
  semana configurable y exportación a `.ics` para llevar los eventos a otros
  calendarios.
- **Notas:** en Markdown, con **vista renderizada** e interruptor ver/editar;
  organizadas en carpetas, con búsqueda, adjuntos (copiados o enlazados),
  exportación a `.md` y copia al portapapeles.
- **Evento ↔ nota:** vincula notas a eventos del calendario; la nota aparece
  en el panel del evento y el evento, en la cabecera de la nota.
- **Presupuestos:** clientes, artículos, líneas con IVA y retención
  (calculada sobre la base imponible), estados (borrador, enviado, aceptado,
  rechazado) y PDF con el logo de tu empresa. El PDF lleva el pie "Documento
  sin validez como factura": **K34 Toolbox no es un programa de facturación**.
- **Gastos e ingresos:** categorías con **límite mensual y aviso** al
  superarlo, movimientos que se repiten y resúmenes por mes, trimestre y año.
- **Copias de seguridad:** un `.zip` con la base de datos y los adjuntos, que
  se restaura desde *Configuración* (antes se guarda una copia `.bak` de los
  datos actuales).
- **Configuración:** tema claro, oscuro o automático; español o inglés; y
  módulos que puedes activar o desactivar.

## Capturas

Todos los datos que aparecen en las capturas son **ficticios**.

| | |
|---|---|
| ![Notas en tema oscuro](docs/screenshots/notas-oscuro.png) | ![Presupuestos en tema oscuro](docs/screenshots/presupuestos-oscuro.png) |
| **Notas:** acta con la vista Markdown renderizada, tareas marcables y el evento vinculado en la cabecera. | **Presupuestos:** lista filtrable por estado y detalle con base, IVA, retención y total. |
| ![Gastos del mes en tema oscuro](docs/screenshots/gastos-mes-oscuro.png) | ![Configuración en tema oscuro](docs/screenshots/configuracion-oscuro.png) |
| **Gastos:** resumen del mes por categoría y aviso de límite superado. | **Configuración:** tema, idioma, primer día de la semana y módulos activos. |

La captura de cabecera muestra el **calendario** con un evento abierto y la
nota que tiene vinculada.

<details>
<summary>Ver las capturas en tema claro</summary>

![Calendario con un evento y su nota vinculada (tema claro)](docs/screenshots/calendario-evento-nota-claro.png)
*Calendario: evento abierto con su nota vinculada.*

![Notas en tema claro](docs/screenshots/notas-claro.png)
*Notas: lista de tareas renderizada desde Markdown.*

![Presupuestos en tema claro](docs/screenshots/presupuestos-claro.png)
*Presupuestos: presupuesto aceptado con líneas a distintos tipos de IVA.*

![Resumen anual de gastos en tema claro](docs/screenshots/gastos-anual-claro.png)
*Gastos: resumen del año con ingresos, gastos, balance y reparto por categoría.*

![Configuración en tema claro](docs/screenshots/configuracion-claro.png)
*Configuración en tema claro.*

</details>

## Descarga e instalación

Descarga el instalador de la última versión en
[Releases](https://github.com/K34-Software/k34-toolbox/releases): `.dmg`
para macOS y `.msi` para Windows.

Los instaladores **no están firmados**, así que el sistema avisará la primera
vez:

- **macOS:** si dice que no se puede abrir, ve a *Ajustes del Sistema →
  Privacidad y seguridad* y pulsa *Abrir igualmente*. Si dice que la app está
  "dañada", ejecuta en Terminal:
  `xattr -dr com.apple.quarantine "/Applications/K34 Toolbox.app"`
- **Windows:** en el aviso de SmartScreen, pulsa *Más información →
  Ejecutar de todas formas*.

Para comprobar que el archivo descargado es el publicado, calcula su huella
SHA-256 y compárala con la que aparece en la página de la versión:

```
shasum -a 256 <archivo>.dmg            # macOS (Terminal)
Get-FileHash <archivo>.msi             # Windows (PowerShell; SHA-256 por defecto)
```

## Compilar desde el código

Necesitas un **JDK 17 o superior para lanzar Gradle**; Gradle descarga por su
cuenta el **JDK 21** con el que compila (mediante foojay).

```
./gradlew :desktopApp:run                  # arrancar la app
./gradlew :shared:jvmTest                  # tests y verificación de migraciones
./gradlew :desktopApp:packageDmg           # instalador macOS (en macOS)
./gradlew :desktopApp:packageMsi           # instalador Windows (en Windows)
```

Los instaladores quedan en `desktopApp/build/compose/binaries/main/dmg/` y
`desktopApp/build/compose/binaries/main/msi/`. La estructura del código está
explicada en [ARCHITECTURE.md](ARCHITECTURE.md) y los cambios de cada versión
en [CHANGELOG.md](CHANGELOG.md).

## Privacidad

Todo se guarda en tu equipo, en `~/.k34toolbox/` (macOS) o
`%APPDATA%\.k34toolbox\` (Windows). La app no se conecta a internet, no tiene
telemetría y no busca actualizaciones. Las copias de seguridad no van
cifradas, y desinstalar la app no borra tus datos. Detalles en
[docs/PRIVACY.md](docs/PRIVACY.md).

## Próximamente (1.1)

- Recordatorios de eventos con notificación.
- Etiquetas para las notas.
- Eventos recurrentes en el calendario.

## Contribuir

Issues y PR en español o inglés. Lee [CONTRIBUTING.md](CONTRIBUTING.md): los
commits van firmados con DCO (`git commit -s`). Condiciones de uso en
[docs/TERMS_OF_USE.md](docs/TERMS_OF_USE.md).

## Seguridad

Si encuentras una vulnerabilidad, **no** abras un issue público: sigue
[SECURITY.md](SECURITY.md).

## Licencia y marca

Código bajo [Apache-2.0](LICENSE) © 2026 K34 Software. Ver también
[NOTICE](NOTICE).

"K34", "K34 Toolbox", "K34 Software" y el logo de K34 son marcas de K34
Software y **no** están cubiertos por la licencia Apache-2.0. Puedes usar,
modificar y redistribuir el código según la licencia, pero las versiones
modificadas deben usar otro nombre y otro icono y no pueden dar a entender
que K34 Software las respalda.

## Créditos

Hecho por [K34 Software](https://k34.es). Las licencias de las librerías y
recursos de terceros (incluidos los iconos de
[Feather](https://feathericons.com), MIT) están en
[THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).

---

## English

**K34 Toolbox** is a free, open-source, offline desktop app for macOS and
Windows for freelancers and small businesses, with no account and no cloud.
It brings together a **calendar** (monthly view, coloured categories, `.ics`
export), **Markdown notes** (rendered view with a view/edit toggle, folders,
search, attachments, **links to events**), **quotes** (VAT and withholding on
the taxable base, statuses, PDF with your logo — *not* an invoicing tool) and
**income/expenses** (monthly category limits with alerts, recurring entries,
month/quarter/year summaries), plus `.zip` backups, a light/dark/automatic
theme and a Spanish or English interface.

Screenshots (all data is **fictitious**):

| | | |
|---|---|---|
| ![Calendar](docs/screenshots/calendario-evento-nota-oscuro.png) | ![Notes](docs/screenshots/notas-oscuro.png) | ![Quotes](docs/screenshots/presupuestos-oscuro.png) |
| Calendar with a linked note | Rendered Markdown note | Quote with VAT and withholding |
| ![Expenses](docs/screenshots/gastos-mes-oscuro.png) | ![Settings](docs/screenshots/configuracion-oscuro.png) | |
| Monthly expenses and limit alert | Settings | |

<details>
<summary>Light theme</summary>

![Calendar, light](docs/screenshots/calendario-evento-nota-claro.png)
![Notes, light](docs/screenshots/notas-claro.png)
![Quotes, light](docs/screenshots/presupuestos-claro.png)
![Yearly expenses, light](docs/screenshots/gastos-anual-claro.png)
![Settings, light](docs/screenshots/configuracion-claro.png)

</details>

- **Download:** installers in
  [Releases](https://github.com/K34-Software/k34-toolbox/releases) (`.dmg`,
  `.msi`). They are unsigned: on macOS use *Open Anyway* in *System Settings →
  Privacy & Security* (if it says the app is "damaged", run
  `xattr -dr com.apple.quarantine "/Applications/K34 Toolbox.app"`); on
  Windows choose *More info → Run anyway* in SmartScreen. Check the SHA-256
  with `shasum -a 256` or `Get-FileHash` against the release page.
- **Build:** JDK 17+ to launch Gradle (Gradle downloads JDK 21 via foojay);
  `./gradlew :desktopApp:run`, `./gradlew :shared:jvmTest`,
  `./gradlew :desktopApp:packageDmg` / `packageMsi` (output in
  `desktopApp/build/compose/binaries/main/`).
- **Privacy:** data in `~/.k34toolbox/` or `%APPDATA%\.k34toolbox\`; no
  network connections, no telemetry. See [docs/PRIVACY.md](docs/PRIVACY.md).
- **Coming in 1.1:** event reminders, note tags and recurring events.
- **Contributing & security:** DCO sign-off (`git commit -s`), see
  [CONTRIBUTING.md](CONTRIBUTING.md); report vulnerabilities privately via
  [SECURITY.md](SECURITY.md).
- **License & trademark:** Apache-2.0. The K34 name and logo are trademarks
  and are not covered by the license. Credits: [K34 Software](https://k34.es),
  third-party licenses in [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
