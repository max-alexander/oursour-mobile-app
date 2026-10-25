# Coctelera Kotlin — estudio para la Prueba 2

Juego para practicar las etapas 3 (preguntas técnicas) y 4 (programación en vivo) de la Prueba 2 de DSY1105, basado en los videos del curso y en el código de esta app.

- **Versión completa (con revisión de Claude y ranking del grupo):** https://claude.ai/artifact/SjuHapUws8WotDYt8qNH6z
  Hay que abrirla con una cuenta de claude.ai a la que el dueño le haya compartido la página (con acceso de Colaborador para aparecer en el ranking).
- **Versión sin internet:** abre `coctelera-kotlin.html` en el navegador. Funcionan las preguntas de alternativas y "¿dónde está?"; en los desafíos y preguntas abiertas se muestra la solución modelo en vez de la revisión de Claude.

Modos:

1. **Preguntas técnicas:** 121 de alternativas y 19 para responder con tus palabras, por tema. Repaso inteligente: lo que fallas vuelve más seguido.
2. **¿Dónde está?:** 24 preguntas sobre en qué archivo y función está cada funcionalidad.
3. **Explicar código:** 18 fragmentos reales de la app para explicar con tus palabras.
4. **Programar en vivo:** 15 desafíos sobre el código real (modificar e implementar), revisados por Claude.
5. **En pareja:** uno pregunta con la pauta y el otro responde en voz alta, sin IA.
6. **Presentación:** reparto de los 8 temas de la etapa 1, guion y tiempo estimado.
7. **Simulacro:** 3 preguntas + 1 "¿dónde está?" + 1 explicar + 1 desafío, 20 minutos, nota de 1,0 a 7,0.

Cada pregunta tiene un botón para reportar errores; los reportes los lee el dueño de la página.

## Programar en vivo en Android Studio

Cinco de los desafíos (x1, x8, x10, x11, x12) también se pueden hacer sobre el proyecto real, con un test que revisa si quedó bien. Desde la raíz del repo (en Windows, con Git Bash):

```bash
./estudio/retos.sh                 # lista los desafíos
./estudio/retos.sh empezar x8      # muestra el enunciado y agrega el test
#   ...implementas en Android Studio y pruebas la app en el emulador...
./estudio/retos.sh revisar x8      # corre el test y muestra tu git diff
./estudio/retos.sh reiniciar x8    # deshace tus cambios para practicarlo otra vez
```

Mientras no implementes lo pedido el test no compila, y eso también cuenta como "todavía no". El test se puede correr desde Android Studio con la flecha verde (`mobile/app/src/test/java/cl/oursour/mobile/retos/`). Esa carpeta está en `.gitignore` para que no se suba por error.

Los tests usan Robolectric, así que corren sin emulador. La primera vez Gradle descarga las dependencias y tarda un poco.

Si cambia el código de la app, hay que revisar que las preguntas de "¿dónde está?" y los desafíos sigan calzando.
