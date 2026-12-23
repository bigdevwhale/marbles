package app.marbles

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import app.marbles.data.Hours
import app.marbles.ui.T
import app.marbles.ui.components.HoursRow
import app.marbles.ui.components.TimeDialog
import app.marbles.ui.theme.MarblesTheme
import app.marbles.ui.theme.U
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** #2: the end of the family hours has a button of its own, and what's picked on its dial is what's kept. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ru-w360dp-h780dp-xhdpi")
class HoursRowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun endChangesOnItsOwn() {
        var hours by mutableStateOf(Hours(18 * 60, 21 * 60))
        var pick by mutableStateOf<String?>(null)
        rule.setContent {
            MarblesTheme {
                Box(Modifier.fillMaxWidth().background(U.c.surface).padding(20.dp)) {
                    Column {
                        HoursRow(Icons.Rounded.NightsStay, "Будни", T.clock(rule.activity, hours.from), T.clockEnd(rule.activity, hours.to), { pick = "from" }, { pick = "to" })
                    }
                }
                when (pick) {
                    "from" -> TimeDialog(hours.from, { pick = null }, "Будни: начало") { hours = hours.startingAt(it) }
                    "to" -> TimeDialog(hours.to % Hours.DAY, { pick = null }, "Будни: конец") { hours = hours.endingAt(it) }
                }
            }
        }
        shot("hours-row", rule.activity.window.decorView)
        rule.onNodeWithText("21:00").performClick()
        rule.onNodeWithText("Будни: конец").assertExists()
        rule.onNodeWithContentDescription("19 ч", substring = true).performClick()
        rule.waitForIdle()
        shot("hours-dialog", org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView)
        rule.onNodeWithText("Сохранить").performClick()
        rule.waitForIdle()
        assertEquals(Hours(18 * 60, 19 * 60), hours)
        rule.onNode(hasText("19:00")).assertExists()
        assertEquals("the dialog is gone", 0, rule.onAllNodesWithText("Сохранить").fetchSemanticsNodes().size)
    }

    private fun shot(name: String, view: android.view.View) {
        val dir = System.getProperty("render.out") ?: return
        val b = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(android.graphics.Canvas(b)) }
        File(dir).mkdirs()
        File(dir, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
