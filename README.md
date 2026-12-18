# El Ahorcado (Jetpack Compose)

Proyecto de PMDM — aplicación completa del juego El Ahorcado con Jetpack Compose y Material 3.

Autor: Iván Martín Molina

## Requisitos

- Android Studio (Ladybug o superior recomendado)
- JDK 17
- Emulador o dispositivo con API 24+

## Cómo abrir y ejecutar

1. Abre la carpeta del proyecto en Android Studio (`File > Open`).
2. Espera a que Gradle sincronice.
3. Pulsa **Run** sobre un emulador o dispositivo.

## Funcionalidades

1. **Inicio**: nombre del jugador (validación), categoría y dificultad.
2. **Juego**: palabra oculta, campo de letra con `Probar`, letras usadas, imagen del ahorcado, barra de intentos, pistas (si están activadas) y diálogo de abandono.
3. **Resultado**: puntuación, resumen de palabras en `LazyColumn`, compartir con `Intent.ACTION_SEND` y volver a jugar.
4. **Ajustes**: tema oscuro en vivo, palabras por partida (5/10), pistas y mostrar categoría.

La interfaz está en español por defecto (`values/`) y en inglés si el dispositivo está en inglés (`values-en/`).

## Paquete

`com.dam.ahorcado`
