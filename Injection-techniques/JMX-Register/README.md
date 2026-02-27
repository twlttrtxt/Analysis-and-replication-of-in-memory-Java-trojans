# JMX Register
This subdirectory holds the source code to the custom MBean which dynamically registers the [EvilFilter](/Malicious-Filter/EvilFilter/src/main/java/org/example/EvilFilter.java). To load that MBean, the Java class [JMXAttacher](JMXAttacher.java) uses an MLet on the target to reference the [register.mlet](register.mlet), which in turn references the JAR containing the MBean. The MBean can be found under the Java file [Evil](EvilMBean/src/main/java/org/example/Evil.java).

A pre-compiled JAR can be found in this directory. It includes the MBean which holds the Base64 encoded `.class` of the [EvilFilter](/Malicious-Filter/EvilFilter/src/main/java/org/example/EvilFilter.java) to dynamically register it. It is ready to be referenced and invoked by the [JMXAttacher](JMXAttacher.java) and [register.mlet](register.mlet). This approach requires an outbound connection from the server.

If you wish to modify the MBean, you can do so with the `maven` project included here.

## Creating your own MBean
Due to its simplicity, the creation of the `JAR` file is achieved by using `maven`. To view and modify the Java source code, edit the [Evil](EvilMBean/src/main/java/org/example/Evil.java) file. If you choose the approach of inserting the Base64 encoded `EvilFilter.class`, make sure to create it beforehand, as described [here](/Malicious-Filter/).

To package this file, go into the [EvilMBean](EvilMBean/) directory, and issue this command:
 
 ```bash
 mvn clean package
 ```
 
 This will create the JAR at `target/EvilMBean-1.0-SNAPSHOT.jar`.

 Make sure to copy the resulting JAR into the directory of the `register.mlet`, or edit the `archive` and `codebase` tags to reflect the different name and directory of where the JAR is to be found (`/EvilMBean/target`).

 ## Executing the MBean
To run the code of the MBean on the target Tomcat server, you can use the `JMXAttacher`(JMXAttacher.java) file as follows:
```bash
java JMXAttacher.java
```
Do not forget to start a listener in this directory with `python3 -m http.server 1883`, as the MLet will send an HTTP request, trying to locate the `register.mlet`.

This will start the chain reaction of:
- Loading the MLet
- Loading the `register.mlet`
- Loading the JAR containing the `EvilMBean` 
- Executing the method `register` of the MBean, which dynamically registers the Filter.