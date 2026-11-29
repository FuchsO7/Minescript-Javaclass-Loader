package de.minescript_javaclass_loader.compiler;

import javax.tools.*;
import javax.tools.JavaFileObject.Kind;
import java.io.IOException;
import java.util.*;

public class InMemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
    private final Map<String, JavaBytecodeFile> compiledClasses = new LinkedHashMap<>();
    private final ClassLoader loader;

    public InMemoryFileManager(StandardJavaFileManager fileManager) {
        super(fileManager);
        this.loader = new InMemoryClassLoader(Thread.currentThread().getContextClassLoader(), this);
    }

    @Override
    public ClassLoader getClassLoader(Location location) {
        return loader;
    }

    @Override
    public JavaFileObject getJavaFileForOutput(Location location, String name, Kind kind, FileObject sibling) {
        JavaBytecodeFile classFile = new JavaBytecodeFile(name);
        compiledClasses.put(name, classFile);
        return classFile;
    }

    @Override
    public Iterable<JavaFileObject> list(Location location, String packageName, Set<Kind> kinds, boolean recurse) throws IOException {
        if (location != StandardLocation.CLASS_PATH || !kinds.contains(Kind.CLASS))
            return super.list(location, packageName, kinds, recurse);

        List<JavaFileObject> files = new ArrayList<>();
        super.list(location, packageName, kinds, recurse).forEach(files::add);

        String package_ = packageName.isEmpty() ? "" : packageName + ".";
        for (Map.Entry<String, JavaBytecodeFile> entry : compiledClasses.entrySet()) {
            String name = entry.getKey();
            if (!name.startsWith(package_))
                continue;

            if (recurse || !name.substring(package_.length()).contains(".")) {
                files.add(entry.getValue());
            }
        }

        return files;
    }

    @Override
    public String inferBinaryName(Location location, JavaFileObject file) {
        if (file instanceof JavaBytecodeFile bytecodeFile) {
            return bytecodeFile.getName();
        }
        return super.inferBinaryName(location, file);
    }

    public Map<String, JavaBytecodeFile> getCompiledClasses() {
        return compiledClasses;
    }
}
