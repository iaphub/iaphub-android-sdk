package com.iaphub.testintegration

import android.content.Context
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
class DeferredPurchaseTests : IaphubTestCase() {

    @Test
    fun test01_consumeDeferredPurchase(): Unit = runBlocking {
        var requestCount = 0

        // Mock request fetching user
        Iaphub.testing.mockNetworkRequest() { type, route, params ->
            if (type == "GET" && route.contains("/user")) {
                val emptyList: List<Any> = emptyList()
                requestCount++
                assertNull(params["deferredPurchase"] as? String)
                return@mockNetworkRequest mapOf(
                    "productsForSale" to emptyList,
                    "activeProducts" to emptyList
                )
            }
            return@mockNetworkRequest null
        }
        // Force refresh
        Iaphub.testing.forceUserRefresh()
        // Get active products
        Iaphub.getActiveProducts()
        assertEquals(1, requestCount)

        // Disable enableDeferredPurchaseListener option
        Iaphub.start(context = context as Context, appId = "61718bfd9bf07f0c7d2357d1", apiKey = "Usaw9viZNrnYdNSwPIFFo7iUxyjK23K3", enableDeferredPurchaseListener = false)
        // Mock request fetching user
        Iaphub.testing.mockNetworkRequest() { type, route, params ->
            if (type == "GET" && route.contains("/user")) {
                val emptyList: List<Any> = emptyList()
                requestCount++
                assertEquals("false", params["deferredPurchase"] as? String)
                return@mockNetworkRequest mapOf(
                    "productsForSale" to emptyList,
                    "activeProducts" to emptyList
                )
            }
            return@mockNetworkRequest null
        }
        // Refresh user
        Iaphub.testing.forceUserRefresh()
        Iaphub.getActiveProducts()
        assertEquals(2, requestCount)
    }

    @Test
    fun test02_getDeferredPurchaseEvent(): Unit = runBlocking {
        var requestCount = 0

        // Mock request fetching user
        Iaphub.testing.mockNetworkRequest() { type, route, params ->
            if (type == "GET" && route.contains("/user")) {
                val emptyList: List<Any> = emptyList()
                requestCount++
                return@mockNetworkRequest mapOf(
                    "productsForSale" to emptyList,
                    "activeProducts" to emptyList,
                    "events" to listOf(
                        mapOf(
                            "type" to "purchase",
                            "tags" to listOf("deferred"),
                            "transaction" to mapOf(
                                "id" to "21781dff9bf02f0c6d32c5a7",
                                "type" to "consumable",
                                "purchase" to "6e517bdd0313c56f11e7faz8",
                                "purchaseDate" to "2022-06-22T01:34:40.462Z",
                                "platform" to "android",
                                "isFamilyShare" to false,
                                "user" to "21781dff9bf02f0c6d32c4b2",
                                "webhookStatus" to "success"
                            )
                        )
                    )
                )
            }
            return@mockNetworkRequest null
        }
        // Force refresh
        Iaphub.testing.forceUserRefresh()
        // Get active products
        Iaphub.getActiveProducts()
        assertEquals(1, requestCount)
        assertEquals(1, deferredPurchases.size)
        assertEquals("21781dff9bf02f0c6d32c5a7", deferredPurchases[0].id)
    }

}
