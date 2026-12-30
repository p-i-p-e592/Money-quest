# MONEY QUEST

Juego educativo Android para aprender finanzas mediante misiones y preguntas.

## Incluye
- Pantalla principal con XP, monedas virtuales y retos completados.
- Mapa de misiones sobre ahorro, presupuestos, inversiones, bancos, negocios y emprendimiento.
- Preguntas con explicación y recompensas.
- Biblioteca financiera básica.
- Guardado local del progreso en el dispositivo.
- Flujo de GitHub Actions para generar un APK de depuración.

## Compilar en GitHub
1. Sube todo el contenido de este proyecto a un repositorio GitHub.
2. Abre la pestaña **Actions**.
3. Selecciona **Construir MONEY QUEST APK**.
4. Pulsa **Run workflow** si no se ejecuta automáticamente.
5. Cuando termine, abre la ejecución y descarga el artefacto **MONEY-QUEST-APK**.
6. Dentro encontrarás `app-debug.apk`.

## Compilar localmente
Requisitos: Android Studio, JDK 17 y Gradle 8.9.
Desde la carpeta del proyecto ejecuta:

```bash
gradle assembleDebug
```

El APK se genera en:
`app/build/outputs/apk/debug/app-debug.apk`

## Nota
Este es un prototipo educativo. Las monedas son virtuales y no tienen valor monetario. El contenido explica conceptos generales y no ofrece recomendaciones personalizadas de inversión.
