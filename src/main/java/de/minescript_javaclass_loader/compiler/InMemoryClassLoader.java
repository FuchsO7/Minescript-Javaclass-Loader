package de.minescript_javaclass_loader.compiler;

import java.util.Map;

public class InMemoryClassLoader extends ClassLoader {
    private final InMemoryFileManager fileManager;

    public InMemoryClassLoader(ClassLoader parent, InMemoryFileManager fileManager) {
        super(parent);
        this.fileManager = fileManager;
        Thread.currentThread().setContextClassLoader(this);
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        Map<String, JavaBytecodeFile> compiledClasses = fileManager.getCompiledClasses();
        if (compiledClasses.containsKey(name)) {
            byte[] bytes = compiledClasses.get(name).getBytes();
            return defineClass(name, bytes, 0, bytes.length);
        } else {
            throw new ClassNotFoundException();
        }
    }
}

