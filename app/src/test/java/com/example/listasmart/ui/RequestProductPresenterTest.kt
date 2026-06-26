package com.example.listasmart.ui

import com.example.listasmart.data.ProductRequestSource
import com.example.listasmart.data.RequestProductResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RequestProductPresenterTest {

    private class RecordingView : RequestProductView {
        var clearedErrors = false
        var nameError = false
        var barcodeError = false
        var barcodeTaken = false
        var notLoggedIn = false
        var errorShown = false
        var submittedName: String? = null

        override fun clearErrors() { clearedErrors = true }
        override fun showNameError() { nameError = true }
        override fun showBarcodeError() { barcodeError = true }
        override fun showBarcodeTaken() { barcodeTaken = true }
        override fun showNotLoggedIn() { notLoggedIn = true }
        override fun showError() { errorShown = true }
        override fun onSubmitted(productName: String) { submittedName = productName }
    }

    private class FakeSource(
        private val result: RequestProductResult? = null,
    ) : ProductRequestSource {
        var calls = 0
        var lastName: String? = null
        var lastBrand: String? = null
        var lastCategory: String? = null
        var lastBarcode: String? = null
        var lastUserId: String? = null

        override suspend fun request(
            name: String,
            brand: String?,
            category: String?,
            barcode: String?,
            userId: String?,
        ): RequestProductResult {
            calls++
            lastName = name
            lastBrand = brand
            lastCategory = category
            lastBarcode = barcode
            lastUserId = userId
            return result ?: RequestProductResult.Success(name)
        }
    }

    private val view = RecordingView()

    @Test
    fun `solicitacao valida envia e confirma`() = runTest {
        val source = FakeSource()
        RequestProductPresenter(source, view, this) { "u1" }
            .submit("7891234567890", "Arroz Premium 5kg", "Premium", "Alimentos")
        advanceUntilIdle()

        assertTrue(view.clearedErrors)
        assertEquals("Arroz Premium 5kg", view.submittedName)
        assertEquals("Arroz Premium 5kg", source.lastName)
        assertEquals("Premium", source.lastBrand)
        assertEquals("Alimentos", source.lastCategory)
        assertEquals("7891234567890", source.lastBarcode)
        assertEquals("u1", source.lastUserId)
    }

    @Test
    fun `nome em branco nao envia`() = runTest {
        val source = FakeSource()
        RequestProductPresenter(source, view, this) { "u1" }.submit("7891234567890", "   ", "", "")
        advanceUntilIdle()

        assertTrue(view.nameError)
        assertEquals(0, source.calls)
        assertNull(view.submittedName)
    }

    @Test
    fun `codigo de barras com letras nao envia`() = runTest {
        val source = FakeSource()
        RequestProductPresenter(source, view, this) { "u1" }.submit("ABC123", "Arroz", "", "")
        advanceUntilIdle()

        assertTrue(view.barcodeError)
        assertEquals(0, source.calls)
    }

    @Test
    fun `codigo de barras muito curto nao envia`() = runTest {
        val source = FakeSource()
        RequestProductPresenter(source, view, this) { "u1" }.submit("1234567", "Arroz", "", "")
        advanceUntilIdle()

        assertTrue(view.barcodeError)
        assertEquals(0, source.calls)
    }

    @Test
    fun `campos opcionais em branco viram nulos`() = runTest {
        val source = FakeSource()
        RequestProductPresenter(source, view, this) { "u1" }.submit("", "Arroz", "  ", "")
        advanceUntilIdle()

        assertEquals("Arroz", source.lastName)
        assertNull(source.lastBrand)
        assertNull(source.lastCategory)
        assertNull(source.lastBarcode)
        assertEquals("Arroz", view.submittedName)
    }

    @Test
    fun `codigo de barras ja existente sinaliza conflito`() = runTest {
        val source = FakeSource(result = RequestProductResult.Conflict)
        RequestProductPresenter(source, view, this) { "u1" }
            .submit("7891234567890", "Arroz", "", "")
        advanceUntilIdle()

        assertTrue(view.barcodeTaken)
        assertNull(view.submittedName)
    }

    @Test
    fun `sem login aciona o aviso de login`() = runTest {
        val source = FakeSource(result = RequestProductResult.NotLoggedIn)
        RequestProductPresenter(source, view, this) { null }
            .submit("7891234567890", "Arroz", "", "")
        advanceUntilIdle()

        assertTrue(view.notLoggedIn)
        assertNull(view.submittedName)
    }
}
