#!/usr/bin/env bash
# Prints the notes of the next release: one line for each pull request merged since the latest published release,
# taken from its title. Titles follow Conventional Commits, and only what users of the plugin notice is kept:
#
#   feat          -> Added
#   perf          -> Changed
#   fix           -> Fixed
#   build(deps)   -> Dependencies, for the libraries of the plugin (not for GitHub Actions)
#
# Pull requests of any other type (ci, docs, test, refactor, build, chore, ...) get no line, and neither do the
# commits inside a pull request. Prints nothing when there is nothing to tell.
#
# Usage: release-notes.sh [base [head]]   base: tag to start after (default: the latest release), head: default HEAD
# Needs the GitHub CLI, signed in or with GITHUB_TOKEN set.
set -euo pipefail

base="${1:-$(gh api 'repos/{owner}/{repo}/releases/latest' --jq '.tag_name' 2>/dev/null || true)}"
head="${2:-$(git rev-parse HEAD)}"
[ -n "$base" ] || exit 0

# One line per commit: its subject, a tab, and the first line of its body. A merge commit of a pull request reads
# "Merge pull request #1 from owner/branch" with the title as its body; a squashed one reads "title (#1)".
gh api --paginate "repos/{owner}/{repo}/compare/${base}...${head}?per_page=100" \
    --jq '.commits[] | .commit.message | split("\n") | [.[0], (.[2] // "")] | @tsv' |
awk -F'\t' '
    function scope_name(scope) {
        if (scope == "tizen") return "Tizen TV: "
        if (scope == "webos") return "webOS TV: "
        return ""
    }
    function add(section, text) { lines[section] = lines[section] "- " text "\n" }
    {
        number = ""; title = ""; branch = ""
        if (match($1, /^Merge pull request #[0-9]+ from /)) {
            number = $1; sub(/^Merge pull request #/, "", number); sub(/ .*/, "", number)
            branch = $1; sub(/^Merge pull request #[0-9]+ from [^\/]+\//, "", branch)
            title = $2
        } else if (match($1, / \(#[0-9]+\)$/)) {
            number = substr($1, RSTART + 3, RLENGTH - 4)
            title = substr($1, 1, RSTART - 1)
        }
        if (number == "" || !match(title, /^[a-z]+(\([^)]*\))?!?: /)) next

        prefix = substr(title, 1, RLENGTH - 2); text = substr(title, RLENGTH + 1)
        type = prefix; sub(/[(!].*/, "", type)
        scope = ""
        if (match(prefix, /\([^)]*\)/)) scope = substr(prefix, RSTART + 1, RLENGTH - 2)
        text = text " (#" number ")"
        if (scope_name(scope) == "" || type == "build") text = toupper(substr(text, 1, 1)) substr(text, 2)

        if (type == "build" && scope == "deps") {
            if (branch !~ /^dependabot\/github_actions\//) add("Dependencies", text)
        } else if (type == "feat") add("Added", scope_name(scope) text)
        else if (type == "perf") add("Changed", scope_name(scope) text)
        else if (type == "fix") add("Fixed", scope_name(scope) text)
    }
    END {
        count = split("Added Changed Fixed Dependencies", order, " ")
        for (i = 1; i <= count; i++) {
            if (lines[order[i]] == "") continue
            printf "%s### %s\n\n%s", (printed++ ? "\n" : ""), order[i], lines[order[i]]
        }
    }
'
