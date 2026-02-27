# Dynamic Agent

 This subdirectory holds the source code to the Java Agent which dynamically registers a Filter when attached to a Tomcat Process using the `agentmain` method. It can be found under the Java file [DynAgent](DynAgent/src/main/java/org/example/DynAgent.java).
 
 A pre-compiled JAR can be found in this directory. It includes an agent which holds the Base64 encoded `.class` file of the [EvilFilter](/Malicious-Filter/) to dynamically register it. It is ready to be attached onto a Tomcat server, and does not require an outbound connection from the server.
 
If you wish to modify the agent, you can do so with the `maven` project included here
 
 ## Creating your own Agent
 
 Due to its simplicity, the creation of the `JAR` file is achieved by using `maven`. To view and modify the Java source code, edit the [DynAgent](DynAgent/src/main/java/org/example/DynAgent.java) file. If you choose the approach of inserting the Base64 encoded `EvilFilter.class`, make sure to create it beforehand, as described [here](/Malicious-Filter/).
 
 To package this file, go into the [DynAgent](DynAgent/) directory, and issue this command:
 
 ```bash
 mvn clean package
 ```
 
 This will create the JAR at `target/DynAgent-1.0-SNAPSHOT.jar`.

 ## Attaching the Agent to Tomcat
 This Agent only provides an implementation to `agentmain`, and not to a `premain`, so it cannot be attached during the startup of Tomcat. That is due to the dynamic registration of the Filter. It is not possible to register the Filter before Tomcat has started setting up.
 
 For the dynamic attachment of the Agent, you can use the [AgentAttacher](AgentAttacher.java) file as follows:
```bash
# relative or absolute path
java AgentAttacher.java /path/to/DynAgent.jar
```

As the attachment process iterates through Tomcat's threads, have a browser open with Tomcat to send requests. This will spawn a web application thread, which the Agent can then use.

Alternatively, you can also use the integrated java tool `jcmd`:
```bash
# Get pid with the command "jps",
# or enter "Bootstrap" instead of the pid
jcmd <pid> JVMTI.agent_load $(realpath /path/to/DynAgent.jar)
```