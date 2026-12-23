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
 * Facts about each library that are the same in every language: its current version and
 * what it requires. Each library is a typed {@link Library} entry in the base bundle,
 * LibrariesBundle.json, and there are no other bundles, so every language falls back to
 * it and a release changes one file.
 */
public class Libraries extends SiteText
{
    /**
     * Creates the text in the default locale.
     */
    public Libraries()
    {
    }
}
