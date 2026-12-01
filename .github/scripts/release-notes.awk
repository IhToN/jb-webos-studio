# Keeps the parts of the generated changelog that matter to users of the plugin, for the release notes:
# features, fixes and, from the Build section, the dependency updates (as a section of their own).
# The plugin's "What's New" text keeps the same parts, see build.gradle.kts.
/^### / {
    section = $0
    keep = (section == "### Feature" || section == "### Bug Fixes" || section == "### Performance")
    announced = 0
}
keep { print; next }
# Dependabot starts its commit subjects with "Bump"; the project's own commits are written in lower case.
section == "### Build" && /^- Bump / {
    if (!announced) { print "### Dependencies\n"; announced = 1 }
    print
}
