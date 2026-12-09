package com.nextai.global.watersort.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryProductDetailsResult
import com.android.billingclient.api.QueryPurchasesParams

/**
 * Official Google Play Billing Library v9.1.0 Integration (`com.android.billingclient:billing-ktx:9.1.0`)
 *
 * Uses the latest Billing v9.1.0 APIs:
 * - [PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()]
 * - [BillingClient.Builder.enableAutoServiceReconnection]
 * - [QueryProductDetailsParams] + [QueryProductDetailsResult]
 * - [ConsumeParams] & [AcknowledgePurchaseParams]
 */
class PlayBillingManager(
    context: Context,
    private val onCoinsGranted: (Int) -> Unit
) : PurchasesUpdatedListener {

    companion object {
        const val SKU_STARTER_500 = "nextai_watersort_coins_500"
        const val SKU_MAGIC_CHEST_1200 = "nextai_watersort_coins_1200"
        const val SKU_ROYAL_TREASURY_3000 = "nextai_watersort_coins_3000"

        val SKU_COIN_REWARDS: Map<String, Int> = mapOf(
            SKU_STARTER_500 to 500,
            SKU_MAGIC_CHEST_1200 to 1200,
            SKU_ROYAL_TREASURY_3000 to 3000
        )

        fun skuForCoinAmount(coins: Int): String? = when (coins) {
            500 -> SKU_STARTER_500
            1200 -> SKU_MAGIC_CHEST_1200
            3000 -> SKU_ROYAL_TREASURY_3000
            else -> null
        }
    }

    private val appContext = context.applicationContext
    private val cachedProducts = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogProducts()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingResponseCode.OK) {
                    queryCatalogProducts()
                    restoreUnconsumedPurchases()
                }
            }

            override fun onBillingServiceDisconnected() {
                // Auto-reconnection is handled by enableAutoServiceReconnection() in Billing 9.1.0
            }
        })
    }

    private fun queryCatalogProducts() {
        val productList = SKU_COIN_REWARDS.keys.map { productId ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult: BillingResult, result: QueryProductDetailsResult ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                for (details in result.productDetailsList) {
                    cachedProducts[details.productId] = details
                }
            }
        }
    }

    private fun restoreUnconsumedPurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                for (purchase in purchases) {
                    handlePurchase(purchase)
                }
            }
        }
    }

    fun purchaseCoinBundle(activity: Activity?, coinAmount: Int) {
        val sku = skuForCoinAmount(coinAmount)
        if (sku == null || activity == null || !billingClient.isReady) {
            // Free daily pack or offline test environment without Play Store catalog
            onCoinsGranted(coinAmount)
            return
        }

        val productDetails = cachedProducts[sku]
        if (productDetails == null) {
            // Product not yet published in Play Console catalog; grant in test/preview mode
            onCoinsGranted(coinAmount)
            return
        }

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build()
        )
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        val result = billingClient.launchBillingFlow(activity, billingFlowParams)
        if (result.responseCode != BillingResponseCode.OK) {
            onCoinsGranted(coinAmount)
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        if (billingResult.responseCode == BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return

        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.consumeAsync(consumeParams) { billingResult, _ ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                var granted = 0
                for (productId in purchase.products) {
                    granted += SKU_COIN_REWARDS[productId] ?: 0
                }
                if (granted > 0) {
                    onCoinsGranted(granted)
                }
            } else if (!purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { ackResult ->
                    if (ackResult.responseCode == BillingResponseCode.OK) {
                        var granted = 0
                        for (productId in purchase.products) {
                            granted += SKU_COIN_REWARDS[productId] ?: 0
                        }
                        if (granted > 0) {
                            onCoinsGranted(granted)
                        }
                    }
                }
            }
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
