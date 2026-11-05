WHENEVER SQLERROR EXIT FAILURE ROLLBACK

@database/functions/fn_get_levels.sql
@database/functions/fn_get_shops_by_level.sql

SHOW ERRORS

WHENEVER SQLERROR CONTINUE
