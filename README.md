<div align="center">
  <img width="160" height="160" src="docs/icon.svg">
  <h1>Mugunghwa</h1>
  <p>El clima, simple y bonito.</p>

  <div align="center">
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-c3a68a?style=flat-square">
    <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B-c3a68a?style=flat-square">
    <img alt="Descargas" src="https://img.shields.io/github/downloads/Jeishoon-bit/Mugunghwa/total.svg?color=c3a68a&style=flat-square">
    <img alt="Último commit" src="https://img.shields.io/github/last-commit/Jeishoon-bit/Mugunghwa?color=c3a68a&style=flat-square">
    <img alt="Estrellas" src="https://img.shields.io/github/stars/Jeishoon-bit/Mugunghwa?color=c3a68a&style=flat-square">
  </div>
</div>

---

Una app de clima para Android con una paleta de crema y marrón, iconos de contorno y nada que estorbe.

## Características

- **Clima actual**: temperatura, sensación térmica, viento, humedad y probabilidad de lluvia.
- **Por horas**: las próximas 24 horas en una fila que se desliza.
- **Siete días**: pronóstico semanal con viento, lluvia e índice UV de cada día.
- **Buscar ciudad**: escribe un nombre y la app busca el lugar.
- **Sin cuentas ni anuncios**: no pide registro, no guarda datos y no muestra publicidad.

## Descargar

[![Descargar APK](https://img.shields.io/badge/Descargar-APK-8a5f42?style=for-the-badge&logo=android&logoColor=FBF4E8)](https://github.com/Jeishoon-bit/Mugunghwa/releases)

> [!NOTE]
> Las versiones son de prueba. El APK está firmado con la clave de depuración, así que sirve para probar la app, no para publicarla.

## Compilar

Necesitas el SDK de Android y Java 17.

```bash
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`.

## Datos del clima

La app usa [Open-Meteo](https://open-meteo.com) para el clima y la búsqueda de ciudades. El servicio es abierto y no necesita clave.

## Comentarios

¿Un error o una idea? Abre un [issue](https://github.com/Jeishoon-bit/Mugunghwa/issues). Si quieres cambiar el código, haz un fork y manda un pull request.
