plugins {
    id("net.voxelyn.mod")
}

version = providers.gradleProperty("modVersion").get()
group = "net.voxelyn.entitytextures"

tasks.jar {
    archiveBaseName.set("voxelyn-entity-textures")
    from("LICENSE", "NOTICE.md")
}
