repositories {
    maven("https://repo.momirealms.net/releases/")
}

dependencies {
    compileOnly(project(":crates-api"))
    compileOnly("net.momirealms:craft-engine-core:26.12.2")
    compileOnly("net.momirealms:craft-engine-bukkit:26.12.2")
}
