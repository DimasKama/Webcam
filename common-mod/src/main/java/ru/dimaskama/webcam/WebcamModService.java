package ru.dimaskama.webcam;

import net.minecraft.commands.CommandSourceStack;

import java.util.function.Predicate;

public interface WebcamModService {

    boolean isModLoaded(String modId);

    /**
     * Requirement of the /webcamconfig command node. Since 26.4 vanilla accepts only
     * specific predicate types here (e.g. PermissionProviderCheck), so it is provided by the loader
     */
    Predicate<CommandSourceStack> getWebcamconfigCommandRequirement();

    /**
     * Additionally checked on command execution and suggestion
     */
    boolean checkWebcamconfigCommandPermission(CommandSourceStack commandSource);

}
