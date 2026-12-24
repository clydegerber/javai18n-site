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
 * A file shown as a code block: its name, its language for syntax highlighting, and its
 * code. The home page's worked example is an array of these, in the base bundle only,
 * since the code is the same in every language.
 */
public class CodeFile extends SiteEntry
{
    private static final Set<String> REQUIRED = Set.of("name", "lang", "code");

    /**
     * Creates an empty file, for the bundle loader to fill in.
     */
    public CodeFile()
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
        return Set.of();
    }
}
