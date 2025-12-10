package com.iaphub.testintegration

import android.util.Log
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
class AuthTests : IaphubTestCase() {

    @Test
    fun test01_getUserId() {
        val userId = Iaphub.getUserId()
        assertEquals("a", userId?.split(":")?.get(0))
    }

    @Test
    fun test02_login(): Unit = runBlocking {
        var loginTriggered = false

        // Mock request posting receipt
        Iaphub.testing.mockNetworkRequest() { type, route, params ->
            if (route.contains("/login")) {
                loginTriggered = true
            }
            return@mockNetworkRequest null
        }

        // Login
        Iaphub.login("42")
        assertEquals("42", Iaphub.getUserId())
        assertEquals(false, loginTriggered)
    }

    @Test
    fun test03_logout() {
        Iaphub.logout()
    }

    @Test
    fun test04_logoutAndPurchase(): Unit = runBlocking {
        Iaphub.logout()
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

        var activity: MainActivity? = null
        scenario.onActivity { a: MainActivity -> activity = a }

        var transaction = Iaphub.buy(activity = activity!!, sku = "consumable")
    }

    @Test
    fun test05_loginWithServer(): Unit = runBlocking {
        var loginTriggered = false

        // Mock request posting receipt
        Iaphub.testing.mockNetworkRequest() { type, route, params ->
            if (route.contains("/login")) {
                loginTriggered = true
                assertEquals("42", params["userId"])
            }
            return@mockNetworkRequest null
        }

        // Login
        Iaphub.login("42")
        assertEquals("42", Iaphub.getUserId())
        assertEquals(true, loginTriggered)

        Iaphub.logout()
        loginTriggered = false
        Iaphub.login("43")
        assertEquals(false, loginTriggered)
    }

}
