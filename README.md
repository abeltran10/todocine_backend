# Todo Cine

## What is Todo Cine

Todo Cine is a web app to manage movies from [TMDB](https://www.themoviedb.org/) 

The application allows users to browse a vast catalog of movies, manage their favourites, keep track of award-winning films and share lists of movies.

## Code

Todo Cine is an API REST developed with [Java and Springboot in backend](https://github.com/abeltran10/todocine_backend) and there is a frontend with [Angular](https://github.com/abeltran10/todocine_front_angular). I have migrated the DBMS to PostgreSQL.

application.properties loads properties from three files, one per environment (prod, dev, test).

For creating new users it is implemented [Google reCaptchaV3](https://docs.cloud.google.com/recaptcha/docs/overview?hl=en).

## pom.xml

To maintain configurations shared across multiple projects, as well as core services, I have added them to a library called [com.abeltran.commons](https://github.com/abeltran10/commons); this way, the "Todo Cine" project contains only what is specific to the project itself.

```

<dependency>
  <groupId>com.abeltran</groupId>
  <artifactId>commons</artifactId>
  <version>4.2-SNAPSHOT</version>
</dependency>

```


## Last release
- [v8.1.3](https://github.com/abeltran10/todocine_backend/releases/tag/v8.1.3)

## Version: v8.1.3

### Available authorizations
#### BearerAuth (HTTP, bearer)
Bearer format: JWT

---

### [POST] /usuarios
**Insert a new user**

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [UsuarioReqDTO](#usuarioreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 201 | Created - User registered successfully. | **application/json**: [UsuarioDTO](#usuariodto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 409 | Resource already exists. |  |

### [GET] /usuarios/{username}
**Get user by ID**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| username | path | Username | Yes | string |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | OK - User found. | **application/json**: [UsuarioDTO](#usuariodto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [PUT] /usuarios/{username}
**Update user**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| username | path | Username | Yes | string |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [UsuarioReqDTO](#usuarioreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | OK - User updated. | **application/json**: [UsuarioDTO](#usuariodto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [GET] /usuarios/{username}/movies
**Get user movies (Paginated)**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| username | path | Username | Yes | string |
| vista | query | Filter by watched movies (true/false) | No | string |
| votada | query | Filter by voted movies | No | string |
| orderBy | query | Sorting field (e.g., popularity) | No | string |
| page | query | Requested page number | Yes | integer |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | OK - Paginated list retrieved. | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [PUT] /usuarios/{username}/movies/{movieId}
**Update movie status for a user**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| username | path | Username | Yes | string |
| movieId | path | Movie ID | Yes | long |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [UsuarioMovieDTO](#usuariomoviedto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | OK - Movie status updated. | **application/json**: [MovieDetailDTO](#moviedetaildto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [GET] /usuarios/{username}/listas
**Get user's lists of movies**

Returns a paginated list of all movie lists created by a specific user.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| page | query | Page index (1..N) | Yes | integer |
| username | path | Unique identifier of the specific user | Yes | string |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Paginated lists retrieved successfully | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


---

### [GET] /listas
**Get public lists of movies**

Returns a paginated list of all public movie lists.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| page | query | Page index (1..N) | Yes | integer |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Paginated lists retrieved successfully | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [POST] /listas
**Create a new list of movies**

Registers a new list of movies associated with the specified user.

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [ListaReqDTO](#listareqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 201 | List created successfully | **application/json**: [ListaDTO](#listadto)<br> |
| 400 | Invalid data. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [GET] /listas/{id}
**Get details of the movie list**

Returns a specific list.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the specific list of movies | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List details retrieved successfully | **application/json**: [ListaDTO](#listadto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [PUT] /listas/{id}
**Update an existing list**

Updates the name or description of a specific list.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the specific list of movies | Yes | long |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [ListaReqDTO](#listareqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List updated successfully | **application/json**: [ListaDTO](#listadto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [DELETE] /listas/{id}
**Delete a list of movies**

Permanently removes the list from the user's profile.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the specific list of movies | Yes | long |

#### Responses

| Code | Description |
| ---- | ----------- |
| 204 | List deleted successfully (No Content) |
| 400 | Invalid data. |
| 403 | Access denied. |
| 404 | Not found. |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [GET] /listas/{id}/movies
**Get paginated movies from the list**

Returns paginated movies from the list.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| orderBy | query | Sorting field (e.g., title) | No | string |
| direction | query | Sorting direction (e.g., asc) | No | string |
| page | query | Requested page number | Yes | integer |
| id | path | Unique identifier of the specific list of movies | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Movies from the list retrieved successfully | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [POST] /listas/{listaId}/movies/{movieId}
**Add movie to list**

Adds a specific movie to the list. If the movie does not exist in the local database, it will be persisted.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| listaId | path |  | Yes | long |
| movieId | path |  | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Movie added successfully. Returns the updated list. | **application/json**: [MovieListaDTO](#movielistadto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [DELETE] /listas/{listaId}/movies/{movieId}
**Remove movie from list**

Removes the relationship between the movie and the list without deleting the movie from the global catalog.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| listaId | path |  | Yes | long |
| movieId | path |  | Yes | long |

#### Responses

| Code | Description |
| ---- | ----------- |
| 204 | Movie removed from list successfully |
| 400 | Invalid data. |
| 403 | Access denied. |
| 404 | Not found. |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [GET] /listas/{id}/valoraciones
**Get a list of users' opinions about one specific list**

Returns a list of opinions.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the specific list of movies | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Opinions retrieved successfully | **application/json**: [ [ValoracionListaDTO](#valoracionlistadto) ]<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [PUT] /listas/{id}/valoraciones
**Update or post an opinion**

Updates or posts an opinion about the list

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the specific list of movies | Yes | long |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [ValoracionListaReqDTO](#valoracionlistareqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Opinion created or updated successfully | **application/json**: [ValoracionListaDTO](#valoracionlistadto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


---

### [GET] /movies
**List movies with filters (Paginated)**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| name | query | Movie title | Yes | string |
| status | query | Status (Released, Post-Production...) | Yes | string |
| region | query | Region code (ES, US...) | Yes | string |
| page | query | Page number | Yes | integer |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Filtered movie list. | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [GET] /movies/{id}
**Get full movie detail by ID**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Movie ID | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Movie detail. | **application/json**: [MovieDetailDTO](#moviedetaildto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [GET] /ganadores
**Get winners by award and year**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| premioId | query | Award ID | Yes | long |
| anyo | query | Award year | Yes | integer |
| pagina | query | Results page | Yes | integer |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List of winners retrieved. | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [POST] /ganadores
**Insert a new winner**

Requires ADMIN role.

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [GanadorReqDTO](#ganadorreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 201 | Winner registered. | **application/json**: [GanadorDTO](#ganadordto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 409 | Resource already exists. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [GET] /premios
**Get awards**

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List of awards. | **application/json**: [ [PremioDTO](#premiodto) ]<br> |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [GET] /premios/{id}
**Get specific award**

Get award by unique identifier

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | query | Award ID | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | OK-Award. | **application/json**: [PremioDTO](#premiodto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [GET] /premios/{id}/categorias
**Get categories for a specific award**

Requires ADMIN role.

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Award ID (e.g., Oscars) | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List of categories. | **application/json**: [ [CategoriaDTO](#categoriadto) ]<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [GET] /movies/{id}/comentarios
**Get root comments of the movie**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the movie | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List of root comments of the movie | **application/json**: [ [ComentarioDTO](#comentariodto) ]<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [POST] /comentarios
**Post or update a comment or a response**

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [ComentarioReqDTO](#comentarioreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Comment saved uccessfully | **application/json**: [ComentarioDTO](#comentariodto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |
| 409 | Resource already exists. |  |
| 502 | External server error. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [PUT] /comentarios/{id}
**Update a comment or a response**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the comment | Yes | long |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [ComentarioReqDTO](#comentarioreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Comment updated successfully | **application/json**: [ComentarioDTO](#comentariodto)<br> |
| 400 | Invalid data. |  |
| 403 | Access denied. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [GET] /comentarios/{id}/replies
**Get responses to a comment**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the comment | Yes | long |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List of responses to a comment | **application/json**: [ [ComentarioDTO](#comentariodto) ]<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [PUT] /comentarios/{id}/votos
**Like or Dislike**

Like or dislike the comment

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| id | path | Unique identifier of the comment | Yes | long |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [VotoComentarioReqDTO](#votocomentarioreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Vote added successfully | **application/json**: [ComentarioDTO](#comentariodto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

### [DELETE] /comentarios/{comentarioId}
**Delete a comment**

Delete a comment by comment ID

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| comentarioId | path | Unique identifier of the comment | Yes | long |

#### Responses

| Code | Description |
| ---- | ----------- |
| 204 | Comment removed successfully |
| 400 | Invalid data. |
| 403 | Access denied. |
| 404 | Not found. |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


---

### [GET] /timeline
**Followed users' activity**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| page | query | Page number | Yes | integer |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | List of followed user's activity. | **application/json**: [Paginator](#paginator)<br> |
| 400 | Invalid data. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### [GET] /usuarios/{username}/seguidos
**Returns whether username is followed or not**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| username | path | Username | Yes | string |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Whether user is followed or not | **application/json**: [SeguidorDTO](#seguidordto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |


### [PUT] /usuarios/{username}/seguidos
**Update following state**

#### Parameters

| Name | Located in | Description | Required | Schema |
| ---- | ---------- | ----------- | -------- | ------ |
| username | path | Username | Yes | string |

#### Request Body

| Required | Schema |
| -------- | ------ |
|  Yes | **application/json**: [SeguidorReqDTO](#seguidorreqdto)<br> |

#### Responses

| Code | Description | Schema |
| ---- | ----------- | ------ |
| 200 | Following state updated | **application/json**: [SeguidorDTO](#seguidordto)<br> |
| 400 | Invalid data. |  |
| 404 | Not found. |  |

##### Security

| Security Schema | Scopes |
| --------------- | ------ |
| BearerAuth |  |

---

### Schemas

#### UsuarioReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| username | string | Access username | Yes |
| password | string (string) | Access password | Yes |
| rol | string | Assigned role (USER/ADMIN) | No |
| captcha | string | Token for captcha varification | No |

#### UsuarioDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| username | string | Access username | Yes |
| rol | string | Assigned role (USER/ADMIN) | Yes |

#### Paginator

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| page | integer | Current page | Yes |
| results | [  ] | List of results | No |
| total_pages | integer | Total pages | Yes |
| total_results | integer | Total records | Yes |

#### MovieDetailDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Movie ID | Yes |
| original_title | string | Original title | Yes |
| title | string | Translated title | Yes |
| poster_path | string | Poster image path | Yes |
| overview | string | Summary or synopsis | No |
| release_date | string | Release date | Yes |
| popularity | double | Popularity index | Yes |
| vote_count | integer | Total external votes | Yes |
| vote_average | double | Average external score | Yes |
| original_language | string | Original language | Yes |
| favoritos | boolean | Is marked as favorite by user | No |
| voto | double | User's personal vote | No |
| vista | boolean | Already watched by user | No |
| total_votos_TC | integer | Total votes in Todo Cine | Yes |
| votos_media_TC | double | Average score in Todo Cine | Yes |
| genres | [ [GenreDTO](#genredto) ] | Genre list | Yes |
| videos | [ [VideoDTO](#videodto) ] | Trailers or video list | No |

#### GenreDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | string | Genre ID | Yes |
| name | string | Genre name | No |

#### VideoDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | string | Video identifier | Yes |
| name | string | Video name | Yes |
| key | string | Platform key (e.g., YouTube ID) | Yes |
| site | string | Hosting site | Yes |
| type | string | Video type (Trailer, Teaser) | Yes |

#### UsuarioMovieDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| movieId | long | Movie ID | Yes |
| favoritos | boolean | Favorite status | Yes |
| vista | boolean | Watch status | Yes |
| voto | double | Personal score | No |

#### MovieDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Unique ID | Yes |
| original_title | string | Original title | Yes |
| title | string | Title | Yes |
| poster_path | string | Image path | Yes |
| overview | string | Synopsis | No |
| release_date | string | Release date | Yes |
| popularity | double | Popularity | No |
| vote_count | integer | Total votes | No |
| vote_average | double | Average score | No |
| original_language | string | Language | No |
| genres | [ [GenreDTO](#genredto) ] | Associated genres | No |
| videos | [ [VideoDTO](#videodto) ] | Associated videos | No |
| total_votos_TC | integer | Local votes | No |
| votos_media_TC | double | Local average | No |

#### GanadorReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| premioId | long | Award ID | Yes |
| categoriaId | long | Category ID | Yes |
| anyo | integer | Gala year | Yes |
| movieId | long | Movie ID | Yes |

#### GanadorDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| premioId | long | Award ID | Yes |
| premio | string | Award name | No |
| categoriaId | long | Category ID | Yes |
| categoria | string | Category name | No |
| anyo | integer | Gala year | Yes |
| movieId | long | Movie ID | Yes |
| original_title | string | Original title | No |
| title | string | Title | No |
| poster_path | string | Poster image | No |
| overview | string | Synopsis | No |
| release_date | string | Release date | No |

#### CategoriaDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Unique category ID | Yes |
| nombre | string | Category description | Yes |

#### PremioDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Unique award ID | Yes |
| titulo | string | Award name | Yes |
| anyos | [ integer ] | Award years | No |

#### ListaDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Unique list ID | Yes |
| nombre | string | List name | Yes |
| descripcion | string | List description | Yes |
| username | string | List owner | Yes |
| publica | boolean | List visibility | Yes |

#### ListaReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Unique list ID | No |
| nombre | string | List name | Yes |
| descripcion | string | List description | Yes |
| publica | boolean | List visibility | No |

#### MovieListaDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Movie ID | Yes |
| original_title | string | Original title | No |
| title | string | Translated title | Yes |
| poster_path | string | Poster image path | Yes |
| overview | string | Summary or synopsis | No |
| release_date | string | Release date | Yes |

#### ValoracionListaDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| listaId | long | Unique list ID | Yes |
| puntuacion | double | Rating | Yes |
| comentario | string | A comment about the list | No |
| username | string | Opinion owner | Yes |
| fecha | string | Opinion creation date | Yes |

#### ValoracionListaReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| listaId | long | Unique list ID | Yes |
| puntuacion | double | Rating | Yes |
| comentario | string | A comment about the list | No |
| fecha | string | Opinion creation date | No |

#### VotoComentarioDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| username | string | Username | Yes |
| comentarioId | long | Comment unique ID | Yes |
| voto | integer | Type of vote (0 = DISLIKE, 1 = LIKE) | Yes |

#### VotoComentarioReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| comentarioId | long | Comment unique ID | Yes |
| voto | integer | Type of vote (0 = DISLIKE, 1 = LIKE) | Yes |

#### ComentarioDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Comment unique identifier | Yes |
| username | string | Username | Yes |
| movieId | long | Movie unique identifier | Yes |
| contenido | string | Comment about a movie or response to comment | Yes |
| fecha | string | Post creation date | Yes |
| hasReplies | boolean | Wether there are response to this comment or not | Yes |
| parentId | long | Comment parent unique identifier | No |
| votes | [ [VotoComentarioDTO](#votocomentariodto) ] |  | No |

#### ComentarioReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Comment unique identifier | No |
| movieId | long | Movie unique identifier | Yes |
| contenido | string | Comment about a movie or response to comment | Yes |
| parentId | long | Comment parent unique identifier | No |


#### ActividadDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| id | long | Activity unique identifier | Yes |
| username | string | Username | Yes |
| tipo | string | Activity type | Yes |
| referenciaId | long | Reference to modified object | Yes |
| tituloReferencia | string | Reference to modified object title | Yes |
| posterPath | string | Poster if movie is referenced | Yes |
| detalleExtra | string | Activity description | Yes |
| fechaCreacion | string | Activity creation date | Yes |

#### SeguidorReqDTO

| Name | Type | Description | Required |
| ---- | ---- | ----------- | -------- |
| siguiendo | boolean | State to update | Yes |

#### SeguidorDTO

| Name | Type | Description   | Required |
| ---- | ---- |---------------| -------- |
| username | string | Username      | Yes |
| siguiendo | boolean | State updated | Yes |

---

## Entity-Relation Diagram

![Entity-Relation diagram](src/main/resources/sql/entity-relation_diagram.png)


## UML

### Use cases diagram

![Use cases](src/main/resources/uml/case_use_diagram.png)




### Classes diagram

![Classes diagram](src/main/resources/uml/classes_diagram.png)






## Demo

Demo is hosted in https://render.com/, there is a free service with PostgresSQL database. You can create a user account, or you can use this one if you prefer not to:

- username: test_demo
- password: 1234

[Demo](https://todocine-backend.onrender.com/index.html)






















