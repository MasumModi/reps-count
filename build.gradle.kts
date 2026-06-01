plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

tasks.register("verifyFormatting") {
    group = "verification"
    description = "Checks repository text files for basic formatting issues before CI builds."

    val checkedFiles = fileTree(rootDir) {
        include(
            "**/*.kt",
            "**/*.kts",
            "**/*.xml",
            "**/*.md",
            "**/*.pro",
            "**/*.properties",
            "**/*.yml",
            "**/*.yaml",
        )
        exclude(
            ".git/**",
            ".gradle/**",
            ".idea/**",
            ".kotlin/**",
            "**/build/**",
            "app/schemas/**",
            "stitch_ui/**",
            "AGENTS.md",
        )
    }
    inputs.files(checkedFiles)

    doLast {
        val failures = checkedFiles.files.flatMap { file ->
            val text = file.readText()
            val trailingWhitespace = text
                .lineSequence()
                .withIndex()
                .filter { (_, line) -> line.endsWith(" ") || line.endsWith("\t") }
                .map { (index, _) -> "${file.relativeTo(rootDir)}:${index + 1} has trailing whitespace" }
                .toList()
            val fileFailures = mutableListOf<String>()
            fileFailures += trailingWhitespace
            if (text.contains("\r\n")) {
                fileFailures += "${file.relativeTo(rootDir)} uses CRLF line endings"
            }
            if (text.isNotEmpty() && !text.endsWith("\n")) {
                fileFailures += "${file.relativeTo(rootDir)} must end with a newline"
            }
            fileFailures
        }
        check(failures.isEmpty()) {
            "Formatting verification failed:\n${failures.joinToString(separator = "\n")}"
        }
    }
}
