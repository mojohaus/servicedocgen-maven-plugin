/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.codehaus.mojo.servicedocgen;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

public class JaxRsTest extends Assertions {

    /**
     * Every kind of annotation in {@link JaxRs} has the {@code javax} type first and the {@code jakarta} type of the
     * same name second.
     *
     * @throws Exception if a field cannot be read.
     */
    @Test
    public void testEveryKindHasJavaxAndJakarta() throws Exception {
        int kinds = 0;
        for (Field field : JaxRs.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || !List.class.equals(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            List<?> types = (List<?>) field.get(null);
            assertThat(types).as(field.getName()).hasSize(2);
            String javax = ((Class<?>) types.get(0)).getName();
            String jakarta = ((Class<?>) types.get(1)).getName();
            assertThat(javax).as(field.getName()).startsWith("javax.");
            assertThat(jakarta).as(field.getName()).isEqualTo("jakarta." + javax.substring("javax.".length()));
            kinds++;
        }
        assertThat(kinds).isEqualTo(18);
    }
}
