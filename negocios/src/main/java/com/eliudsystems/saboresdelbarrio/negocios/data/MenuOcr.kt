package com.eliudsystems.saboresdelbarrio.negocios.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.text.Normalizer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.max
import kotlinx.coroutines.suspendCancellableCoroutine

data class OcrLine(
    val text: String,
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0,
    val blockIndex: Int = 0,
) {
    val centerY: Int get() = (top + bottom) / 2
    val height: Int get() = max(1, bottom - top)
}

object MenuOcrRecognizer {
    suspend fun recognize(
        context: Context,
        uris: List<Uri>,
        existingItems: List<OwnerMenuItem>,
    ): List<ImportedDishDraft> {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val allLines = mutableListOf<OcrLine>()
            uris.take(5).forEachIndexed { pageIndex, uri ->
                val image = InputImage.fromFilePath(context, uri)
                val result = suspendCancellableCoroutine { continuation ->
                    recognizer.process(image)
                        .addOnSuccessListener { text ->
                            if (continuation.isActive) continuation.resume(text)
                        }
                        .addOnFailureListener { error ->
                            if (continuation.isActive) {
                                continuation.resumeWithException(error)
                            }
                        }
                }
                result.textBlocks.forEachIndexed { blockIndex, block ->
                    block.lines.forEach { line ->
                        val box = line.boundingBox
                        allLines += OcrLine(
                            text = line.text,
                            left = box?.left ?: 0,
                            top = (box?.top ?: 0) + pageIndex * 100_000,
                            right = box?.right ?: 0,
                            bottom = (box?.bottom ?: 0) + pageIndex * 100_000,
                            blockIndex = pageIndex * 1_000 + blockIndex,
                        )
                    }
                }
            }
            return MenuOcrParser.parse(allLines, existingItems)
        } finally {
            recognizer.close()
        }
    }
}

object MenuOcrParser {
    private val priceRegex = Regex(
        """(?<!\d)(\$\s*)?(\d{1,4}(?:[.,]\d{2})?)(\s*(?:MXN|pesos))?(?!\d)""",
        RegexOption.IGNORE_CASE,
    )

    private val headings = setOf(
        "menu", "nuestro menu", "entradas", "platillos", "platos fuertes",
        "bebidas", "postres", "antojitos", "tacos", "desayunos", "comidas",
        "cenas", "especialidades", "promociones", "extras", "acompanamientos",
    )

    private data class PriceMatch(
        val range: IntRange,
        val value: Double,
        val hasCurrency: Boolean,
        val hasDecimals: Boolean,
    )

    fun parse(
        rawLines: List<OcrLine>,
        existingItems: List<OwnerMenuItem> = emptyList(),
    ): List<ImportedDishDraft> {
        val lines = rawLines
            .map { it.copy(text = cleanSpaces(it.text)) }
            .filter { it.text.isNotBlank() }
            .sortedWith(compareBy<OcrLine> { it.top }.thenBy { it.left })

        val consumed = mutableSetOf<Int>()
        val drafts = mutableListOf<ImportedDishDraft>()

        lines.forEachIndexed { index, line ->
            if (index in consumed || drafts.size >= 100) return@forEachIndexed
            val prices = findPrices(line.text)
            if (prices.isEmpty()) return@forEachIndexed

            if (prices.size > 1) {
                val baseName = cleanName(line.text.substring(0, prices.first().range.first))
                if (baseName.length >= 2 && !isHeading(baseName)) {
                    prices.forEachIndexed { priceIndex, price ->
                        val labelStart = if (priceIndex == 0) {
                            prices.first().range.first
                        } else {
                            prices[priceIndex - 1].range.last + 1
                        }
                        val label = if (priceIndex == 0) {
                            ""
                        } else {
                            cleanName(line.text.substring(labelStart, price.range.first))
                        }
                        val sizeWords = setOf(
                            "chico", "mediano", "grande", "pequeno",
                            "familiar", "individual",
                        )
                        val baseWords = baseName.split(" ")
                        val name = when {
                            label.isBlank() -> baseName
                            normalized(label) in sizeWords &&
                                normalized(baseWords.last()) in sizeWords ->
                                (baseWords.dropLast(1) + label).joinToString(" ")
                            else -> "$baseName $label"
                        }
                        addDraft(drafts, name, "", price)
                    }
                    consumed += index
                    return@forEachIndexed
                }
            }

            val price = prices.first()
            val before = cleanName(line.text.substring(0, price.range.first))
            val after = cleanName(line.text.substring(price.range.last + 1))

            if (before.length >= 2 && !isHeading(before)) {
                val description = when {
                    after.length in 4..120 -> after
                    else -> descriptionAfter(lines, index, consumed)
                }
                addDraft(drafts, before, description, price)
                consumed += index
                return@forEachIndexed
            }

            // Menús en dos columnas: el nombre y el precio llegan como
            // líneas separadas, pero comparten la misma altura en la foto.
            val nameIndex = lines.indices
                .filter { candidate ->
                    candidate != index &&
                        candidate !in consumed &&
                        findPrices(lines[candidate].text).isEmpty() &&
                        !isHeading(lines[candidate].text) &&
                        lines[candidate].left < line.left &&
                        abs(lines[candidate].centerY - line.centerY) <=
                        max(22, max(lines[candidate].height, line.height))
                }
                .minByOrNull { candidate ->
                    abs(lines[candidate].centerY - line.centerY)
                }

            if (nameIndex != null) {
                val name = cleanName(lines[nameIndex].text)
                if (name.length >= 2) {
                    val description = descriptionAfter(lines, nameIndex, consumed)
                    addDraft(drafts, name, description, price)
                    consumed += index
                    consumed += nameIndex
                }
            }
        }

        val existingKeys = existingItems.map {
            normalized(it.name) to formatPrice(it.price)
        }.toSet()
        val seen = mutableSetOf<Pair<String, String>>()

        return drafts.map { draft ->
            val key = normalized(draft.name) to formatPrice(
                draft.priceText.replace(",", ".").toDoubleOrNull() ?: 0.0,
            )
            when {
                key in existingKeys -> draft.copy(
                    selected = false,
                    warning = "Ya existe en tu menú; no se importará",
                )
                key in seen -> draft.copy(
                    selected = false,
                    warning = "Posible duplicado; no se importará",
                )
                else -> {
                    seen += key
                    draft
                }
            }
        }
    }

    private fun addDraft(
        drafts: MutableList<ImportedDishDraft>,
        name: String,
        description: String,
        price: PriceMatch,
    ) {
        if (name.length < 2 || price.value <= 0.0 || price.value > 99_999.99) return
        drafts += ImportedDishDraft(
            id = drafts.size + 1,
            name = name.take(100),
            description = description.take(120),
            priceText = formatPrice(price.value),
            warning = if (!price.hasCurrency && !price.hasDecimals) {
                "Revisa este precio"
            } else {
                null
            },
        )
    }

    private fun descriptionAfter(
        lines: List<OcrLine>,
        index: Int,
        consumed: MutableSet<Int>,
    ): String {
        val current = lines[index]
        val nextIndex = lines.indices.firstOrNull { candidate ->
            candidate > index &&
                candidate !in consumed &&
                lines[candidate].blockIndex == current.blockIndex &&
                lines[candidate].top >= current.bottom - 4
        } ?: return ""
        val next = lines[nextIndex]
        val text = cleanSpaces(next.text)
        val startsLikeDescription = text.firstOrNull()?.isLowerCase() == true ||
            normalized(text).startsWith("con ") ||
            normalized(text).startsWith("de ") ||
            normalized(text).startsWith("incluye ") ||
            normalized(text).startsWith("porcion ")
        if (
            findPrices(text).isEmpty() &&
            !isHeading(text) &&
            text.length in 8..120 &&
            startsLikeDescription
        ) {
            consumed += nextIndex
            return text
        }
        return ""
    }

    private fun findPrices(text: String): List<PriceMatch> {
        return priceRegex.findAll(text).mapNotNull { match ->
            val rawValue = match.groupValues[2]
            val value = rawValue.replace(",", ".").toDoubleOrNull()
                ?: return@mapNotNull null
            val hasCurrency = match.groupValues[1].contains('$') ||
                match.groupValues[3].isNotBlank()
            val hasDecimals = rawValue.contains('.') || rawValue.contains(',')
            val nearEnd = match.range.last >= text.trimEnd().length - 2
            val plausible = value in 1.0..99_999.99 &&
                (hasCurrency || hasDecimals || (nearEnd && value >= 10.0))
            if (!plausible) {
                null
            } else {
                PriceMatch(match.range, value, hasCurrency, hasDecimals)
            }
        }.toList()
    }

    private fun cleanName(value: String): String {
        return cleanSpaces(value)
            .trim(' ', '-', '–', '—', '•', '*', ':', '.', '_')
            .replace(Regex("""[.·_]{2,}"""), " ")
            .trim()
    }

    private fun cleanSpaces(value: String): String =
        value.replace(Regex("""\s+"""), " ").trim()

    private fun isHeading(value: String): Boolean {
        val normalizedValue = normalized(value)
        if (normalizedValue in headings) return true
        val letters = value.filter { it.isLetter() }
        return letters.length >= 4 &&
            letters.all { it.isUpperCase() } &&
            findPrices(value).isEmpty()
    }

    private fun normalized(value: String): String {
        val withoutAccents = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("""\p{Mn}+"""), "")
        return withoutAccents.lowercase()
            .replace(Regex("""[^a-z0-9]+"""), " ")
            .trim()
    }

    private fun formatPrice(value: Double): String =
        if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", value)
        }
}
