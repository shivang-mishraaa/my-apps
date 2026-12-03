package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("FinTrack", appName)
    }

    @Test
    fun `test currency formatter`() {
        val formattedWhole = CurrencyFormatter.format(1500.0)
        assertEquals("₹1,500", formattedWhole)

        val formattedDec = CurrencyFormatter.format(150.75)
        assertEquals("₹150.75", formattedDec)
    }

    @Test
    fun `test categories exist`() {
        assertEquals(9, ExpenseCategory.values().size)
        assertEquals("Food & Meals", ExpenseCategory.FOOD.displayName)
    }
}
