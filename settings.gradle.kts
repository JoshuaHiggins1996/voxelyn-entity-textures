// The Voxelyn API and Gradle plugin come from a checkout of the loader repo: next door by default, or wherever
// voxelynDir (gradle.properties or -PvoxelynDir=...) points.
pluginManagement {
    includeBuild(providers.gradleProperty("voxelynDir").getOrElse("../inecraft-modapi") + "/gradle-plugin")
}

rootProject.name = "voxelyn-entity-textures"

includeBuild(providers.gradleProperty("voxelynDir").getOrElse("../inecraft-modapi"))
