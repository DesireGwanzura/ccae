# CCAE scoring and decision specification

This is the binding implementation specification for automated CCAE scoring.
Execution and verification create immutable technical observations. The scoring
engine interprets observations against a versioned rubric; decision routing then
applies completeness, thresholds, and critical gates. Tech Lead review records
human judgement separately. CCAE does not use AI and never makes a recruitment
decision.

## Historical model

CCAE maintains distinct, traceable records:

| Record | Purpose |
|---|---|
| Assessment | External assessment case and opaque references |
| Assessment attempt | Candidate submission or permitted resubmission |
| Execution run | Source revision, test-suite version, and environment |
| Observation | Immutable verification, test, assertion, and evidence result |
| Rubric version | Immutable published requirements and scoring policy |
| Scoring revision | Immutable calculation from observations and a rubric |
| Review record | Append-only human decision or manual adjustment |

Changing a priority, inclusion state, threshold, or gate policy creates a new
scoring revision using valid existing observations. A source, test-suite, test
implementation, or relevant execution-environment change requires a new
execution run. Historical observations, runs, scores, and reviews are never
overwritten.

## Configuration and calculation

A rubric version contains competencies, requirements, acceptance criteria,
tests, verification rules, priorities, inclusion state, critical-gate policy,
thresholds, score bands, rounding mode, and algorithm version. Priorities are
P1=5, P2=4, P3=3, P4=2, P5=1; they are weights, not percentages.

Calculations use `BigDecimal`, preserve full precision, and round only for
presentation using the rubric's configured scale and rounding mode.

For weighted assertions:

`testScore = sum(assertionAchievement × assertionWeight) / sum(assertionWeight) × 100`

For included, validly assessed tests of a requirement:

`requirementScore = sum(testScore × testPriorityWeight) / sum(testPriorityWeight)`

For included, validly assessed requirements:

`overallScore = sum(requirementScore × requirementPriorityWeight) / sum(requirementPriorityWeight)`

Excluded items enter neither numerator nor denominator. Unassessed, invalid, and
infrastructure-failed tests never silently become zero. A requirement with no
valid included test is unassessed and is routed by completeness policy.

## Gates, evidence, and review

Critical gates are evaluated separately from the numerical score and may be
scored-and-gated or gated-only. Routing returns explicit outcomes such as
threshold met, threshold not met, critical failure, awaiting review, incomplete,
or infrastructure issue. Platform failures are not candidate failures.

Each scoring revision links to an Evidence Packet: source revision/checksum,
acquisition metadata, rule and test versions/results, environment/log references,
findings, gate outcomes, rubric and algorithm versions, inputs/outputs, and
review records. Large artifacts remain in Document Service.

Manual adjustment is an audited review record containing original automated
score, adjusted score, delta, reason, actor, timestamp, evidence, and required
approval. It cannot alter the automated score.

## Test vectors

The scoring module must test pass/fail/mixed/partial results, priorities,
exclusions, unassessed and infrastructure outcomes, empty denominators, critical
gates, threshold changes, re-score without re-execution, new execution triggers,
reproducibility, precision/rounding, manual adjustments, and historical
preservation using known-input/known-output fixtures.
