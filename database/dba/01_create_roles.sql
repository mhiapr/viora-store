
SET DEFINE OFF;
SET VERIFY OFF;
SET SERVEROUTPUT ON SIZE UNLIMITED;

PROMPT ============================================================
PROMPT Creating Application Roles
PROMPT ============================================================

DECLARE

    PROCEDURE create_role_if_not_exists (
        p_role_name IN VARCHAR2
    )
        IS
        l_count NUMBER;
    BEGIN

        SELECT COUNT(*)
        INTO l_count
        FROM DBA_ROLES
        WHERE ROLE = UPPER(p_role_name);

        IF l_count = 0 THEN

            EXECUTE IMMEDIATE
                'CREATE ROLE ' || DBMS_ASSERT.SIMPLE_SQL_NAME(p_role_name);

            DBMS_OUTPUT.PUT_LINE('[CREATED] ' || p_role_name);

        ELSE

            DBMS_OUTPUT.PUT_LINE('[EXISTS ] ' || p_role_name);

        END IF;

    END;

BEGIN

    create_role_if_not_exists('ECOMMERCE_APP_ROLE');

END;
/

PROMPT ============================================================
PROMPT Roles are ready.
PROMPT ============================================================