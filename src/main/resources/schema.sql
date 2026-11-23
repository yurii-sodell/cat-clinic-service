DROP TABLE IF EXISTS cats;
DROP TABLE IF EXISTS cat_owners;


CREATE TABLE cats
(
    cat_id             UUID
        CONSTRAINT pk_cats PRIMARY KEY,
    name               VARCHAR(100)
        CONSTRAINT nn_name NOT NULL,
    date_of_birth      DATE
        CONSTRAINT nn_date_of_birth NOT NULL,
    gender             VARCHAR(10)
        CONSTRAINT nn_gender NOT NULL
        CONSTRAINT ch_gender CHECK (gender IN ('MALE', 'FEMALE')),
    weight_in_kilos    DOUBLE PRECISION DEFAULT 0
        CONSTRAINT nn_weight_in_kilos NOT NULL
        CONSTRAINT ch_weight_in_kilos CHECK (weight_in_kilos >= 0),
    visits             INT              DEFAULT 0
        CONSTRAINT nn_visits NOT NULL
        CONSTRAINT ch_visits CHECK (visits >= 0),
    is_hospitalized    BOOLEAN          DEFAULT FALSE
        CONSTRAINT nn_is_hospitalized NOT NULL,
    photo              VARCHAR(500),
    belonging_owner_id UUID
        CONSTRAINT nn_belonging_owner_id NOT NULL
);

CREATE TABLE cat_owners
(
    owner_id                         UUID
        CONSTRAINT pk_cat_owners PRIMARY KEY,
    name                             VARCHAR(100)
        CONSTRAINT nn_cat_owners_name NOT NULL
        CONSTRAINT ch_cat_owners_name CHECK (name <> ''),
    family_name                      VARCHAR(100)
        CONSTRAINT nn_cat_owners_family_name NOT NULL
        CONSTRAINT ch_cat_owners_family_name CHECK (family_name <> ''),
    living_space_square_meters       DOUBLE PRECISION DEFAULT 0
        CONSTRAINT nn_cat_owners_living_space NOT NULL
        CONSTRAINT ch_cat_owners_living_space CHECK (living_space_square_meters >= 0),
    amount_of_kids                   INT              DEFAULT 0
        CONSTRAINT nn_cat_owners_amount_of_kids NOT NULL
        CONSTRAINT ch_cat_owners_amount_of_kids CHECK (amount_of_kids >= 0),
    owner_persons_phone              VARCHAR(30)
        CONSTRAINT nn_cat_owners_phone NOT NULL,
    photo_of_owners_id_card          VARCHAR(500)     DEFAULT ''
        CONSTRAINT nn_cat_owners_id_card_photo NOT NULL,
    registration_date                DATE
        CONSTRAINT nn_cat_owners_registration_date NOT NULL,
    smokes_at_home                   BOOLEAN          DEFAULT FALSE
        CONSTRAINT nn_cat_owners_smokes_at_home NOT NULL,
    preferred_communication_language VARCHAR(30)
        CONSTRAINT nn_cat_owners_language NOT NULL
);