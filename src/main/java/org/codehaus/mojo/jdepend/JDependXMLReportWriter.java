package org.codehaus.mojo.jdepend;

/*
 * #%L
 * JDepend Maven Plugin
 * %%
 * Copyright (C) 2006 - 2014 Codehaus
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import java.io.PrintWriter;

import jdepend.framework.JavaClass;
import jdepend.framework.JavaPackage;
import jdepend.xmlui.JDepend;

/**
 * JDepend 2.9.5 writes class-file metadata directly into its XML. Escape the values at the
 * output hooks so JDepend still analyzes and sorts the original names.
 */
final class JDependXMLReportWriter extends JDepend {
    JDependXMLReportWriter(PrintWriter writer) {
        super(writer);
    }

    @Override
    protected void printClassName(JavaClass javaClass) {
        getWriter().println(tab(4) + "<Class sourceFile=\"" + escape(javaClass.getSourceFile()) + "\">");
        getWriter().println(tab(5) + escape(javaClass.getName()));
        getWriter().println(tab(4) + "</Class>");
    }

    @Override
    protected void printPackageHeader(JavaPackage javaPackage) {
        printSectionBreak();
        getWriter().println(tab(2) + "<Package name=\"" + escape(javaPackage.getName()) + "\">");
    }

    @Override
    protected void printPackageName(JavaPackage javaPackage) {
        getWriter().println(tab(4) + "<Package>" + escape(javaPackage.getName()) + "</Package>");
    }

    @Override
    protected void printCycleHeader(JavaPackage javaPackage) {
        getWriter().println(tab(2) + "<Package Name=\"" + escape(javaPackage.getName()) + "\">");
    }

    @Override
    protected void printCycleContributor(JavaPackage javaPackage) {
        // JDepend also delegates printCycleTarget here.
        getWriter().println(tab(3) + "<Package>" + escape(javaPackage.getName()) + "</Package>");
    }

    /** Produce XML 1.0 suitable for both element text and double-quoted attributes. */
    private static String escape(String value) {
        StringBuilder result = new StringBuilder(value.length());
        for (int offset = 0; offset < value.length(); ) {
            int c = value.codePointAt(offset);
            offset += Character.charCount(c);
            switch (c) {
                case '&':
                    result.append("&amp;");
                    break;
                case '<':
                    result.append("&lt;");
                    break;
                case '>':
                    result.append("&gt;");
                    break;
                case '"':
                    result.append("&quot;");
                    break;
                case '\t':
                case '\n':
                case '\r':
                    // Literal whitespace in attributes is normalized to spaces by XML parsers.
                    result.append("&#").append(c).append(';');
                    break;
                default:
                    // XML 1.0 cannot represent these characters, even as numeric references.
                    if (c < 0x20 || (c >= 0xD800 && c <= 0xDFFF) || c == 0xFFFE || c == 0xFFFF) {
                        throw new IllegalArgumentException(String.format("Invalid XML 1.0 character U+%04X", c));
                    }
                    result.appendCodePoint(c);
            }
        }
        return result.toString();
    }
}
