package com.storepos.app.ui.screens

import com.storepos.app.data.model.Product
import com.storepos.app.data.model.ProductCategory

internal const val CASHIER_OTHER_CATEGORY = "__other__"
internal data class CashierCategoryOption(val key: String, val label: String)

internal fun cashierCategoryOptions(products: List<Product>, categories: List<ProductCategory>): List<CashierCategoryOption> {
    val activeProducts = products.filter { it.isActive }
    val known = categories.filter { it.isActive }.sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))
    val ids = known.map { it.id }.toSet()
    val productIds = activeProducts.map { it.categoryId }.toSet()
    return buildList {
        known.filter { it.id in productIds }.forEach { add(CashierCategoryOption(it.id, it.name)) }
        if (activeProducts.any { it.categoryId !in ids }) add(CashierCategoryOption(CASHIER_OTHER_CATEGORY, "Other items"))
    }
}

internal fun cashierVisibleProducts(
    products: List<Product>, categories: List<ProductCategory>, selected: String?, query: String
): List<Product> {
    val known = categories.filter { it.isActive }.map { it.id }.toSet()
    val term = query.trim()
    return products.filter { p ->
        p.isActive && (selected == null ||
            (selected == CASHIER_OTHER_CATEGORY && p.categoryId !in known) ||
            (selected != CASHIER_OTHER_CATEGORY && p.categoryId == selected)) &&
            (term.isEmpty() || p.name.contains(term, true) || p.sku.contains(term, true) ||
                p.barcode?.contains(term, true) == true || p.brand?.contains(term, true) == true)
    }
}
