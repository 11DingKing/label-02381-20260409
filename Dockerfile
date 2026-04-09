FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

WORKDIR /app

COPY backend/settings.xml /root/.m2/settings.xml

COPY backend/pom.xml .
RUN mvn dependency:go-offline -B

COPY backend/src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN apk add --no-cache fontconfig ttf-dejavu wqy-zenhei wqy-microhei && \
    fc-cache -f

COPY --from=builder /app/target/welfare-shopping-1.0.0.jar /app/app.jar
COPY --from=builder /app/target/lib /app/lib

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
