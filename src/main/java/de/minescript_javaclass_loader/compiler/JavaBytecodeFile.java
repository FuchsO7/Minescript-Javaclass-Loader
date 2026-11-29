package de.minescript_javaclass_loader.compiler;

import javax.tools.SimpleJavaFileObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

public class JavaBytecodeFile extends SimpleJavaFileObject {
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final String name;

    public JavaBytecodeFile(String name) {
        super(URI.create("bytes:///" + name.replace('.', '/') + Kind.CLASS.extension), Kind.CLASS);
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public InputStream openInputStream() {
        return new ByteArrayInputStream(getBytes());
    }

    @Override
    public OutputStream openOutputStream() {
        return bytes;
    }

    public byte[] getBytes() {
        return bytes.toByteArray();
    }
}
