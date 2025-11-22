package net;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;

public class JsonParser<T> {
    private final Gson gsonObject = new Gson();

    public T  serialize(String payload, Class<T> type) {
        return gsonObject.fromJson(payload, type);
    }

    public String deserialize(T t) {
        return gsonObject.toJson(t);

    }

}
