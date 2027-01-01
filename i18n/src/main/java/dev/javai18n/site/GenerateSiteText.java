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
import dev.javai18n.core.NestedResourceBundle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeMap;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Writes the site's text in every language the site has, as one JSON file the Astro
 * build reads. Each part of the site is a {@link Localizable} object; for each language
 * this sets the object's locale and copies every value its bundles provide, including
 * the values inherited from {@link SiteText} and those that fall back to English. Most
 * values are strings; a typed entry, a {@link SiteEntry}, is written as an object, and an
 * array, of strings or of typed entries, as a list.
 *
 * <p>For a {@link DocPage}, it also writes whether the language has its own bundle for the
 * page, as "translated", and checks the page: every key in its outline must have an entry,
 * and every key in a language's bundle must also be in the base bundle, which catches a
 * mistyped key in a translation. The Astro build writes each page's Markdown from these
 * values.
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
        parts.put("metadata", new SiteMetadata());
        parts.put("starlight", new StarlightText());
        parts.put("corePage", new CoreLibraryPage());
        parts.put("swingPage", new SwingLibraryPage());
        parts.put("fxPage", new FxLibraryPage());
        parts.put("icui18nPage", new Icui18nLibraryPage());
        parts.put("surefireGuide", new SurefireLocaleTrapGuide());
        parts.put("routingGuide", new ModularRoutingGuide());
        parts.put("siteGuide", new SiteGuide());
        parts.put("springGuide", new SpringIntegrationGuide());
        parts.put("vaadinGuide", new VaadinIntegrationGuide());
        parts.put("validationGuide", new ValidationIntegrationGuide());
        parts.put("micronautGuide", new MicronautIntegrationGuide());
        parts.put("quarkusGuide", new QuarkusIntegrationGuide());
        parts.put("designPrinciples", new DesignPrinciplesPage());
        parts.put("contact", new ContactPage());

        Map<String, Map<String, Map<String, Object>>> text = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();
        // The keys of each page's base bundle, from the first language, English.
        Map<String, Set<String>> baseKeys = new LinkedHashMap<>();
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
                    else if (value instanceof Object[] array)
                    {
                        List<Object> list = new ArrayList<>();
                        for (int i = 0; i < array.length; i++)
                        {
                            if (!(array[i] instanceof SiteEntry entry))
                            {
                                throw new IllegalStateException(language.getKey() + " " + part.getKey() + " \"" + key
                                    + "\": an array may hold strings or typed entries, not " + array[i]);
                            }
                            for (String problem : entry.problems())
                            {
                                problems.add(language.getKey() + " " + part.getKey() + " \"" + key + "\"[" + i + "]: "
                                    + problem);
                            }
                            list.add(entry.attributes());
                        }
                        values.put(key, list);
                    }
                    else
                    {
                        values.put(key, value);
                    }
                }
                if (localizable instanceof DocPage && values.containsKey("outline"))
                {
                    String where = language.getKey() + " " + part.getKey();
                    Set<String> ownKeys = ((NestedResourceBundle) bundle).getDelegate().keySet();
                    baseKeys.putIfAbsent(part.getKey(), ownKeys);
                    checkPage(where, bundle, ownKeys, baseKeys.get(part.getKey()), problems);
                    // A bundle for the page's class in this language, rather than only the
                    // base bundle, means the language has the page.
                    values.put("translated", !Locale.ROOT.equals(bundle.getLocale()));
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

    /**
     * Checks a page's outline and its keys in one language.
     *
     * @param where the language and part, for the messages.
     * @param bundle the page's bundle in that language, with the bundles it inherits.
     * @param ownKeys the keys of the page class's own bundles in that language: the
     *     language's bundle and the base bundle it falls back to.
     * @param baseKeys the keys of the page class's base bundle.
     * @param problems the list to add a message to for each problem found.
     */
    private static void checkPage(String where, ResourceBundle bundle, Set<String> ownKeys, Set<String> baseKeys,
        List<String> problems)
    {
        Set<String> outline = new HashSet<>(Arrays.asList(bundle.getStringArray("outline")));
        for (String key : outline)
        {
            if (!bundle.containsKey(key))
            {
                problems.add(where + " \"" + key + "\": in the outline but has no entry");
            }
        }
        for (String key : ownKeys)
        {
            if (!baseKeys.contains(key))
            {
                problems.add(where + " \"" + key + "\": not in the base bundle");
            }
        }
    }
}
