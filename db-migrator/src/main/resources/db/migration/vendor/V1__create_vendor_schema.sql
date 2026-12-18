CREATE TABLE VENDOR.VENDOR_VENDOR (
    ID                          RAW(16)             DEFAULT SYS_GUID()          NOT NULL,
    OWNER_USER_REF_ID           RAW(16)                                             NULL,
    BUSINESS_NAME               VARCHAR2(300 CHAR)                              NOT NULL,
    NATIONAL_ID                 VARCHAR2(50  CHAR)                              NOT NULL,
    STATUS                      VARCHAR2(20  CHAR)  DEFAULT 'PENDING_REVIEW'    NOT NULL,
    DEFAULT_COMMISSION_RATE     NUMBER(5,2)         DEFAULT 20.00               NOT NULL,
    VERSION                     NUMBER(10,0)        DEFAULT 0                   NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_VENDOR_VENDOR             PRIMARY KEY (ID),
    CONSTRAINT UQ_VENDOR_NATIONAL_ID        UNIQUE      (NATIONAL_ID),
    CONSTRAINT CK_VENDOR_VENDOR_STATUS      CHECK       (STATUS IN (
        'PENDING_REVIEW','APPROVED','ACTIVE','SUSPENDED','REJECTED'
    ))
);

CREATE INDEX IDX_VENDOR_VENDOR_OWNER_REF ON VENDOR.VENDOR_VENDOR (OWNER_USER_REF_ID);

CREATE TABLE VENDOR.VENDOR_COMMISSION_RATE_OVERRIDE (
    ID                  RAW(16)         DEFAULT SYS_GUID()  NOT NULL,
    VENDOR_ID           RAW(16)                             NOT NULL,
    CATEGORY_REF_ID     RAW(16)                             NOT NULL,
    RATE                NUMBER(5,2)                         NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_VENDOR_COMMISSION_RATE_OVERRIDE               PRIMARY KEY (ID),
    CONSTRAINT FK_VENDOR_COMM_OVERRIDE_VENDOR_VENDOR            FOREIGN KEY (VENDOR_ID) REFERENCES VENDOR.VENDOR_VENDOR (ID)
);

CREATE INDEX IDX_VENDOR_COMM_OVERRIDE_VENDOR   ON VENDOR.VENDOR_COMMISSION_RATE_OVERRIDE (VENDOR_ID);
CREATE INDEX IDX_VENDOR_COMM_OVERRIDE_CAT_REF  ON VENDOR.VENDOR_COMMISSION_RATE_OVERRIDE (CATEGORY_REF_ID);

CREATE TABLE VENDOR.VENDOR_LEDGER_ENTRY (
    ID                  RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    VENDOR_ID           RAW(16)                                             NOT NULL,
    SUB_ORDER_REF_ID    RAW(16)                                                 NULL,
    ENTRY_TYPE          VARCHAR2(30  CHAR)                                  NOT NULL,
    AMOUNT              NUMBER(19,0)                                        NOT NULL,
    CURRENCY            VARCHAR2(3   CHAR)              DEFAULT 'IRR'       NOT NULL,
    BALANCE_AFTER       NUMBER(19,0)                                        NOT NULL,
    CREATED_AT          TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_VENDOR_LEDGER_ENTRY               PRIMARY KEY (ID),
    CONSTRAINT FK_VENDOR_LEDGER_ENTRY_VENDOR_VENDOR  FOREIGN KEY (VENDOR_ID) REFERENCES VENDOR.VENDOR_VENDOR (ID),
    CONSTRAINT CK_VENDOR_LEDGER_ENTRY_ENTRY_TYPE     CHECK       (ENTRY_TYPE IN ('COMMISSION_DEDUCTED','PAYOUT_SETTLED'))
);

CREATE INDEX IDX_VENDOR_LEDGER_VENDOR_CREATED   ON VENDOR.VENDOR_LEDGER_ENTRY (VENDOR_ID, CREATED_AT DESC);

CREATE INDEX IDX_VENDOR_LEDGER_SUB_ORDER_REF    ON VENDOR.VENDOR_LEDGER_ENTRY (SUB_ORDER_REF_ID);

CREATE TABLE VENDOR.VENDOR_PAYOUT (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    VENDOR_ID       RAW(16)                                             NOT NULL,
    AMOUNT          NUMBER(19,0)                                        NOT NULL,
    CURRENCY        VARCHAR2(3   CHAR)              DEFAULT 'IRR'       NOT NULL,
    STATUS          VARCHAR2(20  CHAR)              DEFAULT 'PENDING'   NOT NULL,
    SCHEDULED_AT    TIMESTAMP(6) WITH TIME ZONE                         NOT NULL,
    COMPLETED_AT    TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_VENDOR_PAYOUT             PRIMARY KEY (ID),
    CONSTRAINT FK_VENDOR_PAYOUT_VENDOR_VENDOR FOREIGN KEY (VENDOR_ID) REFERENCES VENDOR.VENDOR_VENDOR (ID),
    CONSTRAINT CK_VENDOR_PAYOUT_STATUS      CHECK       (STATUS IN ('PENDING','COMPLETED','FAILED','HELD'))
);

CREATE INDEX IDX_VENDOR_PAYOUT_VENDOR ON VENDOR.VENDOR_PAYOUT (VENDOR_ID);

