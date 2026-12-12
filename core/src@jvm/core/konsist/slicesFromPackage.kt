package com.maksimowiczm.core.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope

fun Konsist.slicesFromPackage(packagee: String): Sequence<KoScope> =
    scopeFromProduction()
        .slice { it.hasPackage("$packagee..") }
        .files
        .asSequence()
        .mapNotNull { it.packagee?.name }
        .distinct()
        .filterNot { it == packagee }
        .map { it.removePrefix("$packagee.").substringBefore('.') }
        .distinct()
        .map { slice -> scopeFromPackage("$packagee.$slice..") }
