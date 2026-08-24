# MediCare Hospital - Patient Admission System

A console-based, menu-driven Java application for managing patient admissions
and bed allocation for a single 20-bed hospital ward (4 x 5 layout).

No package declaration is used - all classes sit in the default package.

## Project structure

```
src/main/java/
  Gender.java            - enum: MALE, FEMALE (restricts input to a valid choice)
  PatientCategory.java   - enum: INPATIENT, OUTPATIENT, EMERGENCY
  Patient.java            - base class; enforces 13-digit Patient ID
  Inpatient.java          - extends Patient; adds ward number + bed number
  BedManager.java          - declares the 20 bed numbers (B01-B20) in a 4x5 grid
  PatientManager.java     - registers/searches/updates/deletes patients, allocates beds
  HospitalSystem.java     - main() - console menu

src/test/java/
  PatientManagerTest.java - JUnit 5 tests (register, search, update, delete,
                             allocate/release bed, duplicate IDs, full ward, sorting)
  BedManagerTest.java      - JUnit 5 tests for the bed layout and allocation rules
```

## Key requirements implemented

- **Bed numbers are declared** in `BedManager` as a 4 x 5 grid: B01-B20, matching
  the layout in the assignment brief.
- **Gender is a restricted choice**, not free text: the `Gender` enum only allows
  MALE or FEMALE, and the console menu presents it as "1. Male / 2. Female".
- **Patient ID must be exactly 13 digits.** `Patient.isValidPatientId(String)`
  checks this with the regex `^\d{13}$`, the `Patient` constructor throws if it's
  invalid, and the console `readPatientId()` helper keeps re-prompting the user
  until they enter a valid 13-digit ID.

## Build file

`pom.xml` is a Maven build file that pulls in the JUnit 5 (Jupiter) dependency
automatically - no manual jar download needed. It targets Java 21 and passes
`--enable-preview`, since `HospitalSystem.java` uses the instance
`main()` / unnamed-class feature, which is a preview feature on JDK 21-23.
If your installed JDK is newer and that feature has been finalized on it,
you can drop the `--enable-preview` flags and bump `maven.compiler.release`
accordingly.

## How to compile and run (Maven)

```bash
# Compile
mvn compile

# Run the tests
mvn test

# Run the console app
mvn compile exec:java -Dexec.mainClass="HospitalSystem"
```

(The `exec:java` goal needs the `exec-maven-plugin` - add it to `pom.xml` if
it's not already resolving, or just run `HospitalSystem` directly from your
IDE's Run button instead.)

## How to compile and run (plain javac, no Maven)

Since there's no package, everything compiles straight from the source files:

```bash
# Compile
javac --enable-preview --release 21 -d out src/main/java/*.java

# Run
java --enable-preview -cp out HospitalSystem
```

## How to run the JUnit 5 tests without Maven

If you're using an IDE (IntelliJ / Eclipse / VS Code) with JUnit 5 on the
classpath, just right-click the `src/test/java` folder and "Run Tests" - no
extra setup needed since everything is in the default package.

From the command line without Maven, you'll need the JUnit 5 "console
standalone" jar:

```bash
# Compile main + test sources
javac --enable-preview --release 21 -d out -cp junit-platform-console-standalone.jar \
  src/main/java/*.java src/test/java/*.java

# Run all tests
java --enable-preview -jar junit-platform-console-standalone.jar -cp out --scan-classpath
```
