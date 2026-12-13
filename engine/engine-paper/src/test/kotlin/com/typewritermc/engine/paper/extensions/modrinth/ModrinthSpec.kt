package com.typewritermc.engine.paper.extensions.modrinth

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.future.await
import java.net.http.HttpConnectTimeoutException
import java.util.concurrent.CompletableFuture
import javax.net.ssl.SSLHandshakeException

class ModrinthSpec : FunSpec({
    listOf(SSLHandshakeException("reset"), HttpConnectTimeoutException("timeout")).forEach { failure ->
        test("optional update check survives ${failure.javaClass.simpleName}") {
            val warnings = mutableListOf<String>()
            checkForUpdates({ warnings.add(it) }) {
                CompletableFuture.failedFuture<Unit>(failure).await()
            }
            warnings.single().contains(failure.javaClass.simpleName) shouldBe true
        }
    }

    test("shutdown cancellation propagates") {
        shouldThrow<CancellationException> {
            checkForUpdates({ error(it) }) { throw CancellationException() }
        }
    }

    test("successful check runs once without warnings") {
        var calls = 0
        checkForUpdates({ error(it) }) { calls++ }
        calls shouldBe 1
    }
})
