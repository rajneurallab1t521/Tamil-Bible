pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "TamilBible"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:network")
include(":core:navigation")
include(":domain")
include(":data:preferences")
include(":data:bible")
include(":data:audio")
include(":data:user")
include(":feature:home")
include(":feature:bible")
include(":feature:listen")
include(":feature:search")
include(":feature:library")
include(":feature:voice")
