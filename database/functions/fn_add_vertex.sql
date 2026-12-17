-- Saves one corner of the polygon of an area and returns its id (USLP06).
CREATE OR REPLACE FUNCTION fn_add_vertex(p_area_id         IN VERTEX.area_id%TYPE,
                                         p_sequence_number IN VERTEX.sequence_number%TYPE,
                                         p_latitude        IN VERTEX.latitude%TYPE,
                                         p_longitude       IN VERTEX.longitude%TYPE)
RETURN VERTEX.vertex_id%TYPE
IS
    v_areas     NUMBER;
    v_vertex_id VERTEX.vertex_id%TYPE;
BEGIN
    IF p_area_id IS NULL OR p_sequence_number IS NULL
       OR p_latitude IS NULL OR p_longitude IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The area, the sequence number, the latitude and the longitude are required.');
    END IF;

    LOCK TABLE VERTEX IN EXCLUSIVE MODE;

    SELECT COUNT(*) INTO v_areas
    FROM AREA
    WHERE area_id = p_area_id;
    IF v_areas = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'The area ' || p_area_id || ' does not exist.');
    END IF;

    IF p_sequence_number <= 0
       OR p_latitude NOT BETWEEN -90 AND 90
       OR p_longitude NOT BETWEEN -180 AND 180 THEN
        RAISE_APPLICATION_ERROR(-20004, 'Invalid vertex: the sequence number must be positive, '
                                        || 'the latitude between -90 and 90 and the longitude between -180 and 180.');
    END IF;

    SELECT NVL(MAX(vertex_id), 0) + 1 INTO v_vertex_id
    FROM VERTEX;

    INSERT INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude)
    VALUES (v_vertex_id, p_area_id, p_sequence_number, p_latitude, p_longitude);

    RETURN v_vertex_id;
END fn_add_vertex;
/
