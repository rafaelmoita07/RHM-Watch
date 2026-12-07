pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "RHM-WATCH-FACES"
include(":phone", ":wear", ":redphantom", ":carbonrace", ":royalgold", ":marineblue", ":forestgreen", ":titaniumpro", ":pulserunner", ":midnightclassic", ":puretime", ":monoline", ":cyberblue", ":aurora", ":diamondblack", ":fieldops", ":neongrid", ":tacticalpro")
