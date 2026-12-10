# syntax=docker/dockerfile:1
#
# Tum servisler icin ortak Dockerfile. Hangi servisin imaj olacagi SERVICE argumani ile secilir:
#   docker build --build-arg SERVICE=UserService -t shopcore/user-service .
#
# Build context repo kokudur: servisler common-api ve common-events modullerine bagimlidir.

# ---------- 1. asama: derleme ----------
FROM maven:3.9-eclipse-temurin-17 AS build
ARG SERVICE
WORKDIR /workspace

# Once sadece pom'lari kopyala: bagimliliklar degismedikce indirme katmani cache'ten gelir
COPY pom.xml .
COPY common-events/pom.xml common-events/
COPY common-api/pom.xml common-api/
COPY ApiGateway/pom.xml ApiGateway/
COPY UserService/pom.xml UserService/
COPY ProductService/pom.xml ProductService/
COPY InventoryService/pom.xml InventoryService/
COPY OrderService/pom.xml OrderService/
COPY PaymentService/pom.xml PaymentService/
COPY NotificationService/pom.xml NotificationService/
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -pl ${SERVICE} -am dependency:go-offline -DskipTests

# Sonra kaynak kodu kopyala ve derle
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -pl ${SERVICE} -am package -DskipTests

# ---------- 2. asama: calisma ----------
FROM eclipse-temurin:17-jre
ARG SERVICE
WORKDIR /app

# root olmayan kullanici ile calistir
RUN useradd --system --create-home appuser
USER appuser

COPY --from=build /workspace/${SERVICE}/target/${SERVICE}-*-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
