package com.docsassistant.config;

import com.docsassistant.doc.Chunk;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

// the native build can't find these on its own
@Configuration(proxyBeanMethods = false)
@RegisterReflectionForBinding(Chunk.class)
@ImportRuntimeHints(NativeConfig.MarkdownEntities.class)
public class NativeConfig {

    // the list of characters like &amp; that the Markdown parser reads
    static class MarkdownEntities implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            hints.resources().registerPattern("org/commonmark/internal/util/entities.txt");
        }
    }
}
