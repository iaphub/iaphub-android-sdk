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
class DeviceParamsTests : IaphubTestCase() {

    override fun getOptions(): IaphubTestCaseOptions {
        return IaphubTestCaseOptions(
            appId = "69345816b334869c92d2cee3",
            apiKey = "We4TWSvkbAhPGI0JbMc7QRZEEfmujWAZ"
        )
    }

    @Test
    fun test01_setDeviceParams(): Unit = runBlocking {
        var products = Iaphub.getProductsForSale()
        assertEquals(2, products.size)

        Iaphub.setDeviceParams(mapOf("appVersion" to "2.0.0"))

        products = Iaphub.getProductsForSale()
        assertEquals(1, products.size)
    }

    @Test
    fun test02_deleteDeviceParams(): Unit = runBlocking {
        Iaphub.setDeviceParams(mapOf())

        val productsForSale = Iaphub.getProductsForSale()
        assertEquals(2, productsForSale.size)
    }

}
