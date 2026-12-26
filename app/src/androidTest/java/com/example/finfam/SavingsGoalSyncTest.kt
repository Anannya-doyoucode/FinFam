package com.example.finfam

import android.content.Context
import androidx.core.widget.NestedScrollView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.swipeUp
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.model.SavingsGoal
import com.example.finfam.model.User
import com.example.finfam.utils.SessionManager
import org.hamcrest.Matchers.allOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class SavingsGoalSyncTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val db = DatabaseHelper(context)
    private val user = User(fullName = "Test", email = "${UUID.randomUUID()}@example.com", password = "test")
    private var userId = -1L
    private var goalId = -1L

    @Before
    fun createGoal() {
        userId = db.insertUser(user)
        assertTrue(userId > 0)
        goalId = db.addSavingsGoal(
            SavingsGoal(userId = userId, name = "Headphones", targetAmount = 5000.0, savedAmount = 1000.0)
        )
        assertTrue(goalId > 0)
    }

    @After
    fun cleanUp() {
        // Deleting only the test user also removes its goals via ON DELETE CASCADE.
        if (userId > 0) {
            db.writableDatabase.delete(
                DatabaseHelper.TABLE_USERS, "${DatabaseHelper.COL_USER_ID} = ?", arrayOf(userId.toString())
            )
        }
        db.close()
    }

    @Test
    fun editingAnOlderCopyPreservesTheLatestDeposit() {
        val original = requireNotNull(db.getSavingsGoalById(goalId))
        assertTrue(db.addSavingsAmount(goalId, 1500.0))
        assertTrue(db.updateSavingsGoal(original.copy(name = "Wireless Headphones")))

        db.close()
        val saved = requireNotNull(db.getSavingsGoalById(goalId))
        assertEquals("Wireless Headphones", saved.name)
        assertEquals(2500.0, saved.savedAmount, 0.0)
        assertEquals(50, saved.progressPercentage)
    }

    @Test
    fun depositInSavingsAndRenameOnHomeStayInSync() = withTestSession {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.rvDashboardSavings)).check(matches(hasDescendant(withText("20%"))))
            onView(withId(R.id.menu_savings)).perform(click())
            onView(allOf(withId(R.id.btnAddMoney), isDisplayed())).perform(click())
            onView(withId(R.id.etAddAmount)).perform(replaceText("1500"), closeSoftKeyboard())
            onView(withId(R.id.btnConfirmAddMoney)).perform(click())
            checkGoal(R.id.rvSavingsGoals, "Headphones")

            onView(withId(R.id.menu_home)).perform(click())
            onView(isAssignableFrom(NestedScrollView::class.java)).perform(swipeUp())
            checkGoal(R.id.rvDashboardSavings, "Headphones")
            onView(allOf(withId(R.id.btnEditGoal), isDisplayed())).perform(click())
            onView(withId(R.id.etEditGoalName))
                .perform(replaceText("Wireless Headphones"), closeSoftKeyboard())
            onView(withId(R.id.btnConfirmEditGoal)).perform(click())
            checkGoal(R.id.rvDashboardSavings, "Wireless Headphones")

            onView(withId(R.id.menu_savings)).perform(click())
            checkGoal(R.id.rvSavingsGoals, "Wireless Headphones")
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(isAssignableFrom(NestedScrollView::class.java)).perform(swipeUp())
            checkGoal(R.id.rvDashboardSavings, "Wireless Headphones")
        }
    }

    private fun withTestSession(test: () -> Unit) {
        val session = SessionManager(context)
        val previousId = session.getUserId()
        val previousName = session.getUserName()
        val previousEmail = session.getUserEmail()
        val wasLoggedIn = session.isLoggedIn()
        session.saveUserSession(userId, user.fullName, user.email)
        try {
            test()
        } finally {
            if (wasLoggedIn) {
                session.saveUserSession(previousId, previousName, previousEmail)
            } else {
                session.logout()
            }
            // Wait for SessionManager's asynchronous writes before instrumentation exits.
            context.getSharedPreferences("finfam_session", Context.MODE_PRIVATE).edit().commit()
        }
    }

    private fun checkGoal(listId: Int, name: String) {
        onView(withId(listId)).check(matches(isDisplayed()))
            .check(matches(hasDescendant(withText(name))))
            .check(matches(hasDescendant(withText("₹2,500 / ₹5,000"))))
            .check(matches(hasDescendant(withText("50%"))))
    }
}
