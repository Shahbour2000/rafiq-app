package com.rafiq.app.core.domain.tasbeeh

/** A clock, a main thread with delayed tasks and a store, all driven by hand. */
internal class FakeEnvironment(var now: Long = 1_000_000L) {
    private class Task(val at: Long, val order: Int, val run: () -> Unit) {
        var cancelled = false
    }

    private val tasks = mutableListOf<Task>()
    private var order = 0
    private var ids = 0

    val store = FakeStore()
    val errors = mutableListOf<Exception>()

    fun newId() = "id-${++ids}"

    fun controller() = TasbeehController(
        store = store,
        defaultKey = "k",
        clock = { now },
        newId = ::newId,
        runIo = { it() },
        postMain = { delay, run ->
            val task = Task(now + delay, order++, run)
            tasks += task
            val cancel: () -> Unit = { task.cancelled = true }
            cancel
        },
        onError = { errors += it },
    )

    /** Moves time forward, running every task that falls due, in order. */
    fun advance(millis: Long) {
        val end = now + millis
        while (true) {
            val next = tasks.filter { !it.cancelled && it.at <= end }
                .minWithOrNull(compareBy<Task> { it.at }.thenBy { it.order }) ?: break
            tasks.remove(next)
            now = maxOf(now, next.at)
            next.run()
        }
        now = end
    }
}

internal class FakeStore(var snapshot: TasbeehSnapshot = TasbeehSnapshot("k")) : TasbeehStore {
    val saved = mutableListOf<TasbeehBatch>()
    var failLoads = 0
    var failSaves = 0

    override fun load(defaultKey: String): TasbeehSnapshot {
        if (failLoads > 0) {
            failLoads--
            throw IllegalStateException("load failed")
        }
        return snapshot
    }

    override fun save(batch: TasbeehBatch) {
        if (failSaves > 0) {
            failSaves--
            throw IllegalStateException("save failed")
        }
        saved += batch
    }

    val lastCount: Long? get() = saved.lastOrNull()?.counters?.single()?.count
}
