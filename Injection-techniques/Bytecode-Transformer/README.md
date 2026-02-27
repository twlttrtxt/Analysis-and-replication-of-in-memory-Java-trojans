# Bytecode Transformer

 This subdirectory holds the source code to the Java Agent which dynamically appends malicious logic onto the internal filtering method of Tomcat when attached to that process using the `agentmain`- or `premain` method. It can be found under the Java file [DynAgent](DynTransformer/src/main/java/org/example/DynAgent.java). The class which is responsible for the actual transformation of the bytecode is found at the file [BytecodeTransformer](DynTransformer/src/main/java/org/example/BytecodeTransformer.java).
 
 A pre-compiled JAR can be found in this directory. It does not use a `URLClassLoader`, nor does it require a Base64 encoded class file, as it simply appends logic onto a method. It is ready to be attached onto a Tomcat server, and does not require an outbound connection from the server.
 
If you wish to modify the agent or the transformer, you can do so with the `maven` project included here
 
 ## Creating your own Agent
 
 Due to its simplicity, the creation of the `JAR` file is achieved by using `maven`. To view and modify the Java source code, edit the [DynAgent](DynTransformer/src/main/java/org/example/DynAgent.java) and/or the [BytecodeTransformer](DynTransformer/src/main/java/org/example/BytecodeTransformer.java) file.
 
 To package this file, go into the [DynTransformer](DynTransformer/) directory, and issue this command:
 
 ```bash
 mvn clean package
 ```
 
 This will create the JAR at `target/DynTransformer-1.0-SNAPSHOT.jar`.

 ## Attaching the Agent to Tomcat
 This Agent provides an implementation to the `agentmain` and also to the `premain` methods. For the static attachment, edit the `/tomcat/bin/catalina.sh` file, and add the `javaagent` startup option using this line:

 ```bash
 JAVA_OPTS="$JAVA_OPTS -javaagent:/path/to/DynTransformer.jar"
 ```
 
 For the dynamic attachment of the Agent, you can use the [AgentAttacher](/Injection-techniques/Dynamic-Agent/AgentAttacher.java) file from the Dynamic Agent directory as follows:
```bash
# relative or absolute path
java AgentAttacher.java /path/to/DynTransformer.jar
```

The attachment process should finish very quickly without needing to spawn any Threads.

Alternatively, you can also use the integrated java tool `jcmd`:
```bash
# Get pid with the command "jps",
# or enter "Bootstrap" instead of the pid
jcmd <pid> JVMTI.agent_load $(realpath /path/to/DynTransformer.jar)
```