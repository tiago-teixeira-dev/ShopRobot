-- USBD04 - Removes all tables so the tests can be run again from zero.
-- One operation: drops every table of this user with its constraints (PURGE: not kept in the recycle bin).
BEGIN
    FOR t IN (SELECT table_name FROM user_tables WHERE dropped = 'NO') LOOP
        EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS PURGE';
    END LOOP;
END;
/
