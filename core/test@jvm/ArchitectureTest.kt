package com.maksimowiczm.core.konsist

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.Test

class ArchitectureTest {
    @Test
    fun `core slices are isolated`() {
        val basePackage = "com.maksimowiczm.core"

        Konsist.slicesFromPackage(basePackage).assertImports { slice ->
            val currentPackage = slice.relativePackageTo(basePackage)
            allowPackage(currentPackage)
            allowPackage("$basePackage.room")
            allowOutsidePackage(basePackage)
            disallow()
        }
    }
}
