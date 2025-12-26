# 🛒 Store — Full Stack Application
**React · Spring Boot · Docker**

Aplicación **Full Stack** para la gestión de una tienda online, construida con una arquitectura moderna, desacoplada y lista para producción.

---

## 📌 Tecnologías

### Backend
- Java 17
- Spring Boot 3
- Spring Data JPA / Hibernate
- PostgreSQL
- MongoDB (auditoría)
- Bean Validation
- Swagger / OpenAPI

### Frontend
- React
- Fetch API
- Nginx (reverse proxy)
- SPA (Single Page Application)

### Infraestructura
- Docker
- Docker Compose

---

## 📁 Estructura del proyecto

```
store/
├── backend/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── nginx.conf
│   ├── Dockerfile
│   └── package.json
│
├── docker-compose.yml
└── README.md
```

---

## ⚙️ Requisitos

- Docker 20+
- Docker Compose v2
- Node.js 20+ (solo frontend local)
- Java 17 (solo backend local)
- Maven 3.8+

---

## 🐳 Ejecución con Docker (recomendado)

### Construir y levantar
```
docker compose up -d --build
```

### Ver logs
```
docker compose logs -f backend
docker compose logs -f frontend
```

### Detener
```
docker compose down
```

### Reset completo (incluye DB)
```
docker compose down -v
```

---

## 🌐 URLs

| Servicio | URL                                         |
|--------|---------------------------------------------|
| Frontend | http://localhost:3001                       |
| Backend API | http://localhost:8080                       |
| Swagger | http://localhost:8081/swagger-ui/index.html |

---

## 📡 Endpoints principales

### Productos
- GET `/api/products`
- GET `/api/products/{id}`
- POST `/api/products`
- PUT `/api/products/{id}`
- PATCH `/api/products/{id}/stock`
- DELETE `/api/products/{id}`

### Categorías
- GET `/api/categories`
- POST `/api/categories`
- PUT `/api/categories/{id}`
- DELETE `/api/categories/{id}`

### Auditoría
- GET `/api/audit/products`
- GET `/api/audit/products/{id}`
- GET `/api/audit/actions/{action}`

---

## 🔁 Proxy API

El frontend consume siempre `/api/**`.
Nginx redirige automáticamente al backend evitando CORS.

---

## 🧹 Buenas prácticas

- DTOs separados
- Soft delete
- Auditoría desacoplada
- Validaciones claras
- UI moderna
- Docker reproducible

---

## 👨‍💻 Autor

Proyecto Full Stack — Spring Boot · React · Docker
