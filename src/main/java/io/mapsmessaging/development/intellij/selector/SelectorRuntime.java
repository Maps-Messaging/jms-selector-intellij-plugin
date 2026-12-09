/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import io.mapsmessaging.selector.ParseException;
import io.mapsmessaging.selector.SelectorParser;
import io.mapsmessaging.selector.extensions.ParserExtension;
import io.mapsmessaging.selector.operators.ParserExecutor;
import io.mapsmessaging.selector.operators.extentions.ParserFactory;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

final class SelectorRuntime {
  private SelectorRuntime() {}

  // The library uses a singleton ServiceLoader, which is not thread-safe.
  static synchronized ParserExecutor compile(String source) throws ParseException {
    Thread thread = Thread.currentThread();
    ClassLoader previous = thread.getContextClassLoader();
    try {
      thread.setContextClassLoader(SelectorParser.class.getClassLoader());
      return SelectorParser.compile(source);
    } finally {
      thread.setContextClassLoader(previous);
    }
  }

  static synchronized Map<String, String> extensions() {
    Thread thread = Thread.currentThread();
    ClassLoader previous = thread.getContextClassLoader();
    try {
      thread.setContextClassLoader(SelectorParser.class.getClassLoader());
      Map<String, String> names = new TreeMap<>();
      Iterator<ParserExtension> services = ParserFactory.getInstance().getServices();
      while (services.hasNext()) {
        ParserExtension extension = services.next();
        names.put(extension.getName(), extension.getDescription());
      }
      return Map.copyOf(names);
    } finally {
      thread.setContextClassLoader(previous);
    }
  }

  static synchronized boolean evaluate(ParserExecutor executor, Object message) {
    Thread thread = Thread.currentThread();
    ClassLoader previous = thread.getContextClassLoader();
    try {
      thread.setContextClassLoader(SelectorParser.class.getClassLoader());
      return executor.evaluate(message);
    } finally {
      thread.setContextClassLoader(previous);
    }
  }
}
