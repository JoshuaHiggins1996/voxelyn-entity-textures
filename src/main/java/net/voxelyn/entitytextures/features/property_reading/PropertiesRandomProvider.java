package net.voxelyn.entitytextures.features.property_reading;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.ETF;
import net.voxelyn.entitytextures.ETFApi;
import net.voxelyn.entitytextures.ETFException;
import net.voxelyn.entitytextures.features.ETFManager;
import net.voxelyn.entitytextures.utils.ScopedResourceManagerCache;
import net.voxelyn.entitytextures.features.property_reading.properties.RandomProperties;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SimpleIntegerArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;
import net.voxelyn.entitytextures.features.state.ETFState;
import net.voxelyn.entitytextures.features.texture_handlers.ETFDirectory;
import net.voxelyn.entitytextures.utils.ETFLruCache;
import net.voxelyn.entitytextures.utils.ETFUtils2;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public class PropertiesRandomProvider implements ETFApi.ETFVariantSuffixProvider {

    private static final int MAX_LISTED_IN_FILE = 50_000;

    protected final List<RandomPropertyRule> propertyRules;

    protected final ETFLruCache.UUIDBoolean entityCanUpdate = new ETFLruCache.UUIDBoolean();

    protected final @NonNull String packname;

    //protected EntityRandomSeedFunction entityRandomSeedFunction = ETFEntityRenderState::optifineId;

    protected BiConsumer<ETFEntityRenderState, @Nullable RandomPropertyRule> onMeetsRule =
            (entity, rule) -> { };

    private PropertiesRandomProvider(Identifier propertiesFileIdentifier, List<RandomPropertyRule> propertyRules) {
        this.propertyRules = propertyRules;
        this.packname = ScopedResourceManagerCache.lookup(Minecraft.getInstance().getResourceManager(), propertiesFileIdentifier)
                .map(Resource::sourcePackId)
                .orElse("vanilla");
    }

    @Nullable
    public static PropertiesRandomProvider of(Identifier initialPropertiesFileIdentifier, Identifier vanillaIdentifier, String... suffixKeyName) {
        Identifier propertiesFileIdentifier = ETFDirectory.getDirectoryVersionOf(initialPropertiesFileIdentifier);
        if (propertiesFileIdentifier == null) return null;

        try {
            Properties props = ETFUtils2.readAndReturnPropertiesElseNull(propertiesFileIdentifier);
            if (props == null) {
                ETFUtils2.logMessage("Ignoring properties file that was null @ " + propertiesFileIdentifier, false);
                return null;
            }
            if (vanillaIdentifier.getPath().endsWith(".png")) {
                ETFManager.getInstance().grabSpecialProperties(props, vanillaIdentifier, ETFState.state());
            }

            List<RandomPropertyRule> propertyRules = PropertiesRandomProvider.getAllValidPropertyObjects(props, propertiesFileIdentifier, suffixKeyName);
            if (propertyRules.isEmpty()) {
                ETFUtils2.logMessage("Ignoring properties file that failed to load any cases @ " + propertiesFileIdentifier, false);
                return null;
            }

            // assure default return always present
            if (!propertyRules.get(propertyRules.size() - 1).isAlwaysMet()) {
                propertyRules.add(RandomPropertyRule.DEFAULT_RETURN);
            }

            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            String properties = ScopedResourceManagerCache.lookup(resourceManager, propertiesFileIdentifier).map(Resource::sourcePackId).orElse(null);
            String vanillaPack = ScopedResourceManagerCache.lookup(resourceManager, vanillaIdentifier).map(Resource::sourcePackId).orElse(null);

            if (properties != null
                    && properties.equals(ETFUtils2.returnNameOfHighestPackFromTheseTwo(properties, vanillaPack))) {
                return new PropertiesRandomProvider(propertiesFileIdentifier, propertyRules);
            }
        }catch (ETFException etf){
            if (!propertiesFileIdentifier.toString().contains("optifine/cit/")) {
                ETFUtils2.logWarn("Ignoring properties file with problem: " + propertiesFileIdentifier + "\n" + etf, false);
            }
        }catch (Exception e) {
            ETFUtils2.logWarn("Ignoring properties file that caused unexpected Exception: " + propertiesFileIdentifier + "\n" + e, false);
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }
        return null;
    }

    public static List<RandomPropertyRule> getAllValidPropertyObjects(Properties properties, Identifier propertiesFilePath, String... suffixToTest) throws ETFException {

        List<Integer> numbersList = getCaseNumbers(properties.stringPropertyNames());

        validateRuleNumbers(propertiesFilePath, numbersList);

        List<RandomPropertyRule> allRulesOfProperty = new ArrayList<>();
        int listed = 0;
        for (Integer ruleNumber :
                numbersList) {
            // loops through each known number in properties
            // all rule.1 ect should be processed here
            Integer[] suffixesOfRule = getSuffixes(properties, ruleNumber, suffixToTest);
            Integer[] weightsOfRule = getWeights(properties, ruleNumber);

            // many rules with a long list each must not add up either
            listed += (suffixesOfRule == null ? 0 : suffixesOfRule.length) + (weightsOfRule == null ? 0 : weightsOfRule.length);
            if (listed > MAX_LISTED_IN_FILE) {
                throw new ETFException("Too many textures and weights in " + propertiesFilePath);
            }

            // list easier to build
            if (suffixesOfRule != null && suffixesOfRule.length != 0) {
                allRulesOfProperty.add(new RandomPropertyRule(
                        propertiesFilePath.toString(),
                        ruleNumber,
                        suffixesOfRule,
                        weightsOfRule,
                        getSeedOffset(properties, ruleNumber),
                        properties.getProperty("seedSource." + ruleNumber),
                        RandomProperties.getAllRegisteredRandomPropertiesOfIndex(properties, ruleNumber)
                ));
            } else {
                ETFUtils2.logWarn("property number \"" + ruleNumber + ". in file \"" + propertiesFilePath + ". failed to read.");
            }
        }
        return allRulesOfProperty;
    }

    private static int getSeedOffset(Properties props, int num) {
        String seedOffsetStr = props.getProperty("seedOffset." + num);
        if (seedOffsetStr != null) {
            try {
                return Integer.parseInt(seedOffsetStr);
            } catch (NumberFormatException ignored) {}
        }
        return 0;
    }

    private static void validateRuleNumbers(final Identifier propertiesFilePath, final List<Integer> numbersList) {
        if (numbersList.isEmpty()) {
            ETFUtils2.logWarn("Properties file [" + propertiesFilePath + "] contains no rules, this is invalid.", false);
            throw new ETFException("Properties file [" + propertiesFilePath + "] contains no rules, this is invalid.");
        }

        if(numbersList.get(0) < 1){
            ETFUtils2.logWarn("Properties file [" + propertiesFilePath + "] contains rule numbers less than 1, this is invalid.", false);
            throw new ETFException("Properties file [" + propertiesFilePath + "] contains rule numbers less than 1, this is invalid.");
        }

        // send log message if skipping rule numbers
        int last = 0;
        for (Integer i : numbersList) {
            if (i >= last + 10) {
                last = -1;
                break;
            }
            last = i;
        }
        if (last == -1) {
        }
    }

    @NonNull
    private static List<Integer> getCaseNumbers(final Set<String> propIds) {
        Set<Integer> foundRuleNumbers = new HashSet<>();

        // get the foundRuleNumbers we are working with
        for (String str : propIds) {
            String[] split = str.split("\\.");
            if (split.length >= 2 && !split[1].isBlank()) {
                String possibleRuleNumber = split[1].replaceAll("\\D", "");
                if (!possibleRuleNumber.isBlank()) {
                    try {
                        foundRuleNumbers.add(Integer.parseInt(possibleRuleNumber));
                    } catch (NumberFormatException e) {
                    }
                }
            }
        }
        // sort
        return foundRuleNumbers.stream().sorted().toList();
    }

    @Nullable
    private static Integer[] getSuffixes(Properties props, int num, String... suffixToTest) throws ETFException {
        var suffixes = SimpleIntegerArrayProperty.getGenericIntegerList(props, num, suffixToTest);
        // throw if it contains 0 or negatives
        if (suffixes != null) {
            for (Integer suffix : suffixes) {
                if (suffix < 1) {
                    throw new ETFException("Invalid suffix: [" + suffix + "] in " + Arrays.toString(suffixes));
                }
            }
        }
        return suffixes;
    }

    @Nullable
    private static Integer[] getWeights(Properties props, int num) {
        return SimpleIntegerArrayProperty.getGenericIntegerList(props, num, "weights");
    }

    @SuppressWarnings("unused")
    public void setOnMeetsRuleHook(BiConsumer<ETFEntityRenderState, RandomPropertyRule> onMeetsRule) {
        if (onMeetsRule != null)
            this.onMeetsRule = onMeetsRule;
    }

    public @NonNull String getPackName() {//todo check not used by EMF or ESF
        return packname;
    }

    public boolean isHigherPackThan(@Nullable String packNameOther){
        return packname.equals(ETFUtils2.returnNameOfHighestPackFromTheseTwo(packname, packNameOther));
    }

    @Override
    public boolean entityCanUpdate(UUID uuid) {
        return entityCanUpdate.get(uuid);
    }

    @SuppressWarnings("unused")
    @Override
    public Set getAllSuffixes() {
        HashSet allSuffixes = new HashSet();
        for (RandomPropertyRule rule :
                propertyRules) {
            allSuffixes.addAll(rule.getSuffixSet());
        }
        return allSuffixes;
    }

    @Override
    public int size() {
        return propertyRules.size();
    }

    @Override
    public int getSuffixForETFEntity(ETFEntityRenderState entityToBeTested) {
        if (entityToBeTested == null) return 0;
        UUID id = entityToBeTested.uuid();
        boolean entityHasBeenTestedBefore = entityCanUpdate.containsKey(id);

        int result= testEntityAgainstRules(entityToBeTested, entityHasBeenTestedBefore);

        if (!entityHasBeenTestedBefore) {
            // return but capture spawn conditions of first time entity
            // must be done separate to, and after, above method as it sets the entityCanUpdate return
            if (entityCanUpdate.get(id)) {
                for (RandomPropertyRule rule : propertyRules) {
                    // cache entity spawns
                    rule.cacheEntityInitialResultsOfNonUpdatingProperties(entityToBeTested);
                }
            }
        }
        if (result > 0) return result;

        onMeetsRule.accept(entityToBeTested, null);
        return 0;
    }

    private int testEntityAgainstRules(final ETFEntityRenderState entityToBeTested, boolean isUpdate) {
        for (RandomPropertyRule rule : propertyRules) {
            if (rule.doesEntityMeetConditionsOfThisCase(entityToBeTested, isUpdate, entityCanUpdate)) {
                onMeetsRule.accept(entityToBeTested, rule);
                return rule.getVariantSuffixFromThisCase(entityToBeTested);
            }
        }
        return 0;
    }

}
