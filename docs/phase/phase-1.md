# Phase 1 — Strict Scala 3 model compatibility

status=planned
execution_started=false

Purpose: Strict Scala 3 model compatibility.
Progress: [Phase 1 checklist](phase-1-checklist.md).
This is the producer's own Phase; sm-workflow Phase 6.12 is its consumer.

Planned: 2026-11-09
Consumer: [sm-workflow 6.12-B/C](../../../sm-workflow/docs/phase/phase-6.12.md)
Coordination: [delivery dependencies](../../../sm-workflow/docs/phase/phase-6.12-dependencies.md)

## Scope and ownership

Deliver SLP-MODEL for affected domain ID/value types and a representative
library-target generated consumer. This repository already builds against Core
and uses sbt-cozy with `cozyGenerationTarget := "library"`. Preserve its pure
model boundary and absence of a direct CNCF dependency. Core supplies generic
Eq/identity/collection operations; this project owns model-specific instances
and semantics. SimpleModeler/Cozy own generated output, which is not edited here
by hand.

## Work and acceptance

The [Phase 1 checklist](phase-1-checklist.md) is the completion
ledger. Its existing delivery IDs and acceptance criteria are retained unchanged.

## Dependencies and preservation

B compatibility consumes the bounded strict-output handoff from
[Cozy](../../../cozy/docs/phase/phase-89.md) /
[SimpleModeler](../../../simple-modeler/docs/phase/phase-1.md)
and applicable
[build qualification](../../../sbt-cozy/docs/phase/phase-1.md).
C additionally consumes
[SLP-CORE](../../../goldenport-core/docs/phase/phase-4.md).
Qualify a tiny selected consumer, not a copy of sm-workflow or a generator build
that depends on its own newly generated consumer. Existing host/build dependencies
remain unchanged; return the bounded result before consumer Phase closure.

Preserve existing Phase/checklist states, Goals, Sessions, history, counts and
unrelated work. No execution, publication, implementation dispatch, commit or
synchronization is performed by this plan.
