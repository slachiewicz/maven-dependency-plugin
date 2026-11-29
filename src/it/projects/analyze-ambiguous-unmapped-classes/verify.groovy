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

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

String log = new File(basedir, "build.log").text.replace("\r\n", "\n")

int ambiguous = log.indexOf("[INFO] Used classes found in more than one dependency:")
assert ambiguous >= 0 : "ambiguous classes are not listed"
int unmapped = log.indexOf("[INFO] Used classes not found in any dependency:")
assert unmapped > ambiguous : "unmapped classes are not listed after the ambiguous ones"

String ambiguousBlock = log.substring(ambiguous, unmapped)
assert ambiguousBlock.contains("[INFO]    class org.apache.commons.logging.Log\n")
assert ambiguousBlock.contains("[INFO]       in commons-logging:commons-logging:jar:1.2:compile (selected)\n")
assert ambiguousBlock.contains("[INFO]       in org.slf4j:jcl-over-slf4j:jar:1.7.36:compile\n")
assert log.substring(unmapped).contains("[INFO]    class org.apache.commons.lang3.StringUtils\n")

File htmlFile = new File(basedir, "target/reports/dependency-analysis.html")
assert htmlFile.isFile() : "Dependency analysis file missing " + htmlFile
Document doc = Jsoup.parse(htmlFile, "UTF-8")

Element ambiguousSection = doc.select("section:has(> h2:matchesOwn(^Ambiguous Used Classes\$))").first()
assert ambiguousSection != null : "no Ambiguous Used Classes section in " + htmlFile
assert ambiguousSection.select("th")*.text() == ["Used class", "Candidate artifacts", "Selected artifact"]
List<String> logRow = ambiguousSection.select("tr:has(td)")
        .collect { it.select("td")*.text() }
        .find { it[0] == "org.apache.commons.logging.Log" }
assert logRow != null : "org.apache.commons.logging.Log is not in the ambiguous table"
assert logRow[1] == "commons-logging:commons-logging:jar:1.2, org.slf4j:jcl-over-slf4j:jar:1.7.36"
assert logRow[2] == "commons-logging:commons-logging:jar:1.2"

Element unmappedSection =
        doc.select("section:has(> h2:matchesOwn(^Used Classes Not Found in Any Dependency\$))").first()
assert unmappedSection != null : "no Used Classes Not Found in Any Dependency section in " + htmlFile
assert unmappedSection.select("th")*.text() == ["Used class"]
assert unmappedSection.select("td")*.text().contains("org.apache.commons.lang3.StringUtils")

return true
