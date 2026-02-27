import java.lang.management.ManagementFactory;
import com.sun.tools.attach.VirtualMachine;
import com.sun.tools.attach.VirtualMachineDescriptor;
import java.nio.file.Path;
import java.nio.file.Paths;

public class VMAgentAttacher {
        public static final String RED = "\u001B[31m";
        public static final String GREEN = "\u001B[32m";
        public static final String RESET = "\u001B[0m";

        public static void main(String[] args){
                try{
                        String pid = "";
                        String agentPath = args[0]; // Path to Agent
                        String targetSubstr = "Bootstrap"; // Substring in JVM used for ID
                        // Get absolute path of file
                        String fullPath = Paths.get(agentPath).toAbsolutePath().normalize().toString();
                        String ownPid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
                        System.out.println("["+GREEN+"+"+RESET+"] Searching for Tomcat process...");
                        for (VirtualMachineDescriptor vmd : VirtualMachine.list()) {
                                if(vmd.displayName().contains(targetSubstr) && !vmd.id().equals(ownPid)){
                                        pid = vmd.id();   
                                }
                        }
                        if(pid.equals("")){ // No target JVM found...
                                System.out.println("["+RED+"-"+RESET+"] Target not found.");
                                return;
                        }
                        // Injection
                        System.out.println("["+GREEN+"+"+RESET+"] Tomcat found!");
                        System.out.println("["+GREEN+"+"+RESET+"] Loading your specified agent...");
                        System.out.println("["+GREEN+"+"+RESET+"] Dont forget to send an HTTP request (spawn app-thread)!");
                        final VirtualMachine vm = VirtualMachine.attach(pid);
                        try{
                            vm.loadAgent(fullPath);
                            System.out.println("["+GREEN+"+"+RESET+"] "+GREEN+"DONE!"+RESET);
                        }catch (Exception e){
                            System.out.println("["+RED+"-"+RESET+"] Something went wrong...");
                            e.printStackTrace();
                        }
                        // detatch the VM which attaches the Agent!!
                        vm.detach();
                } catch (Exception e2) {
                        System.out.println("["+RED+"-"+RESET+"] Something went wrong...");
                        e2.printStackTrace();
                }
        }
}