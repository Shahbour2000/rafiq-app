package com.rafiq.app

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.content.CollectionSummary
import com.rafiq.app.core.domain.content.ContextFacet
import com.rafiq.app.core.domain.content.Library
import com.rafiq.app.core.domain.content.LibraryEntry
import com.rafiq.app.core.domain.content.Relation
import com.rafiq.app.core.domain.content.webAddresses
import com.rafiq.app.core.domain.localizeDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val LIBRARY_OPEN_TAG = "library_open"
const val LIBRARY_COLLECTION_TAG = "library_collection_"
const val LIBRARY_CONTEXT_TAG = "library_context_"
const val LIBRARY_LIST_TAG = "library_list"

/** What is on screen. Read from content.db off the main thread. */
private sealed interface Page {
    data class Index(
        val collections: List<CollectionSummary>,
        val contexts: List<ContextFacet>,
        val attributions: List<String>,
    ) : Page

    data class Entries(val title: String, val entries: List<LibraryEntry>) : Page

    data object Failed : Page
}

/** The Library by occasion and by context (plan 28, Phase 1). Nothing here is stored or counted. */
@Composable
fun LibraryScreen(library: Library) {
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language

    var collection by rememberSaveable { mutableStateOf<String?>(null) }
    var context by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = collection != null || context != null) {
        collection = null
        context = null
    }

    val page by produceState<Page?>(null, library, language, collection, context) {
        // Blank while reading: a few rows from a local file need no spinner.
        value = null
        value = withContext(Dispatchers.IO) { load(library, language, collection, context) }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = RafiqTheme.colors.background) {
        LazyColumn(
            modifier = Modifier
                .safeDrawingPadding()
                .testTag(LIBRARY_LIST_TAG),
            contentPadding = PaddingValues(RafiqTheme.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
        ) {
            when (val shown = page) {
                null -> Unit
                is Page.Index -> index(shown, onCollection = { collection = it }, onContext = { context = it })
                is Page.Entries -> entries(shown, language)
                Page.Failed -> item {
                    Text(text = stringResource(R.string.library_unavailable), style = RafiqTheme.typography.bodyLarge)
                }
            }
        }
    }
}

private fun load(library: Library, language: String, collection: String?, context: String?): Page = try {
    when {
        collection != null -> Page.Entries(
            title = library.collections(language).firstOrNull { it.key == collection }?.title.orEmpty(),
            entries = library.collection(collection, language),
        )

        context != null -> Page.Entries(
            title = library.contexts(language).flatMap { it.tags }.firstOrNull { it.key == context }?.name.orEmpty(),
            entries = library.context(context, language),
        )

        else -> Page.Index(library.collections(language), library.contexts(language), library.attributions())
    }
} catch (e: Exception) {
    // A content.db that cannot be copied or does not match the app must not take the app down.
    Log.e("RafiqLibrary", "content.db could not be read", e)
    Page.Failed
}

private fun LazyListScope.index(page: Page.Index, onCollection: (String) -> Unit, onContext: (String) -> Unit) {
    item { Title(stringResource(R.string.library_title)) }
    if (page.collections.isNotEmpty()) {
        item { Heading(stringResource(R.string.library_by_occasion)) }
        page.collections.forEach { collection ->
            item { Choice(collection.title, LIBRARY_COLLECTION_TAG + collection.key) { onCollection(collection.key) } }
        }
    }
    if (page.contexts.isNotEmpty()) {
        item { Heading(stringResource(R.string.library_by_context)) }
        page.contexts.forEach { facet ->
            item {
                Text(
                    text = facet.name,
                    style = RafiqTheme.typography.bodyMedium,
                    color = RafiqTheme.colors.onSurfaceVariant,
                )
            }
            facet.tags.forEach { tag ->
                item { Choice(tag.name, LIBRARY_CONTEXT_TAG + tag.key) { onContext(tag.key) } }
            }
        }
    }
    if (page.attributions.isNotEmpty()) {
        item { Heading(stringResource(R.string.library_sources_heading)) }
        page.attributions.forEach { line -> item { Attribution(line) } }
    }
}

/** A licence line as stored, with each web address in it opening in the browser. */
@Composable
private fun Attribution(line: String) {
    val link = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
    val text = buildAnnotatedString {
        append(line)
        webAddresses(line).forEach { address ->
            addLink(LinkAnnotation.Url(line.substring(address), link), address.first, address.last + 1)
        }
    }
    Text(
        text = text,
        // The stored line keeps its own reading direction in either interface language.
        style = RafiqTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content),
        color = RafiqTheme.colors.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun LazyListScope.entries(page: Page.Entries, language: String) {
    item { Title(page.title) }
    var shown: Relation? = null
    page.entries.forEach { entry ->
        // Prescribed and general sit under visibly different headings (plan 9). A collection has neither.
        val relation = entry.relation
        if (relation != null && relation != shown) {
            shown = relation
            item {
                Heading(
                    stringResource(
                        if (relation == Relation.PRESCRIBED) {
                            R.string.library_prescribed_heading
                        } else {
                            R.string.library_general_heading
                        },
                    ),
                )
            }
        }
        item { Entry(entry, language) }
    }
}

@Composable
private fun Title(text: String) {
    Text(text = text, style = RafiqTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
private fun Heading(text: String) {
    Text(
        text = text,
        style = RafiqTheme.typography.titleMedium,
        color = RafiqTheme.colors.secondary,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun Choice(label: String, tag: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = RafiqTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = RafiqTheme.spacing.minTouchTarget)
            .padding(vertical = RafiqTheme.spacing.small),
    )
}

/** Arabic first and largest; then, in English, the translation; then the source lines (plan 5 and 9). */
@Composable
private fun Entry(entry: LibraryEntry, language: String) {
    Column(verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.small)) {
        entry.contextName?.let { name ->
            val line = if (entry.relation == Relation.PRESCRIBED) {
                R.string.library_prescribed_line
            } else {
                R.string.library_general_line
            }
            SourceText(stringResource(line, name))
        }
        Text(text = entry.arabic, style = RafiqTheme.arabicText, modifier = Modifier.fillMaxWidth())
        entry.repeat?.let { repeat ->
            val min = localizeDigits(repeat.min.toString(), language)
            val max = localizeDigits(repeat.max.toString(), language)
            Text(
                text = if (repeat.min == repeat.max) {
                    stringResource(R.string.library_repeat, min)
                } else {
                    stringResource(R.string.library_repeat_range, min, max)
                },
                style = RafiqTheme.typography.labelLarge,
            )
        }
        entry.translation?.let { Text(text = it, style = RafiqTheme.typography.bodyLarge) }
        // Source lines are stored data: shown as written, digits included.
        entry.citation?.let { SourceText(it) }
        entry.translationSource?.let { SourceText(it) }
        HorizontalDivider(color = RafiqTheme.colors.outlineVariant)
    }
}

@Composable
private fun SourceText(text: String) {
    Text(text = text, style = RafiqTheme.typography.bodyMedium, color = RafiqTheme.colors.onSurfaceVariant)
}
