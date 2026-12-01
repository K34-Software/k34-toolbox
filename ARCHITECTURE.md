# Arquitectura

K34 Toolbox es una app de escritorio en **Kotlin + Compose Multiplatform**
con un único target `jvm()`. El código está en dos módulos de Gradle:

| Módulo | Contenido |
|---|---|
| `desktopApp` | Solo `main.kt` (ventana) y el empaquetado: `.dmg`/`.msi`, licencias de terceros (`updateThirdPartyLicenses`) y SBOM (`cyclonedxBom`). |
| `shared` | Toda la app: UI, lógica, base de datos y tests. |

Dentro de `shared`, `commonMain` tiene casi todo (y puede usar APIs de Java,
porque el único target es la JVM); `jvmMain` tiene las piezas `actual`
ligadas a la plataforma (driver SQLite, copias, PDF, adjuntos, Koin).

## Arranque

1. `desktopApp/.../main.kt` llama a `startApp()` (`core/startup/AppStartup.kt`):
   arranca Koin y abre la base de datos.
2. Si la BD no se puede abrir, se muestra `StartupErrorScreen` en ES/EN y no
   se toca el archivo: un aviso específico si no es compatible
   (`IncompatibleDatabaseException`, buscada en toda la cadena de causas porque
   Koin la envuelve en `InstanceCreationException`) y uno genérico con la ruta y
   el error para cualquier otro fallo. La app nunca se cierra sin mensaje.
3. Si no, `App()` aplica idioma y tema desde `AppSettings` y muestra
   `OnboardingScreen` (primer arranque) o `AppNavigator`.

## Módulos funcionales

Cada uno sigue la misma estructura de paquetes:

```
<modulo>/
  domain/model        data classes puras
  domain/repository   interfaz del repositorio
  domain/usecase      casos de uso pequeños
  data/               *Dao (mapea filas de SQLDelight a modelos) y *RepositoryImpl
  ui/screen           composables
  ui/viewmodel        ViewModel con StateFlow
  i18n/               *Strings.kt con los textos ES y EN
```

| Paquete | Qué hace |
|---|---|
| `calendar` | Vista mensual, eventos, categorías y exportación `.ics` (`ExportEventsToIcs`, hora flotante RFC 5545). La recurrencia de eventos (`recurrence_rule`, `RecurrenceRule`) está en el esquema pero no tiene UI ni se expande en la vista mensual: prevista para la 1.1, no se anuncia. |
| `notes` | Notas Markdown, carpetas (`notebook`), búsqueda, adjuntos y vínculos con eventos. |
| `budgets` | Clientes, artículos, presupuestos con líneas; PDF con OpenPDF (`budgets/pdf`, textos en `BudgetPdfStrings`). |
| `expenses` | Movimientos, categorías con límite (`CheckBudgetLimitAlerts`) y resúmenes (`GetMonthlySummary`). |
| `core` | Piezas comunes (ver abajo). |

**Comunicación entre módulos.** Calendario y notas no se importan entre sí:
hablan a través de las interfaces de `core/bridge` (`CalendarBridge`,
`NotesBridge`), implementadas en `calendar/bridge` y `notes/bridge`.

## `core`

| Paquete | Qué hace |
|---|---|
| `core/db` | `Database`: envoltorio del driver con `close()`/`reopen()` para restaurar copias en caliente. `openDriver()` (jvm) gestiona el esquema. |
| `core/di` | Módulo de Koin (`AppModule.kt`, jvm). |
| `core/settings` | `AppSettings` (fila única de `app_settings`) y su repositorio. |
| `core/backup` | `BackupManager`: copias `.zip` y restauración validada. |
| `core/attachments` | Almacenamiento de adjuntos (copia o enlace). |
| `core/navigation` | `K34Module`, `ModuleRegistry` y la barra de navegación. |
| `core/i18n` | `AppLanguage`, `LocalAppLanguage` y textos compartidos (`CommonStrings`). |
| `core/designsystem` | Tema, colores, tipografía y espaciado `K34*`. |
| `core/components` | Componentes reutilizables (diálogos, botones, campos). |
| `core/util` | Dinero en céntimos (`Money.kt`), fechas y horas, carpeta de datos, versión. |

## Datos

- **SQLite con SQLDelight 2.** Las tablas y consultas están en
  `shared/src/commonMain/sqldelight/com/k34/toolbox/core/db/*.sq`, que son la
  única fuente de verdad del esquema.
- **Carpeta de datos fija:** `~/.k34toolbox/` (macOS) o
  `%APPDATA%\.k34toolbox\` (Windows), con `k34toolbox.db` y `attachments/`
  (`core/util/AppDataFolder.kt`). La carpeta que elige el usuario solo se usa
  para PDF, el logo y como destino inicial de las copias.
- **Claves foráneas** activadas en cada conexión (propiedad JDBC
  `foreign_keys`).
- **Importes** siempre en céntimos (`Long`), nunca `Double`.
- **Fechas y horas** se guardan como "hora de pared" codificada en UTC; por eso
  se leen y se formatean también en UTC (`DateTimeUtils.kt`).

### Versiones del esquema y migraciones

- `PRAGMA user_version` guarda la versión del esquema. La 1.0.0 es la
  **versión 1**, y su BD de referencia es
  `shared/src/commonMain/sqldelight/databases/1.db`.
- Al abrir (`openDriver`): BD nueva o vacía → se crea el esquema; versión
  menor → `Schema.migrate()`; versión mayor, o tablas con `user_version` 0
  (versiones de prueba) → `IncompatibleDatabaseException`.
- **Para cambiar tablas:** edita el `.sq` y añade `N.sqm` en la misma carpeta
  (la primera será `1.sqm`, que pasa de la versión 1 a la 2). Después ejecuta
  `./gradlew :shared:generateCommonMainK34ToolboxDatabaseSchema` para crear
  `2.db` y versiónalo. `verifyMigrations` (incluido en `:shared:jvmTest`)
  comprueba que `1.db` más las migraciones dan el esquema actual.

### Copias de seguridad

El `.zip` contiene la BD (hecha con `VACUUM INTO`, consistente aunque la app
esté escribiendo), `attachments/` y `manifest.json` (versión de la app,
`user_version` y fecha). Al restaurar se extrae en una carpeta temporal
(rechazando rutas fuera de ella), se valida la versión, se guardan los datos
actuales como `.bak` y se sustituyen; si algo falla, se vuelve atrás.

## Idioma

Cada módulo tiene un `*Strings.kt` con una instancia en español y otra en
inglés del mismo `data class`, de modo que el compilador obliga a rellenar
las dos. Los composables leen `LocalAppLanguage` mediante la función
`<modulo>Strings()`. Ningún texto visible debe ir escrito directamente en una
pantalla.

## Tests

`shared/src/jvmTest` usa bases de datos reales en carpetas temporales
(`TestDataFolder`). Para ejecutar los tests y la verificación de migraciones:
`./gradlew :shared:jvmTest`.
