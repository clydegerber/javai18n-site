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
 * A page of the site, written as Markdown. A page's base bundle holds its path, such as
 * libraries/core, and its outline: an array of the keys of its blocks, in order. Each block
 * is one entry: a heading, a paragraph, a list, a table, a code block or a component. The
 * base bundle also holds the page's title and description and the English text of every
 * block.
 *
 * <p>A language's bundle, such as CoreLibraryPageBundle_fr.xml, holds the title and
 * description and each block it translates. A block it leaves out, usually a code block,
 * comes from the base bundle by locale fallback, so code that is the same in every
 * language is written once. A page is published in a language only when that language has
 * a bundle for it; otherwise the site shows the English page with a notice.
 *
 * <p>DocPage has no bundles of its own. Its subclasses' bundles inherit the strings in
 * SiteTextBundle.json.
 */
public abstract class DocPage extends SiteText
{
    /**
     * Creates the page's text in the default locale.
     */
    protected DocPage()
    {
    }
}
