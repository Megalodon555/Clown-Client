package net.minecraftforge.fml.relauncher;

/**
 * DEV-ONLY shadow of Forge's Side enum.
 *
 * ForgeGradle 3's mapped dev jar contains a Side enum with an extra BUKKIT value,
 * while NetworkRegistry only initialises channel maps for CLIENT/SERVER - so
 * NetworkRegistry.newChannel NPEs during FML construction in runClient
 * (known FG3 dev-environment issue). The dev classpath puts build output first,
 * so this identical-but-two-value enum shadows the mapped one in runClient only.
 * It is EXCLUDED from the production jar (see build.gradle) - production Forge
 * ships the real two-value Side, and the injector DLL must not embed this class.
 */
public enum Side {
    CLIENT,
    SERVER;

    public boolean isServer() {
        return !this.isClient();
    }

    public boolean isClient() {
        return this == CLIENT;
    }
}
