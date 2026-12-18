CREATE TABLE REVIEW.REVIEW (
    ID                      RAW(16)             DEFAULT SYS_GUID()  NOT NULL,
    USER_REF_ID             RAW(16)                                 NOT NULL,
    PRODUCT_REF_ID          RAW(16)                                 NOT NULL,

    ORDER_ITEM_REF_ID       RAW(16)                                 NOT NULL,
    RATING                  NUMBER(1,0)                             NOT NULL,
    REVIEW_COMMEN                 VARCHAR2(2000 CHAR)                         NULL,
    MODERATION_STATUS       VARCHAR2(20  CHAR)  DEFAULT 'PENDING'   NOT NULL,
    MODERATED_BY_REF_ID     RAW(16)                                     NULL,
    MODERATED_AT            TIMESTAMP(6) WITH TIME ZONE                 NULL,

    CREATED_AT      TIMESTAMP(6) WITH TIME ZONE     DEFAULT SYSTIMESTAMP NOT NULL,
    CREATED_BY      RAW(16)                                                 NULL,
    UPDATED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,
    UPDATED_BY      RAW(16)                                                 NULL,
    DELETED_AT      TIMESTAMP(6) WITH TIME ZONE                             NULL,

    CONSTRAINT PK_REVIEW                        PRIMARY KEY (ID),
    CONSTRAINT UQ_REVIEW_ORDER_ITEM_REF         UNIQUE      (ORDER_ITEM_REF_ID),
    CONSTRAINT CK_REVIEW_RATING_RANGE           CHECK       (RATING BETWEEN 1 AND 5),
    CONSTRAINT CK_REVIEW_MODERATION_STATUS      CHECK       (MODERATION_STATUS IN (
        'PENDING','APPROVED','REJECTED'
    ))
);

CREATE INDEX IDX_REVIEW_PRODUCT_REF ON REVIEW.REVIEW (PRODUCT_REF_ID, MODERATION_STATUS);

CREATE INDEX IDX_REVIEW_USER_REF    ON REVIEW.REVIEW (USER_REF_ID);

