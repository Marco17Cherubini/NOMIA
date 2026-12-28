package nomia.app.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import nomia.workspace.ModuleKind

/** Line icons on a 24-unit grid with a uniform stroke. */
object NomiaIcons {
    val Plus = icon("Plus", "M12 5V19M5 12H19")
    val More = icon("More", "M12 5.5V5.51M12 12V12.01M12 18.5V18.51", strokeWidth = 3f)

    private val Basket = icon("Basket", "M3.5 10H20.5L18.8 19.5H5.2ZM8 10L11 4M16 10L13 4M9.5 13.5V16.5M14.5 13.5V16.5")
    private val Coins =
        icon(
            "Coins",
            "M4 7A6 2.8 0 1 0 16 7A6 2.8 0 1 0 4 7M4 7V12C4 13.5 6.7 14.8 10 14.8M16 7V9.5" +
                "M8 16A6 2.8 0 1 0 20 16A6 2.8 0 1 0 8 16M8 16V18.5C8 20 10.7 21.3 14 21.3S20 20 20 18.5V16",
        )
    private val Folder = icon("Folder", "M3.5 18.5V6H9.5L11.5 8.5H20.5V18.5ZM7.5 12.5H16.5M7.5 15.5H13")
    private val Calendar = icon("Calendar", "M4 6.5H20V20H4ZM4 10.5H20M8 4V8M16 4V8M9 15.5L11 17.5L15.5 13.5")
    private val Capsule = icon("Capsule", "M5 13.5L13.5 5A4 4 0 0 1 19 10.5L10.5 19A4 4 0 0 1 5 13.5M9.2 9.3L14.8 14.8")
    private val Grid = icon("Grid", "M4.5 4.5H10V10H4.5ZM14 4.5H19.5V10H14ZM4.5 14H10V19.5H4.5ZM14 14H19.5V19.5H14Z")

    fun of(kind: ModuleKind): ImageVector =
        when (kind) {
            ModuleKind.FOOD -> Basket
            ModuleKind.FINANCE -> Coins
            ModuleKind.DOCUMENTS -> Folder
            ModuleKind.SCHEDULE -> Calendar
            ModuleKind.HEALTH -> Capsule
            ModuleKind.CUSTOM -> Grid
        }

    private fun icon(name: String, path: String, strokeWidth: Float = 1.75f): ImageVector =
        ImageVector
            .Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = addPathNodes(path),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ).build()
}
