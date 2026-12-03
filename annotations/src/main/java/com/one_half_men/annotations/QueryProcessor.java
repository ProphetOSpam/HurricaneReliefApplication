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
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;

import com.google.auto.service.AutoService;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;

import lombok.AllArgsConstructor;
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

            fieldNames.forEach(field -> {
                averageCode.append(String.format("accum += %1$s;\n", field));
            });

            MethodSpec compare = MethodSpec.methodBuilder("compare")
                    .addModifiers(Modifier.PUBLIC)
                    .addParameter(ParameterSpec.builder(TypeName.get(element.asType()), "obj").build())
                    .addCode("""

                            """)
                    .build();

            Stream<FieldSpec> resultFields = element.getEnclosedElements().stream()
                    .filter(e -> e.getKind() == ElementKind.FIELD)
                    .map(field -> {
                        return FieldSpec.builder(double.class, field.getSimpleName().toString(), Modifier.PUBLIC)
                                .build();
                    });

            resultClass = TypeSpec.classBuilder("Result")
                    .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                    .addAnnotation(AllArgsConstructor.class)
                    .addFields((Iterable<FieldSpec>) resultFields::iterator)
                    .addMethod(compare)
                    .build();
        }

        TypeSpec queryClass;
        {
            StringBuilder matchesCode = new StringBuilder();

            Stream<String> matchLines = fieldNames.stream().map(field -> {
                char[] fieldGetter = field.toCharArray();
                fieldGetter[0] = Character.toUpperCase(fieldGetter[0]);

                return String.format("%s.matches(obj.get%s())", field, new String(fieldGetter));
            });

            matchesCode.append(String.format("return new Result(%s);", String.join(", ", matchLines.toList())));

            MethodSpec matches = MethodSpec.methodBuilder("matches")
                    .addModifiers(Modifier.PUBLIC)
                    .returns(ClassName.get("", "Result"))
                    .addParameter(ParameterSpec.builder(TypeName.get(element.asType()), "obj").build())
                    .addCode(matchesCode.toString())
                    .build();

            Stream<FieldSpec> queryFields = element.getEnclosedElements().stream()
                    .filter(e -> e.getKind() == ElementKind.FIELD)
                    .map(field -> {
                        return FieldSpec.builder(TypeName.get(getGenericType(IQuery.class, field.asType())),
                                field.getSimpleName().toString(), Modifier.PUBLIC).build();
                    });

            queryClass = TypeSpec.classBuilder(queryClassName)
                    .addModifiers(Modifier.PUBLIC)
                    .addFields((Iterable<FieldSpec>) queryFields::iterator)
                    .addAnnotation(generated)
                    .addAnnotation(Builder.class)
                    .addType(resultClass)
                    .addSuperinterface(
                            getGenericType(IQuery.class, element.asType()))
                    // ParameterizedTypeName.get(ClassName.get(IQuery.class), element.asType()))
                    .addMethod(matches)
                    .build();
        }

        note(queryClass.toString(), element);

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
