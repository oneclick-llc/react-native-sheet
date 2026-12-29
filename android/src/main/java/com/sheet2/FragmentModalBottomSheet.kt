package com.sheet2

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.activity.OnBackPressedCallback
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.lang.ref.WeakReference

private val debugLog = LogFactory("FragmentModalBottomSheet")

class FragmentModalBottomSheet() : BottomSheetDialogFragment() {

  private fun log(message: String) = debugLog { "$message | id: $id" }

  private var modalView: ViewGroup? = null
  private var dismissable: Boolean = true
  private var isContentBackgroundLight: Boolean = false
  private var onDismiss: ((dismissAll: Boolean) -> Unit)? = null
  private var onBackPress: (() -> Unit)? = null
  var dismissAll = false

  /**
   * While true, the dialog's back press goes to [onBackPress] instead of
   * cancelling the dialog. The IME still takes the first press while it is shown.
   */
  var interceptsBackPress: Boolean = false
    set(value) {
      field = value
      backPressCallback.isEnabled = value
    }

  private val backPressCallback = object : OnBackPressedCallback(false) {
    override fun handleOnBackPressed() {
      log("handleOnBackPressed()")
      onBackPress?.invoke()
    }
  }

  constructor(
    modalView: ViewGroup,
    dismissable: Boolean,
    isContentBackgroundLight: Boolean,
    interceptsBackPress: Boolean,
    onBackPress: () -> Unit,
    onDismiss: (dismissAll: Boolean) -> Unit
  ) : this() {
    this.modalView = modalView
    this.dismissable = dismissable
    this.isContentBackgroundLight = isContentBackgroundLight
    this.interceptsBackPress = interceptsBackPress
    this.onBackPress = onBackPress
    this.onDismiss = onDismiss
  }

  companion object {
    var presentedWindow: WeakReference<Window>? = null
  }

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {
    log("onCreateView(...) | isModalViewDefined: ${modalView != null}")
    // If modalView is null (fragment restored by system), dismiss immediately
    if (modalView == null) {
      dismissAllowingStateLoss()
      return null
    }
    return modalView
  }

  override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
    log("onCreateDialog(...)")
    this.isCancelable = dismissable

    val dialog = object : CustomBottomSheetDialog(requireContext(), R.style.AppBottomSheetDialog) {
      override fun onAttachedToWindow() {
        log("CustomBottomSheetDialog.onAttachedToWindow()")
        super.onAttachedToWindow()

        window?.let {
          presentedWindow = WeakReference(it)

          WindowCompat.setDecorFitsSystemWindows(it, false)

          WindowInsetsControllerCompat(it, it.decorView).isAppearanceLightNavigationBars =
            isContentBackgroundLight

          it.navigationBarColor = Color.TRANSPARENT
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            it.isNavigationBarContrastEnforced = false
          }
        }

        findViewById<View>(com.google.android.material.R.id.container)?.apply {
          fitsSystemWindows = false
        }
      }

      override fun onDetachedFromWindow() {
        log("CustomBottomSheetDialog.onDetachedFromWindow()")

        super.onDetachedFromWindow()
      }
    }
    dialog.setSheetBackgroundColor(Color.TRANSPARENT)
    dialog.onBackPressedDispatcher.addCallback(backPressCallback)

    return dialog
  }

  fun setNewNestedScrollView(view: View) {
    log("setNewNestedScrollView(view.id: ${view.id})")
    // No dialog while the show is queued; the behavior finds the scroll view on its first layout.
    (dialog as CustomBottomSheetDialog?)?.setNewNestedScrollView(view)
  }

  fun collapse() {
    log("collapse()")
    (dialog as CustomBottomSheetDialog).collapse()
  }

  fun expand() {
    log("expand()")
    (dialog as CustomBottomSheetDialog).expand()
  }

  override fun onCancel(dialog: DialogInterface) {
    log("onCancel(dialog: $dialog)")
    super.onCancel(dialog)
  }

  override fun onDismiss(dialog: DialogInterface) {
    log("onDismiss(...)")
    super.onDismiss(dialog)
    presentedWindow?.clear()
    presentedWindow = null
    onDismiss?.invoke(dismissAll)
  }
}
