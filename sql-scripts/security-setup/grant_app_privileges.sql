SET SERVEROUTPUT ON SIZE UNLIMITED;

DECLARE
    PROCEDURE grant_schema(p_owner VARCHAR2) IS
    BEGIN
        FOR t IN (SELECT table_name FROM dba_tables WHERE owner = p_owner) LOOP
            EXECUTE IMMEDIATE
                'GRANT SELECT, INSERT, UPDATE, DELETE ON "' || p_owner || '"."' || t.table_name || '" TO ECOMMERCE_APP';
        END LOOP;
        FOR s IN (SELECT sequence_name FROM dba_sequences WHERE sequence_owner = p_owner) LOOP
            EXECUTE IMMEDIATE
                'GRANT SELECT ON "' || p_owner || '"."' || s.sequence_name || '" TO ECOMMERCE_APP';
        END LOOP;
    END;
BEGIN
    FOR o IN (SELECT username FROM dba_users WHERE username IN (
        'IAM','VENDOR','CATALOG','INVENTORY','PRICING','CART',
        'ORDERS','PAYMENT','RETURNS','WALLET','REVIEW','NOTIFICATION')) LOOP
        grant_schema(o.username);
        DBMS_OUTPUT.PUT_LINE('Granted on schema ' || o.username);
    END LOOP;
END;
/

SELECT grantee, owner, COUNT(*) AS privilege_count
FROM dba_tab_privs
WHERE grantee = 'ECOMMERCE_APP'
GROUP BY grantee, owner
ORDER BY owner;
