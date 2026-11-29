# LuxRay Widget (teléfono Samsung / One UI)

Widget nativo de Android para la pantalla de inicio que muestra hasta 6 actividades pendientes de LuxRay.

## Decisiones

- Es un proyecto Android de **teléfono** independiente. El módulo `luxraywaer/android` es Wear OS y no puede crear widgets de launcher.
- Los datos se leen de la API pública de Render con la sesión del usuario.
- La transparencia se configura **por widget**, desde el propio widget (⚙) o al añadirlo.
- Al tocar una actividad se abre una pantalla nativa con el detalle y un botón para abrir el curso en la PWA.

## Compilar e instalar

```powershell
cd android-widget
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Requiere Android SDK 36 y JDK 17+. `local.properties` queda fuera del repositorio.

## Uso

1. Abrir la app **LuxRay Widget** e iniciar sesión con la cuenta de LuxRay.
2. Mantener pulsado un espacio libre de la pantalla de inicio y añadir el widget **Actividades pendientes**.
3. Al añadirlo se abre la configuración: deslizar para elegir la visibilidad del fondo (0 % = transparente, 100 % = opaco) y pulsar **Guardar**.
4. El botón ⚙ del widget permite cambiar esa transparencia en cualquier momento.
5. El botón ↻ fuerza una sincronización; el sistema también actualiza cada 30 minutos.

## Fuentes de datos

- `GET /api/cursos/mis-cursos`: cursos inscritos y progreso.
- `GET /api/cursos/{id}`: lecciones del curso.
- `GET /api/cursos/expediente`: entregas y su estado por lección.

Una actividad aparece como pendiente cuando su versión vigente no está `APROBADA`. La nota y el avance siguen siendo autoridad del backend; el widget no marca actividades.

## Seguridad

El JWT se guarda con `EncryptedSharedPreferences`. Si el backend responde 401/403, la app borra el token y el widget muestra «Inicia sesión en la app para ver tus actividades».

## Limitaciones

- Las cuentas demo de Render pueden dormir; el widget reintenta ante 502/503/504 indirectamente al volver a sincronizar.
- El widget muestra hasta 6 actividades y consulta hasta 6 cursos por actualización.
