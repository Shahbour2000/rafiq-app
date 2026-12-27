package com.rafiq.app.core.domain.content

/** How a text relates to a situation (plan 9). Declared in the order the labels are shown. */
enum class Relation(internal val weight: Int) { PRESCRIBED(3), GENERAL(1) }

/**
 * How sure the app is of a context, in tenths. An inference below medium confidence has no value here on
 * purpose: plan 9 does not use it, so it cannot be passed in.
 */
enum class Certainty(internal val tenths: Int) {
    DECLARED(10),

    /** Known from the time, a schedule or a mode. */
    KNOWN(9),

    /** Inferred at medium confidence or above. */
    INFERRED(6),
}

data class ActiveContext(val tagKey: String, val certainty: Certainty)

/** One reviewed `unit_context` row of content.db. [referenceKey] is set on every prescribed row. */
data class TagLink(val unitKey: String, val tagKey: String, val relation: Relation, val referenceKey: String?)

/** A result. [tagKey] and [referenceKey] are the basis of its label, for the explanation line. */
data class RetrievedItem(val unitKey: String, val relation: Relation, val tagKey: String, val referenceKey: String?)

/**
 * Picks the texts that fit the current contexts (plan 9). Only tagged rows can come out; content.db holds
 * reviewed rows only, so nothing unapproved reaches this. Readings of the plan: docs/DECISIONS/0019.
 *
 * @param links the `unit_context` rows.
 * @param parentOf context tag to its parent tag: choosing a parent includes its children.
 * @param sameText pairs related by variant_of or excerpt_of, treated as one item.
 */
class ContextRetrieval(
    private val links: List<TagLink>,
    private val parentOf: Map<String, String>,
    sameText: List<Pair<String, String>>,
) {
    private val roots = HashMap<String, String>()

    init {
        for ((from, to) in sameText) roots[root(from)] = root(to)
    }

    /**
     * @param recentlyShown units shown in the last 24 hours, to leave out of an automatic suggestion. Pass
     *   nothing when the user asked for the screen or scheduled the item.
     */
    fun retrieve(
        contexts: List<ActiveContext>,
        recentlyShown: Set<String> = emptySet(),
        limit: Int = SCREEN_LIMIT,
    ): List<RetrievedItem> {
        // A tag given twice counts once, at its highest certainty.
        val certainty = contexts.groupBy { it.tagKey }.mapValues { (_, same) -> same.minOf { it.certainty } }
        val shown = recentlyShown.mapTo(HashSet(), ::root)
        return links.groupBy { it.unitKey }
            .mapNotNull { (unit, unitLinks) -> score(unit, unitLinks, certainty) }
            .filter { root(it.item.unitKey) !in shown }
            .sortedWith(ORDER)
            .distinctBy { root(it.item.unitKey) }
            .take(limit)
            .map { it.item }
    }

    private fun score(unit: String, unitLinks: List<TagLink>, contexts: Map<String, Certainty>): Scored? {
        // For each context, the strongest row of this unit that it reaches.
        val matches = contexts.mapNotNull { (tag, certainty) ->
            unitLinks.filter { tag in selfAndAncestors(it.tagKey) }
                .minWithOrNull(compareBy<TagLink> { it.relation }.thenBy { it.tagKey })
                ?.let { it to certainty }
        }
        val (basis, _) = matches.minWithOrNull(
            compareBy<Pair<TagLink, Certainty>> { it.first.relation }.thenBy { it.second }.thenBy { it.first.tagKey },
        ) ?: return null
        val points = matches.groupBy({ it.first.relation }, { it.first.relation.weight * it.second.tenths })
            .mapValues { it.value.sum() }
        val general = minOf(points[Relation.GENERAL] ?: 0, GENERAL_CAP_TENTHS)
        return Scored(
            item = RetrievedItem(unit, basis.relation, basis.tagKey, basis.referenceKey),
            declared = matches.any { it.second == Certainty.DECLARED },
            prescribedPoints = points[Relation.PRESCRIBED] ?: 0,
            generalPoints = general,
        )
    }

    private fun selfAndAncestors(tag: String): Set<String> {
        val seen = LinkedHashSet<String>()
        var next: String? = tag
        while (next != null && seen.add(next)) next = parentOf[next]
        return seen
    }

    private fun root(unit: String): String {
        var current = unit
        while (true) current = roots[current]?.takeIf { it != current } ?: return current
    }

    private class Scored(
        val item: RetrievedItem,
        val declared: Boolean,
        val prescribedPoints: Int,
        val generalPoints: Int,
    )

    companion object {
        const val SCREEN_LIMIT = 5
        const val NOTIFICATION_LIMIT = 1

        /** 2.6: below one strong prescribed match (3 x 0.9). A starting value to calibrate (plan 9). */
        private const val GENERAL_CAP_TENTHS = 26

        private val ORDER = compareBy<Scored> { it.item.relation }
            .thenByDescending { it.declared }
            // Prescribed points decide; general points only break a tie between equal ones (0019).
            .thenByDescending { it.prescribedPoints }
            .thenByDescending { it.generalPoints }
            .thenBy { it.item.unitKey }
    }
}
