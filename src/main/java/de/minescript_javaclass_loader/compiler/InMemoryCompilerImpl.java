package de.minescript_javaclass_loader.compiler;

import de.minescript_javaclass_loader.MinescriptJavaclassLoader;

import javax.tools.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

import static de.minescript_javaclass_loader.MinescriptJavaclassLoader.LOGGER;

public final class InMemoryCompilerImpl implements InMemoryCompiler {
    final static InMemoryCompilerImpl INSTANCE;
    private final DiagnosticCollector<JavaFileObject> diagnostics;
    private final JavaCompiler compiler;
    private final InMemoryFileManager fileManager;

    static {
        try {
            if (MinescriptJavaclassLoader.includeModsInClassPath) {
                LOGGER.info("Including Mods in Class Path!");
                INSTANCE = new InMemoryCompilerImpl(true);
            } else {
                LOGGER.info("Not including Mods in Class Path!");
                INSTANCE = new InMemoryCompilerImpl(false);
            }
            LOGGER.info("Created compiler instance!");
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    private InMemoryCompilerImpl(boolean includeModsInClassPath) throws IOException {
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager standardFileManager = compiler.getStandardFileManager(diagnostics, null, null);
        standardFileManager.setLocation(StandardLocation.CLASS_PATH, getClassPaths(includeModsInClassPath));
        this.fileManager = new InMemoryFileManager(standardFileManager);
    }

    private List<File> getClassPaths(boolean includeModsInClassPath) throws FileNotFoundException {
        List<File> classPaths = new ArrayList<>();
        Arrays.stream(System.getProperty("java.class.path").split(File.pathSeparator)).forEach(path -> {
            if (!path.isBlank())
                classPaths.add(new File(path));
        });
        if (includeModsInClassPath){
            Path modsDirectory = Path.of(System.getProperty("user.dir"), "mods");
            File[] mods = modsDirectory.toFile().listFiles();
            if (mods == null)
                throw new FileNotFoundException("Mods folder was not found, expected it at %s".formatted(modsDirectory));
            classPaths.addAll(Arrays.asList(mods));
        }
        return classPaths;
    }

    @Override
    public ClassLoader getClassLoader() {
        return fileManager.getClassLoader(null);
    }

    @Override
    public Map<String, byte[]> compileClass(String className, String sourceCode) {
        compileToBytecodeFiles(List.of(new JavaSourceCodeFile(className, sourceCode)));
        return getBytecode();
    }

    @Override
    public Map<String, byte[]> compileClasses(Map<String, String> classes) {
        compileToBytecodeFiles(classes.entrySet().stream().map(
                entry -> new JavaSourceCodeFile(entry.getKey(), entry.getValue())
        ).toList());
        return getBytecode();
    }

    @Override
    public Class<?> loadClass(String className) throws ClassNotFoundException {
        if (fileManager.getCompiledClasses().isEmpty())
            throw new IllegalStateException("Compile a class before loading it!");
        ClassLoader classLoader = fileManager.getClassLoader(null);
        return classLoader.loadClass(className);
    }

    @Override
    public List<Class<?>> loadClasses(List<String> classNames) throws ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();
        for (String className : classNames) {
            classes.add(loadClass(className));
        }
        return classes;
    }

    private Map<String, JavaBytecodeFile> compileToBytecodeFiles(List<JavaSourceCodeFile> sourceFiles) {
        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, null, null, sourceFiles);

        if (!task.call()) {
            StringBuilder errors = new StringBuilder("Compilation failed:");
            diagnostics.getDiagnostics().forEach(error -> errors.append("\n").append(error.toString()));
            throw new IllegalArgumentException(errors.toString());
        }
        return fileManager.getCompiledClasses();
    }

    @Override
    public Map<String, byte[]> getBytecode() {
        Map<String, byte[]> bytecode = new LinkedHashMap<>();
        fileManager.getCompiledClasses().forEach((name, bytecodeFile) -> bytecode.put(name, bytecodeFile.getBytes()));
        return bytecode;
    }

    @Override
    public void clearBytecode() {
        fileManager.getCompiledClasses().clear();
    }
}
