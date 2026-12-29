package com.sheet2

import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.behavior.BottomSheetBehavior
import com.facebook.react.internal.featureflags.ReactNativeFeatureFlagsForTests
import com.facebook.react.uimanager.ThemedReactContext
import java.lang.ref.WeakReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppFittedSheetTest {
  private lateinit var controller: ActivityController<AppCompatActivity>
  private lateinit var reactContext: TestReactContext
  private lateinit var sheet: AppFittedSheet

  private val fragmentManager get() = controller.get().supportFragmentManager
  private val sheetFragments get() = fragmentManager.fragments.filterIsInstance<FragmentModalBottomSheet>()
  private val dismissEvents get() = reactContext.events.filterIsInstance<SheetDismissEvent>()

  @Before
  fun setUp() {
    // Without it the first ReactViewGroup loads the native feature flags.
    ReactNativeFeatureFlagsForTests.setUp()
    controller = Robolectric.buildActivity(AppCompatActivity::class.java)
    val activity = controller.get()
    activity.setTheme(R.style.BottomSheet_Theme)
    controller.setup()

    reactContext = TestReactContext(activity)
    reactContext.onHostResume(activity)
    sheet = AppFittedSheet(ThemedReactContext(reactContext, activity, null, 1))
    sheet.id = 42
    sheet.addView(FrameLayout(activity), 0)
    activity.setContentView(sheet)
    idle()
  }

  @Test
  fun `show outside a transaction is synchronous`() {
    sheet.showOrUpdate()

    assertPresentedOnce()
  }

  @Test
  fun `show inside a running transaction is presented right after it`() {
    showInsideTransaction()
    assertTrue(sheetFragments.isEmpty())

    idle()

    assertPresentedOnce()
  }

  @Test
  fun `update while the show waits adds no second sheet and keeps its props`() {
    showInsideTransaction()
    sheet.interceptsBackPress = true
    sheet.showOrUpdate()

    idle()

    assertPresentedOnce()
    assertTrue(sheetFragments.single().interceptsBackPress)
  }

  @Test
  fun `dismiss while the show waits leaves no sheet and is reported once`() {
    showInsideTransaction()
    sheet.dismiss()

    idle()

    assertTrue(sheetFragments.isEmpty())
    assertFalse(ShadowDialog.getShownDialogs().any { it.isShowing })
    assertEquals(1, dismissEvents.size)
  }

  @Test
  fun `the sheet can be shown again after a dismiss while the show waited`() {
    showInsideTransaction()
    sheet.dismiss()
    idle()
    reactContext.events.clear()

    sheet.addView(FrameLayout(controller.get()), 0)
    sheet.showOrUpdate()

    assertPresentedOnce()
  }

  @Test
  fun `scroll view passed while the show waits becomes the nested scrolling child`() {
    val scrollView = ScrollView(controller.get())
    (sheet.getChildAt(0) as ViewGroup).addView(scrollView)
    showInsideTransaction()
    sheet.setNewNestedScrollView(BottomSheetBehavior.findView(sheet)!!)

    idle()

    assertPresentedOnce()
    val behavior = (sheetFragments.single().requireDialog() as CustomBottomSheetDialog).behavior
    val childRef = BottomSheetBehavior::class.java.getDeclaredField("nestedScrollingChildRef")
      .apply { isAccessible = true }
      .get(behavior) as WeakReference<*>
    assertSame(scrollView, childRef.get())
  }

  @Test
  fun `activity destroyed while the show waits does not crash`() {
    showInsideTransaction()
    controller.pause().stop().destroy()

    idle()

    assertFalse(ShadowDialog.getShownDialogs().any { it.isShowing })
  }

  private fun showInsideTransaction() {
    fragmentManager.beginTransaction().add(ScreenFragment { sheet.showOrUpdate() }, "screen").commitNow()
  }

  private fun assertPresentedOnce() {
    assertTrue(sheetFragments.single().requireDialog().isShowing)
    assertEquals(0, dismissEvents.size)
  }

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()
}

class ScreenFragment(private val onCreateView: () -> Unit) : Fragment() {
  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    onCreateView()
    return View(inflater.context)
  }
}
