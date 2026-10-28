FROM openjdk:17
EXPOSE 8200
ADD target/BankAccountService-0.0.1-SNAPSHOT.jar /app/api/BankAccountService.jar
ENTRYPOINT [ "java", "-jar", "/app/api/BankAccountService.jar" ]