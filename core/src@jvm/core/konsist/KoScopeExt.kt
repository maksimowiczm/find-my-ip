package com.maksimowiczm.core.konsist

import com.lemonappdev.konsist.api.container.KoScope

fun KoScope.relativePackageTo(basePackage: String): String =
    requireNotNull(files.first().packagee)
        .name
        .removePrefix("$basePackage.")
        .substringBefore('.')
        .let { "$basePackage.$it" }