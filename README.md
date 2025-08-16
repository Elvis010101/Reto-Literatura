# Gutendex Catalog (CLI + Spring Boot + PostgreSQL)

Proyecto de consola que:
- Consume la API **Gutendex** con `HttpClient` / `HttpRequest` / `HttpResponse`.
- Mapea JSON con **Jackson 2.16** usando `@JsonAlias` y `@JsonIgnoreProperties`.
- Persiste **Libro** y **Autor** en **PostgreSQL** (o H2 en memoria por defecto).
- Implementa un menú interactivo (Scanner + CommandLineRunner).

## Requisitos
- Java 17+
- Maven 3.9+
- PostgreSQL (si usas el perfil `postgres`)

## Ejecutar rápido (H2 por defecto)
```bash
mvn spring-boot:run
```

## Usar PostgreSQL
1. Crea la BD (por ejemplo):
```sql
CREATE DATABASE gutendexdb;
```
2. Ajusta credenciales en `src/main/resources/application-postgres.properties`.
3. Ejecuta con el perfil:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Menú (opciones principales)
1. Buscar libro por título (consulta API, toma el **primer resultado**; 1 idioma y 1 autor).
2. Listar todos los libros.
3. Listar autores.
4. Listar autores vivos en un año dado.
5. Mostrar cantidad de libros por idioma (en: Inglés, es: Español).
6. Top 10 libros más descargados (opcional extra).
0. Salir

> Nota: se guardará el autor (si no existe) y el libro asociado cada vez que busques por título.

## Enlaces
- API: https://gutendex.com/books/
- Repo oficial: https://github.com/garethbjohnson/gutendex
