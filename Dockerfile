FROM openjdk:11
ADD target/evaluation-ens-0.0.1-SNAPSHOT.jar ev-ens.jar
ENTRYPOINT ["java", "-jar", "ev-ens.jar"]
Expose 8083
