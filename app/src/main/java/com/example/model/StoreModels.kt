package com.example.model

enum class StoreProvider {
    MYKET,
    CAFEBAZAAR,
    UNCONFIGURED
}

data class GemShopBoosterOffer(
    val id: String,
    val boosterType: BoosterType?, // null for reward chest
    val gemCost: Int,
    val quantity: Int,
    val isChest: Boolean = false
)

data class RealMoneyProductSpec(
    val sku: String,
    val titleFa: String,
    val titleEn: String,
    val gemAmount: Int,
    val isNonConsumable: Boolean = false,
    val isStarterPack: Boolean = false
)

sealed class BillingResult {
    data class VerifiedPurchase(val sku: String, val purchaseToken: String) : BillingResult()
    data object Cancelled : BillingResult()
    data class Error(val messageKey: String) : BillingResult()
}

/**
 * Clean replaceable billing adapter contract for Myket / CafeBazaar IAB SDKs.
 * Never grants unverified purchases or embeds sample RSA keys.
 */
interface StoreBillingAdapter {
    val provider: StoreProvider
    val isConfigured: Boolean
    fun queryProducts(): List<RealMoneyProductSpec>
    fun purchase(sku: String, onResult: (BillingResult) -> Unit)
    fun restorePurchases(onResult: (List<String>) -> Unit)
}

/**
 * Release-safe default adapter when real store RSA keys and SDK bindings are not yet supplied.
 */
class UnconfiguredStoreBillingAdapter : StoreBillingAdapter {
    override val provider: StoreProvider = StoreProvider.UNCONFIGURED
    override val isConfigured: Boolean = false

    override fun queryProducts(): List<RealMoneyProductSpec> = StoreCatalog.realMoneyPacks

    override fun purchase(sku: String, onResult: (BillingResult) -> Unit) {
        onResult(BillingResult.Error("store_unconfigured"))
    }

    override fun restorePurchases(onResult: (List<String>) -> Unit) {
        onResult(emptyList())
    }
}

object StoreCatalog {
    // Store release settings (populate via secure release build config before publishing)
    const val MYKET_RSA_PUBLIC_KEY = ""
    const val CAFEBAZAAR_RSA_PUBLIC_KEY = ""

    val gemBoosterOffers: List<GemShopBoosterOffer> = listOf(
        GemShopBoosterOffer("boost_moves", BoosterType.EXTRA_MOVES, gemCost = 35, quantity = 1),
        GemShopBoosterOffer("boost_bomb", BoosterType.CRYSTAL_BOMB, gemCost = 55, quantity = 1),
        GemShopBoosterOffer("boost_beam", BoosterType.LIGHT_BEAM, gemCost = 50, quantity = 1),
        GemShopBoosterOffer("boost_rainbow", BoosterType.RAINBOW_CORE, gemCost = 90, quantity = 1),
        GemShopBoosterOffer("boost_shuffle", BoosterType.SHUFFLE, gemCost = 25, quantity = 1),
        GemShopBoosterOffer("reward_chest", boosterType = null, gemCost = 80, quantity = 1, isChest = true)
    )

    val realMoneyPacks: List<RealMoneyProductSpec> = listOf(
        RealMoneyProductSpec("velqora_gems_100", "بسته ۱۰۰ جواهر", "100 Prism Gems", 100),
        RealMoneyProductSpec("velqora_gems_300", "بسته ۳۰۰ جواهر", "300 Prism Gems", 300),
        RealMoneyProductSpec("velqora_gems_700", "بسته ۷۰۰ جواهر", "700 Prism Gems", 700),
        RealMoneyProductSpec("velqora_gems_1500", "بسته ۱۵۰۰ جواهر", "1,500 Prism Gems", 1500),
        RealMoneyProductSpec("velqora_gems_3500", "بسته ۳۵۰۰ جواهر", "3,500 Prism Gems", 3500),
        RealMoneyProductSpec("velqora_starter_pack", "بسته شروع جادویی", "Starter Magic Pack", 250, isStarterPack = true),
        RealMoneyProductSpec("velqora_remove_ads", "حذف دائمی تبلیغات", "Remove Ads Forever", 0, isNonConsumable = true)
    )
}
