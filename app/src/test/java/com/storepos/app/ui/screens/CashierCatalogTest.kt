package com.storepos.app.ui.screens

import com.storepos.app.data.model.Product
import com.storepos.app.data.model.ProductCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class CashierCatalogTest {
    private val categories = listOf(
        ProductCategory("drinks", "shop", "Beverages", sortOrder = 2),
        ProductCategory("snacks", "shop", "Snacks", sortOrder = 1)
    )
    private val products = listOf(
        Product("water", "shop", categoryId = "drinks", sku = "W01", barcode = "123456", name = "Water"),
        Product("chips", "shop", categoryId = "snacks", sku = "C01", name = "Chips", brand = "Crunch"),
        Product("other", "shop", sku = "O01", name = "Other"),
        Product("unknown", "shop", categoryId = "unavailable", sku = "U01", name = "Unknown"),
        Product("inactive", "shop", categoryId = "drinks", sku = "I01", name = "Inactive", isActive = false)
    )
    @Test fun categoryOptionsAreOrderedAndUnknownProductsStayReachable() {
        assertEquals(listOf("snacks", "drinks", CASHIER_OTHER_CATEGORY), cashierCategoryOptions(products, categories).map { it.key })
        assertEquals(listOf("other", "unknown"), cashierVisibleProducts(products, categories, CASHIER_OTHER_CATEGORY, "").map { it.id })
    }
    @Test fun categoryAndSearchCombineAndExcludeInactiveProducts() {
        assertEquals(listOf("water"), cashierVisibleProducts(products, categories, "drinks", " 123456 ").map { it.id })
        assertEquals(emptyList<String>(), cashierVisibleProducts(products, categories, "snacks", "123456").map { it.id })
        assertEquals(listOf("chips"), cashierVisibleProducts(products, categories, null, "crunch").map { it.id })
        assertEquals(listOf("water", "chips", "other", "unknown"), cashierVisibleProducts(products, categories, null, "").map { it.id })
    }
}
