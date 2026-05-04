FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:resolve -DskipTests
COPY src/ src/
RUN ./mvnw package -DskipTests

FROM quay.io/wildfly/wildfly:30.0.1.Final-jdk21
# Copy WAR to WildFly deployments
COPY --from=build /app/target/BookingService-1.0-SNAPSHOT.war /opt/jboss/wildfly/standalone/deployments/BookingService.war

# Add MySQL driver and datasource configuration
RUN /opt/jboss/wildfly/bin/add-user.sh admin Admin#70365 --silent

# Expose HTTP port
EXPOSE 8080

# Start WildFly with binding to all interfaces
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0", "-bmanagement", "0.0.0.0"]
