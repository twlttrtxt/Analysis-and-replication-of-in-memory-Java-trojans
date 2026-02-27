# Analysis and replication of in-memory Java trojans
This repository contains all relevant contents related to my bachelor's thesis "Analysis and replication of in-memory Java trojans". This thesis was conducted at the [Technische Hochschule Ulm (THU)](https://www.thu.de/en), in cooperation with [MOGWAI LABS](https://mogwailabs.de/en/).

## About this project
 The goal of this project was to shed light on the inner workings of the malware described in [this article](https://cloud.google.com/blog/topics/threat-intelligence/brickstorm-espionage-campaign), and to propose indicators of compromise (IoC's) which help in identifying the presence of said malware. 
 
 To do so, a designated test environment was set up to implement a proof-of-concept (PoC) which resembles the malware mentioned before. This PoC was then used to infect an Apache Tomcat web server in different ways. Each injection technique was inspected further to monitor changes in the underlying operating system.
 
 The resulting techniques and IoC's are divided into subchapters (see [subchapters](#subchapters)).

### Testing setup
This repository provides an bash script ([setup.sh](/setup.sh)), which automates the setup of an linux-based system, to enable the testing of the displayed techniques and IoCs. This script was implemented based on an `Ubuntu 24.04 LTS` system. Different distributions or versions of Ubuntu may (or may not) produce incorrect results.

After cloning this repository with `git clone`, execute the following commands in this directory to automate the setup: 

```bash
chmod +x setup.sh
sudo ./setup.sh
```
> **_NOTE:_**  This setup script deploys an instance of Apache Tomcat alongside an application which is **not safe for production**, as it has a Remote Code Execution (RCE) vulnerability. Please ensure that this demo application is not exposed to the internet!

After setting up the project, you can try the injection techniques and/or the indicators of compromise. An explanation on their usage is given in their respective subchapter.

## Subchapters
### Reference Implementation
- [Malicious Filter (Malware)](Malicious-Filter/): Source code of the Servlet Filter which includes Java code aimed at providing a hidden backdoor and a credential harvester.
### Injection techniques
- [Dynamic Agent](Injection-techniques/Dynamic-Agent/): Source code of the Java Agent which uses the `agentmain` method to dynamically register the aforementioned Filter during the runtime of Tomcat.

- [Bytecode Transformer](Injection-techniques/Bytecode-Transformer/): Source code of the Java Agent which appends the malicious logic (backdoor + cred. harvester) onto the web server's internal filtering method using the `BytecodeTransformer`.

- [JMX-Register](Injection-techniques/JMX-Register/): Source code of the malicious MBean and the JMX-Connector which dynamically register the aforementioned Filter during the runtime of Tomcat.

- [Web-server Vulnerability](Injection-techniques/Servlet-Vuln/): Small example on how to register a malicious Filter using a Java-code injection vulnerability within the webserver.
### IoC's
- Unix Domain Sockets: After attempting to attach to the target in any way, inspect if any socket files exist using the command: `ls -la /tmp`

- [Listing registered Filters](Indicators-of-Compromise/List-Filters): Source code of the Servlet Filter which lists all currently registered Filters, and creates an alert file on the users desktop.

- [Java Flight Recorder](Indicators-of-Compromise/JFR/): Source code of automated JFR scanner which inspects the process for dynamically loaded agents.

- [Java Bytecode Diffing](Indicators-of-Compromise/Bytecode-Diffing/): Explanation on the process of checking the running classes in the JVM for any changes.

- Inspecting JVM Arguments: Can be done using `jps -v | grep javaagent`, but only works for statically loaded agents.