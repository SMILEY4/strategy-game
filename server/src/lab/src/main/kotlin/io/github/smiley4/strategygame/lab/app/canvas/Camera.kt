package io.github.smiley4.strategygame.lab.app.canvas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

class Camera {
    var offset by mutableStateOf(Offset.Zero)
    var zoom by mutableStateOf(1f)
}