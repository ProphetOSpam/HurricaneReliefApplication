module com.one_half_men.annotations {
    requires transitive java.compiler;
    requires com.google.auto.service;
    requires com.palantir.javapoet;
    requires lombok;

    exports com.one_half_men.annotations;
    exports com.one_half_men.annotations.matchable;
}
