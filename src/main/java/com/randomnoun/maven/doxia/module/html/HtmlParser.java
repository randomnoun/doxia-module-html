/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package com.randomnoun.maven.doxia.module.html;

import javax.inject.Named;
import javax.inject.Singleton;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.CharBuffer;

import org.apache.maven.doxia.parser.ParseException;
import org.apache.maven.doxia.parser.Xhtml5BaseParser;
import org.apache.maven.doxia.sink.Sink;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

/**
 * Parse an xhtml5 model and emit events into a Doxia Sink.
 */
@Singleton
@Named("html")
public class HtmlParser extends Xhtml5BaseParser {

    /**
     * {@inheritDoc}
     */
    protected void init() {
        super.init();
    }

    public void parse(Reader source, Sink sink, String reference) throws ParseException {

        try {
            StringBuilder sb = new StringBuilder();
            CharBuffer buffer = CharBuffer.allocate(1024);
            while (source.read(buffer) != -1) {
                buffer.flip();
                sb.append(buffer);
                buffer.clear();
            }
            Document doc = Jsoup.parse(sb.toString());
            doc.outputSettings()
                    .syntax(Document.OutputSettings.Syntax.xml) // Use XML syntax (self-closing tags)
                    // .escapeMode(Entities.EscapeMode.xhtml)      // Convert entities like &nbsp; to &#xa0;
                    .prettyPrint(false)
                    .charset("UTF-8");
            String cleanHtml = doc.html();
            super.parse(new StringReader(cleanHtml), sink, reference);

        } catch (IOException e) {
            throw new ParseException("Failed reading HTML source document", e);
        }
    }
}
