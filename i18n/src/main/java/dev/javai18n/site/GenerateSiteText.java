/*
 * Copyright 2026 Clyde Gerber
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.javai18n.site;

import dev.javai18n.core.AttributeCollectionResourceBundle;
import dev.javai18n.core.Localizable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Writes the site's text in every language the site has, as one JSON file the Astro
 * build reads. Each part of the site is a {@link Localizable} object; for each language
 * this sets the object's locale and copies every value its bundles provide, including
 * the values inherited from {@link SiteText} and those that fall back to English. Most
 * values are strings; a typed entry, a {@link SiteEntry}, is written as an object, and an
 * array as a list.
 */
public final class GenerateSiteText
{
    /**
     * The site's languages, keyed by the URL prefix Astro uses for each one. English is
     * the base bundle. Chinese is zh-CN, and its strings come from the zh bundles by
     * locale fallback.
     */
    private static final Map<String, Locale> LANGUAGES = new LinkedHashMap<>();

    static
    {
        LANGUAGES.put("en", Locale.ENGLISH);
        LANGUAGES.put("fr", Locale.FRENCH);
        LANGUAGES.put("de", Locale.GERMAN);
        LANGUAGES.put("es", Locale.forLanguageTag("es"));
        LANGUAGES.put("it", Locale.ITALIAN);
        LANGUAGES.put("ja", Locale.JAPANESE);
        LANGUAGES.put("ko", Locale.KOREAN);
        LANGUAGES.put("zh", Locale.forLanguageTag("zh-CN"));
    }

    private GenerateSiteText()
    {
    }

    /**
     * Writes the site's text.
     *
     * @param args the path of the JSON file to write.
     * @throws IOException if the file cannot be written.
     */
    public static void main(String[] args) throws IOException
    {
        if (1 != args.length)
        {
            throw new IllegalArgumentException("usage: GenerateSiteText <output.json>");
        }
        // ResourceBundle falls back to the JVM's default locale before the root bundle, so a
        // language missing a bundle would otherwise get this machine's language, not English.
        Locale.setDefault(Locale.ROOT);
        // The typed entries' classes are in this package, and i18n-core only constructs
        // classes from packages registered before a bundle that uses them is loaded.
        AttributeCollectionResourceBundle.registerAttributeCollectionPackage(SiteEntry.class.getPackageName());

        Map<String, Localizable> parts = new LinkedHashMap<>();
        parts.put("site", new SiteText());
        parts.put("sidebar", new Sidebar());
        parts.put("home", new HomePage());
        parts.put("libraries", new Libraries());
        parts.put("library", new LibraryPage());
        parts.put("demo", new DemoPage());

        Map<String, Map<String, Map<String, Object>>> text = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, Locale> language : LANGUAGES.entrySet())
        {
            Map<String, Map<String, Object>> languageText = new LinkedHashMap<>();
            for (Map.Entry<String, Localizable> part : parts.entrySet())
            {
                Localizable localizable = part.getValue();
                localizable.setBundleLocale(language.getValue());
                ResourceBundle bundle = localizable.getResourceBundle();
                Map<String, Object> values = new TreeMap<>();
                for (String key : bundle.keySet())
                {
                    Object value = bundle.getObject(key);
                    if (value instanceof SiteEntry entry)
                    {
                        for (String problem : entry.problems())
                        {
                            problems.add(language.getKey() + " " + part.getKey() + " \"" + key + "\": " + problem);
                        }
                        values.put(key, entry.attributes());
                    }
                    else if (value instanceof String[] array)
                    {
                        values.put(key, List.of(array));
                    }
                    else
                    {
                        values.put(key, value);
                    }
                }
                languageText.put(part.getKey(), values);
            }
            text.put(language.getKey(), languageText);
        }
        if (!problems.isEmpty())
        {
            throw new IllegalStateException("Bundle entries with problems:\n  " + String.join("\n  ", problems));
        }

        Path out = Path.of(args[0]).toAbsolutePath().normalize();
        Files.createDirectories(out.getParent());
        JsonMapper mapper = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();
        Files.writeString(out, mapper.writeValueAsString(text) + "\n");
        System.out.println("Wrote " + out);
    }
}
