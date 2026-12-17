package io.github.danieltex.animerecommender.catalog

import io.micronaut.data.annotation.GeneratedValue
import io.micronaut.data.annotation.Id
import io.micronaut.data.annotation.MappedEntity
import io.micronaut.data.annotation.TypeDef
import io.micronaut.data.model.DataType
import io.micronaut.serde.annotation.Serdeable
import java.math.BigDecimal

@Serdeable
@MappedEntity("anime")
data class Anime(
    @field:Id @field:GeneratedValue val id: Long? = null,
    val sourceKey: String,
    val title: String,
    val type: String,
    val status: String,
    val episodes: Int = 0,
    val season: String? = null,
    val seasonYear: Int? = null,
    val durationSeconds: Int? = null,
    val score: BigDecimal? = null,
    val picture: String? = null,
    val thumbnail: String? = null,
    @field:TypeDef(type = DataType.JSON) val synonyms: List<String> = emptyList(),
    @field:TypeDef(type = DataType.JSON) val studios: List<String> = emptyList(),
    @field:TypeDef(type = DataType.JSON) val tags: List<String> = emptyList(),
    @field:TypeDef(type = DataType.JSON) val sources: List<String> = emptyList(),
)
