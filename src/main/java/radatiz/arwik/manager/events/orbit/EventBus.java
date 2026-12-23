package radatiz.arwik.manager.events.orbit;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.events.orbit.listeners.ArrayBackedImmutableList;
import radatiz.arwik.manager.events.orbit.listeners.IListener;
import radatiz.arwik.manager.events.orbit.listeners.LambdaListener;
import radatiz.arwik.manager.events.orbit.listeners.ListOperations;

@Environment(EnvType.CLIENT)
public class EventBus implements IEventBus {
   public final Map<Object, List<IListener>> listenerCache;
   public final Map<Class<?>, List<IListener>> staticListenerCache;
   public final Map<Class<?>, List<IListener>> listenerMap;
   public final Supplier<List<IListener>> listenerListFactory;
   public final List<EventBus.LambdaFactoryInfo> lambdaFactoryInfos = new CopyOnWriteArrayList<>();

   public EventBus(
      Map<Object, List<IListener>> listenerCache,
      Map<Class<?>, List<IListener>> staticListenerCache,
      Map<Class<?>, List<IListener>> listenerMap,
      Supplier<List<IListener>> listenerListFactory
   ) {
      this.listenerCache = listenerCache;
      this.staticListenerCache = staticListenerCache;
      this.listenerMap = listenerMap;
      this.listenerListFactory = listenerListFactory;
   }

   public static EventBus threadSafe() {
      return new EventBus(Collections.synchronizedMap(new IdentityHashMap<>()), new ConcurrentHashMap<>(), new ConcurrentHashMap<>(), CopyOnWriteArrayList::new);
   }

   public static EventBus threadUnsafe() {
      return new EventBus(new IdentityHashMap<>(), new IdentityHashMap<>(), new IdentityHashMap<>(), CopyOnWriteArrayList::new);
   }

   @Override
   public void registerLambdaFactory(String packagePrefix, LambdaListener.Factory factory) {
      this.lambdaFactoryInfos.add(new EventBus.LambdaFactoryInfo(packagePrefix, factory));
   }

   @Override
   public boolean isListening(Class<?> eventClass) {
      List<IListener> listeners = this.listenerMap.get(eventClass);
      return listeners != null && !listeners.isEmpty();
   }

   public boolean isSubscribed(IListener listener) {
      List<IListener> listeners = this.listenerMap.get(listener.getTarget());
      return listeners != null && ListOperations.contains(listeners, listener);
   }

   public boolean isSubscribed(Object object) {
      return this.listenerCache.containsKey(object);
   }

   public boolean isSubscribed(Class<?> staticListener) {
      for (IListener listener : this.staticListenerCache.get(staticListener)) {
         if (listener instanceof LambdaListener lambdaListener) {
            if (lambdaListener.owner != staticListener) {
               break;
            }

            if (!this.isSubscribed(listener)) {
               return true;
            }
         }
      }

      return true;
   }

   public boolean areAnySubscribed(Class<?> staticListener) {
      List<IListener> listeners = this.staticListenerCache.get(staticListener);
      if (listeners == null) {
         return false;
      } else {
         for (IListener listener : listeners) {
            if (this.isSubscribed(listener)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean areAllSubscribed(Class<?> staticListener) {
      List<IListener> listeners = this.staticListenerCache.get(staticListener);
      if (listeners == null) {
         return false;
      } else {
         for (IListener listener : listeners) {
            if (!this.isSubscribed(listener)) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public <T> T post(T event) {
      List<IListener> listeners = this.listenerMap.get(event.getClass());
      if (listeners != null) {
         for (IListener listener : listeners) {
            try {
               listener.call(event);
            } catch (Exception var6) {
               var6.printStackTrace();
            }
         }
      }

      return event;
   }

   @Override
   public <T extends ICancellable> T post(T event) {
      List<IListener> listeners = this.listenerMap.get(event.getClass());
      if (listeners != null) {
         event.setCancelled(false);

         for (IListener listener : listeners) {
            try {
               listener.call(event);
            } catch (Exception var6) {
               var6.printStackTrace();
            }

            if (event.isCancelled()) {
               break;
            }
         }
      }

      return event;
   }

   @Override
   public void subscribe(Object object) {
      if (!this.listenerCache.containsKey(object)) {
         this.QUchckGWCg(this.CWqCJH6f(object), false);
      }
   }

   @Override
   public void subscribe(Class<?> klass) {
      List<IListener> listeners = this.kEjnFsMpB(klass);
      this.QUchckGWCg(listeners, true);
   }

   @Override
   public void subscribe(IListener listener) {
      this.GxRXJO(listener, true);
   }

   public void QUchckGWCg(List<IListener> listeners, boolean check) {
      for (IListener listener : listeners) {
         this.GxRXJO(listener, check);
      }
   }

   public void GxRXJO(IListener listener, boolean check) {
      List<IListener> listeners = this.listenerMap.computeIfAbsent(listener.getTarget(), klass -> this.listenerListFactory.get());
      if (!check || !ListOperations.contains(listeners, listener)) {
         ListOperations.insert(listeners, listener);
      }
   }

   @Override
   public void unsubscribe(Object object) {
      List<IListener> listeners = this.listenerCache.get(object);
      if (listeners != null) {
         this.fQEZL6WN0(listeners);
         this.listenerCache.remove(object);
      }
   }

   @Override
   public void unsubscribe(Class<?> klass) {
      List<IListener> listeners = this.staticListenerCache.get(klass);
      if (listeners != null) {
         this.fQEZL6WN0(listeners);
      }
   }

   @Override
   public void unsubscribe(IListener listener) {
      List<IListener> listeners = this.listenerMap.get(listener.getTarget());
      if (listeners != null) {
         ListOperations.remove(listeners, listener);
      }
   }

   public void fQEZL6WN0(List<IListener> listeners) {
      for (IListener listener : listeners) {
         this.unsubscribe(listener);
      }
   }

   public List<IListener> kEjnFsMpB(Class<?> klass) {
      return this.staticListenerCache.computeIfAbsent(klass, o -> this.zNXcYDY1((Class<?>)o, null, true));
   }

   public List<IListener> CWqCJH6f(Object object) {
      return this.listenerCache.computeIfAbsent(object, o -> this.zNXcYDY1(o.getClass(), o, false));
   }

   public List<IListener> zNXcYDY1(Class<?> klass, Object object, boolean staticOnly) {
      List<IListener> listeners = new ArrayList<>();
      this.TeHsAX0e0Lzj(listeners, klass, object, staticOnly);
      return new ArrayBackedImmutableList<>(listeners);
   }

   public void TeHsAX0e0Lzj(List<IListener> listeners, Class<?> klass, Object object, boolean staticOnly) {
      while (klass != null) {
         LambdaListener.Factory factory = null;

         for (Method method : klass.getDeclaredMethods()) {
            if (this.GuNXSrL(method, staticOnly)) {
               if (LambdaListener.requireLambdaFactoryRegistration() && factory == null) {
                  factory = this.ZD7FAaVJPS(klass);
               }

               listeners.add(new LambdaListener(factory, klass, object, method));
            }
         }

         klass = klass.getSuperclass();
      }
   }

   public boolean GuNXSrL(Method method, boolean staticOnly) {
      if (staticOnly && !Modifier.isStatic(method.getModifiers())) {
         return false;
      } else if (!method.isAnnotationPresent(EventHandler.class)) {
         return false;
      } else if (method.getReturnType() != void.class) {
         return false;
      } else {
         return method.getParameterCount() != 1 ? false : !method.getParameters()[0].getType().isPrimitive();
      }
   }

   public LambdaListener.Factory ZD7FAaVJPS(Class<?> klass) {
      for (EventBus.LambdaFactoryInfo info : this.lambdaFactoryInfos) {
         if (klass.getName().startsWith(info.packagePrefix)) {
            return info.factory;
         }
      }

      throw new NoLambdaFactoryException(klass);
   }

   @Environment(EnvType.CLIENT)
   public record LambdaFactoryInfo(String packagePrefix, LambdaListener.Factory factory) {
   }
}
