# StressSense - Roadmap de Desarrollo

## 📋 Descripción del Proyecto
**StressSense** es una aplicación móvil Android diseñada para detectar el nivel de estrés en estudiantes universitarios mediante técnicas de **fenotipado digital**. Utiliza métricas pasivas del comportamiento digital del usuario y un algoritmo de IA para proporcionar insights y recomendaciones personalizadas.

---

## 🏗️ Arquitectura del Sistema

### Clean Architecture + MVVM
```
app/
├── src/main/java/com/example/stresssense/
│   ├── core/                     # Utilidades compartidas
│   │   ├── di/                   # Inyección de dependencias (Hilt)
│   │   ├── utils/                # Utilidades generales
│   │   └── constants/            # Constantes de la app
│   │
│   ├── domain/                   # Capa de Dominio (Reglas de negocio)
│   │   ├── model/                # Entidades de dominio
│   │   ├── repository/           # Interfaces de repositorios
│   │   └── usecase/              # Casos de uso
│   │
│   ├── data/                     # Capa de Datos
│   │   ├── local/                # Room Database, DataStore
│   │   │   ├── dao/
│   │   │   ├── entity/
│   │   │   └── database/
│   │   ├── remote/               # APIs (Gemini, etc.)
│   │   │   ├── api/
│   │   │   └── dto/
│   │   ├── repository/           # Implementaciones de repositorios
│   │   └── mapper/               # Mappers Entity <-> Model
│   │
│   ├── service/                  # Servicios Android
│   │   ├── phenotyping/          # Servicios de fenotipado
│   │   │   ├── ScreenUsageService
│   │   │   ├── NotificationTrackerService
│   │   │   ├── TypingSpeedService (AccessibilityService)
│   │   │   └── NightUsageMonitor
│   │   └── stress/               # Servicio de análisis de estrés
│   │
│   ├── ui/                       # Capa de Presentación
│   │   ├── theme/                # Material Design 3 Theme
│   │   ├── navigation/           # Navegación Compose
│   │   ├── components/           # Componentes reutilizables
│   │   └── screens/              # Pantallas
│   │       ├── home/
│   │       ├── chatbot/
│   │       ├── stats/
│   │       ├── advice/
│   │       ├── settings/
│   │       └── onboarding/
│   │
│   └── StressSenseApp.kt         # Application class
```

---

## 📊 Diagrama de Flujo del Sistema

```
┌─────────────────────────────────────────────────────────────────┐
│                     STRESSSENSE FLOW                             │
└─────────────────────────────────────────────────────────────────┘

┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Usuario    │───▶│  Permisos    │───▶│  Onboarding  │
└──────────────┘    └──────────────┘    └──────────────┘
                                               │
                                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                    RECOLECCIÓN PASIVA                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │ScreenUsage  │  │Notification │  │TypingSpeed  │              │
│  │  Service    │  │  Listener   │  │  Service    │              │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘              │
│         │                │                │                      │
│         └────────────────┴────────────────┘                      │
│                          │                                       │
└──────────────────────────┼───────────────────────────────────────┘
                           ▼
              ┌────────────────────────┐
              │    LOCAL DATABASE      │
              │    (Room + DataStore)  │
              └───────────┬────────────┘
                          │
                          ▼
              ┌────────────────────────┐
              │    STRESS ANALYZER     │
              │  ┌──────────────────┐  │
              │  │ Normalización    │  │
              │  │ Reglas Heurísticas│  │
              │  │ Modelo IA Básico │  │
              │  └──────────────────┘  │
              │  OUTPUT:               │
              │  - Bajo/Medio/Alto/    │
              │    Crítico             │
              │  - Score 0-100         │
              └───────────┬────────────┘
                          │
          ┌───────────────┼───────────────┐
          ▼               ▼               ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│    HOME      │  │   CHATBOT    │  │    STATS     │
│  Dashboard   │  │   Gemini AI  │  │   Gráficos   │
└──────────────┘  └──────────────┘  └──────────────┘
          │               │               │
          ▼               ▼               ▼
┌─────────────────────────────────────────────────────────────────┐
│                    AI ADVICE GENERATOR                          │
│  - Recomendaciones personalizadas según nivel de estrés         │
│  - Técnicas de respiración, pausas, journaling                  │
│  - Contacto con especialistas si es crítico                     │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🚀 FASES DE DESARROLLO

### FASE 0: Arquitectura Base ✅
**Objetivo:** Establecer la estructura del proyecto y dependencias
**Entregables:**
- [ ] Estructura de carpetas Clean Architecture
- [ ] Configuración de Gradle con todas las dependencias
- [ ] Tema Material Design 3
- [ ] Clase Application con Hilt

**Testing:** Compilación exitosa del proyecto

---

### FASE 1: Core y Modelos de Dominio
**Objetivo:** Definir las entidades y reglas de negocio
**Entregables:**
- [ ] `StressLevel` enum (Bajo, Medio, Alto, Crítico)
- [ ] `PhenotypingMetrics` data class
- [ ] `StressAnalysisResult` data class
- [ ] `UserSession` data class
- [ ] Interfaces de repositorios
- [ ] Casos de uso básicos

**Testing:** Unit tests de modelos

---

### FASE 2: Servicios de Fenotipado Digital
**Objetivo:** Implementar la recolección pasiva de datos
**Entregables:**
- [ ] `ScreenUsageManager` (UsageStatsManager)
- [ ] `NotificationTrackerService` (NotificationListenerService)
- [ ] `TypingAnalyzerService` (AccessibilityService)
- [ ] `NightUsageMonitor`
- [ ] `AppUsageTracker`
- [ ] Room Database para almacenar métricas

**Testing:** 
- Verificar recolección de datos de uso de pantalla
- Log de notificaciones recibidas
- Métricas de tipeo capturadas

---

### FASE 3: StressAnalyzer
**Objetivo:** Algoritmo de detección de estrés
**Entregables:**
- [ ] `MetricsNormalizer` - Normaliza datos
- [ ] `HeuristicRulesEngine` - Reglas basadas en umbrales
- [ ] `StressMLModel` - Modelo simple de ML
- [ ] `StressAnalyzer` - Orquestador principal

**Testing:**
- Datos mock → Nivel de estrés correcto
- Edge cases (datos vacíos, extremos)

---

### FASE 4: UI Base
**Objetivo:** Navegación y pantallas principales
**Entregables:**
- [ ] Navegación con Compose Navigation
- [ ] `HomeScreen` - Dashboard principal
- [ ] `StatsScreen` - Vista de estadísticas
- [ ] `SettingsScreen` - Configuración
- [ ] `AdviceScreen` - Consejos
- [ ] Bottom Navigation Bar

**Testing:** Navegación funcional, UI responsive

---

### FASE 5: Chatbot Terapéutico
**Objetivo:** Integración con Gemini AI
**Entregables:**
- [ ] `GeminiApiService` - Retrofit client
- [ ] `ChatRepository`
- [ ] `ChatViewModel`
- [ ] `ChatBotScreen` - UI tipo chat moderno

**Testing:** Enviar mensaje → Recibir respuesta de Gemini

---

### FASE 6: AIAdviceGenerator
**Objetivo:** Consejos personalizados según estrés
**Entregables:**
- [ ] `AdviceGenerator` - Generador de consejos
- [ ] Integración con API de IA
- [ ] Categorías de consejos (respiración, pausas, etc.)
- [ ] UI de visualización de consejos

**Testing:** Cada nivel de estrés → Consejos apropiados

---

### FASE 7: Estadísticas y Gráficos
**Objetivo:** Visualización de datos
**Entregables:**
- [ ] Gráficos semanales/mensuales (Vico Charts)
- [ ] Dashboard con métricas clave
- [ ] Distribución de apps
- [ ] Evolución del typing speed
- [ ] Picos de estrés detectados

**Testing:** Gráficos renderizando correctamente

---

### FASE 8: Permisos y Onboarding
**Objetivo:** Flujo de primera vez
**Entregables:**
- [ ] `PermissionManager`
- [ ] Pantallas de onboarding
- [ ] Solicitud de permisos especiales
- [ ] Guía de configuración de Accessibility

**Testing:** Flujo completo de permisos

---

### FASE 9: Testing e Integración Final
**Objetivo:** Pulir y documentar
**Entregables:**
- [ ] Unit tests completos
- [ ] UI tests con Compose Testing
- [ ] Optimización de batería
- [ ] Documentación de privacidad
- [ ] README final

---

## 📱 Permisos Requeridos

| Permiso | Uso | Tipo |
|---------|-----|------|
| `PACKAGE_USAGE_STATS` | Estadísticas de uso de apps | Especial (Settings) |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Escuchar notificaciones | Especial (Settings) |
| `BIND_ACCESSIBILITY_SERVICE` | Análisis de tipeo | Especial (Settings) |
| `FOREGROUND_SERVICE` | Servicios en segundo plano | Normal |
| `POST_NOTIFICATIONS` | Mostrar notificaciones | Runtime (API 33+) |
| `INTERNET` | Conexión a Gemini API | Normal |
| `RECEIVE_BOOT_COMPLETED` | Reiniciar servicios tras boot | Normal |

---

## 🎨 Paleta de Colores (Estilo Calmante)

```kotlin
// Primary Colors
val SoftTeal = Color(0xFF64B5A0)      // Principal - Calma
val LightMint = Color(0xFFE0F2EF)     // Fondo claro
val DeepForest = Color(0xFF2D5A4A)    // Texto principal

// Stress Level Colors
val StressLow = Color(0xFF81C784)     // Verde suave
val StressMedium = Color(0xFFFFD54F)  // Amarillo suave
val StressHigh = Color(0xFFFF8A65)    // Naranja suave
val StressCritical = Color(0xFFE57373) // Rojo suave

// Neutrals
val SoftGray = Color(0xFFF5F5F5)
val TextSecondary = Color(0xFF757575)
```

---

## 📦 Dependencias Principales

```kotlin
// Core
androidx-core-ktx
androidx-lifecycle-runtime-ktx
kotlinx-coroutines-android

// Compose
androidx-compose-bom
material3
navigation-compose

// DI
hilt-android
hilt-navigation-compose

// Network
retrofit
okhttp
gson / moshi

// Database
room-runtime
room-ktx
datastore-preferences

// Charts
vico (Compose Charts)

// Testing
junit
mockk
turbine
```

---

## ✅ Criterios de Éxito por Fase

| Fase | Criterio |
|------|----------|
| 0 | Proyecto compila sin errores |
| 1 | Modelos instanciables, tests pasan |
| 2 | Logs muestran datos de fenotipado |
| 3 | Analyzer retorna nivel correcto |
| 4 | Navegación funciona, UI visible |
| 5 | Chat responde con Gemini |
| 6 | Consejos generados según nivel |
| 7 | Gráficos renderizan datos |
| 8 | Permisos solicitados correctamente |
| 9 | App estable, documentada |

---

## 🔐 Buenas Prácticas de Privacidad

1. **Datos locales primero:** Todas las métricas se almacenan localmente en Room
2. **Sin tracking externo:** No se envían datos de comportamiento a servidores
3. **Transparencia:** El usuario puede ver qué datos se recolectan
4. **Opt-out:** Posibilidad de desactivar cualquier métrica
5. **Borrado de datos:** Opción de eliminar todos los datos
6. **API Keys seguras:** BuildConfig o local.properties, nunca hardcodeadas

---

## 🚦 Estado Actual

| Fase | Estado |
|------|--------|
| 0 - Arquitectura Base | 🟡 En Progreso |
| 1 - Core y Modelos | ⚪ Pendiente |
| 2 - Servicios Fenotipado | ⚪ Pendiente |
| 3 - StressAnalyzer | ⚪ Pendiente |
| 4 - UI Base | ⚪ Pendiente |
| 5 - Chatbot | ⚪ Pendiente |
| 6 - AIAdviceGenerator | ⚪ Pendiente |
| 7 - Estadísticas | ⚪ Pendiente |
| 8 - Permisos | ⚪ Pendiente |
| 9 - Testing Final | ⚪ Pendiente |

---

*Última actualización: Diciembre 2024*
