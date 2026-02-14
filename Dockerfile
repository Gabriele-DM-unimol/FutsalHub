FROM maven:3.9.6-eclipse-temurin-21 AS build

LABEL authors="Gabriele Di Menna"
WORKDIR /app

COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

RUN apt-get update && apt-get install -y \
    libgtk-3-0 \
    libgl1-mesa-dri \
    libgl1-mesa-glx \
    libx11-6 \
    libxext6 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    fontconfig \
    && rm -rf /var/lib/apt/lists/*

COPY fonts/ /usr/share/fonts/truetype/custom/
RUN fc-cache -f -v

COPY --from=build /app/target/FutsalHub-1.1.0.jar app.jar

ENTRYPOINT ["java", "-Dprism.order=sw", "-cp", "app.jar", "com.example.futsalhub.GUI.AppLauncher"]