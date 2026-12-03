package com.one_half_men.annotations;

import java.util.HashMap;
import java.util.stream.Stream;

/**
 * A map of types to values of that type. Useful for registries where each entry
 * has a different structure.
 *
 * `T` is the supertype of all the types that can be inserted into this map.
 */
public class TypeMap<T> {
    @SuppressWarnings("rawtypes")
    private HashMap<Class, T> map = new HashMap<>();

    public static <T> TypeMap<T> of(Object... objects) {
        TypeMap<T> typemap = new TypeMap<>();

        for (Object object : objects) {
            typemap.putRaw(object);
        }

        return typemap;
    }

    public static <T> TypeMap<T> of(Stream<T> objects) {
        TypeMap<T> typemap = new TypeMap<>();

        objects.forEach(typemap::putRaw);

        return typemap;
    }

    @SuppressWarnings("unchecked")
    public <S extends T> S get(Class<S> c) {
        return (S) map.get(c);
    }

    @SuppressWarnings("unchecked")
    private Object putRaw(Object value) {
        return map.put(value.getClass(), (T) value);
    }

    @SuppressWarnings("unchecked")
    public <S extends T> S put(S value) {
        return (S) putRaw(value);
    }

    public Stream<T> stream() {
        return map.entrySet().stream().map(entry -> entry.getValue());
    }

    public int size() {
        return map.size();
    }
}
