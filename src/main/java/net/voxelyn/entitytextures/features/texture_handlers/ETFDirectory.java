package net.voxelyn.entitytextures.features.texture_handlers;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.ETFManager;
import net.voxelyn.entitytextures.utils.ETFUtils2;
import net.voxelyn.entitytextures.utils.ScopedResourceManagerCache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;

public enum ETFDirectory {
    DOES_NOT_EXIST(null),
    ETF(new String[]{"textures", "etf/random"}),
    OLD_OPTIFINE(new String[]{"textures/entity", "optifine/mob"}),
    OPTIFINE(new String[]{"textures", "optifine/random"}),
    VANILLA(null);

    private final String[] replaceStrings;

    ETFDirectory(String[] replaceStrings) {
        this.replaceStrings = replaceStrings;
    }


    public static HashMap<@NonNull Identifier, @NonNull ETFDirectory> getCache() {
        return ETFManager.getInstance().ETF_DIRECTORY_CACHE;
    }

    @SuppressWarnings("StaticMethodOnlyUsedInOneClass")
    @Nullable
    public static Identifier getDirectoryVersionOf(@Nullable Identifier vanillaIdentifier) {
        if (vanillaIdentifier == null) return null;
        ETFDirectory directory = getDirectoryOf(vanillaIdentifier);
        return switch (directory) {
            case DOES_NOT_EXIST -> null;
            case VANILLA -> vanillaIdentifier;
            default -> getIdentifierAsDirectory(vanillaIdentifier, directory);
            //ETFUtils2.replaceIdentifier(vanillaIdentifier, directory.replaceStrings[0], directory.replaceStrings[1]);
        };
    }

    @NonNull
    public static ETFDirectory getDirectoryOf(@NonNull Identifier vanillaIdentifier) {
        HashMap<@NonNull Identifier, ETFDirectory> cache = getCache();
        var value = cache.get(vanillaIdentifier);
        if (value == null) {
            value = findDirectoryOf(vanillaIdentifier);
            cache.put(vanillaIdentifier, value);
        }
        return value;
        // compute if absent can crash
        //return cache.computeIfAbsent(vanillaIdentifier, ETFDirectory::findDirectoryOf);
    }

    @NonNull
    private static ETFDirectory findDirectoryOf(Identifier vanillaIdentifier) {
        //check already directory'd textures
        String path = vanillaIdentifier.getPath();
        ResourceManager resources = Minecraft.getInstance().getResourceManager();

        if (path.contains("etf/random/entity") && ScopedResourceManagerCache.lookup(resources, vanillaIdentifier).isPresent()) {
            return ETF;
        } else if (path.contains("optifine/random/entity") && ScopedResourceManagerCache.lookup(resources, vanillaIdentifier).isPresent()) {
            return OPTIFINE;
        } else if (path.contains("optifine/mob") && ScopedResourceManagerCache.lookup(resources, vanillaIdentifier).isPresent()) {
            return OLD_OPTIFINE;
        }

        //it is not cached and does not need to be
        //may either be properties or image
        ArrayList<ETFDirectory> foundDirectories = new ArrayList<>();

        if (ScopedResourceManagerCache.lookup(resources, getIdentifierAsDirectory(vanillaIdentifier, VANILLA)).isPresent())
            foundDirectories.add(VANILLA);
        if (ScopedResourceManagerCache.lookup(resources, getIdentifierAsDirectory(vanillaIdentifier, OLD_OPTIFINE)).isPresent())
            foundDirectories.add(OLD_OPTIFINE);
        if (ScopedResourceManagerCache.lookup(resources, getIdentifierAsDirectory(vanillaIdentifier, OPTIFINE)).isPresent())
            foundDirectories.add(OPTIFINE);
        if (ScopedResourceManagerCache.lookup(resources, getIdentifierAsDirectory(vanillaIdentifier, ETF)).isPresent())
            foundDirectories.add(ETF);

        //these are here as these will be 90%+ cases and will be faster
        if (foundDirectories.isEmpty()) {
            return DOES_NOT_EXIST;
        } else if (foundDirectories.size() == 1) {
            return foundDirectories.get(0);
        } else {
            //must be multiple
            //find the one in the highest resource-pack
            HashMap<String, ETFDirectory> resourcePackNames = new HashMap<>();

            for (ETFDirectory directory :
                    foundDirectories) {
                //map result already has internal 0123 order of pack directories ironed out only need to check pack order
                ScopedResourceManagerCache.lookup(resources, getIdentifierAsDirectory(vanillaIdentifier, directory))
                        .ifPresent(value -> resourcePackNames.put(value.sourcePackId(), directory));
            }

            String returnedPack = ETFUtils2.returnNameOfHighestPackFromTheseMultiple(resourcePackNames.keySet().toArray(new String[0]));
            return returnedPack != null ? resourcePackNames.get(returnedPack) : VANILLA;
        }
    }

    @NonNull
    public static Identifier getIdentifierAsDirectory(Identifier identifier, ETFDirectory directory) {
        if (directory.doesReplace()) {
            return ETFUtils2.res(identifier.getNamespace(), identifier.getPath().replace(directory.replaceStrings[0], directory.replaceStrings[1]));
        } else {
            return identifier;
        }
    }

    public boolean doesReplace() {
        return this.replaceStrings != null;
    }


}
