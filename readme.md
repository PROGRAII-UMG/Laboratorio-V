# Laboratorio V - APIs

Proyecto académico desarrollado con **Spring Boot** que implementa 10 APIs REST independientes para la administración de distintas entidades (Productos, Estudiantes, Libros, Empleados, Películas, Cursos, Vehículos, Tareas, Clientes y Pedidos), cada una con operaciones CRUD completas (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).

## 📌 Datos del estudiante

| Campo | Detalle |
|---|---|
| **Nombre** | Joshua Realiquez |
| **Carnet** | 0900 25 12387 |
| **Universidad** | Universidad Mariano Gálvez de Guatemala |
| **Catedrático** | Ing. Cristopher Muñoz |

## 🛠️ Tecnologías

- Java
- Spring Boot (Spring Web)
- Maven
- Postman (colección incluida en el repositorio)

## 📂 Estructura del proyecto

```
src/main/java/org/realiquez/laboratorio_v_apis/
├── controller/
│   ├── ClienteController.java
│   ├── CursoController.java
│   ├── EmpleadoController.java
│   ├── EstudianteController.java
│   ├── LibroController.java
│   ├── PedidoController.java
│   ├── PeliculaController.java
│   ├── ProductoController.java
│   ├── TareaController.java
│   └── VehiculoController.java
└── model/
    ├── Cliente.java
    ├── Curso.java
    ├── Empleado.java
    ├── Estudiante.java
    ├── Libro.java
    ├── Pedido.java
    ├── Pelicula.java
    ├── Producto.java
    ├── Tarea.java
    └── Vehiculo.java
```

Cada **modelo** es una clase POJO simple con sus atributos, constructor vacío, constructor con parámetros y getters/setters. Cada **controller** es un `@RestController` que mantiene una lista en memoria (`ArrayList`) como fuente de datos, con al menos 5 registros precargados, y expone los 5 endpoints estándar de un CRUD.

Todas las respuestas siguen un formato consistente:

```json
{
    "mensaje": "descripción de lo ocurrido",
    "status": 200,
    "dato": { ... }
}
```

o, en el caso de listados:

```json
{
    "mensaje": "descripción de lo ocurrido",
    "total": 5,
    "datos": [ ... ]
}
```

> **Nota:** en el código, todos los endpoints están montados bajo el prefijo `/api/v1/...` (versión 1 de la API), en lugar de `/api/...`.

## 🔗 APIs disponibles

### 1. Productos
**Modelo:** `id`, `nombre`, `precio`, `categoria`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/productos` |
| GET | `/api/v1/productos/{id}` |
| POST | `/api/v1/productos` |
| PUT | `/api/v1/productos/{id}` |
| PATCH | `/api/v1/productos/{id}` |
| DELETE | `/api/v1/productos/{id}` |

### 2. Estudiantes
**Modelo:** `id`, `nombre`, `apellido`, `carrera`, `edad`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/estudiantes` |
| GET | `/api/v1/estudiantes/{id}` |
| POST | `/api/v1/estudiantes` |
| PUT | `/api/v1/estudiantes/{id}` |
| PATCH | `/api/v1/estudiantes/{id}` |
| DELETE | `/api/v1/estudiantes/{id}` |

### 3. Libros
**Modelo:** `id`, `titulo`, `autor`, `genero`, `precio`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/libros` |
| GET | `/api/v1/libros/{id}` |
| POST | `/api/v1/libros` |
| PUT | `/api/v1/libros/{id}` |
| PATCH | `/api/v1/libros/{id}` |
| DELETE | `/api/v1/libros/{id}` |

### 4. Empleados
**Modelo:** `id`, `nombre`, `puesto`, `salario`, `departamento`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/empleados` |
| GET | `/api/v1/empleados/{id}` |
| POST | `/api/v1/empleados` |
| PUT | `/api/v1/empleados/{id}` |
| PATCH | `/api/v1/empleados/{id}` |
| DELETE | `/api/v1/empleados/{id}` |

### 5. Películas
**Modelo:** `id`, `titulo`, `director`, `genero`, `anio`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/peliculas` |
| GET | `/api/v1/peliculas/{id}` |
| POST | `/api/v1/peliculas` |
| PUT | `/api/v1/peliculas/{id}` |
| PATCH | `/api/v1/peliculas/{id}` |
| DELETE | `/api/v1/peliculas/{id}` |

### 6. Cursos
**Modelo:** `id`, `nombre`, `descripcion`, `creditos`, `modalidad`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/cursos` |
| GET | `/api/v1/cursos/{id}` |
| POST | `/api/v1/cursos` |
| PUT | `/api/v1/cursos/{id}` |
| PATCH | `/api/v1/cursos/{id}` |
| DELETE | `/api/v1/cursos/{id}` |

### 7. Vehículos
**Modelo:** `id`, `marca`, `modelo`, `anio`, `precio`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/vehiculos` |
| GET | `/api/v1/vehiculos/{id}` |
| POST | `/api/v1/vehiculos` |
| PUT | `/api/v1/vehiculos/{id}` |
| PATCH | `/api/v1/vehiculos/{id}` |
| DELETE | `/api/v1/vehiculos/{id}` |

### 8. Tareas
**Modelo:** `id`, `titulo`, `descripcion`, `prioridad`, `completada`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/tareas` |
| GET | `/api/v1/tareas/{id}` |
| POST | `/api/v1/tareas` |
| PUT | `/api/v1/tareas/{id}` |
| PATCH | `/api/v1/tareas/{id}` |
| DELETE | `/api/v1/tareas/{id}` |

**Ejemplo de PATCH** (actualizar únicamente el estado):
```json
{
    "completada": true
}
```

### 9. Clientes
**Modelo:** `id`, `nombre`, `apellido`, `correo`, `telefono`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/clientes` |
| GET | `/api/v1/clientes/{id}` |
| POST | `/api/v1/clientes` |
| PUT | `/api/v1/clientes/{id}` |
| PATCH | `/api/v1/clientes/{id}` |
| DELETE | `/api/v1/clientes/{id}` |

### 10. Pedidos
**Modelo:** `id`, `cliente`, `producto`, `cantidad`, `total`, `estado`

| Método | Endpoint |
|---|---|
| GET | `/api/v1/pedidos` |
| GET | `/api/v1/pedidos/{id}` |
| POST | `/api/v1/pedidos` |
| PUT | `/api/v1/pedidos/{id}` |
| PATCH | `/api/v1/pedidos/{id}` |
| DELETE | `/api/v1/pedidos/{id}` |

**Ejemplo de PATCH** (cambiar únicamente el estado):
```json
{
    "estado": "ENVIADO"
}
```

## ✅ Validaciones generales

Todos los controllers siguen la misma lógica:

- **POST / PUT:** valida que ningún campo obligatorio venga vacío o nulo; de lo contrario responde `400 Bad Request`.
- **PATCH:** permite enviar únicamente los campos que se desean modificar; los campos no incluidos en el body se mantienen sin cambios. Si un campo enviado viene vacío, responde `400 Bad Request`.
- **GET /{id}, PUT, PATCH, DELETE:** si el `id` no existe, responden `404 Not Found`.
- Algunos recursos (Estudiantes, por ejemplo) validan además duplicados de registro, respondiendo `409 Conflict` si ya existe una combinación idéntica.

## ▶️ Cómo ejecutar el proyecto

1. Clonar el repositorio.
2. Ubicarse en la carpeta raíz del proyecto.
3. Ejecutar con el wrapper de Maven:

```bash
./mvnw spring-boot:run
```

o en Windows:

```cmd
.\mvnw.cmd spring-boot:run
```

4. La aplicación quedará disponible en `http://localhost:8080`.

> Si el puerto 8080 ya está en uso, identifica el proceso (`netstat -ano | findstr :8080` en Windows) y detenlo, o cambia el puerto en `application.properties` con `server.port=8081`.

## 📬 Colección de Postman

En la raíz del proyecto se incluye el archivo `Laboratorio V - APIs.postman_collection.json` con las peticiones ya configuradas para cada uno de los 10 recursos.

**Para importarla:**
1. Abrir Postman (o la extensión de Postman en VS Code).
2. Clic en **Import**.
3. Seleccionar el archivo `Laboratorio V - APIs.postman_collection.json`.
4. Si la colección usa la variable `{{BASE_URL}}`, configurarla apuntando a `http://localhost:8080`.