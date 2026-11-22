package com.monitracker.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The two Material icons the app needs that are not part of
 * `material-icons-core`. Inlined here (same path data as the extended set) so
 * the ~11 MB of unused extended icons can be dropped from the APK.
 */

private var _receiptLong: ImageVector? = null

val Icons.Filled.ReceiptLong: ImageVector
    get() {
        if (_receiptLong != null) return _receiptLong!!
        _receiptLong = ImageVector.Builder(
            name = "Filled.ReceiptLong",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.5f, 3.5f)
                lineTo(18f, 2f)
                lineTo(16.5f, 3.5f)
                lineTo(15f, 2f)
                lineTo(13.5f, 3.5f)
                lineTo(12f, 2f)
                lineTo(10.5f, 3.5f)
                lineTo(9f, 2f)
                lineTo(7.5f, 3.5f)
                lineTo(6f, 2f)
                verticalLineTo(16f)
                horizontalLineTo(3f)
                verticalLineTo(19f)
                curveTo(3f, 20.66f, 4.34f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(19.66f, 22f, 21f, 20.66f, 21f, 19f)
                verticalLineTo(2f)
                lineTo(19.5f, 3.5f)
                close()
                moveTo(19f, 19f)
                curveTo(19f, 19.55f, 18.55f, 20f, 18f, 20f)
                reflectiveCurveTo(17f, 19.55f, 17f, 19f)
                verticalLineTo(16f)
                horizontalLineTo(8f)
                verticalLineTo(5f)
                horizontalLineTo(19f)
                verticalLineTo(19f)
                close()
                moveTo(9f, 7f)
                horizontalLineTo(17f)
                verticalLineTo(9f)
                horizontalLineTo(9f)
                close()
                moveTo(9f, 10f)
                horizontalLineTo(17f)
                verticalLineTo(12f)
                horizontalLineTo(9f)
                close()
                moveTo(9f, 13f)
                horizontalLineTo(17f)
                verticalLineTo(15f)
                horizontalLineTo(9f)
                close()
            }
        }.build()
        return _receiptLong!!
    }

private var _smsFailed: ImageVector? = null

val Icons.Filled.SmsFailed: ImageVector
    get() {
        if (_smsFailed != null) return _smsFailed!!
        _smsFailed = ImageVector.Builder(
            name = "Filled.SmsFailed",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 2f)
                horizontalLineTo(4f)
                curveTo(2.9f, 2f, 2f, 2.9f, 2f, 4f)
                verticalLineTo(22f)
                lineTo(6f, 18f)
                horizontalLineTo(20f)
                curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f)
                verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
                close()
                moveTo(13f, 14f)
                horizontalLineTo(11f)
                verticalLineTo(12f)
                horizontalLineTo(13f)
                close()
                moveTo(13f, 10f)
                horizontalLineTo(11f)
                verticalLineTo(6f)
                horizontalLineTo(13f)
                close()
            }
        }.build()
        return _smsFailed!!
    }
