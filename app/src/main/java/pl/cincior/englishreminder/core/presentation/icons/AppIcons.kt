package pl.cincior.englishreminder.core.presentation.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {
    val List: ImageVector by lazy {
        ImageVector.Builder(
            name = "List",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.White)) {
            moveTo(3f, 13f)
            lineTo(5f, 13f)
            lineTo(5f, 11f)
            lineTo(3f, 11f)
            close()
            moveTo(3f, 17f)
            lineTo(5f, 17f)
            lineTo(5f, 15f)
            lineTo(3f, 15f)
            close()
            moveTo(3f, 9f)
            lineTo(5f, 9f)
            lineTo(5f, 7f)
            lineTo(3f, 7f)
            close()
            moveTo(7f, 13f)
            lineTo(21f, 13f)
            lineTo(21f, 11f)
            lineTo(7f, 11f)
            close()
            moveTo(7f, 17f)
            lineTo(21f, 17f)
            lineTo(21f, 15f)
            lineTo(7f, 15f)
            close()
            moveTo(7f, 7f)
            lineTo(7f, 9f)
            lineTo(21f, 9f)
            lineTo(21f, 7f)
            close()
        }.build()
    }

    val Add: ImageVector by lazy {
        ImageVector.Builder(
            name = "Add",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.White)) {
            moveTo(19f, 13f)
            lineTo(13f, 13f)
            lineTo(13f, 19f)
            lineTo(11f, 19f)
            lineTo(11f, 13f)
            lineTo(5f, 13f)
            lineTo(5f, 11f)
            lineTo(11f, 11f)
            lineTo(11f, 5f)
            lineTo(13f, 5f)
            lineTo(13f, 11f)
            lineTo(19f, 11f)
            close()
        }.build()
    }

    val Warning: ImageVector by lazy {
        ImageVector.Builder(
            name = "Warning",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.White)) {
            moveTo(1f, 21f)
            lineTo(23f, 21f)
            lineTo(12f, 2f)
            close()
            moveTo(13f, 18f)
            lineTo(11f, 18f)
            lineTo(11f, 16f)
            lineTo(13f, 16f)
            close()
            moveTo(13f, 14f)
            lineTo(11f, 14f)
            lineTo(11f, 10f)
            lineTo(13f, 10f)
            close()
        }.build()
    }

    val Category: ImageVector by lazy {
        ImageVector.Builder(
            name = "Category",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.White)) {
            moveTo(12f, 2f)
            lineTo(6.5f, 11f)
            lineTo(17.5f, 11f)
            close()
            moveTo(5f, 13f)
            lineTo(10f, 13f)
            lineTo(10f, 18f)
            lineTo(5f, 18f)
            close()
            moveTo(13.5f, 13.5f)
            lineTo(18.5f, 13.5f)
            lineTo(18.5f, 18.5f)
            lineTo(13.5f, 18.5f)
            close()
        }.build()
    }

    val Logout: ImageVector by lazy {
        ImageVector.Builder(
            name = "Logout",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.White)) {
            moveTo(17f, 7f)
            lineTo(15.59f, 8.41f)
            lineTo(17.17f, 10f)
            lineTo(9f, 10f)
            lineTo(9f, 12f)
            lineTo(17.17f, 12f)
            lineTo(15.59f, 13.59f)
            lineTo(17f, 15f)
            lineTo(21f, 11f)
            close()
            moveTo(4f, 5f)
            lineTo(12f, 5f)
            lineTo(12f, 3f)
            lineTo(4f, 3f)
            lineTo(2f, 5f)
            lineTo(2f, 17f)
            lineTo(4f, 19f)
            lineTo(12f, 19f)
            lineTo(12f, 17f)
            lineTo(4f, 17f)
            close()
        }.build()
    }
}
