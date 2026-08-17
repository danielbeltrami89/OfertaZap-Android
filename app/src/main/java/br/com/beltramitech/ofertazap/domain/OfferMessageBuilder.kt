package dev.beltramitech.ofertazap.domain

import dev.beltramitech.ofertazap.data.MercadoLivreItem
import dev.beltramitech.ofertazap.data.AffiliateItem
import dev.beltramitech.ofertazap.data.ShopeeItem
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class OfferMessageBuilder {
    private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    fun buildMessage(
        item: MercadoLivreItem,
        shareUrl: String? = null,
        headline: String? = null,
        footer: String? = null
    ): String {
        val headlineLine = headline?.let { "🔥 $it 🔥" }
        val footerLine = footer?.let { "_${it}_" }
        val priceLine = "✅ por: ${item.price?.let(::formatCurrency) ?: "INSERIR VALOR"}"
        val originalPriceLine = originalPriceLine(item.originalPrice, item.price)
        val linkUrl = shareUrl ?: item.permalink

        return listOfNotNull(
            headlineLine,
            headlineLine?.let { "" },
            "✨ ${limitTitle(item.title).uppercase()}",
            "",
            originalPriceLine,
            priceLine,
            "",
            "🚚 Confira no Mercado Livre",
            "",
            "🛒 $linkUrl",
            footerLine?.let { "" },
            footerLine
        ).joinToString("\n")
    }

    fun buildFallbackMessage(url: String, headline: String? = null, footer: String? = null): String {
        return buildFallbackMessage(
            url = url,
            platformName = ProductPlatform.MercadoLivre.displayName,
            headline = headline,
            footer = footer
        )
    }

    fun buildMessage(
        item: ShopeeItem,
        shareUrl: String? = null,
        headline: String? = null,
        footer: String? = null
    ): String {
        val headlineLine = headline?.let { "🔥 $it 🔥" }
        val footerLine = footer?.let { "_${it}_" }
        val priceLine = item.price?.let { "✅ por: ${formatCurrency(it)}" }
        val originalPriceLine = originalPriceLine(item.originalPrice, item.price)
        val titleLine = item.title?.let { "✨ ${limitTitle(it).uppercase()}" }
        val linkUrl = shareUrl ?: item.permalink

        return listOfNotNull(
            headlineLine,
            headlineLine?.let { "" },
            titleLine,
            titleLine?.let { "" },
            originalPriceLine,
            priceLine,
            priceLine?.let { "" },
            "🚚 Confira na Shopee",
            "",
            "🛒 $linkUrl",
            footerLine?.let { "" },
            footerLine
        ).joinToString("\n")
    }

    fun buildFallbackMessage(
        url: String,
        platformName: String,
        headline: String? = null,
        footer: String? = null
    ): String {
        val headlineLine = headline?.let { "🔥 $it 🔥" }
        val footerLine = footer?.let { "_${it}_" }

        return listOfNotNull(
            headlineLine,
            headlineLine?.let { "" },
            "🚚 Confira ${platformArticle(platformName)} $platformName",
            "",
            "🛒 $url",
            footerLine?.let { "" },
            footerLine
        ).joinToString("\n")
    }

    fun buildMessage(
        item: AffiliateItem,
        platform: ProductPlatform,
        shareUrl: String? = null,
        headline: String? = null,
        footer: String? = null
    ): String {
        val headlineLine = headline?.let { "🔥 $it 🔥" }
        val footerLine = footer?.let { "_${it}_" }
        val priceLine = item.price?.let { "✅ por: ${formatCurrency(it)}" }
        val originalPriceLine = originalPriceLine(item.originalPrice, item.price)
        val titleLine = item.title?.let { "✨ ${limitTitle(it).uppercase()}" }
        val linkUrl = shareUrl ?: item.permalink

        return listOfNotNull(
            headlineLine,
            headlineLine?.let { "" },
            titleLine,
            titleLine?.let { "" },
            originalPriceLine,
            priceLine,
            priceLine?.let { "" },
            "🚚 Confira ${platformArticle(platform)} ${platform.displayName}",
            "",
            "🛒 $linkUrl",
            footerLine?.let { "" },
            footerLine
        ).joinToString("\n")
    }

    private fun platformArticle(platformName: String): String {
        return if (
            platformName.equals("Shopee", ignoreCase = true) ||
            platformName.equals("Amazon", ignoreCase = true) ||
            platformName.equals("loja", ignoreCase = true)
        ) {
            "na"
        } else {
            "no"
        }
    }

    private fun platformArticle(platform: ProductPlatform): String {
        return when (platform) {
            ProductPlatform.Shopee,
            ProductPlatform.Amazon,
            ProductPlatform.Unsupported -> "na"
            ProductPlatform.MercadoLivre,
            ProductPlatform.MagazineLuiza -> "no"
        }
    }

    private fun formatCurrency(value: BigDecimal): String {
        return currencyFormatter.format(value)
    }

    private fun originalPriceLine(originalPrice: BigDecimal?, price: BigDecimal?): String? {
        return if (originalPrice != null && price != null && originalPrice > price) {
            "💰 de: ${formatCurrency(originalPrice)}"
        } else {
            null
        }
    }

    private fun limitTitle(title: String): String {
        val words = title.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size > 10) words.take(10).joinToString(" ") else title
    }
}
