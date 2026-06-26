package com.example.listasmart.ui

interface HomeView {

    fun showGreeting(firstName: String?)
}

class HomePresenter(
    private val view: HomeView,
) {

    fun load(fullName: String?) {
        val firstName = fullName.orEmpty().trim()
            .split(WHITESPACE).firstOrNull()?.takeIf { it.isNotBlank() }
        view.showGreeting(firstName)
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}
