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

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

/**
 * The JAX-RS and Bean Validation annotations the {@link Analyzer} reads, in both the {@code javax} and the
 * {@code jakarta} namespace.
 */
final class JaxRs {

    static final List<Class<? extends Annotation>> PATH = of(javax.ws.rs.Path.class, jakarta.ws.rs.Path.class);

    static final List<Class<? extends Annotation>> CONSUMES =
            of(javax.ws.rs.Consumes.class, jakarta.ws.rs.Consumes.class);

    static final List<Class<? extends Annotation>> PRODUCES =
            of(javax.ws.rs.Produces.class, jakarta.ws.rs.Produces.class);

    static final List<Class<? extends Annotation>> GET = of(javax.ws.rs.GET.class, jakarta.ws.rs.GET.class);

    static final List<Class<? extends Annotation>> PUT = of(javax.ws.rs.PUT.class, jakarta.ws.rs.PUT.class);

    static final List<Class<? extends Annotation>> POST = of(javax.ws.rs.POST.class, jakarta.ws.rs.POST.class);

    static final List<Class<? extends Annotation>> DELETE = of(javax.ws.rs.DELETE.class, jakarta.ws.rs.DELETE.class);

    static final List<Class<? extends Annotation>> OPTIONS = of(javax.ws.rs.OPTIONS.class, jakarta.ws.rs.OPTIONS.class);

    static final List<Class<? extends Annotation>> HEAD = of(javax.ws.rs.HEAD.class, jakarta.ws.rs.HEAD.class);

    static final List<Class<? extends Annotation>> QUERY_PARAM =
            of(javax.ws.rs.QueryParam.class, jakarta.ws.rs.QueryParam.class);

    static final List<Class<? extends Annotation>> HEADER_PARAM =
            of(javax.ws.rs.HeaderParam.class, jakarta.ws.rs.HeaderParam.class);

    static final List<Class<? extends Annotation>> PATH_PARAM =
            of(javax.ws.rs.PathParam.class, jakarta.ws.rs.PathParam.class);

    static final List<Class<? extends Annotation>> FORM_PARAM =
            of(javax.ws.rs.FormParam.class, jakarta.ws.rs.FormParam.class);

    static final List<Class<? extends Annotation>> COOKIE_PARAM =
            of(javax.ws.rs.CookieParam.class, jakarta.ws.rs.CookieParam.class);

    static final List<Class<? extends Annotation>> DEFAULT_VALUE =
            of(javax.ws.rs.DefaultValue.class, jakarta.ws.rs.DefaultValue.class);

    static final List<Class<? extends Annotation>> CONTEXT =
            of(javax.ws.rs.core.Context.class, jakarta.ws.rs.core.Context.class);

    static final List<Class<? extends Annotation>> NOT_NULL =
            of(javax.validation.constraints.NotNull.class, jakarta.validation.constraints.NotNull.class);

    private static final List<Class<?>> URI_INFO =
            Arrays.asList(javax.ws.rs.core.UriInfo.class, jakarta.ws.rs.core.UriInfo.class);

    private JaxRs() {}

    @SafeVarargs
    private static List<Class<? extends Annotation>> of(Class<? extends Annotation>... types) {
        return Arrays.asList(types);
    }

    /**
     * @param annotation the annotation to check.
     * @param types the annotation types of one kind, such as {@link #PATH}.
     * @return {@code true} if {@code annotation} is one of {@code types}.
     */
    static boolean is(Annotation annotation, List<Class<? extends Annotation>> types) {
        return types.contains(annotation.annotationType());
    }

    /**
     * @param element the class or method to read.
     * @param types the annotation types of one kind, such as {@link #PATH}.
     * @return the first of {@code types} present on {@code element}, or {@code null} if there is none.
     */
    static Annotation get(AnnotatedElement element, List<Class<? extends Annotation>> types) {
        for (Class<? extends Annotation> type : types) {
            Annotation annotation = element.getAnnotation(type);
            if (annotation != null) {
                return annotation;
            }
        }
        return null;
    }

    /**
     * @param element the method to check.
     * @param types the annotation types of one kind, such as {@link #GET}.
     * @return {@code true} if one of {@code types} is present on {@code element}.
     */
    static boolean isPresent(AnnotatedElement element, List<Class<? extends Annotation>> types) {
        return get(element, types) != null;
    }

    /**
     * @param type the parameter type.
     * @return {@code true} if {@code type} is a {@code UriInfo} of either namespace.
     */
    static boolean isUriInfo(Class<?> type) {
        for (Class<?> uriInfo : URI_INFO) {
            if (uriInfo.isAssignableFrom(type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param annotation an annotation of {@link #PATH}, a parameter annotation or {@link #DEFAULT_VALUE}.
     * @return its {@code value()}.
     */
    static String value(Annotation annotation) {
        return (String) invokeValue(annotation);
    }

    /**
     * @param annotation an annotation of {@link #CONSUMES} or {@link #PRODUCES}.
     * @return its {@code value()}.
     */
    static String[] values(Annotation annotation) {
        return (String[]) invokeValue(annotation);
    }

    private static Object invokeValue(Annotation annotation) {
        try {
            return annotation.annotationType().getMethod("value").invoke(annotation);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot read value() of " + annotation, e);
        }
    }
}
