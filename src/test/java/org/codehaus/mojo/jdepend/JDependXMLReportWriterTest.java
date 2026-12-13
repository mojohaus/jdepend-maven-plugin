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

import javax.xml.parsers.DocumentBuilderFactory;

import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;

import jdepend.framework.JavaClass;
import jdepend.framework.JavaPackage;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JDependXMLReportWriterTest {
    private final StringWriter output = new StringWriter();
    private final JDependXMLReportWriter writer = new JDependXMLReportWriter(new PrintWriter(output));

    @Test
    void preservesSourceFileMetadata() throws Exception {
        JavaClass sample = new JavaClass("example.Sample");
        for (String source : Arrays.asList(
                "Sample.java",
                "<generated>",
                "A&B.java",
                "A\"B.java",
                "A&amp;B.java",
                "A>B.java",
                "A'B.java",
                "A\tB\nC\rD.java",
                "示例-\uD83D\uDE00.java")) {
            output.getBuffer().setLength(0);
            sample.setSourceFile(source);
            writer.printClassName(sample);

            Element element = parse(output.toString());
            assertEquals(source, element.getAttribute("sourceFile"));
            assertEquals(source, sample.getSourceFile());
        }
    }

    @Test
    void escapesBinaryClassNames() throws Exception {
        writer.printClassName(new JavaClass("example.A&B"));
        assertEquals("example.A&B", parse(output.toString()).getTextContent().trim());
    }

    @Test
    void escapesPackageNamesAndDependencies() throws Exception {
        JavaPackage pkg = new JavaPackage("a&b");
        writer.printPackageHeader(pkg);
        writer.printPackageName(new JavaPackage("x&y"));

        Element element = parse(output + "</Package>");
        assertEquals("a&b", element.getAttribute("name"));
        assertEquals("x&y", element.getTextContent().trim());
    }

    @Test
    void escapesCycleNamesAndMembers() throws Exception {
        writer.printCycleHeader(new JavaPackage("a&b"));
        writer.printCycleContributor(new JavaPackage("x&y"));

        Element element = parse(output + "</Package>");
        assertEquals("a&b", element.getAttribute("Name"));
        assertEquals("x&y", element.getTextContent().trim());
    }

    @Test
    void rejectsCharactersThatXmlCannotRepresent() {
        JavaClass sample = new JavaClass("example.Sample");
        sample.setSourceFile("A\0B.java");
        assertThrows(IllegalArgumentException.class, () -> writer.printClassName(sample));
    }

    private static Element parse(String xml) throws Exception {
        return DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new InputSource(new StringReader(xml)))
                .getDocumentElement();
    }
}
