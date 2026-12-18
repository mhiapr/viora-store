CREATE TABLE CATALOG.PRICE_ALERT (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    USER_REF_ID     RAW(16)                                             NOT NULL,
    SKU             VARCHAR2(64  CHAR)                                  NOT NULL,
    TARGET_PRICE    NUMBER(19,0)                                        NOT NULL,
    CURRENCY        VARCHAR2(3   CHAR)              DEFAULT 'IRR'       NOT NULL,
    NOTIFIED        NUMBER(1)                       DEFAULT 0           NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_PRICE_ALERT           PRIMARY KEY (ID),
    CONSTRAINT CK_PRICE_ALERT_NOTIFIED  CHECK       (NOTIFIED IN (0,1)),
    CONSTRAINT CK_PRICE_ALERT_PRICE     CHECK       (TARGET_PRICE > 0)
);

CREATE INDEX IDX_PRICE_ALERT_USER_SKU ON CATALOG.PRICE_ALERT (USER_REF_ID, SKU);
CREATE INDEX IDX_PRICE_ALERT_SKU      ON CATALOG.PRICE_ALERT (SKU, NOTIFIED);
