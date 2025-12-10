package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class BillingUnavailableTests : IaphubTestCase() {

    @Test
    fun test01_billingReadyTimeout(): Unit = runBlocking {
        var requestCount = 0

        // Mock billing ready
        Iaphub.testing.storeReady = false
        // Mock network
        Iaphub.testing.mockNetworkRequest() { _, route, _ ->
            if (route.contains("/user") && !route.contains("pricing") && !route.contains("receipt")) {
                requestCount++
            }
            return@mockNetworkRequest null
        }

        // Execute concurrent getProductsForSale calls
        val results = (1..3).map {
            async { Iaphub.getProductsForSale() }
        }

        // Wait for all to complete
        val productLists = results.map { it.await() }

        // Verify all three calls returned empty lists
        productLists.forEach { products ->
            assertEquals(0, products.size)
        }

        assertEquals(1, requestCount)
        assertEquals(0, userUpdateCount)

        // Check products report
        val status = Iaphub.getBillingStatus()
        assertEquals("billing_unavailable", status.error?.code)
        assertEquals("billing_ready_timeout", status.error?.subcode)
        assertEquals(listOf("consumable", "renewable_subscription"), status.filteredProductIds)

        // Check that the products details will be updated when the store is ready
        Iaphub.testing.storeReady = true
        val products = Iaphub.getProductsForSale()

        assertEquals(1, requestCount)
        assertEquals(1, userUpdateCount)
        assertEquals(2, products.size)
        assertEquals("consumable", products[0].sku)
        assertEquals("renewable_subscription", products[1].sku)
    }

    @Test
    fun test02_billingReadyDelayed(): Unit = runBlocking {
        // Mock billing ready
        Iaphub.testing.storeReady = false
        Iaphub.testing.storeReadyTimeout = 10000

        // Execute concurrent getProductsForSale calls
        val results = (1..3).map {
            async { Iaphub.getProductsForSale() }
        }

        // Switch to ready after 2 seconds
        launch {
            delay(2000)
            Iaphub.testing.storeReady = true
            Iaphub.testing.notifyStoreReady()
        }

        // Wait for all to complete
        val productLists = results.map { it.await() }

        // Verify all three calls returned 2 products
        productLists.forEach { products ->
            assertEquals(2, products.size)
        }
    }

}
