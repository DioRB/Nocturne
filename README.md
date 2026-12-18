# Nocturne

Reproductor de música nativo para Android de uso personal, diseñado para reproducir archivos locales y gestionar una biblioteca propia sin depender de plataformas de streaming.

El objetivo de este proyecto es doble: construir una herramienta funcional y adaptable a mis necesidades, y profundizar de manera progresiva en la arquitectura Android, el manejo multimedia y las buenas prácticas de desarrollo en Kotlin.

## Estado actual

🚧 **En preparación inicial**

Actualmente se está configurando el Android SDK (API 36.1 / Android 16) y el emulador desde Android Studio (como herramienta auxiliar). El desarrollo del código se llevará a cabo en IntelliJ IDEA.

**Próximo paso:** crear el proyecto base, configurar Gradle (Kotlin DSL) y ejecutar la primera versión mínima funcional.

## Funcionalidades previstas

- Reproducción de archivos locales en formatos **MP3, FLAC, WAV, AAC y OGG**.
- Organización de la biblioteca por **artistas, álbumes y canciones**.
- Lectura de **metadatos y portadas** integradas.
- **Búsqueda** rápida de canciones.
- Gestión de **listas de reproducción** y **favoritos**.
- Manejo de **cola de reproducción**.
- **Reproducción en segundo plano**.
- Controles multimedia desde **notificaciones y pantalla de bloqueo**.
- **Ecualizador** integrado.
- **Visualizadores de audio** y personalización de la interfaz.

## Stack tecnológico

| Área | Tecnología |
| --- | --- |
| Lenguaje | Kotlin |
| Interfaz gráfica | Jetpack Compose |
| Motor de reproducción | AndroidX Media3 / ExoPlayer |
| Acceso a archivos | MediaStore |
| Persistencia local | Room (listas, favoritos y datos) |
| Segundo plano y controles | MediaSession |
| Visualizadores (futuro) | OpenGL ES |
| Construcción | Gradle con Kotlin DSL |

## Entorno de desarrollo

- **IDE principal:** IntelliJ IDEA Ultimate 2026.2.2
- **Herramienta auxiliar:** Android Studio (gestión de Android SDK y emulador)
- **Sistema operativo:** Windows 11
- **Runtime del IDE:** OpenJDK 25 *(el JDK del proyecto se configurará de forma independiente)*
- **SDK objetivo inicial:** Android 16 (API 36.1)
- **Pruebas:** emulador Android y dispositivo físico

## Hoja de ruta

1. [x] Definición del alcance y arquitectura inicial.
2. [ ] Configuración del entorno y creación del proyecto.
3. [ ] Primera aplicación funcional.
4. [ ] Motor de reproducción musical.
5. [ ] Acceso a archivos y construcción de la biblioteca.
6. [ ] Gestión de metadatos y portadas.
7. [ ] Reproducción en segundo plano y controles del sistema.
8. [ ] Ecualizador y funcionalidades avanzadas.
9. [ ] Visualizadores personalizados con OpenGL ES.

## Metodología

El proyecto se construye de forma **incremental y didáctica**: cada componente se implementa priorizando una arquitectura modular y mantenible, documentando las decisiones técnicas y evitando añadir complejidad innecesaria antes de consolidar una base estable.
