CREATE TABLE WALLET.WALLET_ACCOUNT (
    ID                  RAW(16)             DEFAULT SYS_GUID()  NOT NULL,

    USER_REF_ID         RAW(16)                                 NOT NULL,
    BALANCE_AMOUNT      NUMBER(19,0)        DEFAULT 0           NOT NULL,
    BALANCE_CURRENCY    VARCHAR2(3   CHAR)  DEFAULT 'IRR'       NOT NULL,
    VERSION             NUMBER(10,0)        DEFAULT 0           NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_WALLET_ACCOUNT                PRIMARY KEY (ID),
    CONSTRAINT UQ_WALLET_ACCOUNT_USER_REF       UNIQUE      (USER_REF_ID),
    CONSTRAINT CK_WALLET_BALANCE_NONNEG         CHECK       (BALANCE_AMOUNT >= 0)
);

CREATE TABLE WALLET.WALLET_LEDGER_ENTRY (
    ID                  RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    WALLET_ACCOUNT_ID   RAW(16)                                             NOT NULL,
    ENTRY_TYPE          VARCHAR2(10  CHAR)                                  NOT NULL,
    AMOUNT              NUMBER(19,0)                                        NOT NULL,
    CURRENCY            VARCHAR2(3   CHAR)              DEFAULT 'IRR'       NOT NULL,
    BALANCE_AFTER       NUMBER(19,0)                                        NOT NULL,
    REFERENCE_TYPE      VARCHAR2(30  CHAR)                                  NOT NULL,
    REFERENCE_ID        RAW(16)                                                 NULL,
    CREATED_AT          TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_WALLET_LEDGER_ENTRY                   PRIMARY KEY (ID),
    CONSTRAINT FK_WALLET_LEDGER_ENTRY_WALLET_ACCOUNT    FOREIGN KEY (WALLET_ACCOUNT_ID)
                                                            REFERENCES WALLET.WALLET_ACCOUNT (ID),
    CONSTRAINT CK_WALLET_LEDGER_ENTRY_TYPE              CHECK       (ENTRY_TYPE IN ('CREDIT','DEBIT')),
    CONSTRAINT CK_WALLET_LEDGER_AMOUNT_POS              CHECK       (AMOUNT > 0),
    CONSTRAINT CK_WALLET_LEDGER_REFERENCE_TYPE          CHECK       (REFERENCE_TYPE IN (
        'REFUND','TOPUP','PURCHASE_PAYMENT'
    ))
);

CREATE INDEX IDX_WALLET_LEDGER_ACCOUNT_CREATED  ON WALLET.WALLET_LEDGER_ENTRY (WALLET_ACCOUNT_ID, CREATED_AT DESC);

CREATE INDEX IDX_WALLET_LEDGER_REF              ON WALLET.WALLET_LEDGER_ENTRY (REFERENCE_TYPE, REFERENCE_ID);

