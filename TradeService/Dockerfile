FROM eclipse-temurin:17-jre
EXPOSE 8600
ADD target/TradeService-0.0.1-SNAPSHOT.jar /app/TradeService.jar
ENTRYPOINT [ "java", "-jar", "/app/TradeService.jar" ]