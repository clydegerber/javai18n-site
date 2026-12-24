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
 * The strings of the site's framework, Starlight: the search box, the theme and language
 * menus, the table of contents, the untranslated-page notice, and the strings Starlight
 * passes to its code blocks and its search. Starlight comes with these; its keys are
 * Starlight's own. The bundles, StarlightTextBundle.json and its translations, started as
 * copies of them so that all of the site's text is in bundles, and any change made here
 * replaces Starlight's string.
 *
 * <p>Unlike the other parts, StarlightText does not extend SiteText: Starlight accepts only
 * its own keys.
 */
public class StarlightText extends LocalizableImpl
{
    /**
     * Creates the strings in the default locale.
     */
    public StarlightText()
    {
    }
}
