CREATE TABLE PRICING.PRICE_RULE (
    ID                  RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    RULE_TYPE           VARCHAR2(30  CHAR)                      NOT NULL,
    CATEGORY_REF_ID     RAW(16)                                     NULL,
    PRODUCT_REF_ID      RAW(16)                                     NULL,
    IS_ACTIVE           NUMBER(1)           DEFAULT 1           NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_PRICE_RULE                PRIMARY KEY (ID),
    CONSTRAINT CK_PRICE_RULE_RULE_TYPE      CHECK       (RULE_TYPE IN ('TIERED_B2B')),
    CONSTRAINT CK_PRICE_RULE_IS_ACTIVE      CHECK       (IS_ACTIVE IN (0,1))
);

CREATE INDEX IDX_PRICE_RULE_CATEGORY_REF ON PRICING.PRICE_RULE (CATEGORY_REF_ID);
CREATE INDEX IDX_PRICE_RULE_PRODUCT_REF  ON PRICING.PRICE_RULE (PRODUCT_REF_ID);

CREATE TABLE PRICING.PRICING_TIER (
    ID                      RAW(16)         DEFAULT SYS_GUID()  NOT NULL,
    PRICE_RULE_ID           RAW(16)                             NOT NULL,
    MIN_QUANTITY            NUMBER(10,0)                        NOT NULL,
    DISCOUNT_PERCENTAGE     NUMBER(5,2)                         NOT NULL,

    CONSTRAINT PK_PRICING_TIER                  PRIMARY KEY (ID),
    CONSTRAINT UQ_PRICING_TIER_RULE_MINQTY      UNIQUE      (PRICE_RULE_ID, MIN_QUANTITY),
    CONSTRAINT FK_PRICING_TIER_PRICE_RULE       FOREIGN KEY (PRICE_RULE_ID) REFERENCES PRICING.PRICE_RULE (ID),
    CONSTRAINT CK_PRICING_TIER_MIN_QTY          CHECK       (MIN_QUANTITY > 0),
    CONSTRAINT CK_PRICING_TIER_PCT              CHECK       (DISCOUNT_PERCENTAGE BETWEEN 0 AND 100)
);

CREATE INDEX IDX_PRICING_TIER_RULE ON PRICING.PRICING_TIER (PRICE_RULE_ID);

CREATE TABLE PRICING.COUPON (
    ID                      RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    CODE                    VARCHAR2(50  CHAR)                      NOT NULL,
    DISCOUNT_TYPE           VARCHAR2(20  CHAR)                      NOT NULL,
    DISCOUNT_VALUE          NUMBER(19,2)                            NOT NULL,
    USAGE_LIMIT_TOTAL       NUMBER(10,0)                                NULL,
    USAGE_LIMIT_PER_USER    NUMBER(10,0)        DEFAULT 1               NULL,
    VALID_FROM              TIMESTAMP(6) WITH TIME ZONE             NOT NULL,
    VALID_UNTIL             TIMESTAMP(6) WITH TIME ZONE             NOT NULL,
    IS_ACTIVE               NUMBER(1)           DEFAULT 1           NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_COUPON                    PRIMARY KEY (ID),
    CONSTRAINT UQ_COUPON_CODE               UNIQUE      (CODE),
    CONSTRAINT CK_COUPON_DISCOUNT_TYPE      CHECK       (DISCOUNT_TYPE IN ('PERCENTAGE','FIXED_AMOUNT')),
    CONSTRAINT CK_COUPON_IS_ACTIVE          CHECK       (IS_ACTIVE IN (0,1)),
    CONSTRAINT CK_COUPON_VALID_RANGE        CHECK       (VALID_UNTIL > VALID_FROM)
);

CREATE TABLE PRICING.COUPON_USAGE (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    COUPON_ID       RAW(16)                                             NOT NULL,
    USER_REF_ID     RAW(16)                                             NOT NULL,
    ORDER_REF_ID    RAW(16)                                             NOT NULL,

    USED_AT         TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_COUPON_USAGE              PRIMARY KEY (ID),
    CONSTRAINT FK_COUPON_USAGE_COUPON       FOREIGN KEY (COUPON_ID) REFERENCES PRICING.COUPON (ID)
);

CREATE INDEX IDX_COUPON_USAGE_COUPON   ON PRICING.COUPON_USAGE (COUPON_ID);

CREATE INDEX IDX_COUPON_USAGE_USER_REF ON PRICING.COUPON_USAGE (USER_REF_ID);

CREATE INDEX IDX_COUPON_USAGE_ORDER_REF ON PRICING.COUPON_USAGE (ORDER_REF_ID);

