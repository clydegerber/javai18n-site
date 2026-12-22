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
package demo;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import dev.javai18n.swing.SwingModuleRegistrar;
import dev.javai18n.swing.test.AppFrame;

/**
 * Runs the i18n-swing file explorer demo in the browser under CheerpJ. The window fills
 * the page without a title bar, and the home folder gets a few sample files.
 */
public class BrowserDemo
{
    public static void main(String[] args)
    {
        seedSampleFiles(Path.of(System.getProperty("user.home")));
        SwingModuleRegistrar.ensureRegistered();
        SwingUtilities.invokeLater(() ->
        {
            AppFrame frame = AppFrame.create();
            frame.setUndecorated(true);
            frame.pack();
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
            // The demo packs its window after a language change so that it fits the new
            // labels. Here the window should keep filling the page, so once the menu
            // action has finished, maximize it again.
            frame.addLocaleEventListener(event -> SwingUtilities.invokeLater(() -> fillPage(frame)));
            // A look-and-feel change packs the window too.
            UIManager.addPropertyChangeListener(event ->
            {
                if ("lookAndFeel".equals(event.getPropertyName()))
                {
                    SwingUtilities.invokeLater(() -> fillPage(frame));
                }
            });
            // The demo's Exit command only disposes the window. End the program so that
            // the page can tell it has closed.
            frame.addWindowListener(new WindowAdapter()
            {
                @Override
                public void windowClosed(WindowEvent e)
                {
                    System.exit(0);
                }
            });
            frame.setVisible(true);
        });
    }

    private static void fillPage(Frame frame)
    {
        frame.setExtendedState(Frame.NORMAL);
        frame.setBounds(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds());
        frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        frame.validate();
        frame.repaint();
    }

    /**
     * Creates sample files in the home folder unless they are already there. CheerpJ keeps
     * the home folder in the browser's storage, so they persist between visits.
     */
    private static void seedSampleFiles(Path home)
    {
        Path readme = home.resolve("README.txt");
        if (Files.exists(readme))
        {
            return;
        }
        try
        {
            write(readme, "This file explorer runs in your browser. Its files live in the browser's storage.\n"
                    + "Change the language from the Preferences menu: every label, menu and date follows.\n");
            Path docs = Files.createDirectories(home.resolve("Documents"));
            write(docs.resolve("Notes.txt"), "Sort by name and change the language: the order follows each locale's rules.\n");
            write(docs.resolve("Résumé.txt"), "Accented names sort with their base letters.\n");
            write(docs.resolve("Zürich.txt"), "Grüezi!\n");
            write(docs.resolve("東京.txt"), "こんにちは\n");
            write(docs.resolve("서울.txt"), "안녕하세요\n");
            write(docs.resolve("budget.csv"), "Item,Amount\nTrain,120\nHotel,480\n");
            Path pictures = Files.createDirectories(home.resolve("Pictures"));
            try (InputStream in = AppFrame.class.getResourceAsStream("/dev/javai18n/swing/test/folder.png"))
            {
                if (null != in)
                {
                    Files.copy(in, pictures.resolve("folder.png"), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        catch (IOException ex)
        {
            System.getLogger(BrowserDemo.class.getName()).log(System.Logger.Level.WARNING, "Could not create sample files", ex);
        }
    }

    private static void write(Path file, String text) throws IOException
    {
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }
}
