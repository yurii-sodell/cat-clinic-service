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

##### H2 + Hibernate + DataFactory
./gradlew bootRun --args='--spring.profiles.active=dev --spring.profiles.group.dev=hibernate --spring.sql.init.mode=never --db.autofill=true'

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
