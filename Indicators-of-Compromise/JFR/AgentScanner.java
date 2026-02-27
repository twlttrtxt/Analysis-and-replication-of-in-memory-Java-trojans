import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

import com.sun.jdi.Value;
import com.sun.tools.attach.AttachNotSupportedException;
import jdk.jfr.*;
import com.sun.tools.attach.VirtualMachine;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import sun.tools.attach.HotSpotVirtualMachine;
import javax.management.ValueExp;
import java.util.stream.Collectors;


public class Main {
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String RESET = "\u001B[0m";

    public static void main(String[] args) throws IOException, AttachNotSupportedException {
        Set<Integer> jvmSet = new HashSet<Integer>();
        String tmpDirName = "/tmp";
        File tmpDir = new File(tmpDirName);
        String userDirNamePattern = "hsperfdata_\\S*";
        String fileNamePattern = "^[0-9]+$";
        Pattern userDirPattern = Pattern.compile(userDirNamePattern);
        FilenameFilter userDirFilter = new FilenameFilter() {
            public boolean accept(File dir, String name) {
                return userDirPattern.matcher(name).lookingAt();
            }
        };
        Pattern userDirFilePattern = Pattern.compile(fileNamePattern);
        FilenameFilter userDirFileFilter = new FilenameFilter() {
            public boolean accept(File dir, String name) {
                return userDirFilePattern.matcher(name).matches();
            }
        };
        File[] dirs = tmpDir.listFiles(userDirFilter);
        for (File subDir : dirs){
            if(!subDir.isDirectory()) continue;
            File[] files = subDir.listFiles(userDirFileFilter);
            if(files != null){
                for(File file : files){
                    if(file.isFile() && file.canRead()){
                        int vmid = Integer.parseInt(file.getName());
                        if(vmid != -1){
                            jvmSet.add(vmid);
                        }
                    }
                }
            }
        }
        FlightRecorder.getFlightRecorder();

        for (Integer pid : jvmSet) {
            if (pid.equals(Integer.valueOf(ManagementFactory.getRuntimeMXBean().getName().split("@")[0]))) continue;
            System.out.println("["+GREEN+"+"+RESET+"] Found Java Process with PID: " + pid);
            try{
                System.out.println("["+GREEN+"+"+RESET+"] Checking for dynamically loaded Agents...");
                VirtualMachine vm = VirtualMachine.attach(String.valueOf(pid));
                HotSpotVirtualMachine hvm = (HotSpotVirtualMachine) vm;
                hvm.executeJCmd("JFR.start name=check");
                Thread.sleep(300);
                hvm.executeJCmd("JFR.dump name=check filename=/tmp/.check.jfr");
                hvm.executeJCmd("JFR.stop name=check");
                try (RecordingFile rf = new RecordingFile(Path.of("/tmp/.check.jfr"))){
                    boolean found = false;
                    while(rf.hasMoreEvents()){
                        if("jdk.JavaAgent".equals(rf.readEvent().getEventType().getName())){
                            System.out.println("["+RED+"-"+RESET+"] "+RED+"Dynamically loaded agent detected!!!"+RESET);
                            found = true;
                        }
                    }
                    if(!found){
                        System.out.println("["+GREEN+"+"+RESET+"] Seems Good!");
                    }
                }
                File check = new File("/tmp/.check.jfr");
                check.delete();
                vm.detach();
                System.out.println();
            }catch (Exception e){
                System.out.println("["+RED+"-"+RESET+"] Error: " + e.getMessage());
                System.out.println();
            }

        }
    }
}
