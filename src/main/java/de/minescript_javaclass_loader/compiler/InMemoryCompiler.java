package de.minescript_javaclass_loader.compiler;

import java.util.Map;

public interface InMemoryCompiler {

    Map<String, byte[]> compileClass(String className, String sourceCode);

    Class<?> loadClass(String className) throws ClassNotFoundException;

    default Class<?> compileAndLoadClass(String className, String sourceCode) throws ClassNotFoundException {
        compileClass(className, sourceCode);
        return loadClass(className);
    }

    Map<String, byte[]> getBytecode();

    void clearBytecode();

    static InMemoryCompiler getInstance() {
        return InMemoryCompilerImpl.INSTANCE;
    }
}
