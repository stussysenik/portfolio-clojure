#!/bin/bash

set -euo pipefail

echo "=========================================="
echo "OpenSpec Validation Script"
echo "Designer's OS Portfolio"
echo "=========================================="
echo ""

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASS=0
FAIL=0
WARN=0

pass() {
    echo -e "${GREEN}✓${NC} $1"
    PASS=$((PASS + 1))
}

fail() {
    echo -e "${RED}✗${NC} $1"
    FAIL=$((FAIL + 1))
}

warn() {
    echo -e "${YELLOW}⚠${NC} $1"
    WARN=$((WARN + 1))
}

EXPECTED_SPECS=(
    "00-index"
    "00-projectile"
    "01-electric-runtime"
    "02-xtdb-schema"
    "03-frontend-architecture"
    "04-migration-plan"
    "05-backend-architecture"
    "06-wasm-integration"
    "07-threejs-integration"
    "08-garden-css"
    "09-sanity-integration"
    "10-deployment"
    "11-nix-environment"
)

DISCOVERED_SPEC_FILES=()
while IFS= read -r file; do
    DISCOVERED_SPEC_FILES+=("$file")
done < <(find openspec/specs -maxdepth 1 -type f -name '*.md' | sort)

DISCOVERED_CHANGE_FILES=()
while IFS= read -r file; do
    DISCOVERED_CHANGE_FILES+=("$file")
done < <(find openspec/changes -maxdepth 1 -type f -name '*.md' | sort)

echo "📁 Checking file structure..."
echo ""

[[ -d openspec/specs ]] && pass "openspec/specs directory exists" || fail "openspec/specs directory missing"
[[ -d openspec/changes ]] && pass "openspec/changes directory exists" || fail "openspec/changes directory missing"

echo ""
echo "📄 Checking specification files..."
echo ""

for spec in "${EXPECTED_SPECS[@]}"; do
    if [[ -f "openspec/specs/${spec}.md" ]]; then
        pass "Spec ${spec}.md exists"
    else
        fail "Spec ${spec}.md missing"
    fi
done

echo ""
echo "📝 Checking change files..."
echo ""

if [[ ${#DISCOVERED_CHANGE_FILES[@]} -gt 0 ]]; then
    pass "Detected ${#DISCOVERED_CHANGE_FILES[@]} change files"
else
    fail "No change files found in openspec/changes"
fi

for change_file in "${DISCOVERED_CHANGE_FILES[@]}"; do
    change_name="$(basename "$change_file")"
    if [[ "$change_name" =~ ^[0-9]{3}-.*\.md$ ]]; then
        pass "Change ${change_name} follows naming convention"
    else
        fail "Change ${change_name} does not follow 000-name.md naming"
    fi
done

echo ""
echo "📊 Checking content quality..."
echo ""

REQUIRED_SECTIONS=("ID" "Type" "Status" "Summary")

for spec in "${EXPECTED_SPECS[@]}"; do
    file="openspec/specs/${spec}.md"
    if [[ -f "$file" ]]; then
        for section in "${REQUIRED_SECTIONS[@]}"; do
            if grep -q "$section" "$file"; then
                pass "${spec}.md has ${section} section"
            else
                fail "${spec}.md missing ${section} section"
            fi
        done

        if grep -q "Author" "$file" || grep -q "Owners" "$file"; then
            pass "${spec}.md has author/owner section"
        else
            fail "${spec}.md missing author/owner section"
        fi
    fi
done

echo ""
echo "🔗 Checking cross-references..."
echo ""

TOTAL_SPECS=${#DISCOVERED_SPEC_FILES[@]}
SPECS_WITH_REFS=$(grep -l "Related Specs" openspec/specs/*.md | wc -l | tr -d ' ')
SPECS_WITH_CODE=$(grep -l '```clojure' openspec/specs/*.md | wc -l | tr -d ' ')
SPECS_WITH_DIAGRAMS=$(grep -lE '(\+[-]+)|(\|[[:space:]]{2,})|```text' openspec/specs/*.md | wc -l | tr -d ' ')

if [[ "$SPECS_WITH_REFS" -ge 8 ]]; then
    pass "Specs have strong Related Specs coverage (${SPECS_WITH_REFS}/${TOTAL_SPECS})"
else
    warn "Only ${SPECS_WITH_REFS}/${TOTAL_SPECS} specs reference Related Specs"
fi

if [[ "$SPECS_WITH_CODE" -ge 6 ]]; then
    pass "Specs include code examples (${SPECS_WITH_CODE}/${TOTAL_SPECS})"
else
    warn "Only ${SPECS_WITH_CODE}/${TOTAL_SPECS} specs include code examples"
fi

if [[ "$SPECS_WITH_DIAGRAMS" -ge 5 ]]; then
    pass "Specs include architecture diagrams (${SPECS_WITH_DIAGRAMS}/${TOTAL_SPECS})"
else
    warn "Only ${SPECS_WITH_DIAGRAMS}/${TOTAL_SPECS} specs include diagrams"
fi

echo ""
echo "📈 Statistics..."
echo ""

TOTAL_LINES=$(find openspec -name "*.md" -exec cat {} + | wc -l | tr -d ' ')
TOTAL_FILES=$(find openspec -name "*.md" | wc -l | tr -d ' ')

pass "Total documentation: ${TOTAL_LINES} lines"
pass "Total files: ${TOTAL_FILES} markdown files"

echo ""
echo "=========================================="
echo "Validation Summary"
echo "=========================================="
echo -e "${GREEN}Passed: ${PASS}${NC}"
echo -e "${RED}Failed: ${FAIL}${NC}"
echo -e "${YELLOW}Warnings: ${WARN}${NC}"
echo ""

if [[ $FAIL -eq 0 ]]; then
    echo -e "${GREEN}✓ All validations passed!${NC}"
    exit 0
else
    echo -e "${RED}✗ Some validations failed${NC}"
    exit 1
fi
