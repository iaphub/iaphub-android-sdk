package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UserUpdateTests : IaphubTestCase() {

    @Test
    fun test01_detectUserUpdate(): Unit = runBlocking {
        var productsForSale = Iaphub.getProductsForSale()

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
                            "expirationDate" to "2023-05-22T01:34:40.462Z",
                            "subscriptionState" to "active",
                            "subscriptionPeriodType" to "normal",
                            "isSubscriptionRenewable" to true,
                            "isSubscriptionRetryPeriod" to false,
                            "isSubscriptionGracePeriod" to false,
                            "isSubscriptionPaused" to false
                        )
                    )
                )
            }
            return@mockNetworkRequest null
        }
        // Force refresh
        Iaphub.testing.forceUserRefresh()

        val activeProducts = Iaphub.getActiveProducts()
        productsForSale = Iaphub.getProductsForSale()

        assertEquals(1, activeProducts.size)
        assertEquals(0, productsForSale.size)
        assertEquals("renewable_subscription", activeProducts[0].sku)
        assertEquals(9.99, activeProducts[0].price?.toDouble())
        assertEquals("USD", activeProducts[0].currency)
        assertEquals("$9.99", activeProducts[0].localizedPrice)
        assertEquals("Renewable subscription", activeProducts[0].localizedTitle)
        assertEquals("This is a renewable subscription", activeProducts[0].localizedDescription)
        // Wait for the user update to be triggered (because of dispatchToMain)
        delay(10)
        assertEquals(0, errorCount)
        assertEquals(1, userUpdateCount)
    }

}
