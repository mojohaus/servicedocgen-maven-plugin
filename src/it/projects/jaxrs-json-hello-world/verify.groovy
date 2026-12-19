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
import groovy.xml.XmlSlurper

File doc = new File(basedir, 'target/site/servicedoc/index.html')
assert doc.exists()

def html = new XmlSlurper().parse(doc)

assert 'Hello World Documentation' == html.body.div[0].h1.text()
assert 'This is the detailed documentation of the Hello World service.' == html.body.div[0].div[0].p.text()
assert '1.0.0-SNAPSHOT' == html.body.div[0].div.div[0].span.text()
assert 'mailto:joerg.hohwiller@googlemail.com' == html.body.div[0].div.div[1].span.a.@href.text()
assert 'J\u00F6rg Hohwiller' == html.body.div[0].div.div[1].span.a.text()
assert 'http://www.apache.org/licenses/LICENSE-2.0.txt' == html.body.div[0].div.div[2].span.a.@href.text()
assert 'Apache Software Licenese' == html.body.div[0].div.div[2].span.a.text()
assert 'HelloWorldRestService' == html.body.div[1].ul.li.div.h2.span[0].a.text()
assert 'This is a REST-Service to say hello to the world.' == html.body.div[1].ul.li.div.h2.span[1].a.text()

// every Velocity tool reference must have been rendered
for (name in ['index.html', 'OpenApi.yaml', 'SwaggerUI.html']) {
    def text = new File(basedir, 'target/site/servicedoc/' + name).text
    assert !(text =~ /\$(esc|display)\./) : "unrendered Velocity tool reference in ${name}"
}

// one entry per JAX-RS method, with its HTTP method, path, parameters and responses
def operations = html.'**'.findAll { it.name() == 'li' && it.@class.text().endsWith(' operation') }
assert ['post /hello-world/v1/echo', 'delete /hello-world/v1/world', 'get /hello-world/v1/world'] ==
        operations.collect { it.div[0].h3.span[0].text().trim() + ' ' + it.div[0].h3.span[1].text().trim() }
def rows = { String id, int table ->
    def content = html.'**'.find { it.name() == 'div' && it.@id.text() == id }
    assert content : "no operation ${id}"
    content.table[table].tbody.tr.collect { tr -> tr.td.collect { it.text().trim() } }
}
assert [['message', 'body', 'String', 'string', '"text"', '', 'the message to echo.']] == rows('post__echo', 0)
assert ['200', '400'] == rows('post__echo', 1).collect { it[0] }
assert ['400', 'Error', 'IllegalArgumentException'] == rows('post__echo', 1)[1][0..2]
assert ['200', 'Success', 'String'] == rows('get__world', -1)[0][0..2]
assert ['204'] == rows('delete__world', -1).collect { it[0] }

// the OpenAPI YAML lists the same operations
String yaml = new File(basedir, 'target/site/servicedoc/OpenApi.yaml').getText('UTF-8').replace('\r\n', '\n')
assert ['/hello-world/v1/echo', '/hello-world/v1/world'] == (yaml =~ /(?m)^  (\/\S+):$/).collect { it[1] }
assert yaml.contains('''\
  /hello-world/v1/echo:
    post:
      description: Echos the given message.
      operationId: post__echo
      requestBody:
        content:
          application/json:
            schema:
              type: string
      responses:
        '200':
''')
assert yaml.contains("        '400':\n          description: if the given message is invalid (e.g. <code>null</code>).\n")
assert yaml =~ /(?s)  \/hello-world\/v1\/world:\n    delete:\n.*?operationId: delete__world\n      responses:\n        '204':\n/
assert yaml =~ /(?s)\n    get:\n      description: Says hello to the world\.\n      operationId: get__world\n      responses:\n        '200':\n/
