package com.example.listasmart.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class HomePresenterTest {

    private class RecordingView : HomeView {
        var greetingName: String? = "NUNCA_CHAMADO"
        override fun showGreeting(firstName: String?) { greetingName = firstName }
    }

    private val view = RecordingView()

    @Test
    fun `saudacao usa apenas o primeiro nome`() {
        HomePresenter(view).load("Maria Silva Souza")
        assertEquals("Maria", view.greetingName)
    }

    @Test
    fun `sem sessao (nome nulo) cai na saudacao generica`() {
        HomePresenter(view).load(null)
        assertEquals(null, view.greetingName)
    }

    @Test
    fun `nome vazio cai na saudacao generica`() {
        HomePresenter(view).load("")
        assertEquals(null, view.greetingName)
    }

    @Test
    fun `nome com espacos nas pontas e resolvido corretamente`() {
        HomePresenter(view).load("  Ana Clara  ")
        assertEquals("Ana", view.greetingName)
    }
}
