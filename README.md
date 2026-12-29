# kafka-case

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-4.4-231F20?logo=apachekafka&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)
![Bluesky](https://img.shields.io/badge/Bluesky-public%20API-0285FF?logo=bluesky&logoColor=white)

> Stream Bluesky posts through Apache Kafka with a Java producer and consumer.

## Recommended Tools

- [VS Code](https://code.visualstudio.com/)
- [VS Code Extension: Java Extension Pack](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)

## Prerequisites (Once per computer)

If Windows, read
[Windows and WSL](https://professional-analytics.github.io/kafka/windows-wsl/)
and install WSL if not available.

[Install Kafka](https://professional-analytics.github.io/kafka/install-kafka/):
download and configure Apache Kafka (super-scaleable, streaming message brokering system).

## Each Work Session

Follow the [**four-terminal workflow**](https://professional-analytics.github.io/kafka/many-terminals/)
to create the 4 terminals listed below.

### Terminal 1 Run Kafka Service (Brokers Messages)

Follow [Start Kafka](https://professional-analytics.github.io/kafka/start-kafka/) to start Kafka in Terminal 1 (kafka).
Verify the output includes `Kafka Server started`.
**Leave Kafka running** for the entire work session.

### Terminal 2 Create Topic (A Place to Share Messages)

Open a second terminal (use a WSL terminal on Windows) e.g. using VS Code menu `Terminal / New Terminal`.
Use the commands below to:

1. Change to your Kafka installation directory.
2. Create the topic to steam messages on if if it does not already exist. The example command uses the topic name `test`.
3. List the available topics. Verify your topic (e.g `test`) appears in the list.

```bash
cd ~/kafka

bin/kafka-topics.sh --create --if-not-exists --topic test --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```

### Terminal 3 Run Producer (Sends Messages)

Open a project terminal (PowerShell on Windows) in the root project folder.
Use the command below to:

Run the Java producer. Keep the terminal open to keep the producer running.

```powershell
java -cp target/kafka-case-1.0-SNAPSHOT-jar-with-dependencies.jar edu.nwmissouri.isl.professorcase.kafka.CustomProducer
```

### Terminal 4 Run Consumer (Consumes Messages)

Open another project terminal (PowerShell on Windows) in the root project folder.
Use the command below to:

Run the Java consumer. Keep the terminal open to keep the consumer running.

```powershell
java -cp target/kafka-case-1.0-SNAPSHOT-jar-with-dependencies.jar edu.nwmissouri.isl.professorcase.kafka.CustomConsumer
```

### Verify Communications

View the producer and consumer terminals side by side.

- Verify the producer sends messages to the Kafka topic.
- Verify the consumer receives messages from the Kafka topic.
- Observe how the two applications communicate through Kafka.

### When Done, Stop Applications and Kafka

When finished:

1. Terminal 4 - Stop the consumer with Ctrl + C.
2. Terminal 3 - Stop the producer with Ctrl + C.
3. Terminal 2 - Close the topics terminal.
4. Terminal 1 - Follow [Stop Kafka](https://professional-analytics.github.io/kafka/stop-kafka/) to shut down the broker cleanly.

## See also

- Simple examples at <https://github.com/denisecase/kafka-api>
- <http://cloudurable.com/blog/kafka-tutorial-kafka-producer/index.html>

## Customize

- Choose a unique Java namespace (in the world), e.g. `edu.nwmissouri.isl.professorcase`.
- Follow the Maven standard project directory structure, e.g. `edu/nwmissouri/isl/professorcase/`.
- Use `src\main\java` for the code (with namespace folders)
- Use `src\main\resources` for the properties files.
- Write a custom Kafka Producer in your namespace.
- Write a custom Kafka Consumer in your namespace.
- Add `pom.xml`
- Add `README.md`
- Add `.gitignore`
- Experiment. The goal is to be able to add external messaging to any Java app.

## Compile and Build a Fat Jar File

Open PowerShell as Administrator in the root project folder, compile the code using Maven and create an executable jar file.
Generated artifacts can be found in the new 'target' folder.
Recommendation: Run this command after all code changes.

```PowerShell
mvn clean compile assembly:single
```
