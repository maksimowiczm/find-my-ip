package com.maksimowiczm.core.konsist

import kotlin.test.fail

fun failOnViolations(rule: String, violations: List<String>) {
    if (violations.isNotEmpty()) {
        fail("$rule\n" + violations.joinToString("\n") { " - $it" })
    }
}
