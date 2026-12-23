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

import dev.javai18n.core.LocalizableImpl;

/**
 * The base of the site's text. Its bundles hold the strings every part of the site shares:
 * SiteTextBundle.json has the site's name, and each language's bundle, such as
 * SiteTextBundle_fr.json, has that language's name for the language menu. The subclasses'
 * bundles add their own strings and inherit these.
 */
public class SiteText extends LocalizableImpl
{
    /**
     * Creates the site's shared text in the default locale.
     */
    public SiteText()
    {
    }
}
