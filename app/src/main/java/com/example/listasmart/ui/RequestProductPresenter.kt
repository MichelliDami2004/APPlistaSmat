package com.example.listasmart.ui

import com.example.listasmart.data.ProductRequestSource
import com.example.listasmart.data.RequestProductResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface RequestProductView {

    fun clearErrors()

    fun showNameError()

    fun showBarcodeError()

    fun showBarcodeTaken()

    fun showNotLoggedIn()

    fun showError()

    fun onSubmitted(productName: String)
}

class RequestProductPresenter(
    private val source: ProductRequestSource,
    private val view: RequestProductView,
    private val scope: CoroutineScope,
    private val userIdProvider: () -> String?,
) {

    fun submit(rawBarcode: String, rawName: String, rawBrand: String, rawCategory: String) {
        view.clearErrors()
        val name = rawName.trim()
        val barcode = rawBarcode.trim()

        var valid = true
        if (name.isBlank()) {
            view.showNameError()
            valid = false
        }
        if (barcode.isNotEmpty() && !BARCODE_PATTERN.matches(barcode)) {
            view.showBarcodeError()
            valid = false
        }
        if (!valid) return

        scope.launch {
            val result = try {
                source.request(
                    name = name,
                    brand = rawBrand.trim().ifBlank { null },
                    category = rawCategory.trim().ifBlank { null },
                    barcode = barcode.ifBlank { null },
                    userId = userIdProvider(),
                )
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                RequestProductResult.NetworkError
            }
            when (result) {
                is RequestProductResult.Success -> view.onSubmitted(result.productName)
                RequestProductResult.Conflict -> view.showBarcodeTaken()
                RequestProductResult.NotLoggedIn -> view.showNotLoggedIn()
                RequestProductResult.NetworkError -> view.showError()
            }
        }
    }

    private companion object {
        val BARCODE_PATTERN = Regex("\\d{8,14}")
    }
}
