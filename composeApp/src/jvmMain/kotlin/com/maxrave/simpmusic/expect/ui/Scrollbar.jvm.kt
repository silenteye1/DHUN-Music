package com.maxrave.simpmusic.expect.ui

import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.getPlatform
import kotlinx.coroutines.launch

@Composable
actual fun HorizontalScrollBar(
    modifier: Modifier,
    scrollState: LazyListState,
) {
    if (getPlatform() == Platform.Desktop) {
        val adapter = rememberScrollbarAdapter(scrollState = scrollState)
        val scope = rememberCoroutineScope()

        Box(
            modifier =
                modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .padding(vertical = 3.dp)
                    .pointerInput(scrollState) {
                        detectTapGestures { offset ->
                            val trackWidth = size.width.toFloat().coerceAtLeast(1f)
                            val fraction = (offset.x / trackWidth).coerceIn(0f, 1f)
                            val totalItems = scrollState.layoutInfo.totalItemsCount
                            if (totalItems > 0) {
                                val targetIndex = (fraction * (totalItems - 1)).toInt().coerceIn(0, totalItems - 1)
                                scope.launch {
                                    scrollState.animateScrollToItem(targetIndex)
                                }
                            }
                        }
                    }.pointerInput(scrollState) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                // Dragging right scrolls content right smoothly
                                scrollState.scrollBy(dragAmount * 2.5f)
                            }
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            HorizontalScrollbar(
                modifier = Modifier.fillMaxWidth(),
                style =
                    ScrollbarStyle(
                        minimalHeight = 24.dp,
                        thickness = 8.dp,
                        shape = RoundedCornerShape(8.dp),
                        hoverDurationMillis = 150,
                        unhoverColor = Color.White.copy(alpha = 0.28f),
                        hoverColor = Color.White.copy(alpha = 0.85f),
                    ),
                adapter = adapter,
            )
        }
    }
}