package com.one_half_men.annotations;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Generated;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;

import com.google.auto.service.AutoService;
import com.one_half_men.annotations.strength.GenericStrength;
import com.one_half_men.annotations.strength.ItemStrength;
import com.one_half_men.annotations.strength.NumberStrength;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;

import lombok.Builder;

@SupportedAnnotationTypes({ "com.one_half_men.annotations.*" })
@SupportedSourceVersion(SourceVersion.RELEASE_21)
@AutoService(Processor.class)
public class QueryProcessor extends AbstractProcessor {
    protected static final String QUERY_SUFFIX = "Query";

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (annotations.isEmpty()) {
            return false;
        }

        for (Element element : roundEnv.getElementsAnnotatedWith(Query.class)) {
            switch (element.getKind()) {
                case ElementKind.CLASS:
                case ElementKind.RECORD:
                case ElementKind.ENUM:
                    break;
                default:
                    error("Query can only apply to classes, records, and enums", element);
                    return false;
            }

            try {
                generateClass(element);
            } catch (IOException e) {
                error(e.getMessage(), element);
            }
        }

        return false;
    }

    /**
     * Generates the `XQuery` class for the class `element`.
     *
     * @param element The class to generate the query for
     * @throws IOException
     */
    private void generateClass(Element element) throws IOException {

        Types typeUtils = processingEnv.getTypeUtils();
        Elements elementUtils = processingEnv.getElementUtils();

        PackageElement pkg = processingEnv.getElementUtils().getPackageOf(element);

        List<String> fieldNames = element.getEnclosedElements().stream()
                .filter(e -> e.getKind() == ElementKind.FIELD)
                .map(field -> field.getSimpleName().toString())
                .collect(Collectors.toList());

        String queryClassName = element.getSimpleName() + QUERY_SUFFIX;

        AnnotationSpec generated = AnnotationSpec.builder(Generated.class)
                .addMember("value", String.format("\"%s\"", getClass().getPackageName()))
                .build();

        TypeSpec resultClass;
        {
            StringBuilder averageCode = new StringBuilder();
            averageCode.append("double accum = 0;\n");

            for (String fieldName : (Iterable<String>) fieldNames::iterator) {
                averageCode.append(String.format("accum += %1$s;\n", fieldName));
            }

            MethodSpec compare = MethodSpec.methodBuilder("compare")
                    .addModifiers(Modifier.PUBLIC)
                    .addParameter(ParameterSpec.builder(TypeName.get(element.asType()), "obj").build())
                    .addCode("""

                            """)
                    .build();

            resultClass = TypeSpec.classBuilder("Result")
                    .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                    .addFields((Iterable<FieldSpec>) resultFields::iterator)
                    .addMethod(compare)
                    .build();

            note(resultClass.toString(), element);
        }

        TypeSpec queryClass;
        {
            Stream<FieldSpec> queryFields = element.getEnclosedElements().stream()
                    .filter(e -> e.getKind() == ElementKind.FIELD)
                    .map(field -> {
                        TypeMirror comparable = getTypeMirror(Number.class);

                        if (typeUtils.isSubtype(field.asType(), comparable)) {
                            return FieldSpec.builder(
                                    TypeName.get(getGenericType(NumberStrength.class, field.asType())),
                                    field.getSimpleName().toString(),
                                    Modifier.PUBLIC)
                                    .build();
                        }

                        @SuppressWarnings("unchecked")
                        List<TypeMirror> typeArgs = (List<TypeMirror>) ((DeclaredType) field.asType())
                                .getTypeArguments();

                        if (typeArgs.size() == 1) {
                            TypeMirror collection = typeUtils
                                    .getDeclaredType(
                                            (TypeElement) typeUtils.asElement(getTypeMirror(Collection.class)));

                            if (typeUtils.isSubtype(field.asType(), collection)) {
                                return FieldSpec.builder(
                                        TypeName.get(getGenericType(Set.class,
                                                getGenericType(ItemStrength.class, field.asType(), typeArgs.get(0)))),
                                        field.getSimpleName().toString(),
                                        Modifier.PUBLIC)
                                        .build();
                            }
                        }

                        return FieldSpec.builder(
                                TypeName.get(getGenericType(GenericStrength.class, field.asType())),
                                field.getSimpleName().toString(),
                                Modifier.PUBLIC)
                                .build();
                    });
            // Stream<FieldSpec> fields = element.getEnclosedElements().stream()
            //         .filter(e -> e.getKind() == ElementKind.FIELD)
            //         .map(field -> {
            //             TypeName optionalFieldType = TypeName.get(typeUtils.getDeclaredType(
            //                     elementUtils.getTypeElement(Optional.class.getCanonicalName()),
            //                     field.asType()));
            //
            //             FieldSpec fieldSpec = FieldSpec
            //                     .builder(optionalFieldType, field.getSimpleName().toString(), Modifier.PUBLIC)
            //                     .addAnnotation(lombok.Builder.Default.class)
            //                     .initializer("Optional.empty()")
            //                     .build();
            //
            //             return fieldSpec;
            //         });

            StringBuilder matchesCode = new StringBuilder();
            // matchesCode.append(String.format("if (obj instanceof %s type) {\n", element.getSimpleName()));
            // qFields.forEach(s -> {
            //     char[] text = s.toCharArray();
            //     text[0] = Character.toUpperCase(text[0]);
            //     matchesCode.append(String.format(
            //             "\tif (%1$s() && !%1$s.get().equals(type.get%2$s())) return false;\n",
            //             s, new String(text)));
            // });
            //
            // matchesCode.append("""
            //             return true;
            //         }
            //
            //         return false;
            //         """);

            matchesCode.append("return new Result(\n");
            qFields
            matchesCode.append

            MethodSpec matches = MethodSpec.methodBuilder("matches")
                    .addModifiers(Modifier.PUBLIC)
                    .returns(boolean.class)
                    .addParameter(ParameterSpec.builder(TypeName.get(element.asType()), "obj").build())
                    .addCode(matchesCode.toString())
                    .build();

            queryClass = TypeSpec.classBuilder(queryClassName)
                    .addModifiers(Modifier.PUBLIC)
                    .addFields((Iterable<FieldSpec>) fields::iterator)
                    .addAnnotation(generated)
                    .addAnnotation(Builder.class)
                    // .addType(resultClass)
                    .addSuperinterface(typeUtils.getDeclaredType(
                            elementUtils.getTypeElement(IQuery.class.getCanonicalName()), element.asType()))
                    .addMethod(matches)
                    .build();
        }

        JavaFile javaFile = JavaFile.builder(pkg.toString(), queryClass).build();

        javaFile.writeTo(processingEnv.getFiler());
    }

    private TypeMirror getTypeMirror(Class<?> c) {
        Elements elementUtils = processingEnv.getElementUtils();

        return elementUtils.getTypeElement(c.getCanonicalName()).asType();
    }

    private TypeMirror getGenericType(Class<?> c, TypeMirror... type) {
        Types typeUtils = processingEnv.getTypeUtils();

        return typeUtils.getDeclaredType(
                (TypeElement) typeUtils.asElement(getTypeMirror(c)),
                type);
    }

    private void note(String msg, Element e) {
        printMessage(Diagnostic.Kind.NOTE, msg, e);
    }

    private void error(String msg, Element e) {
        printMessage(Diagnostic.Kind.ERROR, msg, e);
    }

    private void printMessage(Diagnostic.Kind kind, String msg, Element e) {
        processingEnv.getMessager().printMessage(kind, msg, e);
    }
}
