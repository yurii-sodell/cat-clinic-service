
INSERT INTO cat_owners (owner_id, name, family_name, living_space_square_meters, amount_of_kids,
                        owner_persons_phone, photo_of_owners_id_card, registration_date,
                        smokes_at_home, preferred_communication_language)
VALUES ('a0000000-0000-0000-0000-000000000001', 'Emma',   'Johnson',  85.5,  2, '+32 470 123 456', 'id_johnson.jpg',  DATE '2019-05-12', FALSE, 'EN'),
       ('a0000000-0000-0000-0000-000000000002', 'Lucas',  'Peeters',  62.0,  0, '+32 486 234 567', 'id_peeters.jpg',  DATE '2020-08-03', TRUE,  'DE'),
       ('a0000000-0000-0000-0000-000000000003', 'Sofia',  'Martinez', 74.3,  1, '+32 493 345 678', 'id_martinez.jpg', DATE '2021-02-27', FALSE, 'NL'),
       ('a0000000-0000-0000-0000-000000000004', 'Noah',   'De Smet',  110.8, 3, '+32 478 456 789', 'id_desmet.jpg',   DATE '2018-11-09', FALSE, 'FR');

INSERT INTO medications (medication_id, title, price, weeks_after_birth_to_start_medication,
                         market_release_date, medication_type, is_prescription_needed,
                         can_be_gifted_on_cats_birthday, photo)
VALUES ('d0000000-0000-0000-0000-000000000001', 'Amoxicillin',       2.50,  4, DATE '2015-06-01', 'PILLS',     TRUE,  FALSE, 'amoxicillin.jpg'),
       ('d0000000-0000-0000-0000-000000000002', 'Frontline Plus',    24.99, 8, DATE '2010-03-15', 'OINTMENT',  FALSE, FALSE, 'frontline.jpg'),
       ('d0000000-0000-0000-0000-000000000003', 'Metacam',           18.75, 6, DATE '2018-09-10', 'SYRUP',     TRUE,  FALSE, 'metacam.jpg'),
       ('d0000000-0000-0000-0000-000000000004', 'Revolution',        32.00, 6, DATE '2012-01-20', 'INJECTION', TRUE,  FALSE, 'revolution.jpg'),
       ('d0000000-0000-0000-0000-000000000005', 'Vitamin Cat Treats', 9.99, 0, DATE '2019-04-05', 'POWDER',    FALSE, TRUE,  'vitamintreats.jpg'),
       ('d0000000-0000-0000-0000-000000000006', 'Panacur',           15.30, 5, DATE '2016-08-12', 'PILLS',     TRUE,  FALSE, 'panacur.jpg'),
       ('d0000000-0000-0000-0000-000000000007', 'Convenia',          45.00, 3, DATE '2013-11-02', 'INJECTION', TRUE,  FALSE, 'convenia.jpg'),
       ('d0000000-0000-0000-0000-000000000008', 'Hill''s z/d Diet',  21.40, 0, DATE '2020-02-17', 'POWDER',    FALSE, TRUE,  'hillszd.jpg'),
       ('d0000000-0000-0000-0000-000000000009', 'AV-Purevax RCP',    38.50, 8, DATE '2009-05-18', 'INJECTION', TRUE,  FALSE, 'purevaxrcp.jpg'),
       ('d0000000-0000-0000-0000-000000000010', 'AV-Nobivac Rabies', 29.90, 12, DATE '2004-09-07', 'INJECTION', TRUE, FALSE, 'nobivacrabies.jpg');

INSERT INTO vaccines (medication_id, activation_window, description)
VALUES ('d0000000-0000-0000-0000-000000000009', 21, 'Against cat flu and panleukopenia'),
       ('d0000000-0000-0000-0000-000000000010', 14, 'Against rabies');

INSERT INTO cats (cat_id, name, date_of_birth, gender, weight_in_kilos, visits,
                  is_hospitalized, photo, belonging_owner_id)
VALUES
    -- owner 1
    ('c0000000-0000-0000-0000-000000000001', 'Whiskers',          DATE '2020-03-14', 'FEMALE', 8.5, 3,  FALSE, 'whiskers.jpg',          'a0000000-0000-0000-0000-000000000001'),
    ('c0000000-0000-0000-0000-000000000002', 'Simba',             DATE '2019-07-22', 'MALE',   6.2, 7,  TRUE,  'simba.jpg',             'a0000000-0000-0000-0000-000000000001'),
    ('c0000000-0000-0000-0000-000000000003', 'Tom',               DATE '2021-01-05', 'FEMALE', 9.1, 1,  FALSE, 'Tom.jpg',               'a0000000-0000-0000-0000-000000000001'),
    -- owner 2
    ('c0000000-0000-0000-0000-000000000004', 'AsteroidDestroyer', DATE '2018-11-30', 'MALE',   5.7, 12, FALSE, 'AsteroidDestroyer.jpg', 'a0000000-0000-0000-0000-000000000002'),
    ('c0000000-0000-0000-0000-000000000005', 'MrPaw',             DATE '2022-05-18', 'MALE',   7.8, 2,  TRUE,  'bella.jpg',             'a0000000-0000-0000-0000-000000000002'),
    -- owner 3
    ('c0000000-0000-0000-0000-000000000006', 'Luna',              DATE '2025-09-02', 'FEMALE', 4.9, 4,  FALSE, 'luna.jpg',              'a0000000-0000-0000-0000-000000000003'),
    ('c0000000-0000-0000-0000-000000000007', 'Oliver',            DATE '2017-02-11', 'MALE',   7.3, 9,  TRUE,  'oliver.jpg',            'a0000000-0000-0000-0000-000000000003'),
    ('c0000000-0000-0000-0000-000000000011', 'Shadow',            DATE '2019-04-08', 'FEMALE', 8.9, 11, TRUE,  'shadow.jpg',            'a0000000-0000-0000-0000-000000000003'),
    -- owner 4
    ('c0000000-0000-0000-0000-000000000008', 'Milo',              DATE '2023-06-27', 'MALE',   3.4, 0,  FALSE, 'milo.jpg',              'a0000000-0000-0000-0000-000000000004'),
    ('c0000000-0000-0000-0000-000000000009', 'Nala',              DATE '2020-12-19', 'FEMALE', 6.8, 5,  FALSE, 'nala.jpg',              'a0000000-0000-0000-0000-000000000004'),
    ('c0000000-0000-0000-0000-000000000010', 'Shadow',            DATE '2016-04-08', 'MALE',   8.9, 11, TRUE,  'shadow.jpg',            'a0000000-0000-0000-0000-000000000004');

INSERT INTO prescriptions (cat_id, medication_id, quantity)
VALUES ('c0000000-0000-0000-0000-000000000001', 'd0000000-0000-0000-0000-000000000005', 1), -- Whiskers  -> Vitamin Cat Treats
       ('c0000000-0000-0000-0000-000000000002', 'd0000000-0000-0000-0000-000000000005', 1), -- Simba     -> Vitamin Cat Treats
       ('c0000000-0000-0000-0000-000000000003', 'd0000000-0000-0000-0000-000000000003', 1), -- Tom       -> Metacam
       ('c0000000-0000-0000-0000-000000000004', 'd0000000-0000-0000-0000-000000000006', 5), -- Asteroid  -> Panacur x5
       ('c0000000-0000-0000-0000-000000000005', 'd0000000-0000-0000-0000-000000000002', 1), -- MrPaw     -> Frontline Plus
       ('c0000000-0000-0000-0000-000000000006', 'd0000000-0000-0000-0000-000000000001', 1), -- Luna      -> Amoxicillin
       ('c0000000-0000-0000-0000-000000000007', 'd0000000-0000-0000-0000-000000000007', 1), -- Oliver    -> Convenia
       ('c0000000-0000-0000-0000-000000000007', 'd0000000-0000-0000-0000-000000000004', 1), -- Oliver    -> Revolution
       ('c0000000-0000-0000-0000-000000000008', 'd0000000-0000-0000-0000-000000000008', 1), -- Milo      -> Hill's z/d
       ('c0000000-0000-0000-0000-000000000009', 'd0000000-0000-0000-0000-000000000005', 1), -- Nala      -> Vitamin Cat Treats
       ('c0000000-0000-0000-0000-000000000010', 'd0000000-0000-0000-0000-000000000003', 1), -- Shadow(4) -> Metacam
       ('c0000000-0000-0000-0000-000000000010', 'd0000000-0000-0000-0000-000000000006', 1); -- Shadow(4) -> Panacur