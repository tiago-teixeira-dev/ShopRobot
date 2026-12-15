-- Returns the elevators of the mall (USLP17, D8): the name of each elevator and one point,
-- the average of the points of its areas on the levels it serves.
-- An elevator with no area with a point is not returned. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_elevators
RETURN SYS_REFCURSOR
IS
    v_elevators SYS_REFCURSOR;
BEGIN
    OPEN v_elevators FOR
        SELECT e.name,
               AVG(a.longitude) AS longitude,
               AVG(a.latitude)  AS latitude
        FROM ELEVATOR e
                 JOIN AREA a ON a.elevator_id = e.elevator_id
        WHERE a.longitude IS NOT NULL
          AND a.latitude IS NOT NULL
        GROUP BY e.elevator_id, e.name
        ORDER BY e.name;

    RETURN v_elevators;
END fn_get_elevators;
/
