package com.iaphub.testintegration

import android.content.Context
import android.util.Log
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.launchActivity
import com.iaphub.*

var context: Context? = null

data class IaphubTestCaseOptions(
    val appId: String = "61718bfd9bf07f0c7d2357d1",
    val apiKey: String = "Usaw9viZNrnYdNSwPIFFo7iUxyjK23K3",
    val allowAnonymousPurchase: Boolean = true
)

// Singleton to hold shared test data
object IaphubTestData {
    var currentTestClass: String? = null
    var errorCount = 0
    var userUpdateCount = 0
    var processReceiptCount = 0
    var deferredPurchases: MutableList<ReceiptTransaction> = mutableListOf()

    fun resetForNewClass(testClassName: String) {
        if (currentTestClass != testClassName) {
            currentTestClass = testClassName
            errorCount = 0
            userUpdateCount = 0
            processReceiptCount = 0
            deferredPurchases.clear()
        }
    }
}

// Track which test classes have already been set up
private val setupCompleted = mutableSetOf<String>()

abstract class IaphubTestCase {

    protected val scenario: ActivityScenario<MainActivity> = launchActivity<MainActivity>()
    protected val errorCount: Int
        get() = IaphubTestData.errorCount
    protected val userUpdateCount: Int
        get() = IaphubTestData.userUpdateCount
    protected val processReceiptCount: Int
        get() = IaphubTestData.processReceiptCount
    protected val deferredPurchases: MutableList<ReceiptTransaction>
        get() = IaphubTestData.deferredPurchases

    open fun getOptions(): IaphubTestCaseOptions {
        return IaphubTestCaseOptions()
    }

    open fun getMockedProductDetails(): List<ProductDetails> {
        return listOf(
            ProductDetails(mapOf(
                "sku" to "consumable",
                "price" to 1.99,
                "currency" to "USD",
                "localizedPrice" to "$1.99",
                "localizedTitle" to "Consumable",
                "localizedDescription" to "This is a consumable"
            )),
            ProductDetails(mapOf(
                "sku" to "renewable_subscription",
                "price" to 9.99,
                "currency" to "USD",
                "localizedPrice" to "$9.99",
                "localizedTitle" to "Renewable subscription",
                "localizedDescription" to "This is a renewable subscription"
            ))
        )
    }

    init {
        val testClassName = this::class.java.name

        // Reset data for new test class
        IaphubTestData.resetForNewClass(testClassName)

        if (!setupCompleted.contains(testClassName)) {
            setupCompleted.add(testClassName)

            this.scenario.onActivity { activity: MainActivity ->
                val options = getOptions()
                // Set testing options
                Iaphub.testing.storeLibraryMock = true
                Iaphub.testing.storeReady = true
                Iaphub.testing.storeReadyTimeout = 2000
                Iaphub.testing.lifecycleEvent = false
                Iaphub.testing.logs = false
                Iaphub.testing.mockedProductDetails = getMockedProductDetails()
                Iaphub.testing.mockStoreLibraryMethod("getPurchases") { _ ->
                    emptyList<Any>()
                }
                context = activity
                // Start IAPHUB
                Iaphub.start(context = activity, appId = options.appId, apiKey = options.apiKey, allowAnonymousPurchase = options.allowAnonymousPurchase)
                // Delete cache before starting
                Iaphub.testing.clearCachedUser()
                // Logout in case we were previously logged in
                Iaphub.logout()
                // Reset device params
                Iaphub.setDeviceParams(mapOf())
                // Add listeners
                Iaphub.setOnErrorListener { err ->
                    Log.d("IAPHUB", "-> Error: ${err.message}")
                    IaphubTestData.errorCount++
                }
                Iaphub.setOnUserUpdateListener { ->
                    Log.d("IAPHUB", "-> User update")
                    IaphubTestData.userUpdateCount++
                }
                Iaphub.setOnReceiptListener() { err, receipt ->
                    Log.d("IAPHUB", "-> Process receipt")
                    IaphubTestData.processReceiptCount++
                }
                Iaphub.setOnDeferredPurchaseListener { transaction ->
                    Log.d("IAPHUB", "-> Process deferred purchase")
                    IaphubTestData.deferredPurchases.add(transaction)
                }
                // Reset mock of requests
                Iaphub.testing.mockNetworkRequest(null)
            }
        }
    }

}
