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

import java.util.Set;

/**
 * Facts about one library that are the same in every language: what it requires, its
 * current version if it is published to Maven Central, and a shorter summary of its
 * requirements for the home page's list if that differs from the full one.
 */
public class Library extends SiteEntry
{
    private static final Set<String> REQUIRED = Set.of("requires");
    private static final Set<String> OPTIONAL = Set.of("version", "summary");

    /**
     * Creates an empty entry, for the bundle loader to fill in.
     */
    public Library()
    {
    }

    @Override
    protected Set<String> requiredAttributes()
    {
        return REQUIRED;
    }

    @Override
    protected Set<String> optionalAttributes()
    {
        return OPTIONAL;
    }
}
