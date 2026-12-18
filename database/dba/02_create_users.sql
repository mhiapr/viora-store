SET DEFINE OFF;
SET VERIFY OFF;
SET SERVEROUTPUT ON SIZE UNLIMITED;

PROMPT ============================================================
PROMPT Creating Migration Users
PROMPT ============================================================

DECLARE

PROCEDURE create_user_if_not_exists(
        p_username   IN VARCHAR2,
        p_password   IN VARCHAR2
    )
    IS
        l_count NUMBER;
BEGIN

SELECT COUNT(*)
INTO l_count
FROM DBA_USERS
WHERE USERNAME = UPPER(p_username);

IF l_count = 0 THEN

            EXECUTE IMMEDIATE
                'CREATE USER '
                || DBMS_ASSERT.SIMPLE_SQL_NAME(p_username)
                || ' IDENTIFIED BY "'
                || REPLACE(p_password,'"','')
                || '"'
                || ' DEFAULT TABLESPACE USERS'
                || ' TEMPORARY TABLESPACE TEMP';

            DBMS_OUTPUT.PUT_LINE(
                RPAD('[CREATED]',12) || ' ' || p_username
            );

ELSE

            DBMS_OUTPUT.PUT_LINE(
                RPAD('[EXISTS]',12) || ' ' || p_username
            );

END IF;

END;

BEGIN

    create_user_if_not_exists('IAM_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('VENDOR_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('CATALOG_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('INVENTORY_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('PRICING_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('CART_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('ORDERS_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('PAYMENT_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('RETURNS_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('WALLET_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('REVIEW_MIGRATOR','ChangeMe_001');
    create_user_if_not_exists('NOTIFICATION_MIGRATOR','ChangeMe_001');

END;
/

PROMPT
PROMPT ============================================================
PROMPT Migration users are ready.
PROMPT ============================================================