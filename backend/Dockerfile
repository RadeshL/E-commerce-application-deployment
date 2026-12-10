FROM maven:3.9-eclipse-temurin-17

WORKDIR /backend

COPY pom.xml /backend/

RUN mvn dependency:go-offline

COPY . /backend/

RUN mvn package

EXPOSE 8080

CMD [ "java" , "-jar", "/backend/target/shoppingcart.jar"]