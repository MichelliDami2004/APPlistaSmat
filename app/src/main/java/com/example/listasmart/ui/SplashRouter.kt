package com.example.listasmart.ui

object SplashRouter {

    enum class Destination {
        LOGIN,

        HOME,
    }

    fun destination(isLoggedIn: Boolean): Destination =
        if (isLoggedIn) Destination.HOME else Destination.LOGIN
}
