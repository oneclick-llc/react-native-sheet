package com.sheet2

import com.facebook.react.bridge.WritableMap
import com.facebook.react.uimanager.events.Event

class SheetBackPressEvent(
  surfaceId: Int,
  viewId: Int,
) : Event<SheetBackPressEvent>(surfaceId, viewId) {
  override fun getEventName() = EVENT_NAME

  // Every press is a separate request to the JS handler.
  override fun canCoalesce(): Boolean = false

  override fun getEventData(): WritableMap? = null

  companion object {
    const val EVENT_NAME = "onSheetBackPress"
  }
}
