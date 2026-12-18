
SET DEFINE OFF;
SET VERIFY OFF;
SET SERVEROUTPUT ON SIZE UNLIMITED;

PROMPT ============================================================
PROMPT Granting System Privileges
PROMPT ============================================================

DECLARE



PROCEDURE grant_system_privilege(
        p_sql VARCHAR2
    )
    IS
BEGIN

EXECUTE IMMEDIATE p_sql;

DBMS_OUTPUT.PUT_LINE(
            RPAD('[GRANTED]',12) || ' ' || p_sql
        );

EXCEPTION
        WHEN OTHERS THEN

            DBMS_OUTPUT.PUT_LINE(
                RPAD('[SKIPPED]',12) || ' ' || SQLERRM
            );

END;

BEGIN



    grant_system_privilege(
        'GRANT CREATE SESSION TO ECOMMERCE_APP_ROLE'
    );



    grant_system_privilege(
        'GRANT CREATE SESSION TO IAM_MIGRATOR_ROLE'
    );

    grant_system_privilege(
        'GRANT CREATE TABLE TO IAM_MIGRATOR_ROLE'
    );

    grant_system_privilege(
        'GRANT CREATE VIEW TO IAM_MIGRATOR_ROLE'
    );

    grant_system_privilege(
        'GRANT CREATE SEQUENCE TO IAM_MIGRATOR_ROLE'
    );

    grant_system_privilege(
        'GRANT CREATE TRIGGER TO IAM_MIGRATOR_ROLE'
    );



FOR r IN (

        SELECT 'VENDOR_MIGRATOR_ROLE' role_name FROM dual
        UNION ALL
        SELECT 'CATALOG_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'INVENTORY_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'PRICING_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'CART_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'ORDERS_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'PAYMENT_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'RETURNS_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'WALLET_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'REVIEW_MIGRATOR_ROLE' FROM dual
        UNION ALL
        SELECT 'NOTIFICATION_MIGRATOR_ROLE' FROM dual

    )
    LOOP

        grant_system_privilege(
            'GRANT CREATE SESSION TO ' || r.role_name
        );

        grant_system_privilege(
            'GRANT CREATE TABLE TO ' || r.role_name
        );

        grant_system_privilege(
            'GRANT CREATE VIEW TO ' || r.role_name
        );

        grant_system_privilege(
            'GRANT CREATE SEQUENCE TO ' || r.role_name
        );

        grant_system_privilege(
            'GRANT CREATE TRIGGER TO ' || r.role_name
        );

END LOOP;



    grant_system_privilege(
        'GRANT ECOMMERCE_APP_ROLE TO ECOMMERCE_APP'
    );

    grant_system_privilege(
        'GRANT IAM_MIGRATOR_ROLE TO IAM_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT VENDOR_MIGRATOR_ROLE TO VENDOR_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT CATALOG_MIGRATOR_ROLE TO CATALOG_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT INVENTORY_MIGRATOR_ROLE TO INVENTORY_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT PRICING_MIGRATOR_ROLE TO PRICING_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT CART_MIGRATOR_ROLE TO CART_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT ORDERS_MIGRATOR_ROLE TO ORDERS_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT PAYMENT_MIGRATOR_ROLE TO PAYMENT_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT RETURNS_MIGRATOR_ROLE TO RETURNS_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT WALLET_MIGRATOR_ROLE TO WALLET_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT REVIEW_MIGRATOR_ROLE TO REVIEW_MIGRATOR'
    );

    grant_system_privilege(
        'GRANT NOTIFICATION_MIGRATOR_ROLE TO NOTIFICATION_MIGRATOR'
    );

END;
/

PROMPT
PROMPT ============================================================
PROMPT System privileges granted successfully.
PROMPT ============================================================