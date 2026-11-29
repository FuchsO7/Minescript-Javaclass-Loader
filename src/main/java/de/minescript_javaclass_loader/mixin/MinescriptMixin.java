package de.minescript_javaclass_loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.minescript_javaclass_loader.compiler.InMemoryCompiler;
import net.minescript.common.Minescript;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minescript.class)
public class MinescriptMixin {

    @WrapOperation(
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;forName(Ljava/lang/String;)Ljava/lang/Class;"),
            method = "runExternalScriptFunction"
    )
    private static Class<?> minescriptJavaclassLoader$findLoadedClass(String className, Operation<Class<?>> original) throws ClassNotFoundException {
        if (InMemoryCompiler.getInstance().getBytecode().keySet().stream().anyMatch(name -> name.equals(className)))
            return InMemoryCompiler.getInstance().loadClass(className);
        return original.call(className);
    }
}
