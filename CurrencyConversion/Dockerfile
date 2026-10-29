FROM eclipse-temurin:17-jre
EXPOSE 8100
ADD target/CurrencyConversion-1.0.0.jar /app/CurrencyConversion.jar
ENTRYPOINT [ "java", "-jar", "/app/CurrencyConversion.jar" ]