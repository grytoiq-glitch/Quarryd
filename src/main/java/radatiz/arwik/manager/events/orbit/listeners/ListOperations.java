package radatiz.arwik.manager.events.orbit.listeners;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ListOperations {
   public static final int MIN_BINARY_SEARCH_THRESHOLD = 8;

   public static IListener remove(List<IListener> listeners, IListener listener) {
      int priority = listener.getPriority();

      for (int i = 0; i < listeners.size(); i++) {
         IListener o = listeners.get(i);
         if (o == listener) {
            return listeners.remove(i);
         }

         if (o.getPriority() < priority) {
            break;
         }
      }

      return null;
   }

   public static boolean contains(List<IListener> listeners, IListener listener) {
      int priority = listener.getPriority();

      for (IListener o : listeners) {
         if (o == listener) {
            return true;
         }

         if (o.getPriority() < priority) {
            break;
         }
      }

      return false;
   }

   public static void insert(List<IListener> listeners, IListener listener) {
      int index = listeners.size() < 8 ? HfZw1ML(listeners, listener) : pI3tFf(listeners, listener);
      listeners.add(index, listener);
   }

   public static int HfZw1ML(List<IListener> listeners, IListener listener) {
      int size = listeners.size();

      for (int i = 0; i < size; i++) {
         if (listener.getPriority() > listeners.get(i).getPriority()) {
            return i;
         }
      }

      return size;
   }

   public static int pI3tFf(List<IListener> listeners, IListener listener) {
      int low = 0;
      int high = listeners.size() - 1;

      while (low <= high) {
         int mid = low + (high - low) / 2;
         IListener midElement = listeners.get(mid);
         int comp = Integer.compare(listener.getPriority(), midElement.getPriority());
         if (comp == 0) {
            return mid;
         }

         if (comp < 0) {
            low = mid + 1;
         } else {
            high = mid - 1;
         }
      }

      return low;
   }
}
