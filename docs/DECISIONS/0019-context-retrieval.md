# 0019 - Context retrieval: how the gaps in plan 9 are read

Status: **decided by the owner**, 2026-12-27: the four readings as they are, and the change below. Applies to plan section 9, "Combining several contexts at once", and `core/domain/.../content/ContextRetrieval.kt`.

## Read this way in the code (the plan does not say)

1. **Order of the rules:** label first (prescribed, then general), then "a declared context takes part", then the score, then the unit key. The last one only makes ties repeatable; the plan's type C ordering replaces it when it exists.
2. **The cap:** the general part of a score is limited to 2.6, just below one strong prescribed match (3 x 0.9). The plan asks for a cap and gives no number.
3. **Same item:** variant_of and excerpt_of are followed through chains, so two excerpts of one hadith count as one item.
4. **Certainty of one context:** a tag given twice counts once, at its highest certainty. Within one context a unit counts once, by its strongest row.

## The change to the plan's formula

The plan's single sum lets a weak prescribed match plus capped general matches pass a strong prescribed match. Inside the prescribed label, items are now ordered by their prescribed points, and the general points only break ties.

As implemented, "a declared context takes part" (reading 1, the plan's context priority) still comes before the points. The cap (reading 2) stays; it now only shapes the order among general points.
