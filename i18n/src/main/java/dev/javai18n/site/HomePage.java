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
 * The home page's text: its title and description, the hero, and everything below it, from the library list to the project table. Its one block is the HomeBody component, which reads the rest of these strings. Each feature card is a typed {@link Feature} entry, and the table's column headers are an array. Its bundle, HomePageBundle.json, also inherits every string in SiteTextBundle.json.
 */
public class HomePage extends DocPage
{
    /**
     * Creates the text in the default locale.
     */
    public HomePage()
    {
    }
}
