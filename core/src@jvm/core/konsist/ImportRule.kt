package com.maksimowiczm.core.konsist

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoImportDeclaration
import kotlin.reflect.KClass

data class ImportRule(
    val allowed: Boolean,
    val matches: KoFileDeclaration.(KoImportDeclaration) -> Boolean,
)

fun MutableCollection<ImportRule>.allow(
    predicate: KoFileDeclaration.(import: KoImportDeclaration) -> Boolean = { true },
) {
    this += ImportRule(allowed = true, matches = predicate)
}

fun MutableCollection<ImportRule>.disallow(
    predicate: KoFileDeclaration.(import: KoImportDeclaration) -> Boolean = { true },
) {
    this += ImportRule(allowed = false, matches = predicate)
}

fun Iterable<ImportRule>.permits(file: KoFileDeclaration, import: KoImportDeclaration): Boolean =
    firstOrNull { rule -> rule.matches(file, import) }?.allowed ?: false

fun MutableCollection<ImportRule>.allow(vararg types: KClass<*>) {
    val names = types.mapNotNull { it.qualifiedName }
    allow { import -> import.name.matchesAnyName(names) }
}

fun MutableCollection<ImportRule>.allow(scope: KoScope) {
    val declarations =
        scope.classesAndInterfacesAndObjects() + scope.functions() + scope.properties()
    val names = declarations.mapNotNull { it.fullyQualifiedName }
    allow { import -> import.name.matchesAnyName(names) }
}

fun MutableCollection<ImportRule>.allowPackage(vararg packages: String) {
    val names = packages.map { it.removeSuffix("..") }
    allow { import -> import.name.matchesAnyName(names) }
}

fun MutableCollection<ImportRule>.allowOutsidePackage(basePackage: String) {
    allow { import ->
        val importName = import.name
        importName != basePackage && !importName.startsWith("$basePackage.")
    }
}

private fun String.matchesAnyName(names: Iterable<String>) = names.any {
    this == it || startsWith("$it.")
}
