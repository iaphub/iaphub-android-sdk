package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ActiveProductsTests : IaphubTestCase() {

    @Test
    fun test01_getActiveProducts(): Unit = runBlocking {
        // Mock request fetching user
        Iaphub.testing.mockNetworkRequest() { type, route, _ ->
            if (type == "GET" && route.contains("/user")) {
                val emptyList: List<Any> = emptyList()

                return@mockNetworkRequest mapOf(
                    "productsForSale" to emptyList,
                    "activeProducts" to listOf(
                        mapOf(
                            "id" to "61781dff9bf07f0c7d32c9a7",
                            "sku" to "renewable_subscription",
                            "type" to "renewable_subscription",
                            "purchase" to "2e517bdd0613c16f11e7faz3",
                            "purchaseDate" to "2021-05-22T01:34:40.462Z",
                            "platform" to "android",
                            "isFamilyShare" to false,
                            "isPromo" to false,
                            "originalPurchase" to "2e517bdd0613c16f11e7fab2",
                            "expirationDate" to "2023-05-22T01:34:40.462Z",
                            "subscriptionState" to "retry_period",
                            "subscriptionPeriodType" to "normal",
                            "isSubscriptionRenewable" to true,
                            "isSubscriptionRetryPeriod" to true,
                            "isSubscriptionGracePeriod" to false,
                            "isSubscriptionPaused" to false
                        ),
                        mapOf(
                            "id" to "61781dff9bf07f0c7d32c9a7",
                            "sku" to "unknown_subscription",
                            "type" to "renewable_subscription",
                            "purchase" to "2e517bdd0613c16f11e7faz4",
                            "purchaseDate" to "2021-06-22T01:34:40.462Z",
                            "platform" to "android",
                            "isFamilyShare" to false,
                            "isPromo" to false,
                            "originalPurchase" to "2e517bdd0613c16f21e5fab1",
                            "expirationDate" to "2023-06-22T01:34:40.462Z",
                            "subscriptionState" to "active",
                            "subscriptionPeriodType" to "grace_period",
                            "isSubscriptionRenewable" to true,
                            "isSubscriptionRetryPeriod" to false,
                            "isSubscriptionGracePeriod" to true,
                            "isSubscriptionPaused" to false
                        ),
                        mapOf(
                            "id" to "21781dff9bf02f0c6d32c5a8",
                            "type" to "renewable_subscription",
                            "purchase" to "6e517bdd0313c56f11e7faz9",
                            "purchaseDate" to "2021-04-22T01:34:40.462Z",
                            "platform" to "ios",
                            "isFamilyShare" to false,
                            "isPromo" to true,
                            "promoCode" to "SPRING",
                            "originalPurchase" to "6e517bdd0313c56f11e7faz9",
                            "expirationDate" to "2023-05-22T01:34:40.462Z",
                            "subscriptionState" to "active",
                            "subscriptionPeriodType" to "normal",
                            "isSubscriptionRenewable" to true,
                            "isSubscriptionPaused" to false
                        )
                    )
                )
            }
            return@mockNetworkRequest null
        }
        // Force refresh
        Iaphub.testing.forceUserRefresh()

        // Get active products
        var products = Iaphub.getActiveProducts()
        assertEquals(2, products.size)
        assertEquals("unknown_subscription", products[0].sku)
        assertEquals("2e517bdd0613c16f21e5fab1", products[0].originalPurchase)
        assertEquals("", products[1].sku)
        assertEquals(true, products[1].isPromo)
        assertEquals("SPRING", products[1].promoCode)
        assertEquals(0, errorCount)

        // Get active products including all states
        products = Iaphub.getActiveProducts(includeSubscriptionStates = listOf("retry_period", "paused"))
        assertEquals(3, products.size)
        assertEquals("renewable_subscription", products[0].sku)
        assertEquals("unknown_subscription", products[1].sku)
        assertEquals("", products[2].sku)
        assertEquals(0, errorCount)
    }

}
