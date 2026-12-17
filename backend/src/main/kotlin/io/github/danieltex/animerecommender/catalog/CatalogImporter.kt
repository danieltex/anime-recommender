package io.github.danieltex.animerecommender.catalog

import io.micronaut.context.annotation.Requires
import io.micronaut.context.annotation.Value
import io.micronaut.context.event.StartupEvent
import io.micronaut.runtime.event.annotation.EventListener
import io.micronaut.serde.ObjectMapper
import io.micronaut.serde.annotation.Serdeable
import jakarta.inject.Singleton
import org.slf4j.LoggerFactory
import java.io.File
import java.io.InputStream
import java.math.BigDecimal
import java.math.RoundingMode

@Serdeable
data class OfflineAnime(
    val sources: List<String> = emptyList(),
    val title: String? = null,
    val type: String = "UNKNOWN",
    val status: String = "UNKNOWN",
    val episodes: Int = 0,
    val animeSeason: Season? = null,
    val picture: String? = null,
    val thumbnail: String? = null,
    val duration: Duration? = null,
    val score: Score? = null,
    val synonyms: List<String> = emptyList(),
    val studios: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
) {
    @Serdeable data class Season(val season: String? = null, val year: Int? = null)
    @Serdeable data class Duration(val value: Int = 0, val unit: String = "SECONDS")
    @Serdeable data class Score(val arithmeticMean: Double? = null)
}

/**
 * Loads anime-offline-database (.jsonl) into the catalog. Works fully offline: by default it
 * imports the bundled sample; point `catalog.import.path` at the full dump to import everything.
 * Idempotent: rows are matched by `source_key`, so re-running updates instead of duplicating.
 */
@Singleton
@Requires(property = "catalog.import.enabled", value = "true")
class CatalogImporter(
    private val repository: AnimeRepository,
    private val mapper: ObjectMapper,
    @Value("\${catalog.import.path:}") private val path: String,
) {
    private val log = LoggerFactory.getLogger(CatalogImporter::class.java)

    @EventListener
    fun onStartup(event: StartupEvent) {
        val count = open().use { import(it) }
        log.info("Catalog import finished: {} animes", count)
    }

    private fun open(): InputStream =
        if (path.isNotBlank()) File(path).inputStream()
        else requireNotNull(javaClass.getResourceAsStream("/fixtures/anime-sample.jsonl")) { "bundled sample missing" }

    fun import(stream: InputStream): Int {
        var count = 0
        stream.bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() && it.contains("\"title\"") && !it.startsWith("{\"\$schema\"") }
                .forEach { line ->
                    val a = mapper.readValue(line, OfflineAnime::class.java)
                    if (a.title != null && a.sources.isNotEmpty()) { upsert(a); count++ }
                }
        }
        return count
    }

    private fun upsert(a: OfflineAnime) {
        val key = a.sources.firstOrNull { "myanimelist.net" in it } ?: a.sources.first()
        val row = Anime(
            id = repository.findBySourceKey(key)?.id,
            sourceKey = key,
            title = a.title!!,
            type = a.type,
            status = a.status,
            episodes = a.episodes,
            season = a.animeSeason?.season,
            seasonYear = a.animeSeason?.year,
            durationSeconds = a.duration?.let { if (it.unit == "SECONDS") it.value else null },
            score = a.score?.arithmeticMean?.let { BigDecimal(it).setScale(2, RoundingMode.HALF_UP) },
            picture = a.picture,
            thumbnail = a.thumbnail,
            synonyms = a.synonyms,
            studios = a.studios,
            tags = a.tags,
            sources = a.sources,
        )
        if (row.id == null) repository.save(row) else repository.update(row)
    }
}
