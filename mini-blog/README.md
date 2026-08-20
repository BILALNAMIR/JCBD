# Mini Blog — API REST con Spring Boot

Backend en Java de un mini blog: un **usuario** puede escribir muchos **posts** (relación 1:N).
La API no expone entidades JPA: el contrato público son DTOs (el `password` nunca viaja en las respuestas).

## Requisitos

- JDK 17 o superior (`java -version`)
- Maven 3.6+ (`mvn -v`), o el wrapper incluido (`./mvnw`)

## Cómo ejecutarlo

```bash
cd mini-blog
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.
Consola H2: `http://localhost:8080/h2-console`  
JDBC URL `jdbc:h2:mem:miniblog`, usuario `sa`, contraseña vacía.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/users` | Crear usuario |
| GET | `/api/users` | Listar usuarios |
| GET | `/api/users/{id}` | Obtener usuario |
| DELETE | `/api/users/{id}` | Eliminar usuario |
| POST | `/api/posts` | Crear post |
| GET | `/api/posts` | Listar posts |
| GET | `/api/posts/{id}` | Obtener post |
| GET | `/api/posts/by-author/{authorId}` | Posts de un usuario |
| PUT | `/api/posts/{id}` | Editar post |
| DELETE | `/api/posts/{id}` | Eliminar post |

## Ejemplos con curl

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"ana_dev","email":"ana@example.com","password":"123456"}'

curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"title":"Mi primer post","content":"Hola mundo","authorId":1}'

curl http://localhost:8080/api/posts
```

## Tests

```bash
cd mini-blog
mvn test
```

`UserControllerTest` cubre el alta correcta, validación fallida (400) y email duplicado (409).
`PostControllerTest` cubre el ciclo completo de un post y el 404 si el autor no existe.

## Capas

```
Controller  →  Service  →  Repository  →  H2
     ↑ DTOs         ↑ reglas de negocio
```

- **Controller**: HTTP, validación de formato (`@Valid`), códigos de estado.
- **Service**: reglas de negocio (email único, autor existente).
- **Repository**: acceso a datos con Spring Data JPA (sin SQL a mano).
- **`@RestControllerAdvice`**: convierte excepciones de negocio en JSON (`404`, `409`, `400`).
