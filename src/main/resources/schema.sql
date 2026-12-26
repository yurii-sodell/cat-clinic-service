DROP TABLE IF EXISTS prescriptions CASCADE;
DROP TABLE IF EXISTS medications CASCADE;
DROP TABLE IF EXISTS VACCINES CASCADE;
DROP TABLE IF EXISTS cat_owners CASCADE;
DROP TABLE IF EXISTS cats CASCADE;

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
    preferred_communication_language VARCHAR(10)
        CONSTRAINT nn_cat_owners_language NOT NULL
        CONSTRAINT ch_preffered_communication_language CHECK (
            preferred_communication_language IN ('NL', 'FR', 'DE', 'EN', 'OTHER'))
);


CREATE TABLE medications
(
    medication_id                            UUID
        CONSTRAINT pk_medications PRIMARY KEY,
    title                                 VARCHAR(100)
        CONSTRAINT nn_medications_title NOT NULL
        CONSTRAINT ch_medications_title CHECK (title <> ''),
    price                                 DECIMAL(10, 2)
        CONSTRAINT nn_medications_price NOT NULL
        CONSTRAINT ch_medications_price CHECK (price >= 0),
    weeks_after_birth_to_start_medication INT          DEFAULT 0
        CONSTRAINT nn_medications_weeks NOT NULL
        CONSTRAINT ch_medications_weeks CHECK (weeks_after_birth_to_start_medication >= 0),
    market_release_date                   DATE
        CONSTRAINT nn_medications_release_date NOT NULL,
    medication_type                       VARCHAR(30)
        CONSTRAINT nn_medications_type NOT NULL
        CONSTRAINT ch_medication_type CHECK (
            medication_type IN ('PILLS','OINTMENT','DROPS','SYRUP','POWDER','INJECTION')),
    is_prescription_needed                BOOLEAN      DEFAULT FALSE
        CONSTRAINT nn_medications_prescription NOT NULL,
    can_be_gifted_on_cats_birthday        BOOLEAN      DEFAULT FALSE
        CONSTRAINT nn_medications_giftable NOT NULL,
    photo                                 VARCHAR(500) DEFAULT ''
        CONSTRAINT nn_medications_photo NOT NULL
);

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
        CONSTRAINT fk_cats_cat_owners REFERENCES cat_owners (owner_id) ON DELETE CASCADE
);

CREATE TABLE vaccines
(
    medication_id UUID
        CONSTRAINT pk_vaccines PRIMARY KEY
        constraint fk_vaccines REFERENCES medications(medication_id) ON DELETE CASCADE,
    activation_window NUMERIC
        constraint nn_activation_window
        NOT NULL,
    description VARCHAR(500)
);

CREATE TABLE prescriptions
(
    cat_id        UUID
        CONSTRAINT nn_cat_medications_cat_id NOT NULL
        CONSTRAINT fk_cat_medications_cats REFERENCES cats (cat_id) ON DELETE CASCADE,
    quantity      INT DEFAULT 1
        CONSTRAINT nn_cat_medications_quantity NOT NULL
        CONSTRAINT ch_cat_medications_quantity CHECK (quantity > 0),
    medication_id UUID
        CONSTRAINT nn_cat_medications_medication_id NOT NULL
        CONSTRAINT fk_cat_medications_medications REFERENCES medications (medication_id) ON DELETE CASCADE,
    CONSTRAINT pk_cat_medications_pr PRIMARY KEY (cat_id, medication_id)
);