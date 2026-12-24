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
 * The site's description for search engines, which Starlight uses for a page that has no
 * description of its own, and the social card image's alternative text. Both are in
 * English, like the card, so SiteMetadataBundle.json is the only bundle and every language
 * falls back to it. Its strings are not inherited by the other parts.
 */
public class SiteMetadata extends SiteText
{
    /**
     * Creates the metadata in the default locale.
     */
    public SiteMetadata()
    {
    }
}
