package com.rafiq.app.core.domain.content

import com.rafiq.app.core.domain.content.Certainty.DECLARED
import com.rafiq.app.core.domain.content.Certainty.INFERRED
import com.rafiq.app.core.domain.content.Certainty.KNOWN
import com.rafiq.app.core.domain.content.Relation.GENERAL
import com.rafiq.app.core.domain.content.Relation.PRESCRIBED
import org.junit.Assert.assertEquals
import org.junit.Test

/** Plan 9, "Combining several contexts at once". Keys are synthetic: no religious text anywhere. */
class ContextRetrievalTest {
    private fun prescribed(unit: String, tag: String) = TagLink(unit, tag, PRESCRIBED, "ref_$unit")

    private fun general(unit: String, tag: String) = TagLink(unit, tag, GENERAL, null)

    private fun keys(items: List<RetrievedItem>) = items.map { it.unitKey }

    private fun retrieve(
        vararg contexts: Pair<String, Certainty>,
        links: List<TagLink>,
        parents: Map<String, String> = emptyMap(),
        sameText: List<Pair<String, String>> = emptyList(),
        recentlyShown: Set<String> = emptySet(),
        limit: Int = ContextRetrieval.SCREEN_LIMIT,
    ) = ContextRetrieval(links, parents, sameText)
        .retrieve(contexts.map { ActiveContext(it.first, it.second) }, recentlyShown, limit)

    @Test
    fun onlyTaggedItemsComeBack() {
        val links = listOf(general("a", "morning"), general("b", "travel"))
        assertEquals(listOf("a"), keys(retrieve("morning" to KNOWN, links = links)))
        assertEquals(emptyList<String>(), keys(retrieve("evening" to KNOWN, links = links)))
    }

    @Test
    fun prescribedComesBeforeGeneralHoweverManyGeneralMatches() {
        val links = listOf(general("g", "t1"), general("g", "t2"), general("g", "t3"), prescribed("p", "t4"))
        val items = retrieve("t1" to DECLARED, "t2" to DECLARED, "t3" to DECLARED, "t4" to INFERRED, links = links)
        assertEquals(listOf("p", "g"), keys(items))
        assertEquals(listOf(PRESCRIBED, GENERAL), items.map { it.relation })
    }

    @Test
    fun aDeclaredContextOutranksAKnownOneWithinTheSameLabel() {
        val links = listOf(general("known", "t1"), general("known", "t2"), general("declared", "t3"))
        val items = retrieve("t1" to KNOWN, "t2" to KNOWN, "t3" to DECLARED, links = links)
        assertEquals(listOf("declared", "known"), keys(items))
    }

    @Test
    fun scoresAddUpOverContexts() {
        val links = listOf(general("one", "t1"), general("two", "t1"), general("two", "t2"))
        assertEquals(listOf("two", "one"), keys(retrieve("t1" to KNOWN, "t2" to KNOWN, links = links)))
    }

    @Test
    fun generalMatchesAddNoMoreThanTheCap() {
        // Both have the same prescribed match. "capped" has three general ones (30, capped to 26) and
        // "plain" has one of 10 plus two of 9 (28, capped to 26): equal, so the key decides.
        val links = listOf(
            prescribed("b_capped", "p"), general("b_capped", "d1"), general("b_capped", "d2"), general("b_capped", "d3"),
            prescribed("a_plain", "p"), general("a_plain", "d1"), general("a_plain", "k1"), general("a_plain", "k2"),
        )
        val items = retrieve(
            "p" to DECLARED, "d1" to DECLARED, "d2" to DECLARED, "d3" to DECLARED, "k1" to KNOWN, "k2" to KNOWN,
            links = links,
        )
        assertEquals(listOf("a_plain", "b_capped"), keys(items))
    }

    @Test
    fun prescribedPointsDecideBeforeAnyGeneralPoints() {
        // 0019: "b" has the larger sum (18 + 20) but the weaker prescribed match (18 against 30).
        val links = listOf(
            prescribed("a", "p"), prescribed("b", "i"), general("b", "d1"), general("b", "d2"),
        )
        val items = retrieve(
            "p" to DECLARED, "i" to INFERRED, "d1" to DECLARED, "d2" to DECLARED, links = links,
        )
        assertEquals(listOf("a", "b"), keys(items))
    }

    @Test
    fun generalPointsBreakATieBetweenEqualPrescribedMatches() {
        val links = listOf(prescribed("a", "p"), prescribed("b", "p"), general("b", "d"))
        assertEquals(listOf("b", "a"), keys(retrieve("p" to DECLARED, "d" to DECLARED, links = links)))
    }

    @Test
    fun aParentContextIncludesItsChildrenButNotTheReverse() {
        val parents = mapOf("airport" to "journey", "journey" to "travel")
        val links = listOf(general("child", "airport"), general("parent", "travel"))
        assertEquals(listOf("child", "parent"), keys(retrieve("travel" to DECLARED, links = links, parents = parents)))
        assertEquals(listOf("child"), keys(retrieve("airport" to DECLARED, links = links, parents = parents)))
    }

    @Test
    fun aParentLoopDoesNotHang() {
        val links = listOf(general("a", "x"))
        assertEquals(emptyList<String>(), keys(retrieve("z" to KNOWN, links = links, parents = mapOf("x" to "y", "y" to "x"))))
    }

    @Test
    fun anItemAppearsOnceUnderItsStrongestLabelWithItsBasis() {
        val links = listOf(general("a", "distress"), prescribed("a", "morning"))
        val items = retrieve("distress" to DECLARED, "morning" to KNOWN, links = links)
        assertEquals(listOf(RetrievedItem("a", PRESCRIBED, "morning", "ref_a")), items)
    }

    @Test
    fun theExplanationNamesTheMostCertainMatchOfThatLabel() {
        val links = listOf(general("a", "morning"), general("a", "distress"))
        val items = retrieve("morning" to KNOWN, "distress" to DECLARED, links = links)
        assertEquals("distress", items.single().tagKey)
    }

    @Test
    fun variantsAndExcerptsAreOneItem() {
        val links = listOf(general("full", "t"), prescribed("excerpt", "t"), general("variant", "t"))
        // "variant" is related to "excerpt" only through "full".
        val sameText = listOf("excerpt" to "full", "variant" to "full")
        assertEquals(listOf("excerpt"), keys(retrieve("t" to KNOWN, links = links, sameText = sameText)))
    }

    @Test
    fun aRecentlyShownItemIsLeftOutWithItsVariants() {
        val links = listOf(general("a", "t"), general("a2", "t"), general("b", "t"))
        val items = retrieve("t" to KNOWN, links = links, sameText = listOf("a2" to "a"), recentlyShown = setOf("a"))
        assertEquals(listOf("b"), keys(items))
    }

    @Test
    fun atMostFiveOnAScreenAndPrescribedFirst() {
        val links = (1..6).map { general("g$it", "t") } + prescribed("p", "t")
        assertEquals(listOf("p", "g1", "g2", "g3", "g4"), keys(retrieve("t" to KNOWN, links = links)))
        assertEquals(listOf("p"), keys(retrieve("t" to KNOWN, links = links, limit = ContextRetrieval.NOTIFICATION_LIMIT)))
    }

    @Test
    fun aContextGivenTwiceCountsOnceAtItsHighestCertainty() {
        val links = listOf(general("twice", "t1"), general("other", "t2"), general("other", "t3"))
        val items = retrieve("t1" to KNOWN, "t1" to KNOWN, "t1" to KNOWN, "t2" to KNOWN, "t3" to KNOWN, links = links)
        assertEquals(listOf("other", "twice"), keys(items))
    }
}
