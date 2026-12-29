package com.sheet2;

import android.content.Context;

import com.facebook.react.bridge.CatalystInstance;
import com.facebook.react.bridge.Callback;
import com.facebook.react.bridge.JavaScriptContextHolder;
import com.facebook.react.bridge.JavaScriptModule;
import com.facebook.react.bridge.NativeModule;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.RuntimeExecutor;
import com.facebook.react.bridge.UIManager;
import com.facebook.react.turbomodule.core.interfaces.CallInvokerHolder;
import com.facebook.react.uimanager.events.BatchEventDispatchedListener;
import com.facebook.react.uimanager.events.Event;
import com.facebook.react.uimanager.events.EventDispatcher;
import com.facebook.react.uimanager.events.EventDispatcherListener;
import com.facebook.react.uimanager.events.EventDispatcherProvider;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A React context without a React instance that records dispatched events.
 * Java, because EventDispatcherProvider is internal for Kotlin.
 */
class TestReactContext extends ReactApplicationContext implements EventDispatcherProvider {
  final List<Event<?>> events = new ArrayList<>();

  private final EventDispatcher eventDispatcher = new EventDispatcher() {
    @Override public void dispatchEvent(Event<?> event) { events.add(event); }
    @Override public void dispatchAllEvents() {}
    @Override public void addListener(EventDispatcherListener listener) {}
    @Override public void removeListener(EventDispatcherListener listener) {}
    @Override public void addBatchEventDispatchedListener(BatchEventDispatchedListener listener) {}
    @Override public void removeBatchEventDispatchedListener(BatchEventDispatchedListener listener) {}
    @Override public void onCatalystInstanceDestroyed() {}
  };

  TestReactContext(Context context) { super(context); }

  @Override public EventDispatcher getEventDispatcher() { return eventDispatcher; }
  @Override public void handleException(Exception e) { throw new RuntimeException(e); }

  @Override public <T extends JavaScriptModule> T getJSModule(Class<T> jsInterface) { return null; }
  @Override public <T extends NativeModule> boolean hasNativeModule(Class<T> nativeModuleInterface) { return false; }
  @Override public Collection<NativeModule> getNativeModules() { return new ArrayList<>(); }
  @Override public <T extends NativeModule> T getNativeModule(Class<T> nativeModuleInterface) { return null; }
  @Override public NativeModule getNativeModule(String moduleName) { return null; }
  @Override public CatalystInstance getCatalystInstance() { return null; }
  @Override public boolean hasActiveCatalystInstance() { return false; }
  @Override public boolean hasActiveReactInstance() { return false; }
  @Override public boolean hasCatalystInstance() { return false; }
  @Override public boolean hasReactInstance() { return false; }
  @Override public RuntimeExecutor getRuntimeExecutor() { return null; }
  @Override public void destroy() {}
  @Override public boolean isBridgeless() { return true; }
  @Override public JavaScriptContextHolder getJavaScriptContextHolder() { return null; }
  @Override public CallInvokerHolder getJSCallInvokerHolder() { return null; }
  @Override public UIManager getFabricUIManager() { return null; }
  @Override public String getSourceURL() { return null; }
  @Override public void registerSegment(int segmentId, String path, Callback callback) {}
}
