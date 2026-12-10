CREATE TABLE individual (
                            id           UUID          NOT NULL,
                            given_name   VARCHAR(100)  NOT NULL,
                            family_name  VARCHAR(100)  NOT NULL,
                            birth_date   DATE,
                            status       VARCHAR(20)   NOT NULL DEFAULT 'initialized',
                            created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
                            updated_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
                            version      BIGINT        NOT NULL DEFAULT 0,

                            CONSTRAINT pk_individual PRIMARY KEY (id),


                            CONSTRAINT ck_individual_status
                                CHECK (status IN ('initialized', 'validated', 'deceased')),


                            CONSTRAINT ck_individual_given_name_not_blank
                                CHECK (length(trim(given_name)) > 0),


                            CONSTRAINT ck_individual_family_name_not_blank
                                CHECK (length(trim(family_name)) > 0)
);

CREATE INDEX idx_individual_created_at_id ON individual (created_at, id);