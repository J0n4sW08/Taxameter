# Taximeter

A small taximeter that charges by time, with profiles and a ride history.

## Try it

1. Install [Java 17 or newer](https://adoptium.net/temurin/releases/) if you don't have it.
2. Download [Taxameter.jar](https://github.com/J0n4sW08/Taxameter/releases/latest/download/Taxameter.jar).
3. Double-click the file, or run `java -jar Taxameter.jar`.

On macOS the first start may be blocked because the file is not signed. Allow it under
System Settings > Privacy & Security > Open Anyway, or start it with the command above.

Profiles and rides are stored in the folder `Taxameter` in your home directory.
If the folder you start the app from already contains `profile` or `fahrten`, that folder is used instead.

## Build the JAR

Requires a JDK 17 or newer.

```bash
mkdir -p out/jar
(cd out/jar && jar xf ../../lib/gson-2.11.0.jar && rm -rf META-INF)
javac --release 17 -encoding UTF-8 -cp "lib/*" -d out/jar src/*.java
jar cfe out/Taxameter.jar Main -C out/jar .
```
