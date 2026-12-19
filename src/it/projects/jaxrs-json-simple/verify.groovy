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

assert 'Demo Documentation' == html.body.div[0].h1.text()
assert 'This is a showcase, example and integration test of the plugin.' == html.body.div[0].div[0].p.text()
assert '1.0-SNAPSHOT' == html.body.div[0].div.div[0].span.text()
assert 'mailto:joerg.hohwiller@googlemail.com' == html.body.div[0].div.div[1].span.a.@href.text()
assert 'J\u00F6rg Hohwiller' == html.body.div[0].div.div[1].span.a.text()
assert 'http://www.apache.org/licenses/LICENSE-2.0.txt' == html.body.div[0].div.div[2].span.a.@href.text()
assert 'Apache Software Licenese' == html.body.div[0].div.div[2].span.a.text()
assert 'DemoRestService' == html.body.div[1].ul.li.div.h2.span[0].a.text()
assert 'This is a cool REST-Service to demonstrate servicedocgen-maven-plugin.' == html.body.div[1].ul.li.div.h2.span[1].a.text()

// every Velocity tool reference must have been rendered
for (name in ['index.html', 'OpenApi.yaml', 'SwaggerUI.html']) {
    def text = new File(basedir, 'target/site/servicedoc/' + name).text
    assert !(text =~ /\$(esc|display)\./) : "unrendered Velocity tool reference in ${name}"
}

// one entry per JAX-RS method, with its HTTP method, path, parameters and responses
def operations = html.'**'.findAll { it.name() == 'li' && it.@class.text().endsWith(' operation') }
assert ['get /demo/v1/error', 'post /demo/v1/longs', 'post /demo/v1/string', 'delete /demo/v1/string/{id}', 'get /demo/v1/string/{id}'] ==
        operations.collect { it.div[0].h3.span[0].text().trim() + ' ' + it.div[0].h3.span[1].text().trim() }
def rows = { String id, int table ->
    def content = html.'**'.find { it.name() == 'div' && it.@id.text() == id }
    assert content : "no operation ${id}"
    content.table[table].tbody.tr.collect { tr -> tr.td.collect { it.text().trim() } }
}
assert ['id', 'path', 'long', 'integer'] == rows('get__string__id_', 0)[0][0..3]
assert ['200', 'Success', 'DemoTo<String>'] == rows('get__string__id_', -1)[0][0..2]
assert ['id', 'path', 'long', 'integer'] == rows('delete__string__id_', 0)[0][0..3]
assert ['204'] == rows('delete__string__id_', -1).collect { it[0] }
assert ['object', 'body', 'DemoTo<String>'] == rows('post__string', 0)[0][0..2]
assert ['200', '400'] == rows('post__string', -1).collect { it[0] }
assert ['objects', 'body', 'List<DemoTo<Long>>'] == rows('post__longs', 0)[0][0..2]
assert ['204', '500'] == rows('get__error', -1).collect { it[0] }
assert ['500', 'Error', 'IllegalStateException'] == rows('get__error', -1)[1][0..2]

// the OpenAPI YAML lists the same operations, with path parameters and schema references
String yaml = new File(basedir, 'target/site/servicedoc/OpenApi.yaml').getText('UTF-8').replace('\r\n', '\n')
assert ['/demo/v1/error', '/demo/v1/longs', '/demo/v1/string', '/demo/v1/string/{id}'] == (yaml =~ /(?m)^  (\/\S+):$/).collect { it[1] }
assert ['get__error', 'post__longs', 'post__string', 'delete__string__id_', 'get__string__id_'] == (yaml =~ /(?m)^      operationId: (\S+)$/).collect { it[1] }
assert yaml.contains('''\
      operationId: get__error
      responses:
        '204':
          description: No content
        '500':
          description: in every case.
''')
assert yaml.contains('''\
      operationId: post__longs
      requestBody:
        content:
          application/json:
            schema:
              type: array
              items:
                $ref: '#/components/schemas/DemoTo'
''')
assert yaml.contains('''\
      operationId: get__string__id_
      parameters:
        - name: id
          in: path
          description: is the primary key of the requested object.
          required: true
          schema:
            type: integer
''')
assert yaml.contains('''\
    DemoTo:
      type: object
      properties:
        parent:
          $ref: '#/components/schemas/DemoTo'
        id:
          type: integer
''')
