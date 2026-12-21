package com.wird.app.data

import com.islamic.core.db.DhikrEntity
import com.islamic.core.db.KnowledgeEntity

private const val SEP = "\u0001"

/** Favorites are stored as self-contained records so favourites/mahfuzat work offline without lookups. */
object Favorites {
    const val DHIKR = "d"
    const val KNOWLEDGE = "k"
    const val DAILY = "h"

    fun prefix(kind: String, id: Int) = "$kind:$id$SEP"

    fun isFavorite(favorites: Set<String>, kind: String, id: Int): Boolean =
        favorites.any { it.startsWith(prefix(kind, id)) }

    fun encodeDhikr(dhikr: DhikrEntity): String = listOf(
        "${DHIKR}:${dhikr.id}",
        dhikr.chapter,
        dhikr.textVocalized,
        dhikr.reference,
        dhikr.virtue,
        dhikr.repeatCount.toString(),
        dhikr.categoryTag,
    ).joinToString(SEP)

    fun decodeDhikr(record: String): DhikrEntity? {
        val p = record.split(SEP)
        if (p.size < 7 || !p[0].startsWith("$DHIKR:")) return null
        val id = p[0].substringAfter(":").toIntOrNull() ?: return null
        return DhikrEntity(
            id = id,
            chapter = p[1],
            categoryTag = p[6],
            textVocalized = p[2],
            textPlain = "",
            reference = p[3],
            repeatCount = p[5].toIntOrNull() ?: 1,
            virtue = p[4],
        )
    }

    fun favoriteDhikr(favorites: Set<String>): List<DhikrEntity> =
        favorites.filter { it.startsWith("$DHIKR:") }.mapNotNull { decodeDhikr(it) }

    fun encodeKnowledge(item: KnowledgeEntity, kind: String = KNOWLEDGE): String = listOf(
        "$kind:${item.id}",
        item.title,
        item.contentVocalized,
        item.authentication,
        item.referenceDetail,
        item.explanation,
        item.chapter,
    ).joinToString(SEP)

    fun decodeKnowledge(record: String): KnowledgeEntity? {
        val p = record.split(SEP)
        if (p.size < 7) return null
        val head = p[0]
        if (!head.startsWith("$KNOWLEDGE:") && !head.startsWith("$DAILY:")) return null
        val id = head.substringAfter(":").toIntOrNull() ?: return null
        return KnowledgeEntity(
            id = id,
            sourceId = 0,
            type = "",
            chapter = p[6],
            title = p[1],
            contentVocalized = p[2],
            contentPlain = "",
            authentication = p[3],
            referenceDetail = p[4],
            explanation = p[5],
        )
    }

    fun favoriteKnowledge(favorites: Set<String>): List<KnowledgeEntity> =
        favorites.filter { it.startsWith("$KNOWLEDGE:") || it.startsWith("$DAILY:") }.mapNotNull { decodeKnowledge(it) }
}
