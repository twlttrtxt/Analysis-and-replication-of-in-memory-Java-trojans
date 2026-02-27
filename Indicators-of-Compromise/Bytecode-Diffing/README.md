# Bytecode Diffing
This subdirectory only includes the decompiler `CFR` by Lee Benfield. That is because the other files are created during the bytecode diffing. 

This is the process of comparing a clean state of an internal class to a infected state. With infected state, it is implied that the selected class has been modified using bytecode instrumentation. It is also possible to simply read the Java code of the infected class and try to find out what was added, but comparing it to an expected state is easier.

The first step is to extract the clean / infected Java class. This may essentially be any class, but the the example in [Bytecode Instrumentation](/Injection-techniques/Bytecode-Transformer/) specifically targets `org.apache.catalina.core.ApplicationFilterChain`, as it is the central filtering logic class of Tomcat. This can be achieved using the builtin Java hotspot debugger tool `jhsdb` as follows:
```bash
# Get pid with the command "jps"
# Make sure to run as sudo
sudo jhsdb clhsdb --pid <pid>
Attaching to process <pid>, please wait...
hsdb> dumpclass org.apache.catalina.core.ApplicationFilterChain
hsdb> quit
```

This creates the directory structure with the file `org/apache/catalina/core/ApplicationFilterChain.class` in the directory where this command was issued.

As `.class` files are not human-readable, the next step would be to decompile that class file into a `.java` file, which is human-readable. Java itself does not have any builtin decompilers, as it is not in the intended workflow of using Java applications. Therefore, the thirdparty decompiler `CFR` is used to create the Java file as follows:

```bash
java -jar cfr-0.152.jar org/apache/catalina/core/ApplicationFilterChain.class > tomcat.java
```

If you have created a Java file of the infected and the expected state, it is then possible to find the differences within the code using:
```bash
diff file1.java file2.java
```