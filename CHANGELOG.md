# Changelog

Todos los cambios relevantes de K34 Toolbox. El formato sigue
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa
[versionado semántico](https://semver.org/lang/es/).

## [1.0.0] - Sin publicar

Primera versión pública.

### Añadido

- Calendario mensual con categorías de color y exportación a `.ics` (hora
  local, sin desplazamiento al importar).
- Notas en Markdown con vista renderizada e interruptor ver/editar, carpetas,
  búsqueda, adjuntos (copiados o enlazados), exportación a `.md`, copia al
  portapapeles y vínculos con eventos.
- Presupuestos con clientes, artículos, IVA y retención, estados y PDF con
  logo, en el idioma de la app y con el pie "Documento sin validez como
  factura".
- Gastos e ingresos con categorías, límite mensual con aviso, movimientos
  recurrentes y resúmenes por periodo.
- Copias de seguridad `.zip` (base de datos, adjuntos y manifiesto) con
  restauración validada y copia `.bak` previa de los datos actuales.
- Interfaz en español e inglés; tema claro, oscuro o automático.
- Instaladores `.dmg` (macOS) y `.msi` (Windows).

### Notas

- El esquema de la base de datos parte de la versión 1. Las bases de datos
  de versiones de prueba anteriores a la 1.0.0 no se abren: la app lo explica
  en pantalla y no las modifica.
- Recordatorios de eventos, etiquetas de notas y eventos recurrentes quedan
  para la 1.1.

[1.0.0]: https://github.com/K34-Software/k34-toolbox/releases/tag/v1.0.0
