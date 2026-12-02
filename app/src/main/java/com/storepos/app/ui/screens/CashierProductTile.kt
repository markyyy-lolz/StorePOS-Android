package com.storepos.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.storepos.app.data.model.Product
import com.storepos.app.ui.components.money
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

/** Small, bounded, in-memory thumbnail cache; no credentials are sent to image hosts. */
internal class CashierImageCache {
    private val cache = object : LruCache<String, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val slots = Semaphore(3)
    fun cached(url: String): Bitmap? = cache.get(url)
    suspend fun load(url: String): Bitmap? = slots.withPermit {
        cached(url) ?: withContext(Dispatchers.IO) {
            try {
                val address = URL(url)
                if (address.protocol != "https" || address.userInfo != null) return@withContext null
                val connection = address.openConnection() as HttpsURLConnection
                try {
                    connection.instanceFollowRedirects = false
                    connection.connectTimeout = 4000
                    connection.readTimeout = 4000
                    if (connection.responseCode !in 200..299 ||
                        connection.contentLengthLong > 2L * 1024 * 1024) return@withContext null
                    val bytes = connection.inputStream.use { input ->
                        val result = ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var count = input.read(buffer)
                        while (count != -1) {
                            if (result.size() + count > 2 * 1024 * 1024) return@withContext null
                            result.write(buffer, 0, count)
                            count = input.read(buffer)
                        }
                        result.toByteArray()
                    }
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 320) sample *= 2
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size,
                        BitmapFactory.Options().apply { inSampleSize = sample })
                        ?.also { cache.put(url, it) }
                } finally {
                    connection.disconnect()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
    }
}

@Composable
internal fun CashierProductTile(product: Product, cache: CashierImageCache, online: Boolean,
    enabled: Boolean, onClick: () -> Unit) {
    val url = product.imageUrl?.trim().orEmpty()
    val bitmap by produceState<Bitmap?>(initialValue = null, url, online, cache) {
        value = if (url.isNotBlank()) cache.cached(url) else null
        if (value == null && online && url.isNotBlank()) value = cache.load(url)
    }
    val lowStock = product.trackStock && product.stockQuantity <= product.reorderLevel
    OutlinedCard(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(shape = RoundedCornerShape(9.dp), color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(78.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    val loaded = bitmap
                    if (loaded != null) {
                        Image(loaded.asImageBitmap(), contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(3.dp), contentScale = ContentScale.Fit)
                    } else {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                    }
                }
            }
            Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(product.sku, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val stock = if (!product.trackStock) "Stock not tracked" else
                java.text.NumberFormat.getNumberInstance(java.util.Locale.US).apply { maximumFractionDigits = 3 }
                    .format(product.stockQuantity) + " " + product.unit + " in stock"
            Text(stock, style = MaterialTheme.typography.bodySmall,
                color = if (lowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(money(product.sellingPrice), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp))
            }
        }
    }
}
