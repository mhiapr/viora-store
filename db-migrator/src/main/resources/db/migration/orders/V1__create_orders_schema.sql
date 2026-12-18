CREATE TABLE ORDERS.ORDER_HEADER (
    ID                          RAW(16)             DEFAULT SYS_GUID()          NOT NULL,
    USER_REF_ID                 RAW(16)                                         NOT NULL,
    IDEMPOTENCY_KEY             VARCHAR2(100 CHAR)                              NOT NULL,
    SHIPPING_ADDRESS_SNAPSHOT   JSON                                            NOT NULL,
    ORDER_STATUS                VARCHAR2(30  CHAR)  DEFAULT 'AWAITING_PAYMENT'  NOT NULL,
    TOTAL_AMOUNT                NUMBER(19,0)                                    NOT NULL,
    TOTAL_CURRENCY              VARCHAR2(3   CHAR)  DEFAULT 'IRR'               NOT NULL,
    COUPON_REF_ID               RAW(16)                                             NULL,
    VERSION                     NUMBER(10,0)        DEFAULT 0                   NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,

    CONSTRAINT PK_ORDER_HEADER              PRIMARY KEY (ID),
    CONSTRAINT UQ_ORDER_IDEMPOTENCY_KEY     UNIQUE      (IDEMPOTENCY_KEY),
    CONSTRAINT CK_ORDER_HEADER_STATUS       CHECK       (ORDER_STATUS IN (
        'AWAITING_PAYMENT','PAYMENT_FAILED','PARTIALLY_PAID',
        'PAID','CANCELLED'
    ))
);

CREATE INDEX IDX_ORDER_HEADER_USER_REF    ON ORDERS.ORDER_HEADER (USER_REF_ID);
CREATE INDEX IDX_ORDER_HEADER_STATUS      ON ORDERS.ORDER_HEADER (ORDER_STATUS);

CREATE INDEX IDX_ORDER_HEADER_USER_STATUS ON ORDERS.ORDER_HEADER (USER_REF_ID, ORDER_STATUS, CREATED_AT DESC);

CREATE TABLE ORDERS.SUB_ORDER (
    ID                      RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    ORDER_ID                RAW(16)                                 NOT NULL,
    VENDOR_REF_ID           RAW(16)                                     NULL,
    SUB_ORDER_STATUS        VARCHAR2(30  CHAR)  DEFAULT 'PLACED'    NOT NULL,
    TRACKING_CODE           VARCHAR2(100 CHAR)                          NULL,
    SHIPPING_PROVIDER       VARCHAR2(100 CHAR)                          NULL,
    COMMISSION_RATE         NUMBER(5,2)                             NOT NULL,
    COMMISSION_AMOUNT       NUMBER(19,0)        DEFAULT 0           NOT NULL,
    COMMISSION_CURRENCY     VARCHAR2(3   CHAR)  DEFAULT 'IRR'       NOT NULL,
    SUBTOTAL_AMOUNT         NUMBER(19,0)                            NOT NULL,
    SUBTOTAL_CURRENCY       VARCHAR2(3   CHAR)  DEFAULT 'IRR'       NOT NULL,
    VERSION                 NUMBER(10,0)        DEFAULT 0           NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_SUB_ORDER                     PRIMARY KEY (ID),
    CONSTRAINT FK_SUB_ORDER_ORDER_HEADER        FOREIGN KEY (ORDER_ID) REFERENCES ORDERS.ORDER_HEADER (ID),
    CONSTRAINT CK_SUB_ORDER_STATUS              CHECK       (SUB_ORDER_STATUS IN (
        'PLACED','PAID','PREPARING','SHIPPED','DELIVERED',
        'CANCELLED','RETURNED'
    ))
);

CREATE INDEX IDX_SUB_ORDER_ORDER         ON ORDERS.SUB_ORDER (ORDER_ID);

CREATE INDEX IDX_SUB_ORDER_VENDOR_REF    ON ORDERS.SUB_ORDER (VENDOR_REF_ID);

CREATE INDEX IDX_SUB_ORDER_VENDOR_STATUS ON ORDERS.SUB_ORDER (VENDOR_REF_ID, SUB_ORDER_STATUS);

CREATE TABLE ORDERS.ORDER_ITEM (
    ID                              RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    SUB_ORDER_ID                    RAW(16)                                 NOT NULL,
    SKU_SNAPSHOT                    VARCHAR2(64  CHAR)                      NOT NULL,
    PRODUCT_TITLE_SNAPSHOT          VARCHAR2(300 CHAR)                      NOT NULL,
    UNIT_PRICE_SNAPSHOT_AMOUNT      NUMBER(19,0)                            NOT NULL,
    UNIT_PRICE_SNAPSHOT_CURRENCY    VARCHAR2(3   CHAR)  DEFAULT 'IRR'       NOT NULL,
    QUANTITY                        NUMBER(10,0)                            NOT NULL,
    LINE_TOTAL_AMOUNT               NUMBER(19,0)                            NOT NULL,
    LINE_TOTAL_CURRENCY             VARCHAR2(3   CHAR)  DEFAULT 'IRR'       NOT NULL,

    CONSTRAINT PK_ORDER_ITEM            PRIMARY KEY (ID),
    CONSTRAINT FK_ORDER_ITEM_SUB_ORDER  FOREIGN KEY (SUB_ORDER_ID) REFERENCES ORDERS.SUB_ORDER (ID),
    CONSTRAINT CK_ORDER_ITEM_QTY        CHECK       (QUANTITY > 0)
);

CREATE INDEX IDX_ORDER_ITEM_SUB_ORDER    ON ORDERS.ORDER_ITEM (SUB_ORDER_ID);
CREATE INDEX IDX_ORDER_ITEM_SKU_SNAPSHOT ON ORDERS.ORDER_ITEM (SKU_SNAPSHOT);

CREATE TABLE ORDERS.INVOICE (
    ID                  RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    ORDER_ID            RAW(16)                                             NOT NULL,
    INVOICE_NUMBER      VARCHAR2(30  CHAR)                                  NOT NULL,
    PDF_URL             VARCHAR2(500 CHAR)                                      NULL,
    VENDOR_BREAKDOWN    JSON                                                    NULL,
    ISSUED_AT           TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_INVOICE               PRIMARY KEY (ID),
    CONSTRAINT UQ_INVOICE_ORDER         UNIQUE      (ORDER_ID),
    CONSTRAINT UQ_INVOICE_NUMBER        UNIQUE      (INVOICE_NUMBER),
    CONSTRAINT FK_INVOICE_ORDER_HEADER  FOREIGN KEY (ORDER_ID) REFERENCES ORDERS.ORDER_HEADER (ID)
);

CREATE TABLE ORDERS.ORDER_STATUS_HISTORY (
    ID                  RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    ORDER_ID            RAW(16)                                             NOT NULL,
    SUB_ORDER_ID        RAW(16)                                                 NULL,
    FROM_STATUS         VARCHAR2(30  CHAR)                                      NULL,
    TO_STATUS           VARCHAR2(30  CHAR)                                  NOT NULL,
    CHANGED_BY_REF_ID   RAW(16)                                                 NULL,
    CHANGED_AT          TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_ORDER_STATUS_HISTORY              PRIMARY KEY (ID),
    CONSTRAINT FK_ORDER_STATUS_HIST_ORDER_HEADER    FOREIGN KEY (ORDER_ID)     REFERENCES ORDERS.ORDER_HEADER (ID),
    CONSTRAINT FK_ORDER_STATUS_HIST_SUB_ORDER       FOREIGN KEY (SUB_ORDER_ID) REFERENCES ORDERS.SUB_ORDER    (ID)
);

CREATE INDEX IDX_ORDER_STATUS_HIST_ORDER ON ORDERS.ORDER_STATUS_HISTORY (ORDER_ID);
CREATE INDEX IDX_ORDER_STATUS_HIST_SUB   ON ORDERS.ORDER_STATUS_HISTORY (SUB_ORDER_ID);

