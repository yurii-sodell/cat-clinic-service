# CatClinic

Author: Sodel Yurii

Start url: http://localhost:8081

## Domain

A small clinic app for cats, their owners and medications.

- **Cat owner** - name, phone, living space, number of kids, registration date, whether they smoke at home, preferred language and a photo of their ID card.
- **Cat** - name, date of birth, gender, weight, number of visits, hospitalization status and a photo. Every cat belongs to one owner.
- **Medication** - title, price, type (pills, ointment, drops, syrup, powder, injection), release date, from which age (weeks) it can be given, whether it needs a prescription and whether it can be a birthday gift.
- **Vaccine** - a special kind of medication with an activation window and a description.

Relations:

```
cat_owner 1 - * cat
cat       * - * medication   (prescriptions, with quantity)
vaccine   is a medication    (own table, same id)
```

Deleting an owner also deletes their cats, deleting a cat or a medication also deletes its prescriptions.

## Prod (PostgreSQL)

Use `cat_clinic` as a name of database, set your password and user in `src/main/resources/.env`:

```
DB_PASSWORD=yourpassword
DB_USER=username
```
## All scenarios
##### Default run (same as dev: H2 + schema.sql + data.sql)
./gradlew bootRun

##### H2 + schema.sql + data.sql
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=h2'

##### H2 + Hibernate + DataFactory
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=hibernate --spring.sql.init.mode=never --db.autofill=true'

##### H2 + EntityManager + DataFactory
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=em --db.autofill=true'

##### H2 + schema.sql + data.sql + EntityManager, Hibernate only validates the schema
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=em --spring.jpa.hibernate.ddl-auto=validate --spring.sql.init.mode=always --spring.sql.init.schema-locations=classpath:schema.sql'

##### In-memory lists + DataFactory
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=list --db.autofill=true'

##### Postgres, normal run
./gradlew bootRun --args='--spring.profiles.active=prod'

##### Postgres, recreate tables (wipes data)
./gradlew bootRun --args='--spring.profiles.active=prod --spring.jpa.hibernate.ddl-auto=create'

##### Postgres, fill existing empty tables
./gradlew bootRun --args='--spring.profiles.active=prod --db.autofill=true'

##### Postgres, recreate tables and fill them (wipes data)
./gradlew bootRun --args='--spring.profiles.active=prod --spring.jpa.hibernate.ddl-auto=create --db.autofill=true'

## Console application
The console menu is disabled by default. Add `--control.cons=true` to any scenario above, for example:

./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=h2 --control.cons=true'
