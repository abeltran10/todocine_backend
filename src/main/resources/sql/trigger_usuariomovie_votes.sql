CREATE OR REPLACE FUNCTION fn_actualizar_votos_movie()
RETURNS TRIGGER AS $$
DECLARE
v_movie_id BIGINT;
BEGIN
    v_movie_id := COALESCE(NEW.movie, OLD.movie);

UPDATE movie m
SET
    total_votostc = sub.total,
    votos_mediatc = sub.media
    FROM (
        SELECT
            COUNT(voto)::INTEGER AS total,
            COALESCE(AVG(voto), 0)::DOUBLE PRECISION AS media
        FROM usuariomovie
        WHERE movie = v_movie_id
          AND voto IS NOT NULL
    ) sub
WHERE m.id = v_movie_id;

RETURN NULL;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_actualizar_votos_movie ON usuariomovie;

CREATE TRIGGER trg_actualizar_votos_movie
    AFTER INSERT OR UPDATE OR DELETE ON usuariomovie
    FOR EACH ROW
    EXECUTE FUNCTION fn_actualizar_votos_movie();