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

/**
 * The text the library pages share: the facts line under each page's introduction and the "See also" line at its end. Each library's page is a subclass, such as {@link CoreLibraryPage}, whose bundles inherit these strings. Its bundle, LibraryPageBundle.json, also inherits every string in SiteTextBundle.json.
 */
public class LibraryPage extends DocPage
{
    /**
     * Creates the text in the default locale.
     */
    public LibraryPage()
    {
    }
}
