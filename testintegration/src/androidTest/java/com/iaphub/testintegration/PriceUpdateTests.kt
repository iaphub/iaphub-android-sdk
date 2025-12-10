package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.util.Date

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PriceUpdateTests : IaphubTestCase() {

    @Test
    fun test01_priceUpdate(): Unit = runBlocking {
      var date1 = Date()

      // Get products for sale (first fetch)
      var products = Iaphub.getProductsForSale()
      var product = products.firstOrNull { it.sku == "renewable_subscription" }
      assertNotNull(product)
      assertEquals(9.99, product?.price?.toDouble())
      assertEquals("$9.99", product?.localizedPrice)
      assertTrue(Iaphub.testing.lastApiRequest?.url?.contains("/user") == true)
      assertTrue((Iaphub.testing.lastApiRequestDate?.time ?: 0) > date1.time)

      // Simulate a "Stale" Cache / Price Change
      // We manually modify the cached product's price to $4.99.
      // This simulates a scenario where the object in memory has an old price,
      // and we want to verify if the next fetch updates it to the "current" GooglePlay price ($9.99).
      val productForSale = Iaphub.testing.getProductForSale("renewable_subscription")
      productForSale?.price = 4.99
      productForSale?.localizedPrice = "$4.99"

      // Reset the cache to force refresh
      Iaphub.testing.forceUserRefresh()

      // Refresh (should get 304 Not Modified from server, but prices should update from GooglePlay)
      var date2 = Date()
      products = Iaphub.getProductsForSale()
      assertTrue(Iaphub.testing.lastApiRequest?.url?.contains("/user") == true)
      assertEquals(304, Iaphub.testing.lastApiRequest?.statusCode)
      assertTrue((Iaphub.testing.lastApiRequestDate?.time ?: 0) > date2.time)

      // Check the price is still correct after refresh
      product = products.firstOrNull { it.sku == "renewable_subscription" }
      assertNotNull(product)
      assertEquals(9.99, product?.price?.toDouble())
      assertEquals("$9.99", product?.localizedPrice)
    }

}
