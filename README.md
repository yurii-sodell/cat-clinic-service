# CatClinic

## Prod (PostgreSQL)

Use `cat_clinic` as a name of database, set your password and user in `src/main/resources/.env`:

```
DB_PASSWORD=yourpassword
DB_USER=username
```
## All scenarios
##### H2 + schema.sql + data.sql
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=h2'

##### H2 + Hibernate + data.sql
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=hibernate'

##### In-memory lists + DataFactory
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=list'

##### Postgres, normal run
./gradlew bootRun --args='--spring.profiles.active=prod'

##### Postgres, recreate tables (wipes data)
./gradlew bootRun --args='--spring.profiles.active=prod --spring.jpa.hibernate.ddl-auto=create'

##### Postgres, recreate tables and fill them (wipes data)
./gradlew bootRun --args='--spring.profiles.active=prod --spring.jpa.hibernate.ddl-auto=create --db.autofill=true'

##### Postgres, fill existing empty tables
./gradlew bootRun --args='--spring.profiles.active=prod --db.autofill=true'
