# kafka-case

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-4.4-231F20?logo=apachekafka&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)
![Bluesky](https://img.shields.io/badge/Bluesky-public%20API-0285FF?logo=bluesky&logoColor=white)

> Stream Bluesky posts through Apache Kafka with a Java producer and consumer.

## Recommended

- Use a custom namespace to avoid naming conflicts with other "CustomProducer" classes.
- Experiment - the goal is to be comfortable adding external messaging to any Java app.

## Recommended Tools

- [VS Code](https://code.visualstudio.com/)
- [VS Code Extension: Java Extension Pack](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)

## Prerequisites

- OpenJDK or JDK (25)
- Apache Kafka
- Configure Kafka

## Customize

- Determine your namespace.
- Follow the Maven standard project directory structure.
- Use src\main\java for your code (with namespace folders)
- Use src\main\resources for your properties files.
- Write your custom Kafka Producer in your namespace.
- Write your custom Kafka Consumer in your namespace.
- Add pom.xml
- Add README.md
- Add .gitignore

## Compile and Build a Fat Jar File

Open PowerShell as Administrator in the root project folder, compile the code using Maven and create an executable jar file.
Generated artifacts can be found in the new 'target' folder.

Recommendation: Run this command each time you make code changes.

```PowerShell
mvn clean compile assembly:single
```

## Each Work Session

Follow the same four-terminal workflow used throughout our Kafka projects.

- [Start Kafka](https://professional-analytics.github.io/kafka/start-kafka/): start the broker in its own terminal.
- [Manage Terminals](https://professional-analytics.github.io/kafka/many-terminals/): open terminals for the broker, topics, producer, and consumer.
- [Stop Kafka](https://professional-analytics.github.io/kafka/stop-kafka/): shut down the broker cleanly when you finish.

The Kafka commands are the same for Python and Java projects.
Only the commands used to run our producer and consumer change.

## 1 - Terminal 1 - Start Kafka

Follow [Start Kafka](https://professional-analytics.github.io/kafka/start-kafka/).

Verify the output includes `Kafka Server started`.

Leave Kafka running for the entire work session.

## 2 - Terminal 2 - Manage Topics

Open a second terminal (WSL on Windows).

Change to your Kafka installation directory.

```bash
cd ~/kafka
```

Create the topic if it does not already exist.

```bash
bin/kafka-topics.sh --create --if-not-exists --topic test --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

List the available topics.

```bash
bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```

Verify `test` appears in the list.

## 3 - Terminal 3 - Start Producer

Open a project terminal (PowerShell on Windows) in the root project folder.

Run the Java producer.

```powershell
java -cp target/kafka-case-1.0-SNAPSHOT-jar-with-dependencies.jar edu.nwmissouri.isl.professorcase.kafka.CustomProducer
```

Leave the producer running.

## 4 - Terminal 4 - Start Consumer

Open another project terminal (PowerShell on Windows) in the root project folder.

Run the Java consumer.

```powershell
java -cp target/kafka-case-1.0-SNAPSHOT-jar-with-dependencies.jar edu.nwmissouri.isl.professorcase.kafka.CustomConsumer
```

Leave the consumer running.

## Verify Communications

View the producer and consumer terminals side by side.

- Verify the producer sends messages to the Kafka topic.
- Verify the consumer receives messages from the Kafka topic.
- Observe how the two applications communicate through Kafka.

## Stop Applications and Kafka

When finished:

1. Terminal 4 - Stop the consumer with Ctrl + C.
2. Terminal 3 - Stop the producer with Ctrl + C.
3. Terminal 2 - Close the topics terminal.
4. Terminal 1 - Follow [Stop Kafka](https://professional-analytics.github.io/kafka/stop-kafka/) to shut down the broker cleanly.

## Test Communications

Verify messages are output by the Consumer.

## See also

- Simple examples at <https://github.com/denisecase/kafka-api>
- <http://cloudurable.com/blog/kafka-tutorial-kafka-producer/index.html>

## Repository

- Source: <https://github.com/denisecase/kafka-case>
