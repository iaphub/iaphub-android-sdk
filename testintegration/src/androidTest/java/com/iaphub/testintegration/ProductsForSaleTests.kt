package com.iaphub.testintegration

import android.util.Log
import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.runBlocking
import net.jodah.concurrentunit.Waiter
import org.junit.Assert.*
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ProductsForSaleTests : IaphubTestCase() {

    @Test
    fun test01_getProductsForSale(): Unit = runBlocking {
        var userFetched = false

        Iaphub.testing.mockNetworkRequest() { _, route, _ ->
            if (route.contains("/user")) {
                userFetched = true
            }
            return@mockNetworkRequest null
        }

        val products = Iaphub.getProductsForSale()
        // Should return the products with no error
        assertEquals(2, products.size)
        assertEquals("consumable", products[0].sku)
        assertEquals(1.99, products[0].price?.toDouble())
        assertEquals("USD", products[0].currency)
        assertEquals("$1.99", products[0].localizedPrice)
        assertEquals("Consumable", products[0].localizedTitle)
        assertEquals("This is a consumable", products[0].localizedDescription)
        assertEquals(true, userFetched)
        // The user should have been cached
        assertNotNull(Iaphub.testing.getFromCache("iaphub_user_a_61718bfd9bf07f0c7d2357d1"))
    }

    @Test
    fun test02_concurrentFetch() {
        val waiter = Waiter()
        var callbackCount = 0
        var requestCount = 0
        // Force refresh
        Iaphub.testing.forceUserRefresh()
        // Mock request fetching user
        Iaphub.testing.mockNetworkRequest() { type, route, _ ->
            if (type == "GET" && route.contains("/user")) {
                requestCount++
            }
            return@mockNetworkRequest null
        }
        // Callback function
        val callback = fun(err: IaphubError?, products: List<Product>?) {
            if (err == null) {
                callbackCount++
            }
            if (callbackCount == 6) {
                waiter.assertEquals(1, requestCount)
                waiter.assertEquals(0, this.errorCount)
                waiter.resume()
            }
        }
        // Execute concurrent fetch
        Iaphub.getProductsForSale(completion = callback)
        Iaphub.getProductsForSale(completion = callback)
        Iaphub.getActiveProducts(completion = callback)
        Iaphub.getActiveProducts(completion = callback)
        Iaphub.getProductsForSale(completion = callback)
        Iaphub.getProductsForSale(completion = callback)
        // Wait waiter
        waiter.await(5000)
    }

}
