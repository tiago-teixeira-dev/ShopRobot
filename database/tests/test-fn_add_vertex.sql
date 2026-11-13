-- tests of fn_add_vertex.

SET SERVEROUTPUT ON

-- a new vertex is saved on an existing area
DECLARE
    v_vertex_id NUMBER;
    v_area_id   VERTEX.area_id%TYPE;
    v_sequence  VERTEX.sequence_number%TYPE;
    v_latitude  VERTEX.latitude%TYPE;
    v_longitude VERTEX.longitude%TYPE;
BEGIN
    v_vertex_id := fn_add_vertex(4, 99, 41.1805, -8.6553);

    SELECT area_id, sequence_number, latitude, longitude
    INTO v_area_id, v_sequence, v_latitude, v_longitude
    FROM VERTEX
    WHERE vertex_id = v_vertex_id;

    IF v_area_id = 4 AND v_sequence = 99 AND v_latitude = 41.1805 AND v_longitude = -8.6553 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_vertex: vertex saved on area 4');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: wrong values saved');
    END IF;
    ROLLBACK;
END;
/

-- an unknown area gives the error -20003
DECLARE
    v_vertex_id NUMBER;
BEGIN
    v_vertex_id := fn_add_vertex(99999, 1, 41.18, -8.65);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: no error for an unknown area');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_vertex: unknown area gives -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a latitude out of range gives the error -20004
DECLARE
    v_vertex_id NUMBER;
BEGIN
    v_vertex_id := fn_add_vertex(4, 1, 100, -8.65);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: no error for a latitude of 100');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_vertex: latitude out of range gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a missing value gives the error -20002
DECLARE
    v_vertex_id NUMBER;
BEGIN
    v_vertex_id := fn_add_vertex(4, 1, NULL, -8.65);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: no error for a null latitude');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_vertex: null latitude gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_vertex: unexpected error ' || SQLERRM);
        END IF;
END;
/
