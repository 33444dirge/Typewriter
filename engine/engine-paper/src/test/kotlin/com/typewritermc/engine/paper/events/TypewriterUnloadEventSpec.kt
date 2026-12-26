package com.typewritermc.engine.paper.events

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.plugin.PluginManager

class TypewriterUnloadEventSpec : FunSpec({
    listOf(
        Triple("shutdown", true, false),
        Triple("global tick", true, true),
        Triple("region tick", true, false),
        Triple("async reload", false, false),
    ).forEach { (context, primary, global) ->
        test("unload event is delivered under the Bukkit event contract on $context") {
            mockkStatic(Bukkit::class)
            try {
                every { Bukkit.isPrimaryThread() } returns primary
                every { Bukkit.isGlobalTickThread() } returns global
                val manager = mockk<PluginManager>()
                every { Bukkit.getPluginManager() } returns manager
                every { manager.callEvent(any()) } answers {
                    val event = firstArg<TypewriterUnloadEvent>()
                    check(event.isAsynchronous != Bukkit.isPrimaryThread()) {
                        "Unload event rejected by the Bukkit event-thread contract"
                    }
                }

                val event = TypewriterUnloadEvent()
                event.callEvent() shouldBe true

                verify(exactly = 1) { manager.callEvent(event) }
            } finally {
                unmockkStatic(Bukkit::class)
            }
        }
    }
})
