
# boleto-bdd-framework-v3.1

Dynamic rule-driven BDD framework for Boletos (Java + Cucumber + RestAssured)

## Overview
This project demonstrates generating valid and invalid test cases automatically from a single JSON rules file (`src/test/resources/data/boletoRules.json`).

The generator will create:
- one valid body
- for each field, multiple invalid variations: Vazio, Curto, Longo, FormatoInvalido (if pattern exists), Ausente

## Files of interest
- `src/test/resources/data/boletoRules.json` - rules file (single source of truth)
- `src/test/resources/schemas/boleto_schema.json` - JSON schema for server-side validation
- `src/test/resources/config.properties` - baseUrl and path (change to point to your API)
- `src/test/java/com/example/boleto/rules/BoletoFieldRules.java`
- `src/test/java/com/example/boleto/utils/BoletoDataGenerator.java`
- `src/test/java/com/example/boleto/services/ApiService.java`
- `src/test/java/com/example/boleto/steps/BoletoSteps.java`
- `src/test/resources/features/boleto_dynamic.feature` - Cucumber scenarios

## How it works (high level)
1. BoletoFieldRules reads the rules JSON and builds a map of FieldRule objects.
2. BoletoDataGenerator creates a valid JSON body and a set of invalid variations per field (grouped).
3. BoletoSteps invokes the generator: sends the valid body and then iterates groups, sending each invalid variation and logging the result.
4. ApiService sends requests to the configured endpoint. Defaults to Postman Echo (`https://postman-echo.com/post`).

## How to run (terminal / Maven)
Requirements:
- Java 11+ (or 17 recommended)
- Maven 3.6+

From project root:

```bash
# compile and run tests
mvn clean test

# serve Allure report (if configured)
mvn allure:serve
```

## Run scripts
Use the bundled scripts to run tests + Allure report automatically:

- Linux/Mac: `./run-tests.sh`
- Windows: `run-tests.bat`

They run `mvn clean test` and then `mvn allure:serve` if tests pass.

## Run in IntelliJ IDEA
1. Open project as Maven project.
2. Ensure Maven imported dependencies if you add them in `pom.xml`.
3. Right click on `TestRunner` (under `src/test/java`) and run as JUnit test.
4. View console for outputs.

## Run in Eclipse
1. Import as Existing Maven Project.
2. Right click `TestRunner` and Run As -> JUnit Test.

## How to point to your API
Edit `src/test/resources/config.properties`:
```
endpoint.baseUrl=https://api.yourcompany.com
endpoint.path=/api/boletos
```
Or pass system properties via Maven:
```bash
mvn test -Dendpoint.baseUrl=https://api.your.com -Dendpoint.path=/api/boletos
```

## How to add a new field
1. Add the new field to `src/test/resources/data/boletoRules.json` with its rule (type, min/max, pattern, required)
2. Optionally update `src/test/resources/schemas/...` if you have server schema.
3. Run `mvn test` — generator will automatically include the new field in valid and invalid cases.

## Extending the invalid cases
Currently generator produces: Vazio, Curto, Longo, FormatoInvalido, Ausente.
You can extend `BoletoDataGenerator.generateInvalidGroups` to include other patterns (e.g. special chars, SQL injection payloads).

## Notes
- The project uses Postman Echo as example. Replace with your API to get real 400 validations.
- Make sure your API returns appropriate 4xx codes for invalid payloads so tests reflect failures.
