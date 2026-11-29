package de.minescript_javaclass_loader.mixin;

import de.minescript_javaclass_loader.MinescriptJavaclassLoader;
import net.minescript.common.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(Config.class)
public abstract class ConfigMixin {

    @Shadow
    protected abstract void reportInfo(Consumer<Config.Status> out, String messagePattern, Object... arguments);

    @Shadow
    public abstract String getValue(String name);

    @Inject(
            at = @At("HEAD"),
            method = "setValue",
            cancellable = true
    )
    private void minescriptJavaclassLoader$extendConfigSetter(String name, String value, Consumer<Config.Status> out, CallbackInfo ci) {
        if (name.equals("include_mods_in_class_path")) {
            MinescriptJavaclassLoader.includeModsInClassPath = Boolean.parseBoolean(value);
            this.reportInfo(out, "Setting include_mods_in_class_path to {}", MinescriptJavaclassLoader.includeModsInClassPath);
            ci.cancel();
        }
    }

    @Inject(
            at = @At("HEAD"),
            method = "getValue",
            cancellable = true
    )
    private void minescriptJavaclassLoader$extendConfigGetter(String name, CallbackInfoReturnable<String> cir) {
        if (name.equals("include_mods_in_class_path")) {
            cir.setReturnValue(String.valueOf(MinescriptJavaclassLoader.includeModsInClassPath));
            cir.cancel();
            return;
        }
    }

    @Inject(
            at = @At(value = "TAIL"),
            method = "forEachValue"
    )
    private void minescriptJavaclassLoader$extendConfigIterator(BiConsumer<String, String> consumer, CallbackInfo ci) {
        consumer.accept("include_mods_in_class_path", this.getValue("include_mods_in_class_path"));
    }
}
