package me.horse.event;

import me.horse.Tree;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EventBus {
    private static final Handler[] EMPTY = new Handler[0];
    private static final Comparator<Handler> BY_PRIORITY = (a, b) -> Integer.compare(b.priority, a.priority);

    private final Map<Class<? extends Event>, Handler[]> handlers = new ConcurrentHashMap<>();
    private final Map<Class<?>, List<FieldInfo>> fieldCache = new ConcurrentHashMap<>();
    private final Map<Object, List<Handler>> subscribed = Collections.synchronizedMap(new IdentityHashMap<>());

    public void subscribe(Object owner) {
        synchronized (subscribed) {
            if (subscribed.containsKey(owner)) {
                return;
            }
            List<Handler> created = new ArrayList<>();
            for (FieldInfo info : scan(owner.getClass())) {
                try {
                    Listener<Event> listener = cast(info.field.get(owner));
                    if (listener != null) {
                        created.add(new Handler(owner, info.eventType, listener, info.priority));
                    }
                } catch (IllegalAccessException e) {
                    Tree.LOGGER.error("Could not read listener {}", info.field, e);
                }
            }
            created.forEach(this::add);
            subscribed.put(owner, created);
        }
    }

    public void unsubscribe(Object owner) {
        synchronized (subscribed) {
            List<Handler> removed = subscribed.remove(owner);
            if (removed != null) {
                removed.forEach(this::remove);
            }
        }
    }

    public <T extends Event> Handler listen(Class<T> type, Listener<T> listener, int priority) {
        Handler handler = new Handler(null, type, cast(listener), priority);
        add(handler);
        return handler;
    }

    public void remove(Handler handler) {
        handlers.computeIfPresent(handler.type, (type, current) -> {
            Handler[] next = Arrays.stream(current).filter(h -> h != handler).toArray(Handler[]::new);
            return next.length == 0 ? null : next;
        });
    }

    public <T extends Event> T post(T event) {
        Handler[] array = handlers.getOrDefault(event.getClass(), EMPTY);
        for (Handler handler : array) {
            // a cancelled event is done, later listeners never see it
            if (event.isCancelled()) break;
            try {
                handler.listener.call(event);
            } catch (Throwable t) {
                Tree.LOGGER.error("Listener for {} threw", event.getClass().getSimpleName(), t);
            }
        }
        return event;
    }

    public boolean isSubscribed(Object owner) {
        return subscribed.containsKey(owner);
    }

    private void add(Handler handler) {
        handlers.compute(handler.type, (type, current) -> {
            Handler[] next = current == null ? new Handler[]{handler} : Arrays.copyOf(current, current.length + 1);
            next[next.length - 1] = handler;
            Arrays.sort(next, BY_PRIORITY);
            return next;
        });
    }

    private List<FieldInfo> scan(Class<?> type) {
        return fieldCache.computeIfAbsent(type, clazz -> {
            List<FieldInfo> found = new ArrayList<>();
            for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    Subscribe annotation = field.getAnnotation(Subscribe.class);
                    if (annotation == null || Modifier.isStatic(field.getModifiers())
                            || !Listener.class.isAssignableFrom(field.getType())) {
                        continue;
                    }
                    Class<? extends Event> eventType = resolveEventType(field);
                    if (eventType == null) {
                        Tree.LOGGER.warn("Listener {} has no concrete event type", field);
                        continue;
                    }
                    field.setAccessible(true);
                    found.add(new FieldInfo(field, eventType, annotation.priority()));
                }
            }
            return found;
        });
    }

    @SuppressWarnings("unchecked")
    private static Class<? extends Event> resolveEventType(Field field) {
        Type generic = field.getGenericType();
        if (generic instanceof ParameterizedType) {
            Type arg = ((ParameterizedType) generic).getActualTypeArguments()[0];
            if (arg instanceof Class && Event.class.isAssignableFrom((Class<?>) arg)) {
                return (Class<? extends Event>) arg;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static Listener<Event> cast(Object listener) {
        return (Listener<Event>) listener;
    }

    public static final class Handler {
        private final Object owner;
        private final Class<? extends Event> type;
        private final Listener<Event> listener;
        private final int priority;

        private Handler(Object owner, Class<? extends Event> type, Listener<Event> listener, int priority) {
            this.owner = owner;
            this.type = type;
            this.listener = listener;
            this.priority = priority;
        }

        public Object getOwner() {
            return owner;
        }
    }

    private static final class FieldInfo {
        private final Field field;
        private final Class<? extends Event> eventType;
        private final int priority;

        private FieldInfo(Field field, Class<? extends Event> eventType, int priority) {
            this.field = field;
            this.eventType = eventType;
            this.priority = priority;
        }
    }
}
