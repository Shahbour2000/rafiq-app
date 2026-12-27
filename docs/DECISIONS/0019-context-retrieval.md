# 0019 - Context retrieval: how the gaps in plan 9 are read

Status: **proposed**, 2026-12-27. Waiting for the owner. Applies to plan section 9, "Combining several contexts at once", and `core/domain/.../content/ContextRetrieval.kt`.

## Read this way in the code (the plan does not say)

1. **Order of the rules:** label first (prescribed, then general), then "a declared context takes part", then the score, then the unit key. The last one only makes ties repeatable; the plan's type C ordering replaces it when it exists.
2. **The cap:** the general part of a score is limited to 2.6, just below one strong prescribed match (3 x 0.9). The plan asks for a cap and gives no number.
3. **Same item:** variant_of and excerpt_of are followed through chains, so two excerpts of one hadith count as one item.
4. **Certainty of one context:** a tag given twice counts once, at its highest certainty. Within one context a unit counts once, by its strongest row.

## Proposed change, not implemented

The plan's formula with a cap still lets a weakly inferred prescribed match (1.8) plus capped general matches (2.6) pass one declared prescribed match (3.0), although the cap is meant to stop many weak matches from doing that. Proposal: inside the prescribed label, order by the prescribed points first and use the general points only to break ties. No cap number is then needed. It replaces the plan's single sum, so it needs the owner's yes. Inferred contexts do not exist before Phase 5, so nothing is affected today.
