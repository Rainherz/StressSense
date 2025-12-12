# StressSense 🧠📱

**Aplicación móvil Android para detección de estrés en estudiantes universitarios mediante fenotipado digital**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-green.svg)](https://developer.android.com/jetpack/compose)
[![API](https://img.shields.io/badge/API-26%2B-brightgreen.svg)](https://android-arsenal.com/api?level=26)

---

## 📋 Descripción

**StressSense** es una aplicación móvil diseñada para ayudar a estudiantes universitarios a monitorear y gestionar su nivel de estrés. Utiliza técnicas de **fenotipado digital** para recolectar métricas pasivas del comportamiento digital del usuario y un algoritmo de IA para proporcionar insights y recomendaciones personalizadas.

### Características Principales

- 📊 **Fenotipado Digital** - Recolección pasiva de métricas de uso
- 🧮 **Algoritmo de Detección de Estrés** - Análisis heurístico + IA
- 💬 **Chatbot Terapéutico** - Integración con Gemini AI
- 💡 **Consejos Personalizados** - Generados por IA según nivel de estrés
- 📈 **Estadísticas Visuales** - Gráficos y dashboards
- 🔒 **Privacidad Primero** - Datos almacenados localmente

---

## 🏗️ Arquitectura

El proyecto sigue **Clean Architecture + MVVM**:

```
app/src/main/java/com/example/stresssense/
├── core/                     # Utilidades compartidas
│   ├── constants/            # Constantes de la app
│   ├── di/                   # Inyección de dependencias (Hilt)
│   └── utils/                # Utilidades (DateTimeUtils, PermissionManager)
│
├── domain/                   # Capa de Dominio
│   ├── model/                # Entidades (StressLevel, PhenotypingMetrics, etc.)
│   ├── repository/           # Interfaces de repositorios
│   └── usecase/              # Casos de uso
│
├── data/                     # Capa de Datos
│   ├── local/                # Room Database
│   │   ├── dao/              # Data Access Objects
│   │   ├── entity/           # Entidades de Room
│   │   └── database/         # Configuración de BD
│   ├── remote/               # APIs (Gemini)
│   │   ├── api/              # Retrofit interfaces
│   │   └── dto/              # Data Transfer Objects
│   └── repository/           # Implementaciones
│
├── service/                  # Servicios Android
│   ├── phenotyping/          # Servicios de fenotipado
│   │   ├── ScreenUsageManager
│   │   ├── NotificationTrackerService
│   │   ├── TypingAnalyzerService
│   │   └── NightUsageMonitor
│   ├── stress/               # StressAnalyzer
│   └── advice/               # AIAdviceGenerator
│
├── ui/                       # Capa de Presentación
│   ├── theme/                # Material Design 3
│   ├── navigation/           # Navegación Compose
│   └── screens/              # Pantallas
│       ├── home/
│       ├── chatbot/
│       ├── stats/
│       ├── advice/
│       └── settings/
│
├── MainActivity.kt
└── StressSenseApp.kt         # Application class
```

---

## 📱 Pantallas

| Pantalla | Descripción |
|----------|-------------|
| **Home** | Dashboard principal con nivel de estrés, métricas rápidas y recomendaciones |
| **Chat** | Chatbot terapéutico "Serena" con Gemini AI |
| **Stats** | Estadísticas detalladas con gráficos semanales/mensuales |
| **Advice** | Consejos personalizados según nivel de estrés |
| **Settings** | Configuración de permisos y privacidad |

---

## 🔬 Fenotipado Digital - Métricas Capturadas

### 1. Uso de Pantalla
- Tiempo total de pantalla encendida
- Número de desbloqueos
- Sesiones por hora
- Duración promedio de sesión

### 2. Notificaciones
- Cantidad total por app
- Categoría de notificación
- Tiempo de respuesta
- Tasa de notificaciones ignoradas

### 3. Uso Nocturno (12 AM - 6 AM)
- Tiempo activo
- Desbloqueos nocturnos
- Nivel de actividad

### 4. Velocidad de Tipeo
- Caracteres por minuto (CPM)
- Tasa de errores (backspaces)
- Ritmo de pulsación

### 5. Apps Más Usadas
- Tiempo por app (diario/semanal)
- Categorización automática
- Detección de sobreuso de redes sociales

---

## 🧮 Algoritmo de Detección de Estrés

El módulo `StressAnalyzer` procesa las métricas del fenotipado digital:

```kotlin
// Pseudocódigo del algoritmo
fun analyze(metrics: PhenotypingMetrics): StressAnalysisResult {
    // 1. Normalizar métricas (0-1)
    val normalized = normalizer.normalize(metrics)
    
    // 2. Aplicar reglas heurísticas
    val factors = heuristicsEngine.evaluate(metrics, normalized)
    
    // 3. Calcular score ponderado
    val baseScore = calculateWeightedScore(factors)
    
    // 4. Ajustes ML (patrones anómalos)
    val adjustedScore = applyMLAdjustments(baseScore, normalized, metrics)
    
    // 5. Determinar nivel
    return StressAnalysisResult(
        stressLevel = StressLevel.fromScore(adjustedScore), // LOW/MEDIUM/HIGH/CRITICAL
        stressScore = adjustedScore, // 0-100
        contributingFactors = factors,
        recommendations = generateRecommendations(level, factors)
    )
}
```

### Niveles de Estrés

| Nivel | Score | Color | Descripción |
|-------|-------|-------|-------------|
| **Bajo** | 0-24 | 🟢 Verde | Estrés bajo control |
| **Medio** | 25-49 | 🟡 Amarillo | Algo de estrés detectado |
| **Alto** | 50-74 | 🟠 Naranja | Estrés elevado |
| **Crítico** | 75-100 | 🔴 Rojo | Nivel muy alto, buscar ayuda |

### Factores de Estrés (con pesos)

| Factor | Peso | Umbral |
|--------|------|--------|
| Uso nocturno | 20% | >15 min entre 12-6 AM |
| Tiempo de pantalla excesivo | 15% | >4 horas/día |
| Sobreuso redes sociales | 15% | >1.5 horas/día |
| Sobrecarga de notificaciones | 12% | >50/día |
| Alta frecuencia desbloqueos | 10% | >50/día |
| Tipeo errático | 10% | >10% tasa error |
| Patrones irregulares | 10% | Detección ML |
| Respuesta lenta a notificaciones | 8% | >5 min promedio |

---

## 🤖 Integración con Gemini AI

### Chatbot Terapéutico

```kotlin
// GeminiClient.kt
val therapeuticSystemPrompt = """
    Eres un asistente de bienestar emocional llamado "Serena".
    Tu rol es ayudar a estudiantes universitarios a manejar el estrés.
    
    Directrices:
    - Sé empático, cálido y comprensivo
    - Ofrece técnicas prácticas de manejo del estrés
    - Si detectas señales de crisis, sugiere contactar profesional
    - Evita diagnósticos médicos
    - Responde siempre en español
"""

suspend fun sendChatMessage(
    userMessage: String,
    conversationHistory: List<ChatMessage>
): Result<String>
```

### AIAdviceGenerator

```kotlin
// Genera consejos personalizados según contexto
suspend fun generateAdvice(
    stressResult: StressAnalysisResult,
    metrics: PhenotypingMetrics?
): Result<List<Advice>>

// Analiza patrones y genera insights
suspend fun analyzePatterns(
    metrics: PhenotypingMetrics
): Result<String>
```

---

## 🔐 Permisos Requeridos

| Permiso | Tipo | Uso |
|---------|------|-----|
| `PACKAGE_USAGE_STATS` | Especial (Settings) | Estadísticas de uso de apps |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Especial (Settings) | Escuchar notificaciones |
| `BIND_ACCESSIBILITY_SERVICE` | Especial (Settings) | Análisis de tipeo |
| `FOREGROUND_SERVICE` | Normal | Servicios en segundo plano |
| `POST_NOTIFICATIONS` | Runtime (API 33+) | Mostrar notificaciones |
| `INTERNET` | Normal | Conexión a Gemini API |
| `RECEIVE_BOOT_COMPLETED` | Normal | Reiniciar servicios tras boot |

---

## 📦 Dependencias

```kotlin
// Core
androidx-core-ktx = "1.17.0"
lifecycle-runtime-ktx = "2.10.0"
kotlinx-coroutines-android = "1.8.1"

// Compose
compose-bom = "2024.09.00"
material3
navigation-compose = "2.8.4"
material-icons-extended = "1.7.5"

// DI
hilt-android = "2.51.1"
hilt-navigation-compose = "1.2.0"

// Database
room = "2.6.1"
datastore-preferences = "1.1.1"

// Network
retrofit = "2.11.0"
okhttp = "4.12.0"
gson = "2.11.0"

// Charts
vico = "2.0.0-alpha.28"
```

---

## 🚀 Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/StressSense.git
cd StressSense
```

### 2. Configurar API Key de Gemini

Añadir en `local.properties`:

```properties
GEMINI_API_KEY=tu_api_key_aqui
```

### 3. Compilar y ejecutar

```bash
./gradlew assembleDebug
```

---

## 🛡️ Buenas Prácticas de Privacidad

1. **Datos locales primero** - Todas las métricas se almacenan en Room Database localmente
2. **Sin tracking externo** - No se envían datos de comportamiento a servidores (solo a Gemini para chat)
3. **Transparencia** - El usuario puede ver qué datos se recolectan en Settings
4. **Opt-out** - Posibilidad de desactivar cualquier tipo de métrica
5. **Borrado de datos** - Opción de eliminar todos los datos en cualquier momento
6. **API Keys seguras** - Almacenadas en BuildConfig, nunca hardcodeadas

---

## 🗓️ Roadmap de Desarrollo

| Fase | Estado | Descripción |
|------|--------|-------------|
| 0 | ✅ | Arquitectura Base y Dependencias |
| 1 | ✅ | Core y Modelos de Dominio |
| 2 | ✅ | Servicios de Fenotipado Digital |
| 3 | ✅ | StressAnalyzer |
| 4 | ✅ | UI Base (Home, Stats, Settings) |
| 5 | ✅ | Chatbot Terapéutico |
| 6 | ✅ | AIAdviceGenerator |
| 7 | ✅ | Estadísticas y Gráficos |
| 8 | 🟡 | Permisos y Onboarding |
| 9 | ⚪ | Testing e Integración Final |

---

## 🧪 Testing

### Para probar las funcionalidades:

1. **Fenotipado Digital**
   - Otorgar permisos en Settings
   - Usar el dispositivo normalmente
   - Verificar métricas en Home y Stats

2. **Chatbot**
   - Asegurar API Key configurada
   - Iniciar conversación en pestaña Chat
   - Probar diferentes escenarios

3. **Detección de Estrés**
   - Revisar score en Home
   - Verificar factores contribuyentes
   - Confirmar recomendaciones apropiadas

---

## 📄 Licencia

Este proyecto es para fines educativos.

---

## 👥 Contribuciones

Las contribuciones son bienvenidas. Por favor, abre un issue primero para discutir cambios importantes.

---

**Desarrollado con ❤️ para el bienestar de estudiantes universitarios**
