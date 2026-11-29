package de.minescript_javaclass_loader.compiler;

import java.util.List;
import java.util.Map;

public interface InMemoryCompiler {

    ClassLoader getClassLoader();

    Map<String, byte[]> compileClass(String className, String sourceCode);

    Map<String, byte[]> compileClasses(Map<String, String> classes);

    Class<?> loadClass(String className) throws ClassNotFoundException;

    List<Class<?>> loadClasses(List<String> classNames) throws ClassNotFoundException;

    default Class<?> compileAndLoadClass(String className, String sourceCode) throws ClassNotFoundException {
        compileClass(className, sourceCode);
        return loadClass(className);
    }

    default List<Class<?>> compileAndLoadClasses(Map<String, String> classes) throws ClassNotFoundException {
        compileClasses(classes);
        return loadClasses(classes.keySet().stream().toList());
    }

    Map<String, byte[]> getBytecode();

    void clearBytecode();

    static InMemoryCompiler getInstance() {
        return InMemoryCompilerImpl.INSTANCE;
    }
}
