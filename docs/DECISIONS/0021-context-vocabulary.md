# 0021 - The starting occasions and context tags

Status: **proposed**, 2026-12-27. Waiting for the owner. Applies to plan section 9 and `content/`.

## Proposed

- **Tags:** the examples in plan section 9's facet table, as five facets. The `state` facet holds only the five codes of decision 0011, so the plan's "fear", "distress" and "seeking reassurance" are not tags.
- **Left out:** the "specific occasion" facet, which has no value yet.
- **Occasions:** the three essential ones of decision 0013, and "after prayer". The five prayers under it come with their content.
- **Timing rule codes:** the same as the occasion key, until the schedule engine of Phase 2 defines them.
- **Names:** the Arabic and English names in `content/contexts.json` are interface wording and need the owner's approval.

## Where the tool and the records differ from plan section 9 (nothing changed here)

- Review states are `pending`, `reviewed`, `rejected`; the plan lists draft, in review, approved, disputed, withdrawn. Withdrawal is needed by Phase 4 (plan 22.12).
- The plan compares each Arabic text with a second independent source. Decision 0014 gives one reviewer plus automated checks and names one source each, and the tool makes no such comparison.

## Needed from the owner before a first text can ship

The tool refuses a reviewed text unless its licence row says cleared, bundling allowed and offline copies allowed. Decision 0014 settles the sources; the values in those fields are his to state.
