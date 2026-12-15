package works.penguin.floatcard

import androidx.compose.ui.test.*
import org.robolectric.annotation.GraphicsMode
import java.io.File
import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1280dp-h720dp-land-xhdpi")
class DeskTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun notesTasksAndFocus() {
        val fields = ui.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("整理灵感")
        ui.onNodeWithText("添加").performClick()
        fields[1].performTextInput("草图\n检查窗口间距")
        ui.onNodeWithText("末行转任务  ↗").performClick()
        ui.onNodeWithText("当前  ·  整理灵感").assertExists()
        ui.onAllNodes(isToggleable())[0].performClick()
        ui.onNodeWithText("当前  ·  检查窗口间距").assertExists()
        ui.onNodeWithText("5 分").performClick()
        ui.onNodeWithText("开始专注").performClick()
        ui.onNodeWithText("暂停").performClick()
        ui.onNodeWithText("已暂停").assertExists()
        val frame = ui.runOnIdle {
            val view = ui.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also {
                view.draw(android.graphics.Canvas(it))
            }
        }
        val file = File("build/reports/desk-robolectric.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { assertTrue(frame.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        val restored = Board(ui.activity)
        assertEquals("草图\n检查窗口间距", restored.note)
        assertEquals(listOf(Task("整理灵感", true), Task("检查窗口间距")), restored.tasks)
        assertEquals(5, restored.minutes)
        assertTrue(restored.remaining(System.currentTimeMillis()) in 1..300000L)
        ui.onNodeWithText("继续").performClick()
        ui.onNodeWithText("重置").performClick()
        ui.onNodeWithText("05:00").assertExists()
        ui.onAllNodesWithText("移除")[0].performClick()
        ui.onNodeWithText("整理灵感").assertDoesNotExist()
    }
}
