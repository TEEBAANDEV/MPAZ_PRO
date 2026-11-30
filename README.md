# MPAZ PRO 2.º - Plataforma Móvil de Apoyo Didáctico con Arquitectura de Microservicios

**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105)  
**Institución:** Duoc UC - Escuela de Informática y Telecomunicaciones  
**Caso de Estudio:** Escuela Pública Escritora Marcela Paz (San Bernardo)  

---

## 📖 1. Descripción del Proyecto

**MPAZ PRO 2.º** es una solución educativa nativa Android conectada **100% en línea** a una arquitectura real de **3 Microservicios Spring Boot** protegidos con **JWT**, orientada a potenciar el aprendizaje en estudiantes de **Segundo Básico**:

1. **Jefatura UTP:** Gestiona el catálogo curricular Mineduc (crea, edita, autoriza y elimina Objetivos de Aprendizaje con preguntas y alternativas reales) y audita la cobertura por asignatura.
2. **Docente de 2° Básico:** Habilita misiones autorizadas para su curso, gestiona el Libro de Calificaciones (CRUD completo Decreto 67 por estudiante) y registra observaciones cualitativas sobre informes pedagógicos en tiempo real.
3. **Estudiante de 2° Básico:** Resuelve desafíos interactivos con apoyo de lectura en voz alta (**Text-To-Speech**), retroalimentación táctil (**vibración háptica**), frases motivacionales desde una **API externa** y registro automático de su progreso y estrellas en línea.

---

## 🏗️ 2. Arquitectura de Microservicios y Frontend Móvil

### 🧩 Backend en Rama Independiente (`backend`)
> **Nota de estructura del repositorio:** El código fuente de los microservicios Spring Boot y del API Gateway se encuentra aislado en la rama **`backend`** de este repositorio, mientras que **`main` / `frontend`** contiene exclusivamente la aplicación nativa Android.

Cada microservicio cuenta con su propio puerto interno, base de datos persistente **H2**, documentación interactiva **Swagger/OpenAPI** unificada a través de **Nginx API Gateway (`:8080`)** y validación de seguridad mediante `JwtAuthFilter`:

| Servicio | Puerto | Base de Datos | Responsabilidad y Endpoints Principales |
| :--- | :---: | :--- | :--- |
| **`api-gateway` (Nginx)** | `8080` | — | Punto de entrada único en AWS EC2 (`http://34.193.30.37:8080`), enrutamiento y Swagger unificado (`/swagger-ui/index.html`) |
| **`auth-service`** | `8081` | `authdb` | `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/usuarios`, `POST /api/usuarios/{username}/foto`, `GET /api/archivos/{file}` |
| **`curricular-service`** | `8082` | `curriculardb` | `GET /api/objetivos`, `GET /api/objetivos/asignados`, `POST /api/objetivos`, `PUT /api/objetivos/{id}`, `PATCH /api/objetivos/{id}/estado`, `PATCH /api/objetivos/{id}/asignacion`, `DELETE /api/objetivos/{id}` |
| **`evaluaciones-service`** | `8083` | `evaluacionesdb` | `GET /api/notas`, `POST /api/notas`, `PUT /api/notas/{id}`, `DELETE /api/notas/{id}`, `GET /api/informes`, `PUT /api/informes/{id}/observacion`, `POST /api/informes/progreso` |

### 📱 Frontend Android (`app/`)
* **Lenguaje y UI:** Kotlin 2.2.10 + Jetpack Compose (Material Design 3), `PullToRefreshBox` y navegación deslizable con `HorizontalPager`.
* **Arquitectura:** MVVM (`Model - View - ViewModel`) con `StateFlow`.
* **Conectividad 100% Online:** `Retrofit2` + `OkHttp3` con inyección automática de `Authorization: Bearer <JWT>` conectado directamente al API Gateway desplegado en **AWS EC2**, incluyendo subida `Multipart` de fotos de perfil.
* **API Externa:** Consumo mediante Retrofit (`https://dummyjson.com/quotes/random`) adaptado a frases motivacionales escolares en español con soporte de lectura por voz.
* **Recursos Nativos:** Cámara y Galería (`FileProvider`), `TextToSpeech` (lectura en voz alta), `Vibrator`/`VibrationEffect` (feedback háptico) e `Intent.ACTION_SEND` (exportación de reportes docentes y ejecutivos UTP).

---

## 🔑 3. Credenciales Iniciales Precargadas en `auth-service`

| Perfil | Usuario | Contraseña | Rol en la Plataforma |
| :--- | :--- | :--- | :--- |
| **Jefatura UTP** | `utp` | `1234` | Gestión y autorización curricular Mineduc |
| **Docente 2° Básico** | `docente` | `1234` | Asignación de misiones, notas y observaciones |
| **Estudiante 1** | `lucas` | `1234` | Misiones con voz TTS, notas y logros |
| **Estudiante 2** | `sofia` | `1234` | Misiones con voz TTS, notas y logros |

*(También puedes crear nuevas cuentas directamente desde la pestaña **Crear Cuenta** en el inicio de sesión).*

---

## 🚀 4. Ejecución, Pruebas Unitarias y APK Firmado

### Pruebas Unitarias y Compilación Android (Rama `main` / `frontend`)
*(La aplicación se conecta por defecto al API Gateway desplegado en vivo en AWS EC2: `http://34.193.30.37:8080`)*

```powershell
# Ejecutar pruebas unitarias (JUnit + MockK + Coroutines Test)
.\gradlew.bat testDebugUnitTest

# Generar APK firmado de Release (keystore app/mpaz_release.jks)
.\gradlew.bat assembleRelease
```

### Levantar el Backend Localmente (Rama `backend`)
```powershell
git clone -b backend https://github.com/TEEBAANDEV/MPAZ_PRO.git mpaz-backend
cd mpaz-backend
docker compose up -d --build
```
* **Swagger Unificado (Gateway):** `http://localhost:8080/swagger-ui/index.html` (y en AWS: `http://34.193.30.37:8080/swagger-ui/index.html`)
