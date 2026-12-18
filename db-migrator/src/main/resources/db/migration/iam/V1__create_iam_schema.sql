CREATE TABLE IAM.IAM_USER (
    ID                  RAW(16)                             DEFAULT SYS_GUID()  NOT NULL,
    PHONE_NUMBER        VARCHAR2(20  CHAR)                                      NOT NULL,
    EMAIL               VARCHAR2(255 CHAR)                                          NULL,
    PASSWORD_HASH       VARCHAR2(255 CHAR)                                          NULL,
    USER_TYPE           VARCHAR2(20  CHAR)                                      NOT NULL,
    STATUS              VARCHAR2(20  CHAR)                  DEFAULT 'ACTIVE'    NOT NULL,
    VERSION             NUMBER(10,0)                        DEFAULT 0           NOT NULL,

    CREATED_AT          TIMESTAMP(6) WITH TIME ZONE         DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY          RAW(16)                                                     NULL,
    UPDATED_AT          TIMESTAMP(6) WITH TIME ZONE                                 NULL,
    UPDATED_BY          RAW(16)                                                     NULL,
    DELETED_AT          TIMESTAMP(6) WITH TIME ZONE                                 NULL,

    CONSTRAINT PK_IAM_USER                PRIMARY KEY (ID),
    CONSTRAINT UQ_IAM_USER_PHONE          UNIQUE      (PHONE_NUMBER),
    CONSTRAINT UQ_IAM_USER_EMAIL          UNIQUE      (EMAIL),
    CONSTRAINT CK_IAM_USER_USER_TYPE      CHECK       (USER_TYPE IN ('B2C','B2B')),
    CONSTRAINT CK_IAM_USER_STATUS         CHECK       (STATUS    IN ('ACTIVE','SUSPENDED','DELETED'))
);

CREATE INDEX IDX_IAM_USER_STATUS ON IAM.IAM_USER (STATUS);

CREATE TABLE IAM.IAM_ROLE (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    CODE            VARCHAR2(50  CHAR)                                  NOT NULL,
    NAME            VARCHAR2(100 CHAR)                                  NOT NULL,
    DESCRIPTION     VARCHAR2(500 CHAR)                                      NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,

    CONSTRAINT PK_IAM_ROLE          PRIMARY KEY (ID),
    CONSTRAINT UQ_IAM_ROLE_CODE     UNIQUE      (CODE)
);

CREATE TABLE IAM.IAM_PERMISSION (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    CODE            VARCHAR2(100 CHAR)                                  NOT NULL,
    DESCRIPTION     VARCHAR2(500 CHAR)                                      NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,

    CONSTRAINT PK_IAM_PERMISSION        PRIMARY KEY (ID),
    CONSTRAINT UQ_IAM_PERMISSION_CODE   UNIQUE      (CODE)
);

CREATE TABLE IAM.IAM_ADDRESS (
    ID                  RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    USER_ID             RAW(16)                                             NOT NULL,
    RECIPIENT_NAME      VARCHAR2(150 CHAR)                                  NOT NULL,
    RECIPIENT_PHONE     VARCHAR2(20  CHAR)                                  NOT NULL,
    PROVINCE            VARCHAR2(100 CHAR)                                  NOT NULL,
    CITY                VARCHAR2(100 CHAR)                                  NOT NULL,
    POSTAL_CODE         VARCHAR2(10  CHAR)                                  NOT NULL,
    FULL_ADDRESS        VARCHAR2(500 CHAR)                                  NOT NULL,
    IS_DEFAULT          NUMBER(1)                       DEFAULT 0           NOT NULL,

    CREATED_AT          TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY          RAW(16)                                                 NULL,
    UPDATED_AT          TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY          RAW(16)                                                 NULL,

    CONSTRAINT PK_IAM_ADDRESS              PRIMARY KEY (ID),
    CONSTRAINT FK_IAM_ADDRESS_IAM_USER     FOREIGN KEY (USER_ID) REFERENCES IAM.IAM_USER (ID),
    CONSTRAINT CK_IAM_ADDRESS_IS_DEFAULT   CHECK       (IS_DEFAULT IN (0,1))
);

CREATE INDEX IDX_IAM_ADDRESS_USER ON IAM.IAM_ADDRESS (USER_ID);

CREATE TABLE IAM.IAM_USER_ROLE (
    USER_ID         RAW(16)                             NOT NULL,
    ROLE_ID         RAW(16)                             NOT NULL,
    ASSIGNED_AT     TIMESTAMP(6) WITH TIME ZONE         DEFAULT SYSTIMESTAMP NOT NULL,
    ASSIGNED_BY     RAW(16)                                                     NULL,

    CONSTRAINT PK_IAM_USER_ROLE             PRIMARY KEY (USER_ID, ROLE_ID),
    CONSTRAINT FK_IAM_USER_ROLE_IAM_USER    FOREIGN KEY (USER_ID) REFERENCES IAM.IAM_USER (ID),
    CONSTRAINT FK_IAM_USER_ROLE_IAM_ROLE    FOREIGN KEY (ROLE_ID) REFERENCES IAM.IAM_ROLE (ID)
);

CREATE TABLE IAM.IAM_ROLE_PERMISSION (
    ROLE_ID             RAW(16)     NOT NULL,
    PERMISSION_ID       RAW(16)     NOT NULL,

    CONSTRAINT PK_IAM_ROLE_PERMISSION                   PRIMARY KEY (ROLE_ID, PERMISSION_ID),
    CONSTRAINT FK_IAM_ROLE_PERMISSION_IAM_ROLE          FOREIGN KEY (ROLE_ID)       REFERENCES IAM.IAM_ROLE       (ID),
    CONSTRAINT FK_IAM_ROLE_PERMISSION_IAM_PERMISSION    FOREIGN KEY (PERMISSION_ID) REFERENCES IAM.IAM_PERMISSION (ID)
);

CREATE TABLE IAM.IAM_REFRESH_TOKEN (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,
    USER_ID         RAW(16)                                             NOT NULL,
    TOKEN_HASH      VARCHAR2(255 CHAR)                                  NOT NULL,
    EXPIRES_AT      TIMESTAMP(6) WITH TIME ZONE                         NOT NULL,
    REVOKED         NUMBER(1)                       DEFAULT 0           NOT NULL,
    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_IAM_REFRESH_TOKEN             PRIMARY KEY (ID),
    CONSTRAINT UQ_IAM_REFRESH_TOKEN_HASH        UNIQUE      (TOKEN_HASH),
    CONSTRAINT FK_IAM_REFRESH_TOKEN_IAM_USER    FOREIGN KEY (USER_ID) REFERENCES IAM.IAM_USER (ID),
    CONSTRAINT CK_IAM_REFRESH_TOKEN_REVOKED     CHECK       (REVOKED IN (0,1))
);

CREATE INDEX IDX_IAM_REFRESH_TOKEN_USER    ON IAM.IAM_REFRESH_TOKEN (USER_ID);
CREATE INDEX IDX_IAM_REFRESH_TOKEN_EXPIRES ON IAM.IAM_REFRESH_TOKEN (EXPIRES_AT);

