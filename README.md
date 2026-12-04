# MotorLog — Cliente Móvil Android

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose (Material 3)** para la gestión de garaje personal, bitácora verificable de mantenimiento vehicular, control de evidencias fotográficas, evaluación de mano de obra y transferencia digital de propiedad mediante código OTP.

---

## Características Principales

* **Autenticación y Seguridad:** Registro, verificación de correo, inicio de sesión con **JWT**, recuperación de contraseña mediante código OTP de 6 dígitos y acceso biométrico multi-cuenta con almacenamiento cifrado **AES-256-GCM** (`EncryptedSharedPreferences`).
* **Garaje Personal:** Administración de automóviles y motocicletas con fotografía, kilometraje y selección normalizada desde el catálogo propio del servidor (`catalog-seed.json`).
* **Bitácora de Intervenciones:** Registro paso a paso de servicios **Preventivos**, **Correctivos** y **Modificaciones**, con validaciones de kilometraje mínimo no regresivo, campos obligatorios de detalle, calificación de mecánico (1 a 5 estrellas), miniaturas de evidencia en línea y visor ampliado.
* **Búsqueda Global en Historial:** Filtrado instantáneo por título, vehículo, número de parte/referencia o proveedor con vista previa de evidencia.
* **Transferencia Vehicular Verificada:** Traspaso seguro de propiedad y bitácora histórica entre usuarios mediante código OTP enviado por correo electrónico.
* **Control de Sesiones Multi-Dispositivo:** Visualización de dispositivos vinculados a la cuenta y cierre de sesión local o remoto.

---

## Stack Tecnológico

| Componente | Tecnología / Versión |
| :--- | :--- |
| **Lenguaje** | Kotlin 2.0.21 |
| **Interfaz de Usuario** | Jetpack Compose + Material 3 (BOM `2024.09.00`) |
| **Arquitectura** | MVVM + Repository Pattern + `StateFlow` + Navigation Compose |
| **Consumo REST** | Retrofit `2.11.0` + OkHttp `4.12.0` + Gson |
| **Imágenes** | Coil Compose `2.7.0` |
| **Seguridad Local** | AndroidX Biometric `1.1.0` + Security Crypto `1.1.0-alpha06` |
| **SDK Android** | `minSdk = 26` (Android 8.0) · `targetSdk = 35` (Android 15) |

---

## Estructura Modular del Proyecto

```text
app/src/main/java/com/universidad/motorlog/
├── data/
│   ├── AppContainer.kt
│   ├── local/
│   │   └── SessionManager.kt
│   ├── model/
│   │   ├── AuthModels.kt
│   │   ├── MaintenanceModels.kt
│   │   ├── TransferModels.kt
│   │   └── VehicleModels.kt
│   ├── remote/
│   │   ├── ApiConfig.kt
│   │   ├── MotorLogApiService.kt
│   │   └── RetrofitClient.kt
│   └── repository/
│       ├── AuthRepository.kt
│       ├── MaintenanceRepository.kt
│       └── VehicleRepository.kt
├── navigation/
│   └── AppNavigation.kt
├── presentation/
│   ├── acceso/
│   │   ├── AuthViewModel.kt
│   │   ├── bienvenida/
│   │   │   └── WelcomeScreen.kt
│   │   ├── login/
│   │   │   ├── BiometricsScreen.kt
│   │   │   └── LoginScreen.kt
│   │   ├── recuperacion/
│   │   │   ├── ForgotPasswordScreen.kt
│   │   │   ├── NewPasswordScreen.kt
│   │   │   └── VerifyResetScreen.kt
│   │   └── registro/
│   │       ├── RegisterScreen.kt
│   │       └── VerifyEmailScreen.kt
│   ├── bitacora/
│   │   └── BitacoraScreen.kt
│   ├── components/
│   │   ├── MotorLogBottomBar.kt
│   │   ├── PistonLoading.kt
│   │   └── VehiclePhotoPicker.kt
│   ├── cuenta/
│   │   ├── perfil/
│   │   │   └── ProfileScreen.kt
│   │   └── seguridad/
│   │       ├── ActiveSessionsScreen.kt
│   │       └── SecurityAccessScreen.kt
│   ├── garage/
│   │   ├── GarageViewModel.kt
│   │   ├── detalle/
│   │   │   ├── EditVehicleScreen.kt
│   │   │   └── VehicleDetailScreen.kt
│   │   ├── lista/
│   │   │   ├── FirstVehicleScreen.kt
│   │   │   └── GarageScreen.kt
│   │   └── registro/
│   │       └── AddVehicleScreen.kt
│   ├── historial/
│   │   └── SearchHistoryScreen.kt
│   ├── intervencion/
│   │   ├── MaintenanceViewModel.kt
│   │   ├── components/
│   │   │   └── StepperHeader.kt
│   │   ├── detalle/
│   │   │   ├── IntervencionDetalleScreen.kt
│   │   │   ├── IntervencionEditarScreen.kt
│   │   │   └── IntervencionVisorScreen.kt
│   │   └── flujo/
│   │       ├── IntervencionDatosScreen.kt
│   │       ├── IntervencionDetallesScreen.kt
│   │       ├── IntervencionEvidenciasScreen.kt
│   │       └── IntervencionRevisionScreen.kt
│   └── transferencia/
│       ├── TransferAuthorizeScreen.kt
│       ├── TransferConfirmScreen.kt
│       └── TransferPendingScreen.kt
├── splash/
│   └── SplashScreen.kt
├── ui/theme/
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
└── util/
    └── BiometricAuthHelper.kt
```

---

## Instalación y Configuración

1. Clonar el repositorio y ubicarse en la versión de entrega:
   ```bash
   git clone [https://github.com/Alavazarez2004/MotorLog-frontend.git](https://github.com/Alavazarez2004/MotorLog-frontend.git)
   cd MotorLog-frontend
   git checkout v1.0.12
   ```
2. Abrir el proyecto en **Android Studio** y esperar la sincronización de Gradle.
3. Configurar la dirección base del servidor backend en `app/src/main/java/com/universidad/motorlog/data/remote/ApiConfig.kt`:
   ```kotlin
   const val BASE_URL = "http://<IP_DEL_SERVIDOR>:8080/"
   ```
4. Ejecutar en un dispositivo físico o emulador (`Shift + F10`).

---

## Compilación Release y Firma Digital

* **Application ID:** `com.universidad.motorlog`
* **Versión:** `versionName = "1.0.12"` · `versionCode = 13`

```powershell
# Generar APK firmado (Release)
.\gradlew.bat assembleRelease

# Generar Android App Bundle firmado (Release)
.\gradlew.bat bundleRelease

# Verificar firma digital
jarsigner -verify -verbose -certs .\app\release\app-release.apk
jarsigner -verify -verbose -certs .\app\release\app-release.aab
```

---

## Autoría

* **Desarrollador:** Miguel Ángel Alavazarez Hernández (Matrícula: `223253`)
* **Institución:** Universidad Politécnica de Chiapas — Ingeniería en Software
* **Asignatura:** Desarrollo de Aplicaciones Móviles
