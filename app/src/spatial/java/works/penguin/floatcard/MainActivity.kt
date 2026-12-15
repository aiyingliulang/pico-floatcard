package works.penguin.floatcard

import android.app.Application
import android.os.Bundle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.foundation.dsl.*
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

class MainActivity : SpatialLaunchActivity()

class FloatApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val board = Board(this)
        launch {
            DefaultWindowContainer {
                val nav = LocalSpatialNavigator.current
                Panel(board, 0, Modifier.windowConstraints(width = 480.dp, height = 620.dp)) {
                    nav.openWindowContainer(it, it, Bundle())
                }
            }
            listOf("tasks", "notes").forEachIndexed { index, id ->
                WindowContainer(
                    id = id,
                    defaultSize = WindowContainerSize(width = 480.dp, height = 620.dp),
                    form = Form.Planar,
                    placement = {
                        val center = containers.firstOrNull { it.id == "focus" }
                        when {
                            center == null -> Placement.none()
                            index == 0 -> Placement.left(center, 32.dp)
                            else -> Placement.right(center, 32.dp)
                        }
                    },
                    resizeType = ContainerResizeType.ContentSize
                ) {
                    Panel(board, index + 1, Modifier.windowConstraints(width = 480.dp, height = 620.dp))
                }
            }
        }
    }
}
