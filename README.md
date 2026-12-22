# Ahorra En Luz

Aplicación nativa para Android desarrollada en **Kotlin** y **Jetpack Compose** que muestra los precios horarios del mercado regulado de la electricidad en España (**PVPC 2.0TD**) de forma rápida y libre de anuncios.

## Características

- **Precio en tiempo real:** Consulta el coste actual de la luz (€/kWh) y comprueba al instante si te encuentras en un tramo económico o elevado.
- **Hoy y Mañana:** Alterna fácilmente entre los precios del día actual y los del día siguiente (disponibles a partir de las 20:15h tras su publicación oficial).
- **Top 3 Horas Baratas:** Identifica de un vistazo las 3 franjas horarias más económicas del día para programar electrodomésticos.
- **Resumen diario:** Visualiza rápidamente la hora más barata, la más cara y la media aritmética de la jornada.
- **Sin publicidad ni rastreadores:** Código abierto y ligero, diseñado exclusivamente para ofrecer utilidad directa.

## Tecnologías y Arquitectura

- **Lenguaje:** Kotlin
- **Interfaz de Usuario:** Jetpack Compose (Material Design 3)
- **Consumo de API y Asincronía:** Retrofit 3 + Gson + Corrutinas de Kotlin (`viewModelScope`)
- **Fuente de datos:** API pública oficial de Red Eléctrica de España ([REData API](https://ree.es))

## Instalación

1. Ve a la sección de **[Releases](../../releases)** en este repositorio.
2. Descarga el archivo **`app-release.apk`** de la última versión desde tu dispositivo Android (requiere **Android 9 / API 28** o superior).
3. Abre el archivo descargado y acepta la instalación desde orígenes desconocidos si el sistema lo solicita.