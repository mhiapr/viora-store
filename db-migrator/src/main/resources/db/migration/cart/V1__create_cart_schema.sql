CREATE TABLE CART.CART (
    ID              RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    USER_REF_ID     RAW(16)                                     NULL,
    SESSION_TOKEN   VARCHAR2(100 CHAR)                          NULL,
    STATUS          VARCHAR2(20  CHAR)  DEFAULT 'ACTIVE'    NOT NULL,
    VERSION         NUMBER(10,0)        DEFAULT 0           NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_CART                  PRIMARY KEY (ID),
    CONSTRAINT UQ_CART_SESSION_TOKEN    UNIQUE      (SESSION_TOKEN),
    CONSTRAINT CK_CART_STATUS           CHECK       (STATUS IN ('ACTIVE','CONVERTED','ABANDONED')),

    CONSTRAINT CK_CART_OWNER_XOR       CHECK       (
        (USER_REF_ID IS NOT NULL AND SESSION_TOKEN IS NULL)
        OR
        (USER_REF_ID IS NULL AND SESSION_TOKEN IS NOT NULL)
    )
);

CREATE INDEX IDX_CART_USER_REF ON CART.CART (USER_REF_ID);
CREATE INDEX IDX_CART_STATUS   ON CART.CART (STATUS);

CREATE TABLE CART.CART_ITEM (
    ID                                  RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    CART_ID                             RAW(16)                                 NOT NULL,
    SKU                                 VARCHAR2(64  CHAR)                      NOT NULL,
    QUANTITY                            NUMBER(10,0)                            NOT NULL,
    UNIT_PRICE_SNAPSHOT_AMOUNT          NUMBER(19,0)                            NOT NULL,
    UNIT_PRICE_SNAPSHOT_CURRENCY        VARCHAR2(3   CHAR)  DEFAULT 'IRR'       NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,

    CONSTRAINT PK_CART_ITEM             PRIMARY KEY (ID),
    CONSTRAINT UQ_CART_ITEM_CART_SKU    UNIQUE      (CART_ID, SKU),
    CONSTRAINT FK_CART_ITEM_CART        FOREIGN KEY (CART_ID) REFERENCES CART.CART (ID),
    CONSTRAINT CK_CART_ITEM_QTY         CHECK       (QUANTITY > 0)
);

CREATE INDEX IDX_CART_ITEM_CART ON CART.CART_ITEM (CART_ID);

CREATE INDEX IDX_CART_ITEM_SKU  ON CART.CART_ITEM (SKU);

CREATE TABLE CART.WISHLIST (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,

    USER_REF_ID     RAW(16)                                             NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_WISHLIST              PRIMARY KEY (ID),
    CONSTRAINT UQ_WISHLIST_USER_REF     UNIQUE      (USER_REF_ID)
);

CREATE TABLE CART.WISHLIST_ITEM (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    WISHLIST_ID     RAW(16)                                             NOT NULL,
    SKU             VARCHAR2(64  CHAR)                                  NOT NULL,
    ADDED_AT        TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_WISHLIST_ITEM             PRIMARY KEY (ID),
    CONSTRAINT UQ_WISHLIST_ITEM_WL_SKU      UNIQUE      (WISHLIST_ID, SKU),
    CONSTRAINT FK_WISHLIST_ITEM_WISHLIST    FOREIGN KEY (WISHLIST_ID) REFERENCES CART.WISHLIST (ID)
);

CREATE INDEX IDX_WISHLIST_ITEM_WISHLIST ON CART.WISHLIST_ITEM (WISHLIST_ID);

