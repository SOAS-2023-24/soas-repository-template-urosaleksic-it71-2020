FROM eclipse-temurin:17-jre
EXPOSE 8500
ADD target/CryptoConversionService-0.0.1-SNAPSHOT.jar /app/api/CryptoConversionService.jar
ENTRYPOINT [ "java", "-jar", "/app/api/CryptoConversionService.jar" ]