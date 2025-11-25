# Five Days in the Cloud – Canteen Project

## 1. Tehnologije i verzije
Projekat koristi sledeće tehnologije:

- **Java**: 21
- **Spring Boot**: 4.0.0
- **Spring Dependency Management**: 1.1.7
- **H2 Database** (ugrađena memorijska baza)
- **Gradle** (build sistem)
- **Lombok** (verzija upravljana od strane Spring Boot-a)
- **JUnit 5** (verzija upravljana od strane Spring Boot-a)
- **Mockito** (verzija upravljana od strane Spring Boot-a)

> Napomena: Verzije ostalih biblioteka koje dolaze kroz Spring Boot starter-e nisu eksplicitno navedene, Spring Boot ih automatski upravlja kako bi bile kompatibilne.

---

## 2. Podešavanje okruženja

1. Instalirati **Java 21 JDK**:  
   - Preuzeti sa [Oracle JDK](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)  
   ili koristiti OpenJDK 21.
2. Instalirati **Gradle** ili koristiti Gradle wrapper `gradlew` koji je uključen u projekat.
3. Klonirati repozitorijum:  
   ```bash
   git clone https://github.com/davorhoma/five-days-in-the-cloud.git
   cd five-days-in-the-cloud
   ```

## 3. Pokretanje build-a
U root folderu projekta, pokrenuti:
  ```bash
  ./gradlew build
  ```
Ovo će kompajlirati projekat, pokrenuti sve testove i napraviti JAR fajl.

## 4. Pokretanje aplikacije
Aplikaciju pokrenuti koristeći Gradle:
  ```bash
  ./gradlew bootRun
  ```

## 5. Pokretanje Unit testova
Testove pokrenuti sa:
  ```bash
  ./gradlew test
  ```
Rezultati testova će biti dostupni u:
  ```
  build/reports/tests/test/index.html
  ```
