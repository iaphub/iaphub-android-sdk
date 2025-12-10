package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import android.util.Log

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class RestoreTests : IaphubTestCase() {

    @Test
    fun test01_restore(): Unit = runBlocking {
        // Mock getPurchases to return a fake purchase
        Iaphub.testing.mockStoreLibraryMethod("getPurchases") { _ ->
            Iaphub.testing.createTestPurchaseList(listOf("test" to "fake_purchase_token_123"))
        }
        // Mock network requests
        Iaphub.testing.mockNetworkRequest() { type, route, params ->
            // Mock user endpoint
            if (type == "GET" && route.contains("/user")) {
                val emptyList: List<Any> = emptyList()
                return@mockNetworkRequest mapOf(
                    "productsForSale" to emptyList,
                    "activeProducts" to emptyList
                )
            }
            // Mock receipt endpoint
            if (route.contains("/receipt")) {
                assertEquals("restore", params["context"])

                val emptyList: List<Any> = emptyList()
                return@mockNetworkRequest mapOf(
                    "status" to "success",
                    "oldTransactions" to emptyList,
                    "newTransactions" to listOf(
                        mapOf(
                            "id" to "5e517bdd0613c16f11e7fae0",
                            "type" to "renewable_subscription",
                            "sku" to "test",
                            "purchase" to "2e517bdd0613c16f11e7faz3",
                            "purchaseDate" to "2020-05-22T01:34:40.462Z",
                            "expirationDate" to "2023-05-22T01:34:40.462Z",
                            "subscriptionState" to "active",
                            "subscriptionPeriodType" to "normal",
                            "isSubscriptionRenewable" to true,
                            "isSubscriptionRetryPeriod" to false,
                            "isSubscriptionGracePeriod" to false,
                            "isSubscriptionPaused" to false,
                            "webhookStatus" to "success"
                        )
                    )
                )
            }
            return@mockNetworkRequest null
        }
        // Run restore
        Iaphub.restore()
        assertEquals(1, processReceiptCount)
        assertEquals(0, errorCount)
    }

}
