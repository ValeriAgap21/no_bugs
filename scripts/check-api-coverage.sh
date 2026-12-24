#!/bin/bash

set -euo pipefail

COVERAGE_FILE="swagger-coverage-results.json"
MIN_COVERAGE=50

if [ ! -f "$COVERAGE_FILE" ]; then
    echo "ERROR: Coverage file not found: $COVERAGE_FILE"
    exit 1
fi

TOTAL=$(jq -er '.conditionCounter.all' "$COVERAGE_FILE")
COVERED=$(jq -er '.conditionCounter.covered' "$COVERAGE_FILE")

if [[ ! "$TOTAL" =~ ^[0-9]+$ || ! "$COVERED" =~ ^[0-9]+$ ]]; then
    echo "ERROR: Invalid coverage data"
    exit 1
fi

if (( TOTAL == 0 || COVERED > TOTAL )); then
    echo "ERROR: Invalid condition counts"
    exit 1
fi

COVERAGE=$(jq -n \
    --argjson covered "$COVERED" \
    --argjson total "$TOTAL" \
    '$covered / $total * 100')

echo "Total conditions: $TOTAL"
echo "Covered conditions: $COVERED"
printf "API Coverage: %.3f%%\n" "$COVERAGE"
echo "Required coverage: $MIN_COVERAGE%"

if (( COVERED * 100 < TOTAL * MIN_COVERAGE )); then
    echo "Quality Gate FAILED"
    exit 1
fi

echo "Quality Gate PASSED"
exit 0