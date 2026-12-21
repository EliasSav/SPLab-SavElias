# Car Maintenance Log

Proiectul individual (descrierea completa e in `descriere.txt`).

Baza de date ruleaza pe alta masina: **PostgreSQL in cloud (Neon)**.
Testele folosesc o baza H2 separata, in memorie, deci nu au nevoie de cloud.

## Cum se ruleaza

1. Copiez `db.properties.example` in `db.properties` (in acelasi folder, `Proj`) si completez
   datele de conectare de pe Neon (host, utilizator, parola).
   `db.properties` e in `.gitignore`, deci parola nu ajunge pe GitHub.
2. Pornesc aplicatia:
   - IntelliJ: File -> Open -> folderul `Proj`, apoi Run pe `CarlogApplication`
   - sau din terminal, in folderul `Proj`: `gradlew.bat bootRun` (Windows) / `./gradlew bootRun`
3. Pagina e la http://localhost:8080. La prima pornire, in baza goala, se creeaza masina demo (Dacia Logan).

In loc de `db.properties` se pot folosi variabilele de mediu `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

Daca apare eroarea `'url' must start with "jdbc"`, inseamna ca lipseste `db.properties`
(sau variabilele de mediu).

Pentru vechea baza locala H2 (fara internet): pornesc cu `--spring.profiles.active=local`.

## Teste

In folderul `Proj`: `gradlew.bat test` (Windows) / `./gradlew test`.
Raportul: `build/reports/tests/test/index.html`.

- teste de non-regresie (`regression/`): pornesc aplicatia si apeleaza API-ul REST (add, view, summary, delete, erori)
- teste pentru structura arborelui si pentru summary
