/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.mapsmessaging.selector.IdentifierResolver;
import io.mapsmessaging.selector.ParseException;
import io.mapsmessaging.selector.operators.ParserExecutor;
import io.mapsmessaging.selector.resolvers.JsonEvaluator;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class SelectorPlaygroundExecutor {
  private SelectorPlaygroundExecutor() {}
  record Result(List<Boolean> matches, double compileMillis, double evaluateMillis) {
    long matched() { return matches.stream().filter(Boolean::booleanValue).count(); }
    long rejected() { return matches.size() - matched(); }
  }

  static Result execute(String expression, String properties, String payload) throws ParseException {
    JsonElement input = JsonParser.parseString(properties);
    List<JsonObject> messages = new ArrayList<>();
    if (input.isJsonObject()) messages.add(input.getAsJsonObject());
    else if (input.isJsonArray()) {
      for (JsonElement item : input.getAsJsonArray()) {
        if (!item.isJsonObject()) throw new IllegalArgumentException("Each message must be a JSON object");
        messages.add(item.getAsJsonObject());
      }
    } else throw new IllegalArgumentException("Message properties must be a JSON object or array of objects");
    if (!payload.isBlank()) JsonParser.parseString(payload);
    byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
    long start = System.nanoTime();
    ParserExecutor executor = SelectorRuntime.compile(expression);
    long compiled = System.nanoTime();
    List<Boolean> matches = new ArrayList<>();
    for (JsonObject message : messages) {
      if (Thread.currentThread().isInterrupted()) throw new java.util.concurrent.CancellationException();
      JsonEvaluator evaluator = new JsonEvaluator(message);
      IdentifierResolver resolver = new IdentifierResolver() {
        @Override public Object get(String key) { return evaluator.get(key); }
        @Override public byte[] getOpaqueData() { return bytes.clone(); }
        @Override public List<String> getKeys() { return new ArrayList<>(message.keySet()); }
      };
      matches.add(SelectorRuntime.evaluate(executor, resolver));
    }
    return new Result(List.copyOf(matches), (compiled - start) / 1_000_000.0,
        (System.nanoTime() - compiled) / 1_000_000.0);
  }
}
