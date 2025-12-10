package com.iaphub.testintegration

import androidx.test.runner.AndroidJUnit4
import com.iaphub.*
import kotlinx.coroutines.runBlocking
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class TagsTests : IaphubTestCase() {

    override fun getOptions(): IaphubTestCaseOptions {
        return IaphubTestCaseOptions(
            appId = "69345816b334869c92d2cee3",
            apiKey = "We4TWSvkbAhPGI0JbMc7QRZEEfmujWAZ"
        )
    }

    @Test
    fun test01_setTags(): Unit = runBlocking {
        var products = Iaphub.getProductsForSale()
        assertEquals(2, products.size)

        Iaphub.setUserTags(mapOf("group" to "1"))
        assertEquals(0, errorCount)
        products = Iaphub.getProductsForSale()

        assertEquals(0, errorCount)
        assertEquals(1, products.size)
    }

    @Test
    fun test02_deleteTags(): Unit = runBlocking {
        Iaphub.setUserTags(mapOf("group" to ""))
        assertEquals(0, errorCount)

        val products = Iaphub.getProductsForSale()
        assertEquals(2, products.size)
    }

}
