package com.iaphub

import android.app.Activity
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Suspend extension functions for Iaphub SDK
 *
 * These functions provide coroutine-based alternatives to the callback-based API.
 * They throw exceptions on error instead of returning error objects.
 *
 * Example usage:
 * ```
 * lifecycleScope.launch {
 *     try {
 *         val products = Iaphub.getProductsForSale()
 *         // Handle products
 *     } catch (e: IaphubException) {
 *         // Handle error
 *     }
 * }
 * ```
 */

/**
 * Exception thrown by suspend functions when an Iaphub error occurs
 */
class IaphubException(val error: IaphubError) : Exception(error.message)

/**
 * Get products for sale
 * @return List of products available for sale
 * @throws IaphubException if an error occurs
 */
suspend fun SDK.getProductsForSale(): List<Product> = suspendCancellableCoroutine { continuation ->
    getProductsForSale { err, products ->
        if (err != null) {
            continuation.resumeWithException(IaphubException(err))
        } else {
            continuation.resume(products ?: emptyList())
        }
    }
}

/**
 * Get active products
 * @param includeSubscriptionStates List of subscription states to include
 * @return List of active products
 * @throws IaphubException if an error occurs
 */
suspend fun SDK.getActiveProducts(
    includeSubscriptionStates: List<String> = listOf()
): List<ActiveProduct> = suspendCancellableCoroutine { continuation ->
    getActiveProducts(includeSubscriptionStates) { err, products ->
        if (err != null) {
            continuation.resumeWithException(IaphubException(err))
        } else {
            continuation.resume(products ?: emptyList())
        }
    }
}

/**
 * Buy a product
 * @param activity Android activity
 * @param sku Product SKU to purchase
 * @param prorationMode Proration mode for subscription upgrades/downgrades
 * @param crossPlatformConflict Whether to allow cross-platform conflicts
 * @return Receipt transaction
 * @throws IaphubException if an error occurs
 */
suspend fun SDK.buy(
    activity: Activity,
    sku: String,
    prorationMode: String? = null,
    crossPlatformConflict: Boolean = true
): ReceiptTransaction = suspendCancellableCoroutine { continuation ->
    buy(activity, sku, prorationMode, crossPlatformConflict) { err, transaction ->
        if (err != null) {
            continuation.resumeWithException(IaphubException(err))
        } else if (transaction != null) {
            continuation.resume(transaction)
        } else {
            continuation.resumeWithException(IaphubException(
                IaphubError(IaphubErrorCode.unexpected, message = "Transaction is null")
            ))
        }
    }
}

/**
 * Restore purchases
 * @return Restore response containing new purchases and transferred active products
 * @throws IaphubException if an error occurs
 */
suspend fun SDK.restore(): RestoreResponse = suspendCancellableCoroutine { continuation ->
    restore { err, response ->
        if (err != null) {
            continuation.resumeWithException(IaphubException(err))
        } else if (response != null) {
            continuation.resume(response)
        } else {
            continuation.resumeWithException(IaphubException(
                IaphubError(IaphubErrorCode.unexpected, message = "Restore response is null")
            ))
        }
    }
}

/**
 * Login user
 * @param userId User ID to login
 * @throws IaphubException if an error occurs
 */
suspend fun SDK.login(userId: String): Unit = suspendCancellableCoroutine { continuation ->
    login(userId) { err ->
        if (err != null) {
            continuation.resumeWithException(IaphubException(err))
        } else {
            continuation.resume(Unit)
        }
    }
}

/**
 * Set user tags
 * @param tags Map of tag key-value pairs
 * @throws IaphubException if an error occurs
 */
suspend fun SDK.setUserTags(tags: Map<String, String>): Unit = suspendCancellableCoroutine { continuation ->
    setUserTags(tags) { err ->
        if (err != null) {
            continuation.resumeWithException(IaphubException(err))
        } else {
            continuation.resume(Unit)
        }
    }
}
