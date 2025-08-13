#To run the application
1. Open the Main folder "EddTechnologies" in VSCode
2. Make sure Maven and Java is installed in package
3. Now open terminal in VSCode
4. In terminal run this below code:
mvn -q clean test
mvn -q -DskipTests package
mvn -q exec:java

5. For running test cases run this below command in terminal:
mvn clean test -Dsurefire.printSummary=true -DtrimStackTrace=false