package com.example.listasmart.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SplashRouterTest {

    @Test
    fun `sem sessao ativa vai para o login`() {
        assertEquals(SplashRouter.Destination.LOGIN, SplashRouter.destination(isLoggedIn = false))
    }

    @Test
    fun `com sessao ativa vai direto para o conteudo principal`() {
        assertEquals(SplashRouter.Destination.HOME, SplashRouter.destination(isLoggedIn = true))
    }
}
