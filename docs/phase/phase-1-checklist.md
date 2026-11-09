# Phase 1 checklist — Strict Scala 3 model compatibility

status=planned

Plan: [Phase 1](phase-1.md).
Owner: SimpleModeling Model development.
The original delivery IDs and criteria are preserved. All items remain OPEN.

## Stage: Producer delivery

Stage Status:
- Current status: OPEN
- Owner: SimpleModeling Model development
- Update rule: Record actual model compatibility and bounded consumer evidence.
- Closure basis: MODEL-01–MODEL-04 below; no new implementation is assumed.

- [ ] MODEL-01: Identify the actual ID/value types used by selected generated
      and AI consumer examples and their existing Eq/CanEqual/identity support.
      Record a no-change finding when adequate; do not infer missing support
      merely from the absence of an import in a handwritten file.
- [ ] MODEL-02: Compile small generated library output with the accepted strict
      policy and existing model types. Prove valid same-type use and rejection
      of incompatible sibling ID/value use. Fix only demonstrated model-owned
      gaps, retaining serialization and domain identity semantics.
- [ ] MODEL-03: After SLP-CORE, qualify actual safe extensions against selected
      model types, including common-parent/generic Eq widening and absent IDs.
      Do not replace domain identity by payload equality or add broad universal
      CanEqual/Eq just to pass compilation.
- [ ] MODEL-04: Return the qualified no-change or bounded implementation handoff
      with exact Core/model/generator/compiler versions, imports, compile-negative
      and behavioral evidence, review disposition and publication status if needed.
