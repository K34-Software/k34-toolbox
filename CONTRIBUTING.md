# Cómo contribuir

¡Gracias por tu interés en K34 Toolbox! Se aceptan issues y pull requests en
español o en inglés.

## Antes de empezar

- **Errores:** abre un issue con la plantilla "Informe de error". Si es un
  problema de seguridad, **no** abras un issue: sigue [SECURITY.md](SECURITY.md).
- **Propuestas:** abre primero un issue con la plantilla "Propuesta" para
  hablarlo antes de dedicar tiempo a un cambio grande.

## Preparar el entorno

- JDK 17 o superior para lanzar Gradle (Gradle descarga por su cuenta el
  JDK 21 que usa para compilar, mediante foojay).
- `./gradlew :desktopApp:run` arranca la app.
- `./gradlew :shared:jvmTest` ejecuta los tests y verifica las migraciones
  de la base de datos. **Tiene que pasar antes de abrir un PR.**

## Normas del código

- Kotlin con el estilo oficial (`kotlin.code.style=official`).
- Todo texto visible va en los archivos `*Strings.kt` de cada módulo, **en
  español y en inglés**.
- Si cambias tablas en un `.sq`, añade la migración `N.sqm` correspondiente
  (ver [ARCHITECTURE.md](ARCHITECTURE.md)); `verifySqlDelightMigration` falla
  si no.
- Nada de telemetría, conexiones de red ni dependencias que las añadan.
- Si añades un icono o una dependencia, actualiza `branding/README.md`,
  `NOTICE` o `THIRD_PARTY_LICENSES.md` según corresponda.

## Licencia de las contribuciones y DCO

Las contribuciones se aceptan bajo la misma licencia del proyecto,
**Apache-2.0** (*inbound = outbound*). No hay CLA: en su lugar usamos el
[Developer Certificate of Origin 1.1](https://developercertificate.org/).

Cada commit debe llevar la línea `Signed-off-by` con tu nombre y correo
reales, que se añade con:

```
git commit -s
```

Con ella certificas que tienes derecho a enviar ese código bajo la licencia
del proyecto. Los PR con commits sin `Signed-off-by` no se pueden aceptar.

## Marca

El código es libre, pero el nombre "K34 Toolbox", "K34 Software" y el logo
no: ver el aviso de marca del [README](README.md).

---

**English summary.** Issues and PRs are welcome in Spanish or English.
Run `./gradlew :shared:jvmTest` before opening a PR. User-facing text goes
into the `*Strings.kt` files in both languages; schema changes need an `N.sqm`
migration. Contributions are accepted under Apache-2.0 with the Developer
Certificate of Origin: sign off every commit with `git commit -s`. Security
issues go through [SECURITY.md](SECURITY.md), not public issues.
