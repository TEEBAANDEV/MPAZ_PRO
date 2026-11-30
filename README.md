# MPAZ PRO 2.º — Backend de Microservicios y API Gateway

**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105)  
**Institución:** Duoc UC - Escuela de Informática y Telecomunicaciones  
**Rama:** `backend` *(Exclusiva de microservicios Spring Boot y Nginx API Gateway — la aplicación Android vive en `main` / `frontend`)*

---

## 🏗️ 1. Arquitectura de Microservicios

El backend está compuesto por **3 microservicios independientes en Spring Boot 3 (Java 21)** protegidos con **JWT (`HS256`)**, cada uno con su propia base de datos persistente **H2**, unificados detrás de un **API Gateway Nginx** en el puerto `:8080`:

| Servicio | Puerto | Base de Datos | Responsabilidad Principal |
| :--- | :---: | :--- | :--- |
| **`api-gateway` (Nginx)** | `8080` | — | Enrutamiento inverso, healthcheck (`/api/health`) y Swagger UI unificado (`/swagger-ui/index.html`) |
| **`auth-service`** | `8081` | `authdb` | Autenticación JWT (`/api/auth/login`, `/api/auth/register`), listado de alumnos y subida/entrega de fotos de perfil (`/api/archivos/`) |
| **`curricular-service`** | `8082` | `curriculardb` | Catálogo curricular Mineduc 2° Básico (`/api/objetivos`), visación UTP y asignación de misiones al curso |
| **`evaluaciones-service`** | `8083` | `evaluacionesdb` | Libro de clases Decreto 67 (`/api/notas`), informes pedagógicos (`/api/informes`) y progreso/estrellas |

---

## 🚀 2. Ejecución Rápida

### Opción A: Docker Compose (Local o Nube)
```bash
docker compose up -d --build
```
* **Gateway Healthcheck:** `http://localhost:8080/api/health`
* **Swagger UI Unificado (3 microservicios):** `http://localhost:8080/swagger-ui/index.html`

### Opción B: Despliegue en AWS EC2
```bash
chmod +x deploy-ec2.sh
./deploy-ec2.sh
```

### Opción C: Ejecución Individual con Gradle
```powershell
.\gradlew.bat :auth-service:bootRun
.\gradlew.bat :curricular-service:bootRun
.\gradlew.bat :evaluaciones-service:bootRun
```

---

## 🔑 3. Usuarios Semilla Precargados (`auth-service`)

| Rol | Usuario | Clave |
| :--- | :--- | :--- |
| **UTP** | `utp` | `1234` |
| **Docente** | `docente` | `1234` |
| **Estudiante 1** | `lucas` | `1234` |
| **Estudiante 2** | `sofia` | `1234` |
