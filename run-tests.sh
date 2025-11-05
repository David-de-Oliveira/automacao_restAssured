
#!/bin/bash
echo "=== RUNNING BDD TESTS ==="
mvn clean test
if [ $? -ne 0 ]; then
  echo "Tests failed. Check console output."
else
  echo "Tests passed. Generating Allure report..."
  mvn allure:serve
fi
