# Keeps the sections of the generated changelog that matter to users of the plugin, for the release notes.
# The same sections are kept for the plugin's "What's New" text in build.gradle.kts (userFacingSections).
/^### / { keep = ($0 == "### Feature" || $0 == "### Bug Fixes" || $0 == "### Performance") }
keep
