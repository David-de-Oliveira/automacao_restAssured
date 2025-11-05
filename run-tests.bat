
@echo off
echo === RUNNING BDD TESTS ===
mvn clean test
IF %ERRORLEVEL% NEQ 0 (
  echo Tests failed. Check console output.
) ELSE (
  echo Tests passed. Generating Allure report...
  mvn allure:serve
)
