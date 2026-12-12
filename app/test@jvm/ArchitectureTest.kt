package com.maksimowiczm.findmyip.app

import androidx.paging.PagingData
import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.konsist.allow
import com.maksimowiczm.core.konsist.allowOutsidePackage
import com.maksimowiczm.core.konsist.allowPackage
import com.maksimowiczm.core.konsist.assertImports
import com.maksimowiczm.core.konsist.disallow
import com.maksimowiczm.core.konsist.relativePackageTo
import com.maksimowiczm.core.konsist.slicesFromPackage
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.history.domain.AddressHistoryId
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.test.Test
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

class ArchitectureTest {
    @Test
    fun `enforce layer dependency hierarchy`() {
        Konsist.scopeFromProduction().assertArchitecture {
            val core = Layer("Core", "com.maksimowiczm.core..")
            val appCore = Layer("AppCore", "com.maksimowiczm.findmyip.core..")
            val capabilities = Layer("AppCapabilities", "com.maksimowiczm.findmyip.capabilities..")
            val features = Layer("AppFeatures", "com.maksimowiczm.findmyip.features..")
            val app = Layer("App", "com.maksimowiczm.findmyip.app..")

            core.dependsOnNothing()
            appCore.dependsOn(core)
            capabilities.dependsOn(core, appCore)
            features.dependsOn(core, appCore, capabilities)
            app.dependsOn(core, appCore, capabilities, features)
        }
    }

    @Test
    fun `core slices are isolated`() {
        val basePackage = "com.maksimowiczm.findmyip.core"
        val domainEventNames =
            Konsist.scopeFromProduction()
                .domainEvents()
                .mapNotNull { it.fullyQualifiedName }
                .toSet()
        val aggregateIdNames = aggregateIds.mapNotNull { it.qualifiedName }.toSet()
        val explicitlyAllowedImports = domainEventNames + aggregateIdNames

        Konsist.slicesFromPackage(basePackage).assertImports { slice ->
            val currentPackage = slice.relativePackageTo(basePackage)
            allowPackage(currentPackage)
            allowPackage("$basePackage.common")
            allow { import -> import.name in explicitlyAllowedImports }
            allowOutsidePackage(basePackage)
            disallow()
        }
    }

    @Test
    fun `feature slices are isolated`() {
        val basePackage = "com.maksimowiczm.findmyip.features"
        Konsist.slicesFromPackage(basePackage).assertImports { slice ->
            val currentPackage = slice.relativePackageTo(basePackage)
            allowPackage(currentPackage)
            allowOutsidePackage(basePackage)
            disallow()
        }
    }

    @Test
    fun `capability slices are isolated`() {
        val basePackage = "com.maksimowiczm.findmyip.capabilities"
        Konsist.slicesFromPackage(basePackage).assertImports { slice ->
            val currentPackage = slice.relativePackageTo(basePackage)
            allowPackage(currentPackage)
            allowOutsidePackage(basePackage)
            disallow()
        }
    }

    @Test
    fun `domain packages only use whitelisted imports`() {
        Konsist.scopeFromProject()
            .files
            .withPackage("com.maksimowiczm.findmyip..domain..")
            .assertImports {
                allow(
                    Instant::class,
                    Uuid::class,
                    Flow::class,
                    Serializable::class,
                    JvmInline::class,
                    PagingData::class,
                )
                allowPackage("kotlinx.serialization")
                allow(Konsist.scopeFromPackage("com.maksimowiczm.core.."))
                allow(Konsist.scopeFromPackage("com.maksimowiczm.findmyip..domain"))
                disallow()
            }
    }

    private fun KoScope.domainEvents() =
        (classes() + interfaces() + objects()).filter {
            it.hasParentOf(DomainEvent::class, indirectParents = true)
        }

    private val aggregateIds =
        arrayOf(ConnectionRecordId::class, AddressHistoryId::class, ProviderId::class)
}
