package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class BuyTests : IaphubTestCase() {

    @Test
    fun test01_buy(): Unit = runBlocking {
        // Mock request posting receipt
        Iaphub.testing.mockNetworkRequest() { type, route, _ ->
            if (route.contains("/receipt")) {
                val emptyList: List<Any> = emptyList()

                return@mockNetworkRequest mapOf(
                    "status" to "success",
                    "oldTransactions" to emptyList,
                    "newTransactions" to listOf(
                        mapOf(
                            "id" to "5e517bdd0613c16f11e7fae0",
                            "type" to "consumable",
                            "sku" to "consumable",
                            "purchase" to "2e517bdd0613c16f11e7faz2",
                            "purchaseDate" to "2020-05-22T01:34:40.462Z",
                            "webhookStatus" to "success"
                        )
                    )
                )
            }
            return@mockNetworkRequest null
        }
        // Buy product
        var activity: MainActivity? = null
        scenario.onActivity { a: MainActivity -> activity = a }
        val transaction = Iaphub.buy(activity = activity!!, sku = "consumable")

        assertEquals("consumable", transaction.sku)
        assertEquals("$1.99", transaction.localizedPrice)
    }

    @Test
    fun test02_buy_user_conflict(): Unit = runBlocking {
        Iaphub.testing.forceUserRefresh()
        // Mock request posting receipt
        Iaphub.testing.mockNetworkRequest() { type, route, _ ->
            if (type == "GET" && route.contains("/user")) {
                val emptyList: List<Any> = emptyList()

                return@mockNetworkRequest mapOf(
                    "id" to "61781dff9bf07f0c7d32c8b6",
                    "productsForSale" to listOf(
                        mapOf(
                            "id" to "61781dff9bf07f0c7d32c9a7",
                            "sku" to "renewable_subscription",
                            "type" to "renewable_subscription",
                            "subscriptionPeriodType" to "normal"
                        )
                    ),
                    "activeProducts" to emptyList
                )
            } else if (route.contains("/receipt")) {
                val emptyList: List<Any> = emptyList()

                return@mockNetworkRequest mapOf(
                    "status" to "success",
                    "oldTransactions" to emptyList,
                    "newTransactions" to listOf(
                        mapOf(
                            "id" to "5e517bdd0613c16f11e7fae0",
                            "type" to "renewable_subscription",
                            "sku" to "renewable_subscription",
                            "user" to "61781dff9bf07f0c7d32c8b5",
                            "purchase" to "2e517bdd0613c16f11e7fbt1",
                            "purchaseDate" to "2021-05-22T01:34:40.462Z",
                            "expirationDate" to "2031-05-22T01:34:40.462Z",
                            "subscriptionState" to "active",
                            "webhookStatus" to "success"
                        )
                    )
                )
            }
            return@mockNetworkRequest null
        }
        // Buy product
        var activity: MainActivity? = null
        scenario.onActivity { a: MainActivity -> activity = a }

        try {
            Iaphub.buy(activity = activity!!, sku = "renewable_subscription")
            throw AssertionError("Expected IaphubException to be thrown")
        } catch (e: IaphubException) {
            assertEquals("user_conflict", e.error.code)
        }
    }

}
