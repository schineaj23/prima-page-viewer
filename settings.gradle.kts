plugins {
    // Lets Gradle auto-provision a matching JDK if one isn't installed locally.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "prima-page-viewer"

// The PRImA core libraries, compiled from source as subprojects.
// Each directory under prima/ holds only a build script that points at that source.
include("prima:PrimaBasic")
include("prima:PrimaMaths")
include("prima:PrimaIo")
include("prima:PrimaDla")
