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

import dev.javai18n.core.AttributeCollection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A typed bundle entry: an object in a JSON bundle whose "type" names a subclass. Each
 * subclass names the attributes it requires and those it allows. A bundle entry resolves
 * as a whole, so a language's entry has to give every required attribute itself; the
 * generator reports any entry that leaves one out, or that has an attribute the type
 * doesn't know, rather than letting the page show nothing in its place.
 */
public abstract class SiteEntry implements AttributeCollection
{
    private final Map<String, String> attributes = new LinkedHashMap<>();
    private final List<String> problems = new ArrayList<>();

    /**
     * Creates an empty entry, for the bundle loader to fill in.
     */
    protected SiteEntry()
    {
    }

    /**
     * Returns the attributes every entry of this type must have.
     *
     * @return the required attribute names.
     */
    protected abstract Set<String> requiredAttributes();

    /**
     * Returns the attributes an entry of this type may leave out.
     *
     * @return the optional attribute names.
     */
    protected abstract Set<String> optionalAttributes();

    @Override
    public void setAttribute(String attributeName, Object attributeValue)
    {
        if (!requiredAttributes().contains(attributeName) && !optionalAttributes().contains(attributeName))
        {
            problems.add("unknown attribute \"" + attributeName + "\"");
        }
        else if (!(attributeValue instanceof String))
        {
            problems.add("attribute \"" + attributeName + "\" is not a string");
        }
        else
        {
            attributes.put(attributeName, (String) attributeValue);
        }
    }

    /**
     * Returns the entry's attributes, in the order the bundle gives them.
     *
     * @return the attributes, keyed by name.
     */
    public Map<String, String> attributes()
    {
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * Returns what is wrong with the entry: unknown or non-string attributes, and missing
     * required ones. An entry with no problems returns an empty list.
     *
     * @return a description of each problem.
     */
    public List<String> problems()
    {
        List<String> all = new ArrayList<>(problems);
        for (String name : requiredAttributes())
        {
            if (!attributes.containsKey(name))
            {
                all.add("missing attribute \"" + name + "\"");
            }
        }
        return all;
    }
}
