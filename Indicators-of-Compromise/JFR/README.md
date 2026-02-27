# Java Flight Recorder
This subdirectory holds the source code to the Java program which scans each available Java process for dynamically registered agents using the `Java Flight Recorder`. It simply automates the process of executing:

```bash
# Get pid with the command "jps",
# or enter "Bootstrap" instead of the pid
jcmd <pid> JFR.start name=check
jcmd <pid> JFR.dump name=check filename=check.jfr
jcmd <pid> JFR.stop name=check
jfr print --events "jdk.JavaAgent" check.jfr
```

... for each Java process. It can also be done manually if desired.

To run the [AgentScanner](AgentScanner.java), issue this command in this directory:

```bash
java --add-exports jdk.attach/sun.tools.attach=ALL-UNNAMED AgentScanner.java
```
