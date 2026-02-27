# List registered Filters
This subdirectory holds the source code to the Servlet Filter which monitors the amount of registered Filters with each HTTP request. If the amount of registered Filters deviates from the standard scenario (here 2), it will create an `ALERT.txt` on the Desktop of the current user, which lists information about all Filters. It can be found under the Java file [LogFilter](LogFilter.java).


The [setup script](/setup.sh) does **NOT** automatically install this detection Filter. That is due to the File it creates on the desktop, which can get annoying with multiple test scenarios. Instead, it must be manually compiled and placed into Tomcat, with the subsequent restart of the webserver.

### Manually compiling the Filter
This Filter can be manually compiled using the following command, including the classpath to servlet api dependency and the destination:

 `javac LogFilter.java -cp "\path\to\tomcat\lib\servlet-api.jar" -d "\path\to\tomcat\webapps\ROOT\WEB-INF\classes\"`
 
  This command automatically places the resulting `.class` file into the directory where Tomcat can read it. Usually, the registration of this Filter must be finished by modifying the `web.xml` file, but this `LogFilter` uses the annotation registration, which means it must not be modified (if annotation scanning has been enabled, as seen in the `setup.sh` script). For the changes to take place, Tomcat must be restarted afterwards.

  ## Usage
  After successfully installing the detection Filter, it will remain dormant during the regular use of the webserver. If any Filter is registered during the runtime of the webserver, it will create the alert file.

  ## Jconsole
  It is also possible to view the registered Filters using the builtin JDK tool `jconsole`. This is possible due to Tomcat, as it automatically creates MBeans for each registered Filter on Tomcat.

  To view them, start the tool, connect to the Tomcat instance and go to `MBeans`. Under `/Catalina/Filter//localhost/` you should be able to see the `LogFilter` and or `EvilFilter` if they were installed before.