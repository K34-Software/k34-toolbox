# Política de seguridad / Security policy

## Versiones soportadas

Solo la última versión publicada de K34 Toolbox recibe correcciones de seguridad.

## Cómo informar de una vulnerabilidad

**No abras un issue público.** Usa una de estas dos vías:

- **"Report a vulnerability"** en la pestaña *Security* del repositorio
  (GitHub Private Vulnerability Reporting), o
- un correo a **laura@k34.es**.

Incluye la versión de la app, tu sistema operativo, los pasos para
reproducir el problema y qué impacto crees que tiene.

## Plazos orientativos

- Acuse de recibo: 7 días.
- Evaluación inicial: 14 días.
- Corrección o mitigación: según la gravedad, con el objetivo de 90 días.

K34 Toolbox es un proyecto gratuito mantenido con recursos limitados: estos
plazos son un compromiso razonable, no una garantía. Cuando la corrección esté
publicada, daremos crédito a quien informó si así lo desea.

## Alcance

K34 Toolbox funciona sin conexión y guarda los datos en el equipo del
usuario (ver [docs/PRIVACY.md](docs/PRIVACY.md)). Son especialmente
relevantes los fallos que permitan leer o escribir archivos fuera de la
carpeta de datos (por ejemplo, al restaurar una copia de seguridad o al
manejar adjuntos) o que corrompan los datos.

---

**English summary.** Only the latest release is supported. Do not open a
public issue: report vulnerabilities through GitHub's "Report a
vulnerability" (Security tab) or by email to **laura@k34.es**, with version,
OS, reproduction steps and impact. Target times: acknowledgement 7 days,
initial assessment 14 days, fix or mitigation within 90 days depending on
severity (best effort, not a guarantee).
