package com.example.listasmart.ui

import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.example.listasmart.R
import com.example.listasmart.data.DatabaseContract
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class ListFlowInstrumentedTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(ListBrowserActivity::class.java)

    @Before
    fun clearDatabaseBefore() = deleteDatabase()

    @After
    fun clearDatabaseAfter() = deleteDatabase()

    private fun deleteDatabase() {
        ApplicationProvider.getApplicationContext<android.content.Context>()
            .deleteDatabase(DatabaseContract.DATABASE_NAME)
    }

    @Test
    fun criarLista_abrirDetalhe_adicionarItem_e_verificarTotal() {

        onView(withId(R.id.fab_create_list)).perform(click())
        onView(withId(R.id.input_list_name)).perform(typeText("Mercado"), closeSoftKeyboard())
        onView(withText(R.string.create_list_confirm)).perform(click())

        onView(withText("Mercado")).check(matches(isDisplayed()))

        onView(withId(R.id.list_recycler)).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, click()),
        )

        onView(withId(R.id.fab_add_item)).perform(click())
        onView(withId(R.id.input_item_name)).perform(typeText("Arroz"), closeSoftKeyboard())
        onView(withId(R.id.input_item_quantity)).perform(typeText("2"), closeSoftKeyboard())
        onView(withId(R.id.input_item_price)).perform(typeText("5,00"), closeSoftKeyboard())
        onView(withText(R.string.item_save)).perform(click())

        onView(withText("Arroz")).check(matches(isDisplayed()))
        onView(
            allOf(withId(R.id.total_estimated), withText(containsString("10,00"))),
        ).check(matches(isDisplayed()))
    }
}
