package com.maksimowiczm.core.konsist

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration

fun Iterable<KoFileDeclaration>.assertImports(configure: MutableCollection<ImportRule>.() -> Unit) {
    failOnViolations("Imports not allowed:", importViolations(configure))
}

fun Sequence<KoScope>.assertImports(configure: MutableCollection<ImportRule>.(KoScope) -> Unit) {
    val violations = flatMap { slice ->
        slice.files.importViolations { configure(slice) }.asSequence()
    }
        .toList()
    failOnViolations("Imports not allowed:", violations)
}

private fun Iterable<KoFileDeclaration>.importViolations(
    configure: MutableCollection<ImportRule>.() -> Unit,
): List<String> {
    val rules = mutableListOf<ImportRule>().apply(configure)

    return flatMap { file ->
        file.imports.filterNot { rules.permits(file, it) }.map { "${file.path}: ${it.name}" }
    }
}
