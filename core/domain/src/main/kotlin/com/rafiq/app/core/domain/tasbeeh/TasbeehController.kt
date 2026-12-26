package com.rafiq.app.core.domain.tasbeeh

/**
 * Connects the screen, the in-memory [TasbeehCounter] and the [TasbeehStore]. It decides when to write and keeps
 * the store's blocking calls off the screen's thread. Pure Kotlin so the timing is tested without a device.
 *
 * Every public function is called on the main thread. [runIo] must run tasks one at a time and in order, so an
 * older batch can never land after a newer one.
 */
class TasbeehController(
    private val store: TasbeehStore,
    private val defaultKey: String,
    private val clock: () -> Long,
    private val newId: () -> String,
    private val runIo: (() -> Unit) -> Unit,
    /** Runs a task on the main thread after a delay and returns a function that cancels it. */
    private val postMain: (delayMillis: Long, task: () -> Unit) -> (() -> Unit),
    private val onError: (Exception) -> Unit,
) {
    private var counter: TasbeehCounter? = null
    private val observers = mutableListOf<(Long?) -> Unit>()

    /** Tile taps that arrived while the stored count was still being read. */
    private var queuedTaps = 0
    private var dirtySince: Long? = null
    private var cancelTimer: (() -> Unit)? = null

    /** Null until the stored state has been read; taps are not accepted before that. */
    val count: Long? get() = counter?.count

    init {
        load()
    }

    /**
     * The screen, the floating window and the tile can all watch at once. A new observer is told the current value
     * at once; the returned function stops it.
     */
    fun observe(observer: (Long?) -> Unit): () -> Unit {
        observers += observer
        observer(count)
        return { observers -= observer }
    }

    /**
     * A tap from the Quick Settings tile. The tile may have just started the process, so a tap that beats the
     * first read is kept rather than dropped, and each one is written at once because the process may be
     * short-lived.
     */
    fun tapAndSave() {
        if (counter == null) {
            queuedTaps++
            return
        }
        tap()
        flush()
    }

    fun tap() {
        val current = counter ?: return
        current.tap()
        notifyObservers()
        val now = clock()
        val since = dirtySince ?: now.also { dirtySince = it }
        schedule(SaveTiming.delayMillis(since, now))
    }

    /** Writes now: the screen is closing or the app is leaving the foreground. */
    fun flush() {
        cancelTimer?.invoke()
        cancelTimer = null
        val current = counter ?: return
        val batch = current.pending() ?: return
        dirtySince = null
        runIo {
            try {
                store.save(batch)
                postMain(0) { current.markSaved(batch) }
            } catch (e: Exception) {
                postMain(0) {
                    onError(e)
                    // The rows stay pending; try again without hammering a store that is failing.
                    if (dirtySince == null) dirtySince = clock()
                    schedule(SaveTiming.MAX_WAIT_MILLIS)
                }
            }
        }
    }

    private fun notifyObservers() {
        // A copy: an observer may stop watching from inside its own call.
        observers.toList().forEach { it(count) }
    }

    private fun schedule(delayMillis: Long) {
        cancelTimer?.invoke()
        cancelTimer = postMain(delayMillis) { flush() }
    }

    /** A failed read never starts from zero: that would overwrite the stored count with the next tap. */
    private fun load() {
        runIo {
            try {
                val stored = store.load(defaultKey)
                postMain(0) {
                    val loaded = TasbeehCounter(stored, clock, newId)
                    counter = loaded
                    val queued = queuedTaps
                    queuedTaps = 0
                    repeat(queued) { loaded.tap() }
                    notifyObservers()
                    if (queued > 0) flush()
                }
            } catch (e: Exception) {
                postMain(0) {
                    onError(e)
                    postMain(SaveTiming.MAX_WAIT_MILLIS) { load() }
                }
            }
        }
    }
}
