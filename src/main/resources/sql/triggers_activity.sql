-- USUARIOMOVIE (favorito, puntuación, vista)
CREATE OR REPLACE FUNCTION fn_trg_actividad_usuariomovie()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_usuario VARCHAR(255);
    v_movie_id BIGINT;
    v_titulo VARCHAR(255);
    v_poster VARCHAR(255);
BEGIN
    v_usuario := COALESCE(NEW.usuario, OLD.usuario);
    v_movie_id := COALESCE(NEW.movie_id, OLD.movie_id);

SELECT m.title, m.poster_path
INTO v_titulo, v_poster
FROM movie m
WHERE m.id = v_movie_id;

IF TG_OP = 'INSERT' THEN
        IF COALESCE(NEW.favorito, false) THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'FAVORITO_PELICULA', v_movie_id, v_titulo, v_poster, 'Marcada como favorita');
        ELSIF COALESCE(NEW.vista, false) THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'VISTA_PELICULA', v_movie_id, v_titulo, v_poster, 'Marcada como vista');
        ELSIF NEW.puntuacion IS NOT NULL THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'PUNTUACION_PELICULA', v_movie_id, v_titulo, v_poster, 'Puntuación: ' || NEW.puntuacion::text);
        END IF;
        RETURN NEW;

ELSIF TG_OP = 'UPDATE' THEN
        IF NEW.favorito IS DISTINCT FROM OLD.favorito AND COALESCE(NEW.favorito, false) THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'FAVORITO_PELICULA', v_movie_id, v_titulo, v_poster, 'Marcada como favorita');
        END IF;

        IF NEW.vista IS DISTINCT FROM OLD.vista AND COALESCE(NEW.vista, false) THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'VISTA_PELICULA', v_movie_id, v_titulo, v_poster, 'Marcada como vista');
        END IF;

        IF NEW.puntuacion IS DISTINCT FROM OLD.puntuacion AND NEW.puntuacion IS NOT NULL THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'PUNTUACION_PELICULA', v_movie_id, v_titulo, v_poster, 'Puntuación: ' || NEW.puntuacion::text);
        END IF;
        RETURN NEW;

END IF;

RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_actividad_usuariomovie ON ON usuariomovie;

CREATE TRIGGER trg_actividad_usuariomovie
    AFTER INSERT OR UPDATE ON usuariomovie
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_actividad_usuariomovie();


-- COMENTARIO (post, respuesta, update, borrar)
CREATE OR REPLACE FUNCTION fn_trg_actividad_comentario()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_usuario VARCHAR(255);
    v_movie_id BIGINT;
    v_titulo VARCHAR(255);
    v_poster VARCHAR(255);
    v_parent_id BIGINT;
    v_contenido TEXT;
BEGIN
    v_usuario := COALESCE(NEW.usuario, OLD.usuario);
    v_movie_id := COALESCE(NEW.movie_id, OLD.movie_id);
    v_parent_id := COALESCE(NEW.parent_id, OLD.parent_id);
    v_contenido := COALESCE(NEW.contenido, OLD.contenido);

SELECT m.title, m.poster_path
INTO v_titulo, v_poster
FROM movie m
WHERE m.id = v_movie_id;

IF TG_OP = 'INSERT' THEN
        INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
        VALUES (
            v_usuario,
            CASE WHEN v_parent_id IS NOT NULL THEN 'RESPUESTA_COMENTARIO' ELSE 'POST_COMENTARIO' END,
            v_movie_id,
            v_titulo,
            v_poster,
            left(COALESCE(v_contenido, ''), 500)
        );
RETURN NEW;

ELSIF TG_OP = 'UPDATE' THEN
        IF NEW.contenido IS DISTINCT FROM OLD.contenido THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'UPDATE_COMENTARIO', v_movie_id, v_titulo, v_poster, left(COALESCE(NEW.contenido, ''), 500));
END IF;
RETURN NEW;

RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_actividad_comentario ON comentario;

CREATE TRIGGER trg_actividad_comentario
    AFTER INSERT OR UPDATE ON comentario
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_actividad_comentario();


-- LISTA (creación, publicar, renombrar/descripción)
CREATE OR REPLACE FUNCTION fn_trg_actividad_lista()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_usuario VARCHAR(255) := COALESCE(NEW.usuario, OLD.usuario);
    v_nombre_cambio BOOLEAN;
    v_desc_cambio BOOLEAN;
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
        VALUES (v_usuario, 'CREACION_LISTA', NEW.id, NEW.nombre, NULL, left(COALESCE(NEW.descripcion, ''), 500));
RETURN NEW;

ELSIF TG_OP = 'UPDATE' THEN
        IF NEW.publica IS DISTINCT FROM OLD.publica AND COALESCE(NEW.publica, false) THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'PUBLICAR_LISTA', NEW.id, NEW.nombre, NULL, 'Lista publicada: ' || COALESCE(NEW.nombre, ''));
END IF;

        v_nombre_cambio := NEW.nombre IS DISTINCT FROM OLD.nombre;
        v_desc_cambio := NEW.descripcion IS DISTINCT FROM OLD.descripcion;

        IF v_nombre_cambio AND v_desc_cambio THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'NOMBRE_DESC_LISTA', NEW.id, NEW.nombre, NULL, left(COALESCE(NEW.descripcion, ''), 500));
        ELSIF v_nombre_cambio THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'NOMBRE_LISTA', NEW.id, NEW.nombre, NULL, 'Nombre actualizado: ' || COALESCE(NEW.nombre, ''));
        ELSIF v_desc_cambio THEN
            INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
            VALUES (v_usuario, 'DESCRIPCION_LISTA', NEW.id, NEW.nombre, NULL, left(COALESCE(NEW.descripcion, ''), 500));
END IF;
RETURN NEW;

RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_actividad_lista ON lista;

CREATE TRIGGER trg_actividad_lista
    AFTER INSERT OR UPDATE ON lista
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_actividad_lista();


-- LISTAMOVIE (solo registrar actividad al añadir película a una lista)
CREATE OR REPLACE FUNCTION fn_trg_actividad_listamovie()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_usuario       VARCHAR(255);
    v_titulo        VARCHAR(255);
    v_poster        VARCHAR(255);
    v_lista_nombre  VARCHAR(255);
    v_detalle       VARCHAR(500);
BEGIN
SELECT l.usuario, l.nombre
INTO v_usuario, v_lista_nombre
FROM lista l
WHERE l.id = NEW.lista_id;

SELECT m.title, m.poster_path
INTO v_titulo, v_poster
FROM movie m
WHERE m.id = NEW.movie_id;

v_detalle := left('Añadida a lista: ' || COALESCE(v_lista_nombre, ''), 500);

INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
VALUES (
           v_usuario,
           'MOVIE_LISTA',
           NEW.lista_id,
           v_titulo,
           v_poster,
           v_detalle
       );

RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_actividad_listamovie ON ON listamovie;

CREATE TRIGGER trg_actividad_listamovie
    AFTER INSERT ON listamovie
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_actividad_listamovie();

-- VALORACIONLISTA (valorar / actualizar)
CREATE OR REPLACE FUNCTION fn_trg_actividad_valoracionlista()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_lista_id      BIGINT := COALESCE(NEW.lista_id, OLD.lista_id);
    v_usuario       VARCHAR(255) := COALESCE(
        NULLIF(current_setting('app.current_user', true), ''),
        NEW.usuario,
        OLD.usuario
    );
    v_lista_nombre  VARCHAR(255);
    v_puntuacion    TEXT;
    v_comentario    TEXT;
    v_detalle       TEXT;
BEGIN
SELECT l.nombre
INTO v_lista_nombre
FROM lista l
WHERE l.id = v_lista_id;

IF TG_OP = 'INSERT' THEN
        v_puntuacion := COALESCE(
            NULLIF(to_jsonb(NEW)->>'puntuacion', ''),
            NULLIF(to_jsonb(NEW)->>'valor', '')
        );
        v_comentario := NULLIF(btrim(COALESCE(to_jsonb(NEW)->>'comentario', '')), '');

        v_detalle := 'Valoración: ' || COALESCE(v_puntuacion, 'registrada');
        IF v_comentario IS NOT NULL THEN
            v_detalle := v_detalle || ' — Comentario: ' || v_comentario;
END IF;

INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
VALUES (v_usuario, 'VALORACION_LISTA', v_lista_id, v_lista_nombre, NULL, left(v_detalle, 500));
RETURN NEW;

ELSIF TG_OP = 'UPDATE' THEN
        v_puntuacion := COALESCE(
            NULLIF(to_jsonb(NEW)->>'puntuacion', ''),
            NULLIF(to_jsonb(NEW)->>'valor', '')
        );
        v_comentario := NULLIF(btrim(COALESCE(to_jsonb(NEW)->>'comentario', '')), '');

        v_detalle := 'Valoración actualizada';
        IF v_puntuacion IS NOT NULL THEN
            v_detalle := v_detalle || ': ' || v_puntuacion;
        END IF;

        IF (to_jsonb(NEW)->>'comentario') IS DISTINCT FROM (to_jsonb(OLD)->>'comentario') THEN
            IF v_comentario IS NOT NULL THEN
                v_detalle := v_detalle || ' — Comentario: ' || v_comentario;
        ELSE
                v_detalle := v_detalle || ' — Comentario eliminado';
        END IF;
        ELSIF v_comentario IS NOT NULL THEN
            v_detalle := v_detalle || ' — Comentario: ' || v_comentario;
        END IF;

INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
VALUES (v_usuario, 'VALORACION_LISTA', v_lista_id, v_lista_nombre, NULL, left(v_detalle, 500));
RETURN NEW;
END IF;

RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_actividad_valoracionlista ON valoracionlista;

CREATE TRIGGER trg_actividad_valoracionlista
    AFTER INSERT OR UPDATE ON valoracionlista
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_actividad_valoracionlista();



-- VOTOCOMENTARIO (registrar votos nuevos o cambios de voto en comentarios)
CREATE OR REPLACE FUNCTION fn_trg_actividad_votocomentario()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
v_comentario_id BIGINT := COALESCE(NEW.comentario_id, OLD.comentario_id);
    v_usuario       VARCHAR(255);
    v_movie_id      BIGINT;
    v_titulo        VARCHAR(255);
    v_poster        VARCHAR(255);
    v_contenido     TEXT;
    v_tipo_voto     TEXT;
    v_detalle       TEXT;
BEGIN
    SELECT c.movie_id, c.contenido, m.title, m.poster_path
    INTO v_movie_id, v_contenido, v_titulo, v_poster
    FROM comentario c
             JOIN movie m ON m.id = c.movie_id
    WHERE c.id = v_comentario_id;

    v_usuario := COALESCE(NEW.usuario, OLD.usuario);

    IF TG_OP = 'INSERT' THEN
        v_tipo_voto := COALESCE(NULLIF(NEW.tipo, ''), 'voto');
        v_detalle := 'Ha votado ' || v_tipo_voto || ' para el comentario: ' || COALESCE(v_contenido, '');

INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
VALUES (v_usuario, 'VOTO_COMENTARIO', v_movie_id, v_titulo, v_poster, left(v_detalle, 500));
RETURN NEW;

ELSIF TG_OP = 'UPDATE' THEN
        IF NEW.tipo IS DISTINCT FROM OLD.tipo THEN
            v_tipo_voto := COALESCE(NULLIF(NEW.tipo, ''), 'voto');
            v_detalle := 'Ha votado ' || v_tipo_voto || ' para el comentario: ' || COALESCE(v_contenido, '');

INSERT INTO actividad (usuario, tipo, referencia_id, titulo_referencia, poster_path, detalle_extra)
VALUES (v_usuario, 'VOTO_COMENTARIO', v_movie_id, v_titulo, v_poster, left(v_detalle, 500));
END IF;
RETURN NEW;
END IF;

RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_actividad_votocomentario ON votocomentario;

CREATE TRIGGER trg_actividad_votocomentario
    AFTER INSERT OR UPDATE ON votocomentario
                        FOR EACH ROW
                        EXECUTE FUNCTION fn_trg_actividad_votocomentario();