package com.iaphub

import androidx.annotation.VisibleForTesting
import java.util.Date

@VisibleForTesting(otherwise = VisibleForTesting.PACKAGE_PRIVATE)
class SDKTesting(private val sdk: SDK) {
  // Disable/enable the lifecycle event
  var lifecycleEvent: Boolean? = null
  // Disable/enable the mock of the store library
  var storeLibraryMock: Boolean? = null
  // Disable/enable the store ready state
  var storeReady: Boolean? = null
  // Disable/enable the store ready timeout (default 10s)
  var storeReadyTimeout: Long? = null
  // Disable/enable the product details query timeout (default 20s)
  var productDetailsQueryTimeout: Long? = null
  // Store library method mocks
  var storeLibraryMethodMocks: MutableMap<String, (Any?) -> Any?> = mutableMapOf()
  // Mocked product details
  var mockedProductDetails: List<ProductDetails>? = null
  // Disable/enable logs
  var logs: Boolean? = null
  // Last API request
  var lastApiRequest: NetworkResponse? = null
  // Last API request date
  var lastApiRequestDate: Date? = null

  /**
   * Notify store ready
   */
  fun notifyStoreReady() {
    this.sdk.store?.notifyBillingReady()
  }

  /**
   * Mock network request
   */
  fun mockNetworkRequest(mock: ((String, String, Map<String, Any>) -> Map<String, Any>?)?) {
    this.sdk.user?.api?.network?.mockRequest(mock)
  }

  /**
   * Mock store library method
   */
  fun mockStoreLibraryMethod(methodName: String, mock: ((Any?) -> Any?)?) {
    if (mock == null) {
      this.storeLibraryMethodMocks.remove(methodName)
    } else {
      this.storeLibraryMethodMocks[methodName] = mock
    }
  }

  /**
   * Create test purchase object (for testing)
   */
  internal fun createTestPurchaseObject(sku: String, purchaseToken: String? = null): com.android.billingclient.api.Purchase {
    val token = purchaseToken ?: "fake_purchase_token_${System.currentTimeMillis()}"
    return com.android.billingclient.api.Purchase(
      "{\"purchaseState\": 1, \"acknowledged\": false, \"purchaseToken\": \"${token}\", \"productIds\": [\"${sku}\"]}",
      "fakesignature"
    )
  }

  /**
   * Create test purchase list for mocking (for testing)
   */
  fun createTestPurchaseList(skus: List<Pair<String, String?>>): List<com.android.billingclient.api.Purchase> {
    return skus.map { (sku, token) -> createTestPurchaseObject(sku, token) }
  }

  /**
   * Add test purchase to queue (for testing)
   */
  fun addTestPurchaseToQueue(sku: String) {
    val purchase = createTestPurchaseObject(sku)
    (this.sdk.store as? GooglePlay)?.addPurchaseToQueue(purchase)
  }

  /**
   * Clear cached user
   */
  fun clearCachedUser() {
    Util.setToCache(context=this.sdk.context, key="iaphub_user_a_${this.sdk.appId}", value=null)
    Util.setToCache(context=this.sdk.context, key="iaphub_user_${this.sdk.appId}", value=null)
  }

  /**
   * Force user refresh
   */
  fun forceUserRefresh() {
    this.sdk.user?.resetCache()
  }

  /**
   * Get from cache
   */
  fun getFromCache(key: String): String? {
    return Util.getFromCache(context=this.sdk.context, key=key)
  }

  /**
   * Get app id
   */
  fun getAppId(): String? {
    return this.sdk.appId
  }

  /**
   * Get product for sale by SKU (for testing)
   */
  fun getProductForSale(sku: String): Product? {
    return this.sdk.user?.productsForSale?.firstOrNull { it.sku == sku }
  }

}
