package net.justmili.dslprops

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

private fun Project.prop(key: String): String =
    root.property(key) as? String ?: error("Missing or non-string Gradle property '$key'")

val Project.root: Project
    get() = rootProject

val Project.modId: String
    get() = prop("mod_id")

val Project.modName: String
    get() = prop("mod_name")

val Project.modVersion: String
    get() = prop("mod_version")

val Project.modDesc: String
    get() = prop("mod_description")

val Project.modLicense: String
    get() = prop("mod_license")

val Project.modAuthor: String
    get() = prop("mod_authors")

val Project.baseName: String
    get() = prop("mod_archives_base_name")

val Project.mcVersion: String
    get() = root.extensions.getByType<VersionCatalogsExtension>()
        .find("libs").get()
        .findVersion("minecraft").get()
        .requiredVersion

fun Project.readChangelogFromBranch(branch: String, path: String): String {
    return try {
        val output = providers.exec {
            workingDir = rootProject.projectDir // `git show <branch>:<path>` resolves the path from the repo root
            commandLine("git", "show", "$branch:$path")
            isIgnoreExitValue = true
        }

        if (output.result.get().exitValue == 0) {
            output.standardOutput.asText.get().trim()
        } else {
            "No changelog found"
        }
    } catch (e: Exception) {
        "No changelog found"
    }
}
