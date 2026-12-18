CREATE TABLE NOTIFICATION.NOTIFICATION_TEMPLATE (
    ID              RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    CODE            VARCHAR2(100 CHAR)                      NOT NULL,
    CHANNEL         VARCHAR2(20  CHAR)                      NOT NULL,
    SUBJECT         VARCHAR2(300 CHAR)                          NULL,
    BODY_TEMPLATE   CLOB                                    NOT NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_NOTIFICATION_TEMPLATE         PRIMARY KEY (ID),
    CONSTRAINT UQ_NOTIF_TEMPLATE_CODE           UNIQUE      (CODE),
    CONSTRAINT CK_NOTIF_TEMPLATE_CHANNEL        CHECK       (CHANNEL IN ('EMAIL','SMS','PUSH'))
);

CREATE TABLE NOTIFICATION.NOTIFICATION_LOG (
    ID              RAW(16)                         DEFAULT SYS_GUID()  NOT NULL,

    USER_REF_ID     RAW(16)                                             NOT NULL,
    CHANNEL         VARCHAR2(20  CHAR)                                  NOT NULL,
    TEMPLATE_CODE   VARCHAR2(100 CHAR)                                  NOT NULL,
    STATUS          VARCHAR2(20  CHAR)                                  NOT NULL,
    SENT_AT         TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT PK_NOTIFICATION_LOG              PRIMARY KEY (ID),
    CONSTRAINT CK_NOTIF_LOG_CHANNEL             CHECK       (CHANNEL IN ('EMAIL','SMS','PUSH')),
    CONSTRAINT CK_NOTIF_LOG_STATUS              CHECK       (STATUS  IN ('SENT','FAILED','PENDING'))
);

CREATE INDEX IDX_NOTIF_LOG_USER_SENT ON NOTIFICATION.NOTIFICATION_LOG (USER_REF_ID, SENT_AT DESC);

